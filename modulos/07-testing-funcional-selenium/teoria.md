# Módulo 07. Testing funcional y automatización con Selenium

Duración: 2,5 h (aprox. 45 min de teoría y 1 h 45 min de práctica). 10 de diciembre.

## Objetivos

Al terminar el módulo el alumno sabe:
- Derivar escenarios de usuario de los requisitos y los criterios de aceptación.
- Mantener la trazabilidad entre requisito, criterio y prueba.
- Decidir qué flujos merecen ser de extremo a extremo y cuáles se prueban en niveles inferiores.
- Gestionar datos, estado y condiciones previas.
- Automatizar escenarios representativos con Selenium WebDriver y el patrón Page Object.
- Reducir pruebas inestables y automatizaciones costosas de mantener.

## 1. Del requisito al escenario

Una prueba funcional comprueba que el sistema hace lo que el usuario necesita, **en términos del usuario**, no del código.

```
Requisito  →  Criterios de aceptación  →  Escenarios  →  Casos de prueba  →  Automatización (o no)
```

Ejemplo de la Tienda:

| Requisito | Criterio de aceptación | Escenario de usuario |
|---|---|---|
| REQ-03 Pagar un pedido | CA-03.2 Un pago rechazado devuelve 402 y el pedido sigue CREADO | Ana intenta pagar un pedido de 1500 €, ve que se rechaza el pago y el pedido sigue sin pagar |

Cómo derivar escenarios, en orden:
1. **Camino principal:** el usuario consigue su objetivo.
2. **Variantes válidas:** otros datos o rutas igualmente correctos (cliente premium, envío express).
3. **Errores del usuario:** datos inválidos, acciones no permitidas por el estado.
4. **Fallos del entorno:** servicio externo caído, respuesta lenta.
5. **Permisos:** quién puede y quién no.

Cada escenario tiene **precondiciones** (el estado de partida), **acciones** y un **resultado observable**. Si no puedes decir
qué se observa, no es un caso de prueba.

## 2. Trazabilidad

La trazabilidad responde dos preguntas:
- *Hacia delante:* ¿está probado este requisito? ¿Con qué?
- *Hacia atrás:* esta prueba falla, ¿qué requisito está en riesgo?

Al leer una matriz de trazabilidad, observa:

- Un mismo criterio suele estar cubierto en **varios niveles** (unitaria, API, navegador). Es una red de seguridad, no duplicación,
  siempre que cada nivel compruebe algo distinto.
- Los criterios con una sola prueba son los más frágiles. Los que no tienen ninguna son un hueco.
- Conviene distinguir "no probado" de "probado y roto" (un defecto conocido).

En el ejercicio 07-G construirás la matriz de la Tienda a partir de las pruebas que has escrito.

En herramientas de gestión como OpenText ALM / Quality Center, el equivalente es el módulo *Requirements* enlazado con
*Test Plan*: el mismo concepto con otra interfaz.

## 3. ¿Qué se prueba por la interfaz?

Las pruebas de navegador son las **más lentas, más caras y más frágiles** del conjunto. Cada una debe justificar su existencia.

| Pregunta | Si la respuesta es sí |
|---|---|
| ¿Se comprueba lo que **ve o hace el usuario** en la pantalla? | Navegador |
| ¿Se comprueba que **las capas están conectadas** (pantalla, API, seguridad, base de datos)? | Navegador, **un** recorrido representativo |
| ¿Es una **regla de negocio** (cálculo, estado, permiso)? | Unitaria o API |
| ¿Es un **contrato** de la API (códigos, formato)? | API |
| ¿Depende de un servicio externo o de un fallo de red? | Integración con servicio simulado |

Aplicado a la Tienda:

| Comportamiento | Nivel más bajo que lo detecta |
|---|---|
| Cliente premium con 50 unidades: 15 % de descuento | **Unitaria** |
| Un pedido enviado no se puede cancelar | **Unitaria** (reglas) y **API** (el contrato HTTP) |
| Luis no puede pagar el pedido de Ana | **API** |
| Un nombre de producto con HTML se muestra como texto | **Navegador** (es lo que ve el usuario) |
| Tras un pago rechazado la pantalla muestra el motivo | **Navegador** |
| Entrar, crear, pagar y ver el pedido pagado | **Navegador**, un solo recorrido E2E |

El resultado típico: **muchas** unitarias, **bastantes** de API y **pocas** de navegador. Convertir las 40 pruebas de reglas en
40 pruebas de navegador las hace órdenes de magnitud más lentas (las 7 pruebas de navegador de este módulo tardan unos 35 s;
las 20 de la matriz de estados de RN-03 por la API tardan unos 10 s y las unitarias, milisegundos) y mucho más caras de mantener.

## 4. Datos, estado y condiciones previas

Un escenario de interfaz suele necesitar un estado de partida: un pedido ya creado, ya pagado, un usuario concreto.

