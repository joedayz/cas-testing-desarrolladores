# Módulo 05. Pruebas de APIs

Duración: 2,5 h (aprox. 50 min de teoría y 1 h 40 min de práctica). 9 de diciembre.

## Objetivos

Al terminar el módulo el alumno sabe:
- Diseñar pruebas a partir del contrato de la API y de sus reglas de funcionamiento.
- Validar respuestas: estructura, tipos, códigos de estado y errores.
- Probar autenticación, autorización, entradas incorrectas y operaciones no permitidas.
- Probar secuencias de llamadas y consistencia, y construir una batería de regresión reutilizable.

## 1. Qué es una prueba de API

Una prueba de API envía peticiones HTTP a la aplicación en marcha y comprueba las respuestas. Está a medio camino
entre la integración y lo funcional:

| | Unitaria | API | E2E con navegador |
|---|---|---|---|
| Qué arranca | Una clase | La aplicación completa | Aplicación y navegador |
| Qué verifica | Una regla | El contrato público y la cadena completa (seguridad, validación, lógica, persistencia) | Un flujo de usuario |
| Velocidad | ms | decenas de ms | segundos |
| Estabilidad | Muy alta | Alta | Media |

Las pruebas de API son el **mejor retorno** de la pirámide para una aplicación con interfaz: ejercen casi todo el
sistema, no dependen de la interfaz gráfica (que cambia mucho) y son rápidas y estables.

## 2. Diseño basado en contratos

El **contrato** describe qué ofrece la API, independientemente de cómo esté implementada. Es el oráculo de las pruebas.
En el curso: `contrato/openapi.yaml` y los esquemas `pedido.schema.json` y `error.schema.json`.

Un contrato útil especifica:
- Rutas y métodos.
- Cuerpos de entrada: campos, tipos, obligatorios, rangos y formatos.
- Respuestas por código de estado, con su estructura.
- **Formato de los errores**, igual para todos los fallos.
- Seguridad: quién puede llamar a qué.

**Cómo se deriva una prueba del contrato.** Por cada afirmación comprobable del contrato, una o más pruebas:

| Afirmación del contrato | Prueba |
|---|---|
| `POST /api/pedidos` responde 201 con `Location` | Crear y comprobar estado y cabecera |
| `unidades` mínimo 1 | Límites: 0 rechazado, 1 aceptado |
| La respuesta cumple `pedido.schema.json` | Validar el cuerpo contra el esquema |
| Todo error es `{codigo, mensaje}` | Provocar cada tipo de error y validar contra `error.schema.json` |
| `enviar` solo ADMIN | Un usuario normal recibe 403; el admin 200 |

**Matriz de cobertura del contrato.** Una tabla endpoint × código de estado declarado. Cada celda debe tener al menos una
prueba. Las celdas vacías son huecos de cobertura que ninguna métrica de líneas va a mostrar.

**Regla de oro:** si el contrato y la aplicación no coinciden, hay un defecto. Hay que decidir cuál de los dos está mal
(a veces es el contrato) y corregirlo. Una prueba nunca "ajusta el contrato" a lo que hace la aplicación.

## 3. Validar respuestas

Qué se comprueba, de más a menos importante:

1. **Código de estado.** Con significado correcto (ver tabla).
2. **Estructura:** campos obligatorios, tipos, valores permitidos, sin campos inesperados. Se hace con un **esquema JSON**,
   no campo a campo.
3. **Valores relevantes para el negocio:** el total, el estado, el propietario.
4. **Cabeceras que importan:** `Content-Type`, `Location`, cabeceras de seguridad.
5. **Tiempo de respuesta** solo si es un requisito (si no, produce pruebas frágiles; se estudia con JMeter).

Qué **no** se comprueba: valores que cambian en cada ejecución (marcas de tiempo, identificadores generados) salvo su
formato, ni el orden de campos de un JSON, ni el texto exacto de mensajes pensados para humanos si pueden reformularse.

### Códigos de estado

