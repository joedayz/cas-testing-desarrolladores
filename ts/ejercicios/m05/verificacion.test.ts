import { expect, inject, it } from 'vitest';
import { TiendaApi } from '../../soporte/tiendaApi';

// VERIFICACION DEL ENTORNO (no es un ejercicio): la tienda Java arranca y responde.
// Ejecuta:  npm run test:api:ejercicios   (antes, una vez: cd java && mvn -q -DskipTests install)
it('sin credenciales la API responde 401', async () => {
  const api = new TiendaApi(inject('tiendaUrl'));
  expect((await api.llamar(null, 'GET', '/api/pedidos')).estado).toBe(401);
});

it('con credenciales la API responde 200', async () => {
  const api = new TiendaApi(inject('tiendaUrl'));
  expect((await api.listar('ana')).estado).toBe(200);
});
