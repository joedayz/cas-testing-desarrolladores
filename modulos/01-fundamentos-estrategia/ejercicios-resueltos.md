# Módulo 01. Ejercicios resueltos
Solución de `ejercicios.md` de este módulo, con las tablas rellenas. Todos los valores numéricos se calcularon ejecutando el código real de la Tienda.
Úsala para **comparar con tu respuesta** después de intentarlo.

---

## Ejercicio 01-A (básico, 25 min). ¿En qué nivel lo pruebo?

Principio que se evalúa: **cubrir cada comportamiento en el nivel más bajo que pueda detectar el fallo.**

| # | Comportamiento | Nivel | Justificación |
|---|---|---|---|
| 1 | Un cliente premium con 50 unidades recibe un 15 % de descuento | **Unitaria** | Regla pura de cálculo (`CalculadoraDescuento`), sin dependencias. Se prueba con tablas en milisegundos y de forma exhaustiva |
| 2 | Un pedido guardado se recupera con los mismos datos de la base de datos | **Integración** (con base de datos real) | Lo que puede fallar es el mapeo, el SQL o la escala de los importes. Un mock del repositorio no lo vería |
| 3 | Un usuario sin autenticar recibe 401 al listar pedidos | **API** | Es un contrato HTTP y de seguridad. No hace falta navegador |
| 4 | Un usuario puede crear un pedido y verlo en la pantalla | **E2E (navegador)**, un solo recorrido | Lo que se comprueba es la **conexión** pantalla, API, seguridad y base de datos, y lo que ve el usuario |
| 5 | El cálculo del envío internacional con express | **Unitaria** | Regla pura de cálculo (`TarifaEnvio`), con tabla de decisión |
| 6 | Si la pasarela de pagos no responde, el pedido sigue en CREADO | **Servicio con dobles** (la lógica) **+ integración con servicio simulado** (el cliente HTTP) | La regla RN-04 se prueba simulando el fallo. El timeout y el servicio caído reales se prueban con un servidor HTTP falso |
| 7 | La aplicación arranca y la página principal responde | **Smoke** (humo) | Comprueba lo imprescindible sobre el sistema desplegado: una petición a `/index.html` |
| 8 | Ana no puede ver los pedidos de Luis | **API** (y unitaria de la regla en el servicio) | Es autorización por propiedad del recurso (RN-06): hay que comprobar el 403 por HTTP y que el pedido no cambia |

**Pregunta de cierre: ¿y si las 8 fueran E2E con navegador?** Serían mucho más lentas (en el curso, 7 pruebas de navegador tardan unos 40 s;
las 20 combinaciones de estados por la API, unos 10 s; las unitarias, milisegundos), más frágiles (esperas, localizadores, datos compartidos),
más difíciles de diagnosticar (un fallo no dice qué regla se rompió) y más caras de mantener. Sería el "cono de helado".

---

## Ejercicio 01-B (básico, 30 min). Particiones y límites (RN-01)

**1. Particiones de equivalencia de `unidades`** (iguales para ESTÁNDAR y PREMIUM; cambia el resultado):

| Partición | Rango | Representante | ESTÁNDAR | PREMIUM |
|---|---|---|---|---|
| Inválida | ≤ 0 | -3 | Error | Error |
| Sin descuento por volumen | 1 a 9 | 5 | 0 % | 5 % |
| Descuento medio | 10 a 49 | 25 | 5 % | 10 % |
| Descuento alto | ≥ 50 | 80 | 10 % | 15 % |

**2. Valores límite.** Tres bordes: 0/1 (validez), 9/10 y 49/50 (cambio de tramo). Se prueba el valor del borde y sus vecinos: **0, 1, 9, 10, 11, 49, 50, 51**.
El 10 distingue `>= 10` de `> 10`; el 50, `>= 50` de `> 50`.

**3. Número de casos.** 8 valores × 2 tipos de cliente = **16 casos** (mínimo razonable: 6 valores por tipo, 0, 1, 9, 10, 49 y 50, es decir **12**).
Más los casos de entrada inválida de otro tipo (`tipo` nulo): **17**.

