import { defineConfig } from 'vitest/config';

/**
 * Configuracion de las pruebas de calidad (modulo 08): cobertura y mutacion de la suite heredada.
 * La suite a evaluar se elige con la variable SUITE (por defecto, la heredada). Ejemplo para medir tambien las
 * pruebas buenas de los modulos 2 y 3:  SUITE="heredada/**,ejercicios/m02/**,ejercicios/m03/**"
 */
const suites = (process.env.SUITE ?? 'heredada/**').split(',').map((s) => `${s.trim()}/*.test.ts`);

export default defineConfig({
  test: {
    globals: true,
    include: suites,
    coverage: {
      provider: 'v8',
      // Todo el codigo de producto (sin material didactico): asi lcov incluye tambien lo que no se prueba
      include: ['src/**/*.ts'],
      exclude: ['src/didactico/**'],
      all: true,
      reporter: ['text', 'html', 'lcov'],
    },
  },
});
