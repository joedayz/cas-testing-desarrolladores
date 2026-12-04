# Módulo 07. Ejercicios

Reglas implicadas: RN-01 a RN-06. Plantilla de trazabilidad: [`plantillas/matriz-trazabilidad.csv`](../../plantillas/matriz-trazabilidad.csv).

**Requisitos:** Google Chrome instalado y acceso a red la primera vez (Selenium Manager descarga el controlador).

**Java:** `java/ejercicios/src/test/java/es/curso/ejercicios/m07/`. Quita `@Disabled`. `UiBase` abre un Chrome sin pantalla; `PaginaTienda`
es el Page Object ya hecho.
```bash
mvn -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido -Dtest=Ejercicio07A*
mvn -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido -Dtest=Ejercicio07A* -Dnavegador.visible=true   # ver el navegador
```
**TypeScript:** `ts/ejercicios/m07/`. Cambia `describe.skip` por `describe`. La tienda Java se arranca sola (antes, una vez:
`cd java && mvn -q -DskipTests install`).
```bash
npm run test:ui:ejercicios
NAVEGADOR_VISIBLE=1 npm run test:ui:ejercicios    # ver el navegador (en Windows PowerShell: $env:NAVEGADOR_VISIBLE=1)
```

**Consejos de ejecución:** si lanzas Maven con tuberías (`| grep`) y un navegador queda abierto, la tubería puede no terminar. En
integración continua redirige la salida a un fichero. Si una prueba falla, mira la captura en `target/capturas`.

> **Los ejercicios de navegador son más lentos** (cada prueba abre un Chrome). Es normal que 7 escenarios tarden 30 a 40 s.

---

## Ejercicio 07-A (básico, 30 min). Escenarios de usuario a partir de criterios

Archivo: `Ejercicio07A_EscenariosBasicosTest.java` / `ejercicio07A07B.escenarios.test.ts`

1. Escribe en formato Dado/Cuando/Entonces los tres criterios (`plantillas/criterios-aceptacion.feature`):
   - **CA-UI-01** Credenciales correctas: el usuario entra y ve el panel de pedidos (sesión "Sesion: ana").
   - **CA-UI-02** Pedido válido (2 uds, 20,00, 1 kg): fila con estado `CREADO` y total `44.00`.
   - **CA-UI-03** 0 unidades: mensaje "Error: datos de pedido no validos" y **no** se añaden filas.
2. Automatízalos con el Page Object.
3. Reglas: nada de esperas fijas; producto único por prueba (`System.nanoTime()` / `Date.now()`).

**Preguntas:**
- ¿Por qué CA-UI-03 comprueba también que no hay filas nuevas y no solo el mensaje?
- ¿Por qué el total es 44,00? ¿Qué regla de negocio interviene? ¿En qué nivel más bajo se comprobó ya?

---

## Ejercicio 07-B (intermedio, 40 min). Condiciones previas por la API

Archivo: `Ejercicio07B_PrecondicionesPorApiTest.java` / `ejercicio07A07B.escenarios.test.ts`

| Criterio | Precondición (por API) | Acción en la pantalla | Resultado observable |
|---|---|---|---|
| CA-UI-04 | Pedido de ana creado | Pagar | Estado `PAGADO`; mensaje con "pagar correcto" |
| CA-UI-05 | Pedido de ana de 1500,00 | Pagar | Mensaje con "rechazado"; estado sigue `CREADO` (RN-04) |
| CA-UI-06 | Pedido de ana creado | Cancelar y volver a cancelar | `CANCELADO`; el segundo intento muestra "No se puede cancelar" |
| CA-UI-07 | Un pedido de ana y otro de luis | Luis entra | Ve el suyo y **no** ve el de ana |

**Preguntas:**
- Mide cuánto tardaría CA-UI-06 si prepararas el pedido recorriendo la interfaz. ¿Qué ganas con la API?
- Preparar datos por la API tiene un riesgo. ¿Cuál? (Pista: ¿y si la API que usas para preparar tuviera un defecto?)
- ¿Por qué CA-UI-07 no afirma "la tabla tiene N filas"?