**Tabla de entrega (20 filas, valores calculados con el código real):**

| Tipo | Unidades | % esperado | Tipo | Unidades | % esperado |
|---|---|---|---|---|---|
| ESTÁNDAR | -1 | Error | PREMIUM | -1 | Error |
| ESTÁNDAR | 0 | Error | PREMIUM | 0 | Error |
| ESTÁNDAR | 1 | 0 | PREMIUM | 1 | 5 |
| ESTÁNDAR | 9 | 0 | PREMIUM | 9 | 5 |
| ESTÁNDAR | 10 | 5 | PREMIUM | 10 | 10 |
| ESTÁNDAR | 11 | 5 | PREMIUM | 11 | 10 |
| ESTÁNDAR | 49 | 5 | PREMIUM | 49 | 10 |
| ESTÁNDAR | 50 | 10 | PREMIUM | 50 | 15 |
| ESTÁNDAR | 51 | 10 | PREMIUM | 51 | 15 |
| ESTÁNDAR | 100 | 10 | PREMIUM | 100 | 15 |

---

## Ejercicio 01-C (intermedio, 45 min). Del requisito al caso de prueba (REQ-12)

*"El cliente puede cancelar un pedido mientras no haya sido enviado."*

### 1. Escenarios de aceptación (valores concretos)

```gherkin
Característica: Cancelar un pedido

  Escenario: Cancelar un pedido recién creado
    Dado un pedido de ana de 2 unidades de "Teclado" a 20,00 en estado CREADO
    Cuando ana solicita cancelarlo
    Entonces el pedido pasa a estado CANCELADO

  Escenario: Cancelar un pedido ya pagado, límite de lo permitido
    Dado un pedido de ana en estado PAGADO
    Cuando ana solicita cancelarlo
    Entonces el pedido pasa a estado CANCELADO

  Escenario: No se puede cancelar un pedido enviado
    Dado un pedido de ana en estado ENVIADO
    Cuando ana solicita cancelarlo
    Entonces el sistema responde con un error de estado inválido (409 ESTADO_INVALIDO)
    Y el pedido sigue en estado ENVIADO

  Escenario: No se puede cancelar un pedido ya cancelado
    Dado un pedido de ana en estado CANCELADO
    Cuando ana solicita cancelarlo de nuevo
    Entonces el sistema responde con un error de estado inválido (409 ESTADO_INVALIDO)
    Y el pedido sigue en estado CANCELADO
```

El **límite** es PAGADO: es el último estado en el que todavía se puede cancelar (el siguiente, ENVIADO, ya no).
Escenarios opcionales para quien termine antes: *luis no puede cancelar el pedido de ana (403 ACCESO_DENEGADO)* y *un pedido ENTREGADO no se puede cancelar*.

### 2. Transiciones de estado: cuántos casos

La acción **cancelar** se prueba desde cada uno de los **5 estados**: **5 casos** (2 válidos y 3 inválidos).

| Estado de partida | ¿Se puede cancelar? | Resultado |
|---|---|---|
| CREADO | Sí | CANCELADO |
| PAGADO | Sí (límite) | CANCELADO |
| ENVIADO | No | 409, sigue ENVIADO |
| ENTREGADO | No | 409, sigue ENTREGADO |
| CANCELADO | No | 409, sigue CANCELADO |

Con el caso de permisos (otro usuario) son **6**. Si el alumno prueba la matriz completa de RN-03 (5 estados × 4 acciones) serían 20, pero REQ-12 solo habla de cancelar.

### 3. Casos de prueba y trazabilidad

`plantillas/casos-de-prueba.csv` (separador `;`):

