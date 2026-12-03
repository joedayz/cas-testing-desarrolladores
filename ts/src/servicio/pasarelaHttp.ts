import { PasarelaNoDisponibleError } from './errores';
import type { PasarelaPago, ResultadoPago } from './puertos';

/**
 * Cliente HTTP de la pasarela real.
 * Contrato: POST {url}/cobros  {"pedidoId":7,"importe":44}  ->  200 {"estado":"APROBADO"|"RECHAZADO"}
 * Cualquier fallo de red, timeout, 5xx o respuesta no valida se traduce en PasarelaNoDisponibleError.
 */
export class PasarelaHttp implements PasarelaPago {
  constructor(private readonly url: string, private readonly timeoutMs = 1000) {}

  async cobrar(pedidoId: number, importeCentimos: number): Promise<ResultadoPago> {
    try {
      const respuesta = await fetch(`${this.url}/cobros`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ pedidoId, importe: importeCentimos / 100 }),
        signal: AbortSignal.timeout(this.timeoutMs),
      });
      if (!respuesta.ok) throw new Error(`HTTP ${respuesta.status}`);
      const cuerpo = (await respuesta.json()) as { estado?: string };
      if (cuerpo.estado !== 'APROBADO' && cuerpo.estado !== 'RECHAZADO') throw new Error('estado desconocido');
      return cuerpo.estado;
    } catch {
      throw new PasarelaNoDisponibleError();
    }
  }
}
