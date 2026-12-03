import { defineConfig } from 'vitest/config';

export default defineConfig({
  test: {
    globals: true,
    passWithNoTests: true,
    include: ['ejercicios/**/*.test.ts'],
    // Las pruebas de API y de navegador necesitan la tienda en marcha: npm run test:api (vitest.api.config.ts)
    exclude: ['node_modules/**', '**/m05/**', '**/m07/**'],
    coverage: {
      provider: 'v8',
      include: ['src/**/*.ts'],
      reporter: ['text', 'html', 'lcov'],
    },
  },
});