| Código | Cuándo | Ejemplo en la Tienda |
|---|---|---|
| 200 OK | Operación correcta con cuerpo | Consultar, pagar |
| 201 Created | Recurso creado (con `Location`) | Crear pedido |
| 400 Bad Request | Entrada mal formada o inválida | Unidades 0, JSON roto, id no numérico |
| 401 Unauthorized | No autenticado o credenciales inválidas | Sin cabecera `Authorization` |
| 402 Payment Required | Pago rechazado | Pasarela rechaza el importe |
| 403 Forbidden | Autenticado pero sin permiso | Ana intenta enviar; Luis ve el pedido de Ana |
| 404 Not Found | Recurso o ruta inexistente | Pedido 999999 |
| 405 Method Not Allowed | Método HTTP no previsto | `DELETE /api/pedidos/1` |
| 409 Conflict | Estado actual no lo permite | Pagar un pedido ya pagado |
| 415 Unsupported Media Type | `Content-Type` no admitido | Enviar `text/plain` |
| 503 Service Unavailable | Dependencia externa caída | Pasarela no disponible |

**Confusiones que se pagan caras:** 401 (quién eres) frente a 403 (qué puedes hacer); 400 (la solicitud está mal) frente
a 409 (la solicitud es válida pero el estado no lo permite); 404 frente a 403 para recursos ajenos (decisión de
diseño: 403 confirma que el recurso existe).

### Esquemas JSON

```java
.body(matchesJsonSchemaInClasspath("contrato/pedido.schema.json"))     // REST Assured
```
```ts
expect(incumplimientos('pedido', r.json)).toEqual([]);                  // Ajv
```

Con `additionalProperties: false` el esquema detecta también la fuga de campos internos (hashes, ids de otras tablas).

### Importes y números
- Java: configura REST Assured con `BigDecimal` y compara con `comparesEqualTo`. Con `float` obtendrás errores de redondeo.
- JavaScript: los JSON numéricos son `number` (coma flotante). Para comprobar el formato exacto (dos decimales) usa el
  texto sin interpretar de la respuesta.

### Cómo se lee una prueba de REST Assured

REST Assured escribe una petición como una frase: **dado** esto, **cuando** hago esto, **entonces** espero esto.

```java
given()                                         // dado: cómo es la petición
    .auth().preemptive().basic("ana", "ana123") //   usuario y clave
    .contentType(ContentType.JSON)              //   formato del cuerpo
    .body(cuerpo)                               //   datos que se envían
.when()                                         // cuando: la acción
    .post("/api/pedidos")                       //   método HTTP y ruta
.then()                                         // entonces: lo que debe cumplirse
    .statusCode(201)                            //   código de estado
    .header("Location", notNullValue());        //   cabecera (notNullValue es un «matcher» de Hamcrest)
```

| Pieza | Para qué |
|---|---|
| `.statusCode(201)` | Comprueba el código de estado |
| `.body("total", comparesEqualTo(...))` | Comprueba un campo del JSON usando su ruta (`"cliente.nombre"` para campos anidados) |
| `.extract().jsonPath().getLong("id")` | Saca un valor de la respuesta para usarlo en el siguiente paso |
| `.log().ifValidationFails()` | Imprime la petición y la respuesta **solo si** la prueba falla: ayuda a diagnosticar |
| `TiendaApi` (clase del curso) | Esconde puerto, usuario y formato para que la prueba quede en una línea |

En TypeScript no hay esta sintaxis: se usa `fetch` y `expect(respuesta.status).toBe(201)`.

## 4. Errores: un contrato también para lo que sale mal

Un cliente de la API necesita poder reaccionar a los errores por programa. Por eso **todos** los errores deben tener la
misma forma `{codigo, mensaje}` y un código estable. Se prueba que:
- Cada situación de error devuelve el código de estado correcto **y** el cuerpo del contrato.
- El mensaje no filtra información interna (trazas, nombres de tablas, rutas de ficheros).
- Los errores que genera el *framework* (ruta inexistente, método no permitido, tipo de contenido) siguen el mismo formato.
  Son los que más se olvidan y los más habituales en producción.

## 5. Seguridad de la API

Tres preguntas distintas, tres pruebas distintas:

| Pregunta | Fallo | Prueba |
|---|---|---|
| ¿Quién eres? (autenticación) | 401 | Sin credenciales, clave incorrecta, usuario inexistente, en **todos** los endpoints protegidos |
| ¿Puedes hacer esto? (autorización por rol) | 403 | Usuario normal en operaciones de administrador, y el administrador en las suyas (prueba positiva) |
| ¿Es tuyo? (autorización por recurso) | 403 | Usuario A sobre un recurso del usuario B: lectura **y** escritura. Comprobar después que el recurso **no cambió** |