---

## Ejercicio 07-C (intermedio, 45 min). ¿Qué flujos merecen ser extremo a extremo?

Archivo: `Ejercicio07C_FlujoExtremoAExtremoTest.java` / `ejercicio07C.extremoAExtremo.test.ts`

**Parte 1 (papel, 15 min).** Para cada comportamiento indica el nivel **más bajo** que lo detecta y por qué
(unitaria / servicio con dobles / integración / API / navegador):

| # | Comportamiento | Nivel | Justificación |
|---|---|---|---|
| 1 | Un cliente PREMIUM con 50 unidades recibe un 15 % de descuento | | |
| 2 | Entrar, crear un pedido, pagarlo y verlo pagado | | |
| 3 | Un pedido enviado no se puede cancelar | | |
| 4 | El botón "Pagar" de cada fila llama al endpoint correcto | | |
| 5 | La tarifa de envío internacional con express | | |
| 6 | Luis no puede pagar el pedido de ana | | |
| 7 | Un nombre de producto con HTML se muestra como texto | | |
| 8 | Tras un pago rechazado la pantalla muestra el motivo | | |

**Parte 2 (código).** Escribe **un** recorrido E2E: entrar, crear, pagar y ver `PAGADO`. La comprobación final debe hacerse además por
la API (`api.obtener`).

**Preguntas:**
- ¿Cuántas pruebas de navegador necesitas para los 8 comportamientos? ¿De dónde sale el resto?
- Estima el coste de mantenimiento si los 8 fueran E2E, y si una pantalla cambia.

---

## Ejercicio 07-D (intermedio, 40 min). Esperas

Archivo: `Ejercicio07D_EsperasTest.java` / `ejercicio07D.esperas.test.ts`

Con el modo lento (`abrirLenta`) las filas se pintan 800 ms después de recibir los datos.

1. **Diagnóstico.** Crea un pedido y, en cuanto aparezca "Pedido N creado", comprueba **sin esperar** que la fila aún no existe.
2. **La "solución" mala.** Añade una espera fija de 500 ms; ejecuta 5 veces. Después de 5000 ms: ¿qué pasa con el tiempo total si tienes 200 pruebas?
3. **La buena.** Usa `esperarFila` / `esperarEstado`. Mide cuánto tarda realmente la condición.
4. Explica los tres tipos de espera de Selenium y por qué no se mezclan la implícita y la explícita.
5. Añade un método de espera nuevo al Page Object y úsalo.

---

## Ejercicio 07-E (avanzado, 60 min, autónomo). Refactorizar pruebas frágiles

Archivo: `Ejercicio07E_RefactorizarPruebasFragilesTest.java` / `ejercicio07E.refactorizarPruebasFragiles.test.ts`

La prueba **pasa tal cual** y se romperá con cualquier cambio.

1. Ejecútala. Después **rómpela de dos formas**: abre la página con `?lento=1`, y ejecútala tras crear antes otro pedido de ana.
   Anota qué error aparece en cada caso.
2. Haz una tabla con **todos** los problemas (localizadores, esperas, datos, duplicación), el riesgo de cada uno y su corrección.
3. Refactoriza con `PaginaTienda`: `data-testid`, esperas por condición, datos propios, login reutilizable, aserciones fuera del Page Object.
4. Añade una segunda prueba (cancelar un pedido) reutilizando lo anterior. ¿Cuántas líneas te cuesta?
5. Ejecútala 10 veces seguidas, incluida la variante `?lento=1`. Debe pasar siempre.

---

## Ejercicio 07-F (avanzado, reto, 60 min). Encuentra los defectos de la interfaz

Archivo: `Ejercicio07F_AuditoriaUiTest.java` / `ejercicio07F.auditoriaUi.test.ts`

La pantalla tiene al menos **dos defectos reales**, de naturaleza distinta: uno de **seguridad** y otro de **usabilidad**. Se encuentran **usándola**.

