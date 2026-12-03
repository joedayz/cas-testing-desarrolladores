import { defineConfig } from 'vitest/config';

/**
 * Configuracion de las pruebas que necesitan la tienda Java en marcha (API y navegador).
 * globalSetup la arranca automaticamente (o usa TIENDA_URL si ya esta levantada).
 */
export default defineConfig({
  test: {
    globals: true,
    globalSetup: ['soporte/arrancarTienda.ts'],
    include: ['ejercicios/m05/**/*.test.ts', 'ejercicios/m07/**/*.test.ts'],
    testTimeout: 30_000,
    hookTimeout: 120_000,
    fileParallelism: false,
  },
});