```csv
id;requisito;titulo;precondiciones;pasos;resultado_esperado;tecnica;nivel;prioridad;automatizable;estado
TC-101;REQ-12;Cancelar un pedido CREADO;Pedido de ana en estado CREADO;1. Ana solicita cancelar el pedido;El pedido pasa a CANCELADO (200);Transiciones de estado;API;Alta;Si;Disenado
TC-102;REQ-12;Cancelar un pedido PAGADO (limite);Pedido de ana en estado PAGADO;1. Ana solicita cancelar el pedido;El pedido pasa a CANCELADO (200);Transiciones de estado;Unitaria;Alta;Si;Disenado
TC-103;REQ-12;No cancelar un pedido ENVIADO;Pedido en estado ENVIADO;1. Ana solicita cancelar el pedido;409 ESTADO_INVALIDO y el pedido sigue ENVIADO;Transiciones de estado;API;Alta;Si;Disenado
TC-104;REQ-12;No cancelar un pedido ENTREGADO;Pedido en estado ENTREGADO;1. Ana solicita cancelar el pedido;409 ESTADO_INVALIDO y el pedido sigue ENTREGADO;Transiciones de estado;Unitaria;Media;Si;Disenado
TC-105;REQ-12;No cancelar un pedido ya CANCELADO;Pedido en estado CANCELADO;1. Ana solicita cancelar de nuevo;409 ESTADO_INVALIDO y el pedido sigue CANCELADO;Transiciones de estado;Unitaria;Media;Si;Disenado
```

`plantillas/matriz-trazabilidad.csv`:

```csv
requisito;criterio_aceptacion;caso_de_prueba;nivel;ultimo_resultado;defecto
REQ-12;CA-12.1 Cancelar un pedido CREADO;TC-101;API;Pendiente;
REQ-12;CA-12.2 Cancelar un pedido PAGADO (limite);TC-102;Unitaria;Pendiente;
REQ-12;CA-12.3 No cancelar un pedido ENVIADO;TC-103;API;Pendiente;
REQ-12;CA-12.3 No cancelar un pedido ENTREGADO;TC-104;Unitaria;Pendiente;
REQ-12;CA-12.4 No cancelar un pedido ya CANCELADO;TC-105;Unitaria;Pendiente;
```

### 4. Qué se automatiza y en qué nivel

**Los 5**, y casi todos **abajo**:
- **Unitaria** (los 5): la regla vive en `Pedido`. Tabla parametrizada de estados; milisegundos. Es el oráculo.
- **API** (2: CREADO→CANCELADO y ENVIADO→409): comprueba el contrato HTTP y que el estado no cambia tras el error.
- **Navegador** (1: cancelar desde la pantalla): solo para comprobar que el botón está conectado. No se repiten los 5 casos.

---

## Ejercicio 01-D (intermedio, 45 min). Tabla de decisión (RN-02)

### 1. Condiciones

| Condición | Tipo | Valores |
|---|---|---|
| Peso | Numérica, 3 tramos más inválidos | ≤ 1 kg, ≤ 5 kg, > 5 kg; inválido si ≤ 0 o > 30 |
| Zona | Enumerada | NACIONAL, INTERNACIONAL |
| Express | Booleana | sí, no |
| Subtotal (con descuento) | Numérica con umbral | < 100,00 o ≥ 100,00 |

### 2. Tabla de decisión completa y reducida

Reglas: *base* según peso (4,00 / 7,50 / 12,00); INTERNACIONAL multiplica la base **×3**; express suma **6,00** (después de la zona);
**gratis** solo si NACIONAL **y** sin express **y** subtotal ≥ 100,00.

| | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| Zona nacional | sí | sí | sí | no | no |
| Express | no | no | sí | no | sí |
| Subtotal ≥ 100,00 | sí | no | indiferente | indiferente | indiferente |
| **Resultado** | **0,00 (gratis)** | base(peso) | base(peso) + 6,00 | base(peso) × 3 | base(peso) × 3 + 6,00 |

**Reducción:** en R1 (gratis) el **peso es indiferente**, porque el resultado es 0,00 con cualquier peso. En R3, R4 y R5 el **subtotal es indiferente**: se cobra
aunque el subtotal sea alto. Por eso no hace falta combinar las 3 × 2 × 2 × 2 = 24 posibilidades.

### 3. Valores límite

- **Peso:** 0 (inválido), 1 / 1,01 (cambio a 7,50), 5 / 5,01 (cambio a 12,00), 30 (válido) / 30,01 (inválido).
- **Subtotal:** 99,99 (se cobra) / 100,00 (gratis).
- Zona y express no tienen límites (solo dos valores).

