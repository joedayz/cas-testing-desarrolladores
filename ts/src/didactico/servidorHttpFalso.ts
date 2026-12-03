import { createServer, type IncomingMessage, type Server } from 'node:http';
import type { AddressInfo } from 'node:net';

export interface PeticionRegistrada { metodo: string; ruta: string; cabeceras: IncomingMessage['headers']; cuerpo: string }

export interface RespuestaFalsa { estado: number; cuerpo?: string; retrasoMs?: number }

/**
 * Servidor HTTP falso para pruebas de integracion (equivalente simple a WireMock).
 * Usa un puerto libre elegido por el sistema (puerto 0) para no chocar entre ejecuciones.
 */
export class ServidorHttpFalso {
  private servidor?: Server;
  private respuesta: RespuestaFalsa = { estado: 200, cuerpo: '{}' };
  readonly peticiones: PeticionRegistrada[] = [];

  get url(): string {
    const { port } = this.servidor!.address() as AddressInfo;
    return `http://127.0.0.1:${port}`;
  }

  responder(respuesta: RespuestaFalsa) { this.respuesta = respuesta; }

  reiniciar() {
    this.peticiones.length = 0;
    this.respuesta = { estado: 200, cuerpo: '{}' };
  }

  async iniciar(): Promise<void> {
    this.servidor = createServer((req, res) => {
      const trozos: Buffer[] = [];
      req.on('data', (t) => trozos.push(t));
      req.on('end', () => {
        this.peticiones.push({
          metodo: req.method ?? '', ruta: req.url ?? '', cabeceras: req.headers, cuerpo: Buffer.concat(trozos).toString(),
        });
        const { estado, cuerpo = '', retrasoMs = 0 } = this.respuesta;
        setTimeout(() => {
          res.writeHead(estado, { 'Content-Type': 'application/json' });
          res.end(cuerpo);
        }, retrasoMs);
      });
    });
    await new Promise<void>((ok) => this.servidor!.listen(0, '127.0.0.1', ok));
  }

  async detener(): Promise<void> {
    this.servidor?.closeAllConnections();
    await new Promise<void>((ok) => this.servidor!.close(() => ok()));
  }
}