| Forma de preparar | Velocidad | Fiabilidad | Cuándo |
|---|---|---|---|
| Recorrer la interfaz | Lenta | Baja: un fallo en un paso previo rompe todo | Solo si **es** lo que se prueba |
| **Llamar a la API** | Rápida | Alta | **Lo habitual** para precondiciones |
| Insertar en la base de datos | Muy rápida | Media: salta las reglas de negocio | Volúmenes grandes o estados imposibles de alcanzar |
| Datos fijos compartidos | Rápida | **Mala**: las pruebas se pisan | Casi nunca |

Reglas:
- **Cada prueba crea sus propios datos** y los identifica por un valor único (un id devuelto, un nombre con marca de tiempo).
- **Nunca** se asume "la primera fila" ni "hay exactamente N pedidos": otras pruebas también crean datos.
- Una prueba **no depende** de otra: debe poder ejecutarse sola y en cualquier orden.
- La comprobación final de un E2E conviene hacerla también **por otra vía** (la API): lo que se ve es lo que hay guardado.

## 5. Selenium WebDriver

Selenium controla un navegador real a través de un *driver* (ChromeDriver). Desde Selenium 4, **Selenium Manager** descarga el
driver adecuado automáticamente: se necesita el navegador instalado y acceso a red la primera vez.

Ideas clave:
- **Localizadores.** Cómo se encuentra un elemento. De más a menos estable:
  1. Un atributo pensado para pruebas: `data-testid` (la interfaz de la Tienda los incluye).
  2. `id` y `name` (estables si los controla el equipo).
  3. Texto visible o etiquetas accesibles (cambian con las traducciones y los textos).
  4. CSS por clases (cambian con el estilo).
  5. **XPath absoluto o por posición** (`/html/body/fieldset[1]/label[2]/input`, `tr:nth-child(1)`): lo más frágil. Evitar.
- **Aislamiento.** Un navegador **nuevo** por prueba: sin cookies ni estado heredado.
- **Modo sin pantalla** (`--headless=new`) para integración continua; con pantalla (`-Dnavegador.visible=true`) para depurar.
- **Cerrar siempre** el navegador (`driver.quit()` en `@AfterEach`). Un navegador huérfano consume memoria y bloquea el pipeline.
- **Captura de pantalla al fallar.** Una imagen del momento del fallo vale más que un mensaje. El curso la guarda en `target/capturas`.

Anotaciones que aparecen en `UiBase` y en las pruebas de navegador:

| Anotación | Qué hace aquí |
|---|---|
| `@BeforeEach` / `@AfterEach` | Abre un navegador nuevo antes de cada prueba y lo cierra después, aunque la prueba falle |
| `@Tag("ui")` | Etiqueta las pruebas de navegador para poder excluirlas (`-Dexcluded.groups=ui`) cuando no hay Chrome |
| `@RegisterExtension` | Registra `CapturaAlFallar`, una extensión que hace una captura de pantalla cuando la prueba falla |

## 6. El patrón Page Object

Un **Page Object** encapsula una pantalla: sus localizadores, sus acciones y sus esperas.

```java
// MAL: los detalles de la pantalla en cada prueba
driver.findElement(By.xpath("//*[@id='panel-nuevo']/label[2]/input")).sendKeys("2");
Thread.sleep(1000);

// BIEN: la prueba habla el lenguaje del usuario
tienda.rellenarPedido("Teclado", 2, "20.00", "1", "ESTANDAR", "NACIONAL", false).pulsarCrear();
long id = tienda.idDelPedidoCreado();
tienda.esperarFila(id);
```

Beneficios: un cambio en la pantalla se corrige en **un** sitio; las pruebas se leen como los criterios de aceptación; la
duplicación desaparece.

Reglas:
- Los métodos del Page Object **hacen cosas o devuelven datos**. **Las aserciones (`assert`) viven en la prueba.**
- Incluye las **esperas** dentro del Page Object (`esperarFila`, `esperarEstado`): el que escribe la prueba no debe pensar en tiempos.
- No lo conviertas en un "God Object": una clase por pantalla o fragmento con sentido.

## 7. Esperas: la causa número uno de pruebas inestables

La interfaz es **asíncrona**: tras una acción, el resultado tarda en aparecer. Hay tres enfoques:

| Enfoque | Cómo | Problema |
|---|---|---|
| **Espera fija** | `Thread.sleep(2000)` | Lenta si todo va bien e insuficiente si algo tarda más. Es la peor |
| **Espera implícita** | Tiempo máximo global al buscar | Oculta problemas, difícil de razonar; **no mezclar** con la explícita |
| **Espera explícita** | `WebDriverWait` hasta una **condición** | La buena: continúa en cuanto la condición se cumple, falla con un mensaje claro |

Esperar **una condición observable**, no un tiempo: "la fila del pedido 12 es visible", "el estado del pedido 12 es PAGADO",
"el mensaje contiene *creado*".

La Tienda tiene un **modo lento** (`?lento=1`) que retrasa 800 ms el pintado de las filas: una prueba sin esperas correctas falla
y una con esperas explícitas pasa. Sirve para simular un entorno cargado.

## 8. Reducir pruebas inestables y costosas de mantener