1. Explora a mano (arranca la tienda y abre `http://localhost:8080`): un login con clave incorrecta; nombres de producto con símbolos
   `<` `>` y comillas; las herramientas del navegador (F12): consola y red.
2. Reproduce lo raro y anota los pasos exactos.
3. Escribe una prueba por defecto que exprese el comportamiento **correcto** (fallará hoy). Nómbrala `DEF-UI-nn`.
4. Clasifica gravedad y prioridad, y redacta el informe del más grave (`plantillas/plantilla-defecto.md`).

Para ejecutar: Java `-Dexcluded.groups=contenedores -Dtest=Ejercicio07F*`; TypeScript `DEFECTOS=1` con `describe.skipIf(!process.env.DEFECTOS)`.

---

## Ejercicio 07-G (extra, 45 min). Completa la trazabilidad

Con `plantillas/matriz-trazabilidad.csv` como plantilla y **tus** pruebas de los módulos 02 a 07:

1. Elige un requisito nuevo: *"El cliente puede ver el desglose de un pedido (descuento y envío)"*. Escribe sus criterios de aceptación.
2. Para cada criterio, decide el nivel y añade la fila a la matriz (en `plantillas/matriz-trazabilidad.csv`).
3. ¿Qué criterios existentes están cubiertos por **una sola** prueba? ¿Son los más arriesgados?
4. Haz una lista de criterios que **no tienen** ninguna prueba hoy.

---

## Ejercicio 07-H (extra, 60 min). Aplícalo a tu aplicación

1. Elige un flujo de usuario crítico de tu aplicación y escribe su criterio de aceptación.
2. Decide qué parte es E2E y qué parte se prueba en niveles inferiores.
3. Escribe el Page Object de la pantalla principal con localizadores estables. Si tu aplicación no tiene `data-testid`, propón
   cuáles añadir y por qué.
4. Automatiza un escenario con la precondición preparada por la API.
5. Ejecútalo 10 veces. Si falla alguna, aplica el diagnóstico de la sección 8.

---

## Ejercicio 07-I (extra, 45 min). Escenarios en Gherkin con Cucumber (solo Java)
Archivos: `java/ejercicios/src/test/resources/features/pedidos.feature` y `java/ejercicios/src/test/java/es/curso/ejercicios/m07/cucumber/`
(`Ejercicio07I_CucumberTest.java` y `PasosTienda.java`). Antes, lee la sección 10 de `teoria.md`.
Esta clase no corre con un `mvn test` normal: se ejecuta pidiéndola por nombre (informe en `ejercicios/target/cucumber/informe.html`):
```bash
mvn -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido -Dtest=Ejercicio07I_CucumberTest
```
Los pasos llaman a la API (`TiendaApi`, módulo 05), no al navegador.

**Parte A (escenarios, 15 min).** Con los pasos que ya existen, añade al `.feature` estos tres escenarios. Redáctalos en español,
con valores concretos:
1. Pagar un pedido que ya está pagado devuelve 409 y el pedido sigue `PAGADO`.
2. Un cliente no puede ver el pedido de otro cliente: devuelve 403.
3. Un pedido que no se ha pagado no se puede enviar (lo intenta el administrador): devuelve 409 y el pedido sigue `CREADO`.

**Parte B (pasos, 15 min).** El escenario del pedido habitual falla con `PendingException`. Implementa en `PasosTienda.java` los
pasos `el envío es {importe}` y `el total es {importe}`, copiando el patrón de `el descuento es {importe}`. Ejecuta de nuevo.

**Parte C (esquema, 10 min).** Convierte en un **Esquema del escenario** con tabla de **Ejemplos** la comprobación de quién puede
enviar un pedido ya pagado: `ana` y `luis` reciben 403 y el pedido sigue `PAGADO`; `admin` recibe 200 y el pedido pasa a `ENVIADO`.

**Parte D (reflexión, 5 min).** ¿Qué escenario de tu proyecto leería alguien de negocio o QA y te diría «esto no es lo que
pedimos»? ¿Qué escenario **no** merece estar en Gherkin?

