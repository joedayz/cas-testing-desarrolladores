# Módulo 05. Ejercicios

Reglas implicadas: RN-01, RN-02 (cálculos), RN-03 (estados), RN-04 (pago), RN-06 (permisos).
Contrato: `contrato/openapi.yaml`, `contrato/pedido.schema.json`, `contrato/error.schema.json`.

**Java:** `java/ejercicios/src/test/java/es/curso/ejercicios/m05/`. Quita `@Disabled`. `ApiBase` arranca la aplicación en un puerto
aleatorio y `TiendaApi` ya sabe autenticar y enviar JSON.
`mvn -pl ejercicios test -Dtest=Ejercicio05A*`

**TypeScript:** `ts/ejercicios/m05/`. Cambia `describe.skip` por `describe`. La tienda Java se arranca sola.
Primero compila la tienda una vez: `cd java && mvn -q -DskipTests install`. Después: `npm run test:api:ejercicios`.
Si ya la tienes levantada: `TIENDA_URL=http://localhost:8080 npm run test:api:ejercicios`.

Usuarios: `ana/ana123`, `luis/luis123`, `admin/admin123`.

---

## Ejercicio 05-A (básico, 30 min). Crear y consultar con validación de contrato

Archivo: `Ejercicio05A_PedidosApiTest.java` / `ejercicio05A.pedidosApi.test.ts`

1. **Crear:** 201, `Content-Type` JSON, cabecera `Location` con `/api/pedidos/{id}`, cuerpo que cumple el esquema, y valores
   `cliente=ana`, `estado=CREADO`, descuento 0,00, envío 4,00, total 44,00.
2. **Consultar:** 200 y los mismos datos que al crear.
3. **Inexistente:** 404 con el contrato de error y código `PEDIDO_NO_ENCONTRADO`.
4. **Listado:** incluye el pedido creado y todos los elementos son de ana.
5. **Reglas de negocio por HTTP**, con una tabla (precio unitario 20,00):

| Cliente | Unidades | Peso | Zona | Express | Descuento | Envío | Total |
|---|---|---|---|---|---|---|---|
| ESTANDAR | 4 | 1,0 | NACIONAL | no | 0,00 | 4,00 | 84,00 |
| ESTANDAR | 5 | 1,0 | NACIONAL | no | 0,00 | 0,00 | 100,00 |
| ESTANDAR | 10 | 1,0 | NACIONAL | no | 10,00 | 0,00 | 190,00 |
| PREMIUM | 10 | 1,0 | NACIONAL | no | 20,00 | 0,00 | 180,00 |
| PREMIUM | 50 | 1,0 | NACIONAL | no | 150,00 | 0,00 | 850,00 |
| ESTANDAR | 1 | 6,0 | INTERNACIONAL | sí | 0,00 | 42,00 | 62,00 |

**Preguntas:**
- ¿Por qué hay un caso con subtotal exactamente 100,00? ¿Qué valor límite de RN-02 cubre?
- ¿Por qué se compara con `comparesEqualTo(BigDecimal)` y no con un `float`?
- ¿Qué ventaja tiene validar con el esquema frente a comprobar cada campo?

---

## Ejercicio 05-B (intermedio, 40 min). Entradas incorrectas y valores límite

Archivo: `Ejercicio05B_ValidacionApiTest.java` / `ejercicio05B.validacionApi.test.ts`

Parte del pedido válido y modifica **un solo campo cada vez**.

1. **400 con el contrato de error y código `SOLICITUD_INVALIDA`** para: producto vacío, solo espacios y ausente; 0 y −1 unidades;
   unidades como texto; precio 0, negativo y como texto; peso 0 y 30,01; zona ausente y desconocida; tipo de cliente ausente
   y desconocido (15 casos).
2. También 400: JSON mal formado, cuerpo vacío, id no numérico en la ruta.
3. **Se aceptan (201)** en el límite: 1 unidad, precio 0,01, peso 0,01, peso 30, sin el campo `express`.

**Preguntas:**
- ¿Por qué se cambia un solo campo cada vez?
- ¿Por qué son importantes las pruebas de lo que **sí** se acepta en el límite?
- Añade un caso de 50 000 caracteres en `producto`. ¿Qué debería pasar según el contrato? ¿Hay hueco en el contrato?

---

## Ejercicio 05-C (intermedio, 45 min). Seguridad

Archivo: `Ejercicio05C_SeguridadApiTest.java` / `ejercicio05C.seguridadApi.test.ts`

| Pregunta | Qué probar |
|---|---|
| Autenticación | Sin credenciales los 7 endpoints protegidos dan 401; clave incorrecta y usuario inexistente también |
| Rol | Ana no puede `enviar` ni `entregar` (403); el admin sí puede enviar un pedido PAGADO |
| Propiedad del recurso (RN-06) | Luis no puede obtener, pagar ni cancelar el pedido de ana (403 `ACCESO_DENEGADO`) y el pedido **no cambia**; el admin ve cualquiera; el listado de luis no incluye pedidos de ana |
| Asignación masiva | Enviar `cliente: admin`, `descuento: 99`, `estado: PAGADO`, `total: 0.01`: todo se ignora |
| Datos hostiles | Un producto con SQL y HTML se guarda como dato; la API sigue funcionando |

**Preguntas:**
- ¿Por qué después de un 403 se comprueba que el pedido de ana **no cambió**?
- ¿Qué defecto dejaría pasar una batería con solo pruebas negativas (si todo estuviera prohibido)?
- ¿Qué pasaría si la API aceptara el campo `cliente` del cuerpo?

---

## Ejercicio 05-D (avanzado, 45 min). Secuencias y consistencia

Archivo: `Ejercicio05D_SecuenciasApiTest.java` / `ejercicio05D.secuenciasApi.test.ts`