Pruebas de entradas hostiles que conviene automatizar:
- **Asignación masiva:** enviar campos que el cliente no debe controlar (`cliente`, `estado`, `total`, `descuento`) y comprobar
  que se ignoran. Si se aceptan, un usuario podría suplantar a otro o ponerse el precio.
- **Texto con SQL o HTML:** se guarda como dato y la API sigue funcionando.
- **Valores extremos:** números gigantes, textos de megabytes, anidación profunda.
- **Identificadores de otros usuarios** en la ruta (IDOR): es el defecto de seguridad más habitual en APIs.

Una prueba de seguridad **negativa** (se rechaza) siempre se acompaña de una **positiva** (quien debe poder, puede). Si no,
una configuración que rechaza a todo el mundo pasaría todas las pruebas negativas.

## 6. Secuencias, consistencia y regresión reutilizable

### Secuencias
Muchos defectos solo aparecen al combinar llamadas: pagar dos veces, cancelar tras enviar, consultar justo después de crear.

- **Ciclo de vida completo** con una comprobación tras cada paso: la respuesta de la operación y una consulta posterior
  deben coincidir (consistencia).
- **Repetición:** ¿qué pasa si repito la operación? (idempotencia). Aquí, pagar dos veces da 409 y no cobra dos veces.
- **Efectos laterales:** tras un error, el estado no debe cambiar (el pedido rechazado sigue `CREADO`).
- **Orden inverso:** operaciones fuera de orden (enviar antes de pagar).

### Independencia de los datos
Las pruebas comparten la aplicación y su base de datos. Cada prueba:
- Crea **sus propios** datos y los identifica por su id.
- No afirma sobre totales globales ("hay exactamente 3 pedidos"), sino sobre lo suyo ("contiene mi pedido", "ningún
  pedido ajeno").
- No depende del orden de ejecución.

### Regresión reutilizable
Una buena batería de API se diseña para reutilizarse:
1. **Un cliente de API** (`TiendaApi`) que oculta URL, autenticación y formato. Las pruebas leen como escenarios.
2. **Funciones de preparación** (`pedidoEnEstado`) que llevan el sistema al estado de partida usando solo la API.
3. **Pruebas dirigidas por datos:** una tabla (como la matriz 5 × 4 de estados) en vez de 20 métodos.
4. **El mismo oráculo en varios niveles:** la matriz de RN-03 se probó en la clase (módulo 02) y ahora por HTTP.
5. **Parametrizar el entorno:** la misma batería contra local, integración o preproducción cambiando solo la URL
   (`TIENDA_URL`).

Esa batería se convierte en el núcleo de la regresión (módulo 09) y en una prueba de humo desplegable.

## 7. Herramientas

| Herramienta | Uso en el curso |
|---|---|
| REST Assured (Java) | Pruebas automatizadas con sintaxis legible y validación de esquemas |
| `fetch` + Vitest + Ajv (TypeScript) | Mismo enfoque en la pista TypeScript |
| `curl` | Sondeo manual rápido y reproducción de defectos |
| Postman / Bruno / Insomnia | Exploración manual; no sustituyen a las pruebas automatizadas versionadas |
| JMeter (módulo 06) | Rendimiento sobre la misma API |

La exploración manual descubre defectos; la automatización impide que vuelvan. Todo hallazgo se convierte en una prueba.

## Errores frecuentes

- Comprobar solo el código 200 y no el cuerpo.
- Comprobar campo a campo en lugar de con un esquema, y olvidar los campos nuevos o inesperados.
- No probar los errores del framework (rutas, métodos, tipos de contenido), solo los de la lógica.
- Pruebas de seguridad solo negativas.
- Afirmar sobre datos globales ("hay 3 pedidos") en una base compartida.
- Comparar importes con `float` / `==`.
- Ajustar el contrato a lo que hace la aplicación sin decidir quién tiene razón.

## Preguntas de repaso

1. ¿Por qué una prueba de API valida contra un esquema y no campo a campo?
2. ¿Qué diferencia hay entre 401 y 403? ¿Y entre 400 y 409?
3. ¿Qué es la asignación masiva y cómo se prueba?
4. Una prueba afirma que el listado de un usuario tiene exactamente 3 pedidos. ¿Qué problema tiene?
5. ¿Qué hace que una batería de API sea "reutilizable"?