### 4. Los 12 casos finales (valores calculados con el código real)

| # | Peso | Zona | Express | Subtotal | Resultado | Qué comprueba |
|---|---|---|---|---|---|---|
| 1 | 1,0 | Nacional | no | 50,00 | **4,00** | Tramo 1, caso base |
| 2 | 1,01 | Nacional | no | 50,00 | **7,50** | Límite 1/1,01 |
| 3 | 5,0 | Nacional | no | 50,00 | **7,50** | Límite del tramo 2 |
| 4 | 5,01 | Nacional | no | 50,00 | **12,00** | Límite 5/5,01 |
| 5 | 1,0 | Nacional | sí | 50,00 | **10,00** | Express suma 6,00 |
| 6 | 6,0 | Nacional | sí | 50,00 | **18,00** | Express con el tramo más caro |
| 7 | 1,0 | Internacional | no | 50,00 | **12,00** | Zona ×3 |
| 8 | 6,0 | Internacional | no | 50,00 | **36,00** | ×3 con el tramo más caro |
| 9 | 1,0 | Internacional | sí | 50,00 | **18,00** | Orden: primero ×3 y luego +6 (12 + 6) |
| 10 | 1,0 | Nacional | no | 99,99 | **4,00** | Límite del subtotal: no es gratis |
| 11 | 6,0 | Nacional | no | 100,00 | **0,00** | Gratis; el peso no influye |
| 12 | 1,0 | Nacional | sí | 500,00 | **10,00** | **Express anula la gratuidad** (respuesta a la pista) |

Casos de error aparte: peso 0 → error; peso 30,01 → error; zona nula → error. Peso 30 es válido (12,00).
Otro caso valioso que suelen añadir: INTERNACIONAL con subtotal 500,00 → 12,00 (la gratuidad solo es nacional).

---

## Ejercicio 01-E (avanzado, 60 min). Estrategia de pruebas con análisis de riesgo

Historia: *"Los clientes pagan con tarjeta a través de la pasarela externa y reciben un correo de confirmación"*. Respuesta modelo (no única).

### 1. Riesgos (probabilidad 1 a 3 × impacto 1 a 3)

| # | Riesgo | Tipo | P | I | Riesgo |
|---|---|---|---|---|---|
| 1 | La pasarela no responde o tarda y el pedido queda en un estado incoherente | Técnico | 3 | 3 | **9** |
| 2 | Un pago rechazado deja el pedido como pagado | Negocio | 2 | 3 | **6** |
| 3 | Se cobra un importe distinto del total del pedido (redondeo, descuento, envío) | Negocio | 2 | 3 | **6** |
| 4 | Doble cobro por reintento o doble pulsación | Negocio | 2 | 3 | **6** |
| 5 | Un usuario paga o ve el pedido de otro (acceso indebido) | Seguridad | 2 | 3 | **6** |
| 6 | Los datos de la tarjeta se guardan o aparecen en registros | Seguridad y datos | 2 | 3 | **6** |
| 7 | El fallo del correo deshace el pago o bloquea la compra | Técnico | 2 | 2 | **4** |
| 8 | Bajo carga (pico de compras) los pagos fallan o van lentos | Rendimiento | 2 | 2 | **4** |
| 9 | El correo de confirmación lleva datos erróneos o no llega | Negocio | 2 | 1 | **2** |

### 2. Estrategia para los 5 mayores riesgos

| Riesgo | Nivel | Técnica de diseño | ¿Se automatiza? Criterios |
|---|---|---|---|
| 1 Pasarela caída o lenta | Integración con servidor HTTP simulado + servicio con dobles | Tabla de escenarios de fallo (500, timeout, caído, respuesta mal formada) y transición de estado | **Sí.** Se repetirá en cada cambio, es objetivo, es crítico y difícil de provocar a mano |
| 2 Pago rechazado | Servicio con dobles + API | Partición (aprobado, rechazado) y comprobación del estado resultante | **Sí.** Crítico, objetivo y barato |
| 3 Importe distinto | Unitaria + API | Valores límite y tabla de decisión (RN-01, RN-02); comparar importes con la escala correcta | **Sí.** Muchos datos, dinero |
| 4 Doble cobro | API (secuencia) | Transición de estado: pagar dos veces → 409 | **Sí.** Barato y crítico |
| 5 Acceso indebido | API | Pruebas por rol y por propiedad del recurso; asignación masiva | **Sí.** Crítico y objetivo |