1. **Ciclo de vida completo:** crear, pagar (ana), enviar y entregar (admin). Tras **cada** paso, la respuesta de la operación y
   un GET posterior dicen el mismo estado.
2. **Pagar dos veces:** el segundo pago es 409 `ESTADO_INVALIDO` y el estado sigue PAGADO.
3. **RN-04:** un pedido de 1500,00 es rechazado por la pasarela simulada: 402 `PAGO_RECHAZADO` y sigue CREADO.
4. **Límite de la pasarela:** 1000,00 se acepta y 1000,01 se rechaza. (Con subtotal ≥ 100 el envío es gratis, así que el total coincide con el precio.)
5. **Independencia:** tu prueba debe funcionar aunque otras hayan creado pedidos. ¿Qué **no** puedes afirmar sobre el listado?

**Preguntas:**
- Si el paso 3 de la secuencia falla, ¿tu mensaje de error dice en qué paso fue?
- ¿Qué otras secuencias podrían romper el sistema? Propón dos y pruébalas (por ejemplo: cancelar dos veces; pagar un pedido cancelado).

---

## Ejercicio 05-E (avanzado, 45 min). Regresión reutilizable: la matriz de estados por HTTP

Archivo: `Ejercicio05E_RegresionReutilizableTest.java` / `ejercicio05E.regresionReutilizable.test.ts`

En el módulo 02 probaste la matriz 5 estados × 4 acciones sobre la clase `Pedido`. Ahora la pruebas a través de la API con **una**
prueba parametrizada de 20 filas.

1. Deja un pedido en cada estado con `pedidoEnEstado(...)` (usa solo la API).
2. Pagar y cancelar los ejecuta ana; enviar y entregar, el admin.
3. Las 5 transiciones válidas devuelven 200; las 15 inválidas, 409 `ESTADO_INVALIDO`.
4. En ambos casos, consulta después y comprueba el estado final.
5. Comprueba que tus datos suman 20 combinaciones.

**Preguntas:**
- Si se añade el estado `DEVUELTO`, ¿qué cambias y cuántas líneas?
- ¿Por qué la misma matriz sirve como oráculo en la clase y en la API?
- ¿Qué parte de `TiendaApi` hace que la prueba sea corta? ¿Qué ocurriría sin ella?
- ¿Cuánto tarda la batería? ¿Qué harías si tuviera 2 000 filas?

---

## Ejercicio 05-F (avanzado, reto, 60 min). Auditoría del contrato: encuentra los defectos

Archivo: `Ejercicio05F_AuditoriaContratoTest.java` / `ejercicio05F.auditoriaContrato.test.ts`

La API se desvía del contrato en **al menos 7 puntos**. No hay que leer el código: se descubren observando.

1. Lee `openapi.yaml` y subraya cada afirmación comprobable.
2. Sondea la API con `curl`, un cliente gráfico o tu propia prueba. Intenta romper cada afirmación.
   Arranca la tienda con `mvn -pl app spring-boot:run` y prueba, por ejemplo,
   `curl -i -u ana:ana123 localhost:8080/api/lo-que-quieras`.
3. Por cada desviación, escribe una prueba que exprese el comportamiento **correcto según el contrato** (fallará hoy).
   Nómbrala `DEF-API-nn`.
4. Clasifica cada hallazgo: defecto de la aplicación, laguna del contrato o decisión pendiente.
5. Prioriza por severidad y redacta el informe de los dos más graves con `plantillas/plantilla-defecto.md`.

El grupo de pruebas `defecto-conocido` no se ejecuta por defecto, porque fallan a propósito. Para ejecutar las tuyas:
`mvn -pl ejercicios test -Dexcluded.groups=ui,contenedores -Dtest=Ejercicio05F*`. En TypeScript: `DEFECTOS=1` (ver el archivo).

---

## Ejercicio 05-G (extra, 30 min). Matriz de cobertura del contrato

Construye una tabla con las filas de cada endpoint y las columnas de cada código de estado que `openapi.yaml` declara.
En cada celda anota la prueba que la cubre (de los ejercicios anteriores) o "hueco".

| Endpoint | 200/201 | 400 | 401 | 402 | 403 | 404 | 405 | 409 | 415 | 503 |
|---|---|---|---|---|---|---|---|---|---|---|
| `POST /api/pedidos` | | | | | | | | | | |
| `GET /api/pedidos` | | | | | | | | | | |
| `GET /api/pedidos/{id}` | | | | | | | | | | |
| `POST /api/pedidos/{id}/pagar` | | | | | | | | | | |
| `POST /api/pedidos/{id}/cancelar` | | | | | | | | | | |
| `POST /api/pedidos/{id}/enviar` | | | | | | | | | | |
| `POST /api/pedidos/{id}/entregar` | | | | | | | | | | |

1. ¿Cuántas celdas tienen cobertura? ¿Cuáles son los huecos más arriesgados?
2. ¿Hay códigos de estado que la aplicación devuelve y el contrato **no** declara?
3. El 503 no se puede provocar con la pasarela simulada: ¿cómo lo probaste en el módulo 04?

---

## Ejercicio 05-H (extra, 45 min). Aplícalo a tu API

Elige un servicio de tu proyecto con un contrato (OpenAPI, Swagger o documento).

1. Extrae 10 afirmaciones comprobables del contrato.
2. Escribe una prueba para cada una y ejecútalas.
3. Añade dos pruebas de seguridad: una de autenticación y una de propiedad del recurso (IDOR).
4. Si alguna falla: ¿el defecto está en la aplicación o en el contrato? Anótalo y propón la corrección.
5. Escribe cómo ejecutarías esta batería contra cada entorno (desarrollo, integración) cambiando solo la URL.
