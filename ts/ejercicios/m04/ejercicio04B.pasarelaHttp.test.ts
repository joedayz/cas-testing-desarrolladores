import { afterAll, beforeAll, beforeEach, describe, it } from 'vitest';
import { ServidorHttpFalso } from '../../src/didactico/servidorHttpFalso';
import { PasarelaHttp } from '../../src/servicio/pasarelaHttp';

/**
 * EJERCICIO 04-B (intermedio) - Un servicio externo simulado a nivel de protocolo.
 * PasarelaHttp llama por HTTP a una pasarela. Contrato:
 *   POST /cobros  {"pedidoId":7,"importe":44}  ->  200 {"estado":"APROBADO" | "RECHAZADO"}
 * Fallo de red, timeout, 5xx o respuesta no valida -> PasarelaNoDisponibleError.
 *
 * ServidorHttpFalso (src/didactico) hace de WireMock: responder({estado, cuerpo, retrasoMs}) y peticiones[].
 * Escribe pruebas para:
 *   1. APROBADO   2. RECHAZADO
 *   3. El cuerpo enviado cumple el contrato (metodo, ruta, cabecera content-type y JSON {pedidoId:7, importe:44})
 *   4. HTTP 500   5. Cuerpo que no es JSON   6. Estado desconocido ("QUIZAS")
 *   7. Respuesta lenta (retrasoMs mayor que el timeout)
 *   8. Servicio caido: reserva un puerto con net.createServer().listen(0), anotalo y cierralo; nadie escucha ahi
 * Reflexion: por que puerto 0 (aleatorio) y no un puerto fijo como 3001?
 */
describe.skip('04-B PasarelaHttp', () => {
  const externa = new ServidorHttpFalso();
  let cliente: PasarelaHttp;

  beforeAll(() => externa.iniciar());
  afterAll(() => externa.detener());
  beforeEach(() => {
    externa.reiniciar();
    cliente = new PasarelaHttp(externa.url, 300);
  });

  it('respuesta aprobada', async () => {
    // TODO
    void cliente;
  });
});
