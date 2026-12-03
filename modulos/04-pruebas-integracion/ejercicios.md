# Módulo 04. Ejercicios

Reglas implicadas: RN-04 (pago rechazado o pasarela caída: el pedido sigue `CREADO`), RN-06 (permisos) y la persistencia de `Pedido`.

**Java:** `java/ejercicios/src/test/java/es/curso/ejercicios/m04/`. Quita `@Disabled`.
`mvn -pl ejercicios test -Dtest=Ejercicio04A*`
**TypeScript:** `ts/ejercicios/m04/`. Cambia `describe.skip` por `describe`. `npm run test:ejercicios`

**Contenedores (04-C):** primero lee `docs/contenedores-podman.md` y ejecuta `source scripts/podman-env.sh`.
Java: añade `-Dexcluded.groups=ui`. TypeScript: `CONTENEDORES=1`. Si tu máquina no ejecuta contenedores, haz solo el 04-A: es el respaldo.

---

## Ejercicio 04-A (básico, 30 min). Persistencia con base de datos embebida

Archivo: `Ejercicio04A_PersistenciaTest.java` / `ejercicio04A.contrato.test.ts`

Escribe 4 pruebas del repositorio **sin mocks**:
1. Guardar y recuperar un pedido comprobando **todos** los campos (incluido el total: 3 × 19,99 − 2,50 + 4,00 = 61,47).
2. `findByCliente` devuelve solo los del cliente (2 de ana, 1 de luis; y lista vacía para un cliente inexistente).
3. `findByEstado` filtra por el estado guardado.
4. El cambio de estado se persiste: pagar, guardar, limpiar la caché, releer.

**Preguntas:**
- ¿Qué pasa si quitas `em.flush()` y `em.clear()`? ¿La prueba sigue pasando? ¿Qué te dice eso?
- ¿Por qué se compara el importe con `compareTo` y no con `equals`?
- ¿Qué defecto de mapeo no detectaría un mock de `PedidoRepository`?

---

## Ejercicio 04-B (intermedio, 45 min). Un servicio externo con WireMock

Archivo: `Ejercicio04B_PasarelaHttpTest.java` / `ejercicio04B.pasarelaHttp.test.ts`

Contrato de la pasarela: `POST /cobros {"pedidoId":7,"importe":44.00}` → `200 {"estado":"APROBADO"|"RECHAZADO"}`.

Cubre los 8 escenarios:

| # | Escenario | Resultado esperado |
|---|---|---|
| 1 | `APROBADO` | `ResultadoPago.APROBADO` |
| 2 | `RECHAZADO` | `ResultadoPago.RECHAZADO` |
| 3 | Cuerpo enviado | Cumple el contrato: JSON, cabecera `Content-Type`, importe |
| 4 | HTTP 500 | `PasarelaNoDisponibleException` |
| 5 | Cuerpo que no es JSON | `PasarelaNoDisponibleException` |
| 6 | Estado `"QUIZAS"` | `PasarelaNoDisponibleException` |
| 7 | Respuesta de 1,5 s con timeout de 300 ms | `PasarelaNoDisponibleException` |
| 8 | Nadie escucha en el puerto | `PasarelaNoDisponibleException` |

**Preguntas:**
- ¿Por qué `dynamicPort()` y no un puerto fijo?
- ¿Qué escenarios habrías pasado por alto con un mock de la interfaz `PasarelaPago`?
- Cambia el timeout del cliente a 3 000 ms. ¿Qué prueba falla y qué te enseña sobre la configuración?

---

## Ejercicio 04-C (intermedio, 45 min). La misma persistencia contra PostgreSQL real

Archivo: `Ejercicio04C_PostgresContenedorTest.java` / `ejercicio04C.postgres.test.ts`

1. Comprueba tu motor: `podman run --rm hello-world`.
2. Levanta un contenedor `postgres:16-alpine` desde la prueba (Testcontainers).
3. Ejecuta las pruebas del 04-A contra PostgreSQL. ¿Pasan igual?
4. Mide el tiempo de la primera ejecución y de las siguientes. Explica la diferencia.
5. Añade una prueba que solo tenga sentido en PostgreSQL (por ejemplo `SELECT version()`).
6. ¿Para qué tipo de defecto es más valioso este ejercicio que el 04-A?