El riesgo 6 se trata con **revisión de diseño y de registros** (no hay prueba funcional simple) y análisis estático; no es el mejor candidato a automatizar por UI.

### 3. Plan

| Riesgo | Prueba | Nivel | Automatizada | Cuándo |
|---|---|---|---|---|
| 1 | Cliente HTTP contra servidor falso: 500, timeout, caído, JSON roto | Integración | Sí | Cada commit |
| 2 | Pago rechazado deja el pedido en CREADO | Servicio / API | Sí | Cada commit |
| 3 | Total correcto con descuento y envío | Unitaria + API | Sí | Cada commit |
| 4 | Segundo pago devuelve 409 | API | Sí | Cada commit |
| 5 | 403 en pedidos ajenos; campos extra ignorados | API | Sí | Cada commit |
| 6 | Revisión de registros con datos de prueba | Revisión | No | Antes de liberar |
| 7 | El correo falla y el pago se mantiene | Servicio con dobles | Sí | Cada commit |
| 8 | Carga con 60 compradores, p95 acotado | Rendimiento | Sí | Cada noche |
| 9 | Contenido del correo | Revisión manual / pocas pruebas | Parcial | Antes de liberar |

### 4. Presupuesto de 2 días

**Entra:** riesgos 1 a 5 y 7 (todo en niveles bajos, rápido y estable) y **un** recorrido E2E de la compra completa.
**Se deja fuera, con riesgo aceptado:** pruebas de carga recurrentes (se hace una puntual), variantes de correo (riesgo 9, impacto bajo) y revisión formal de PCI
(se delega en la pasarela, que es quien trata los datos de tarjeta). Lo importante es que el alumno **diga** qué acepta y por qué.

---

## Ejercicio 01-F (extra). Aplícalo a tu proyecto
No hay respuesta única: depende de tu proyecto.

---

## Ejercicio 01-G (extra, 20 min). Reporta un defecto

Pasos: `ana` crea un pedido de 12 unidades PREMIUM a 20,00 (queda en `CREADO`) y después intenta enviarlo.
Resultado real observado: **HTTP 403 con el cuerpo vacío**.

**El comportamiento (403) es el correcto.** Solo un administrador puede enviar (RN-06 y contrato): `ana` no puede, y el 403 se produce antes de mirar el estado.
(Si lo intenta `admin` sobre ese pedido sin pagar, la respuesta es **409 ESTADO_INVALIDO**: "No se puede enviar un pedido en estado CREADO".)

**Pero sí hay un defecto, y es de otro tipo:** el contrato (`contrato/openapi.yaml`) dice que **todo error lleva el cuerpo `{codigo, mensaje}`** y el 403 por rol
llega **sin cuerpo**. El mismo caso ocurre con el 401.

Informe modelo (`plantillas/plantilla-defecto.md`):

| Campo | Valor |
|---|---|
| Título | El 403 al enviar un pedido sin ser administrador no devuelve el cuerpo de error del contrato |
| Severidad | **Media-Baja**: el sistema protege correctamente la operación; falla el formato de la respuesta, y un cliente de la API no puede distinguir el motivo |
| Prioridad | Media: es barato de corregir y afecta a todos los clientes de la API |
| Entorno | Tienda local, usuario `ana`/`ana123` |
| Requisito | Contrato: "todo error devuelve `{codigo, mensaje}`" |

Pasos: 1) crear un pedido como `ana`; 2) `POST /api/pedidos/{id}/enviar` como `ana`.
Esperado: 403 con `{"codigo":"PROHIBIDO","mensaje":"..."}`. Obtenido: 403 con cuerpo vacío.