Una prueba **inestable** (*flaky*) pasa y falla sin que el código cambie. Es peor que no tener la prueba: el equipo deja de fiarse.

| Causa | Síntoma | Solución |
|---|---|---|
| Esperas fijas o ausentes | Falla "a veces", más en CI | Esperas explícitas por condición |
| Datos compartidos | Falla según el orden o tras otras pruebas | Datos propios por prueba, ids devueltos |
| Localizadores frágiles | Se rompe con cualquier cambio visual | `data-testid`, Page Object |
| Dependencias externas | Falla cuando el servicio tarda | Servicio simulado (módulo 04) |
| Estado del navegador | Falla tras otra prueba | Navegador nuevo por prueba |
| Pruebas encadenadas | Una rompe a las siguientes | Independencia total |

Medidas de política de equipo:
- Una prueba inestable **se arregla o se aísla** (cuarentena) el mismo día; nunca se ignora.
- **Captura y registro** al fallar para diagnosticar sin reproducir.
- **Pocas** pruebas de navegador, bien elegidas. El coste de mantenimiento crece con el número y con la fragilidad.
- Revisar el tiempo de la batería: una suite de navegador que tarda una hora no se ejecutará en cada cambio.

## 9. Hallazgos que solo ve la interfaz

La exploración con navegador encuentra defectos que ninguna prueba de API ve. En esta Tienda aparecen dos reales
(ejercicio 07-F): uno de **seguridad** (el navegador ejecuta como código lo que el usuario escribió como texto) y otro de
**usabilidad** (un login incorrecto deja la pantalla sin respuesta). Ambos se descubren **usando** la pantalla; por eso las
pruebas exploratorias manuales siguen teniendo valor aunque haya automatización.

## 10. BDD y Cucumber (opcional, ejercicio 07-I)

**BDD** (*Behaviour-Driven Development*) es una forma de trabajar: negocio, QA y desarrollo escriben **juntos** ejemplos del
comportamiento esperado, y esos ejemplos se convierten en pruebas. **Cucumber** es la herramienta que ejecuta esos ejemplos.

Retoma el formato Dado / Cuando / Entonces del módulo 01, pero ahora **se ejecuta**:

```gherkin
# language: es
Característica: Ciclo de vida de un pedido

  Escenario: Pagar dos veces no cobra dos veces
    Dado que existe un pedido de ana en estado PAGADO
    Cuando "ana" intenta pagar el pedido
    Entonces la respuesta es 409
```

Dos ficheros, dos personas:

| Pieza | Quién la escribe | Qué contiene |
|---|---|---|
| `pedidos.feature` | QA, negocio, líder técnico, dev | Los escenarios, en lenguaje natural |
| `PasosTienda.java` (*step definitions*) | Dev | Cada frase conectada con código: `@Dado`, `@Cuando`, `@Entonces` |
| `Ejercicio07I_CucumberTest.java` (suite) | Dev, una sola vez | Le dice a JUnit dónde están los `.feature` y los pasos |

Cómo se conectan: la frase `"ana" intenta pagar el pedido` encaja con el paso
`@Cuando("{string} intenta {word} el pedido")`. Lo que está entre llaves (`{string}`, `{int}`, `{word}`) son **parámetros**
que Cucumber extrae de la frase y entrega al método.

En el curso los pasos llaman a la API (`TiendaApi`, módulo 05), no al navegador: es más rápido y estable. El informe queda en
`target/cucumber/informe.html`.

| Cuándo sirve | Cuándo no |
|---|---|
| Hay alguien de negocio o QA que **lee y revisa** los escenarios | Solo los lee quien programa: es una capa extra sin beneficio |
| Los escenarios son pocos, claros y de comportamiento | Se usa para probar detalles técnicos o miles de combinaciones de datos |
| Quieres una documentación viva que no se desactualiza | Nadie mantiene los pasos y se acumulan frases casi iguales |

Una regla útil: los escenarios hablan del **negocio** («el pedido queda pagado»), no de la interfaz («pulso el botón azul»).

## Errores frecuentes

- Convertir cada regla de negocio en una prueba de navegador.
- Preparar los datos recorriendo la interfaz.
- `Thread.sleep` en lugar de esperar una condición.
- Asumir la posición de un elemento (`la primera fila`, `td:nth-child(4)`).
- Pruebas que dependen unas de otras.
- Aserciones dentro del Page Object.
- No cerrar el navegador al fallar la prueba.
- Ignorar una prueba inestable "porque a veces pasa".

## Preguntas de repaso

1. ¿Qué diferencia hay entre un criterio de aceptación, un escenario y un caso de prueba?
2. ¿Por qué la matriz de trazabilidad muestra el mismo criterio cubierto en varios niveles?
3. Tienes 30 reglas de descuento y envío. ¿Cuántas pruebas de navegador escribes para ellas? ¿Y de qué nivel el resto?
4. ¿Por qué se prepara un pedido por la API antes de probar el botón "Cancelar" en la pantalla?
5. Una prueba falla 1 de cada 10 ejecuciones. Describe tus tres primeras acciones.