**Plan B sin contenedores:** si tu máquina no puede ejecutarlos, repite el 04-A y redacta una nota con los riesgos que asumes por no probar el motor real.

---

## Ejercicio 04-D (avanzado, 60 min, autónomo). Flujo completo y coherencia entre capas

Archivo: `Ejercicio04D_FlujoCompletoTest.java` (en TypeScript, dentro del 04-C)

La aplicación arrancada (puerto aleatorio, seguridad real, base de datos) con una pasarela simulada. Comprueba que la
respuesta HTTP y el **estado guardado en la base de datos** son coherentes:

| Escenario | HTTP | Código | Estado en base de datos |
|---|---|---|---|
| Pago aprobado | 200 | n/a | `PAGADO` |
| Pago rechazado | 402 | `PAGO_RECHAZADO` | `CREADO` |
| Pasarela devuelve 503 | 503 | `PASARELA_NO_DISPONIBLE` | `CREADO` |
| Pasarela lenta (2 s, timeout 500 ms) | 503 | `PASARELA_NO_DISPONIBLE` | `CREADO` |
| Sin credenciales | 401 | n/a | n/a |
| Luis consulta el pedido de ana | 403 | `ACCESO_DENEGADO` | n/a |

Además:
- Cada prueba empieza con la base de datos vacía (`@BeforeEach`).
- Explica por qué aquí no sirve `@Transactional` para revertir.
- ¿Cuánto tarda la prueba de la pasarela lenta? ¿Es aceptable? ¿Cómo la acortarías sin perder la comprobación?

---

## Ejercicio 04-E (avanzado, 45 min, autónomo). Pruebas que "funcionan en mi máquina"

Archivo: `Ejercicio04E_TestsFragilesTest.java` / `ejercicio04E.testsFragiles.test.ts`

1. Ejecútalo en orden fijo: pasa.
2. Ejecútalo con orden aleatorio 5 veces.
   Java: `-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer\$Random`
   TypeScript: `npx vitest run ejercicios/m04/ejercicio04E --sequence.shuffle`
3. Diagnostica: ¿defecto de la aplicación o problema de las pruebas? Justifica con evidencia.
4. Corrígelas para que pasen siempre, **sin tocar la aplicación**.
5. Anota las reglas que aplicaste.

---

## Ejercicio 04-F (extra, 30 min). ¿Defecto o entorno?

Para cada caso, indica si apunta a un **defecto de la aplicación**, a un **problema del entorno** o a un **defecto de la propia prueba**, y qué harías primero.

| # | Evidencia |
|---|---|
| 1 | `java.net.ConnectException: Connection refused` en la prueba de la pasarela, solo en el servidor de integración continua |
| 2 | `expected: <PAGADO> but was: <CREADO>` en la prueba de pago aprobado, siempre, en todas las máquinas |
| 3 | `Address already in use: bind` al lanzar dos compilaciones a la vez en el mismo servidor |
| 4 | La prueba `count() == 1` falla a veces; pasa si se ejecuta sola |
| 5 | `Could not find a valid Docker environment` en la VM de un alumno; en la del compañero funciona |
| 6 | El test de caducidad falla solo después de las 23:00 |
| 7 | `org.postgresql.util.PSQLException: relation "pedidos" does not exist` solo en la primera ejecución del día |
| 8 | La prueba de timeout pasa en tu portátil y falla en el servidor, que es más lento |

---

## Ejercicio 04-G (extra, 45 min). Aplícalo a tu proyecto

1. Lista los puntos de integración de un servicio de tu proyecto y puntúa cada uno con las 5 preguntas de la sección 2.
2. Elige los tres que más merecen una prueba y diseña los escenarios de fallo de cada uno.
3. Decide qué base de datos usarás en cada nivel (H2 para cada commit, contenedor para la integración continua) y por qué.
4. Escribe los comandos para ejecutar esas pruebas en tu pipeline.
