# Módulo 08. Calidad del código y cobertura

Duración: 2 h (aprox. 40 min de teoría y 1 h 20 min de práctica). 10 de diciembre.

## Objetivos

Al terminar el módulo el alumno sabe:
- Interpretar las métricas de cobertura y conocer sus límites, con SonarQube como herramienta de referencia.
- Distinguir **ejecutar líneas** de **comprobar comportamientos**.
- Identificar pruebas redundantes, poco útiles o con aserciones insuficientes.
- Usar el análisis estático y mantener el código de pruebas.

## 1. Qué mide la cobertura (y qué no)

La **cobertura** mide qué parte del código **se ejecutó** mientras corrían las pruebas. Nada más.

| Métrica | Qué cuenta |
|---|---|
| **Líneas** | Líneas de código ejecutadas al menos una vez |
| **Ramas** (condiciones) | Cada salida de un `if`, de un `?:` o de un `&&`/`||` ejecutada al menos una vez |
| **Cobertura combinada** (la que muestra SonarQube) | Líneas y condiciones juntas |
| **Cobertura del código nuevo** | La misma métrica, solo sobre lo que cambió recientemente |

### Lo que la cobertura sí dice

- **Una línea sin cobertura es una línea que nadie ha probado.** Es un dato fiable y útil: señala huecos concretos.
- Un valor muy bajo indica falta de pruebas.

### Lo que la cobertura NO dice

- **No dice si se comprobó algo.** Una prueba sin una sola aserción da cobertura.
- **No dice si las comprobaciones son buenas.** `assertNotNull(x)` ejecuta la línea y no detecta casi ningún error.
- **No dice si se probaron los casos límite.** Un `if (u >= 10)` queda al 100 % con un solo valor.
- Un valor alto **no** indica calidad. Un valor concreto como objetivo (80 %) invita a escribir pruebas para llegar al número.

> **Ley de Goodhart:** cuando una medida se convierte en un objetivo, deja de ser una buena medida.

## 2. Ejecutar líneas frente a comprobar comportamientos

En el curso hay una **suite heredada** de la Tienda, escrita "para subir la cobertura". Estos son los números reales:

| Clase | Líneas cubiertas (Java) | Mutantes detectados (Java) | Líneas cubiertas (TS) | Mutantes detectados (TS) |
|---|---|---|---|---|
| Descuento (`CalculadoraDescuento` / `descuento.ts`) | **100 %** | 27 % | **100 %** | 30 % |
| Tarifa de envío (`TarifaEnvio` / `tarifaEnvio.ts`) | **95 %** | 33 % | **100 %** | 22 % |
| Pedido (`Pedido` / `pedido.ts`) | **95 %** | 84 % | **100 %** | 56 % |
| Servicio (`PedidoService` / `pedidoService.ts`) | 75 % | 24 % | 90 % | 38 % |
| **Total (dominio y servicio)** | **89 %** | **45 %** | **95 %** | **35 %** |

Suites con **entre 89 y 95 % de cobertura** que detectan **menos de la mitad** de los defectos introducidos. (Los mutantes de Java y de
TypeScript no son comparables entre sí: cada herramienta genera sus propios tipos de mutación; Stryker, por ejemplo, también cambia textos.) Con las pruebas buenas de los
módulos 2 y 3 sobre el mismo código, la detección sube al **94 % (Java) y al 92 % (TypeScript)**, y con unas pocas pruebas más, al **100 %**.

### La prueba de mutación

Para saber si las pruebas **detectan** defectos, se introducen defectos a propósito y se comprueba si alguna prueba falla.

1. La herramienta crea **mutantes**: copias del código con un cambio mínimo (`>=` por `>`, `+` por `-`, `true` por `false`, se elimina una llamada, un `return` devuelve `null`).
2. Ejecuta las pruebas contra cada mutante.
3. Si alguna prueba **falla**, el mutante está **muerto** (las pruebas detectan el cambio). Si **todas pasan**, el mutante **sobrevive**: un defecto real equivalente pasaría desapercibido.

```
puntuación de mutación = mutantes muertos / mutantes totales
```

| Herramienta | Lenguaje | Cómo se ejecuta en el curso |
|---|---|---|
| **Pitest** | Java | `mvn -pl app org.pitest:pitest-maven:mutationCoverage` |
| **Stryker** | TypeScript | `npm run mutacion` |

Informe HTML: `app/target/pit-reports/index.html` (Java) y `ts/reports/mutation/index.html` (TypeScript). Muestran, línea por línea, qué mutante sobrevivió.

Cómo leer un mutante superviviente:
- *"removed call to Pedido::cancelar"* sobrevive: ninguna prueba comprueba que el pedido quede cancelado.
- *"replaced return value with null"* sobrevive: nadie usa lo que devuelve el método.
- *`subtotal - descuento` cambiado por `+`* sobrevive: ninguna prueba tiene datos donde esa resta decida el resultado.
- Un `StringLiteral` que cambia un mensaje por `""` sobrevive: ninguna prueba exige el texto del error. Puede ser una prueba que falta
  o un mensaje que realmente no importa; **hay que decidirlo**, no ignorarlo.

**Cuándo no hay que perseguir el 100 %:** algunos mutantes son **equivalentes** (el cambio no altera el comportamiento observable), y
otros recaen en código de poco valor (mensajes de depuración). La puntuación sirve para **encontrar huecos**, no para alcanzar un número.

## 3. Pruebas redundantes, inútiles o con aserciones insuficientes

Catálogo de olores en el código de pruebas, con ejemplos de la suite heredada:

| Olor | Ejemplo | Por qué es un problema | ¿Lo detecta SonarQube? |
|---|---|---|---|
| **Sin aserciones** | Llama al método y no comprueba nada | Da cobertura y nunca falla | **Sí** (S2699) |
| **Aserción vacía de significado** | `assertTrue(true)`, `expect(true).toBe(true)` | Nunca falla | No |
| **Aserción que no puede fallar** | `assertNotNull(entero)`, `expect(x).toBeDefined()` | Un valor primitivo nunca es nulo | No |
| **Aserción demasiado débil** | `assertTrue(tarifa >= 0)` | Acepta cualquier importe razonable | No |
| **Excepción tragada** | `try { f(); } catch (Exception e) {}` | Si `f` no lanza la excepción esperada, la prueba pasa igual | Parcial (sin aserciones) |
| **Resultado esperado copiado de producción** | `esperado = subtotal * pct / 100` | Si la fórmula está mal, la prueba también | No |
| **Duplicadas** | Tres pruebas idénticas con nombre distinto | Suman tiempo y ruido, no cobertura | Duplicación (CPD) si son grandes |
| **Nombres vacíos de significado** | `test1`, `test2` | Cuando fallan, no se sabe qué regla se rompió | No |
| **Pruebas desactivadas sin motivo** | `@Disabled` / `it.skip` olvidados | Cobertura falsa y deuda oculta | A veces |
| **Todo simulado** | Solo `verify(...)`, ningún resultado | Pasa aunque la lógica sea incorrecta (módulo 03) | No |
| **Esperas fijas** | `Thread.sleep(100)` | Lentas e inestables (módulo 07) | Sí, en algunas reglas |

**Conclusión práctica:** el análisis estático detecta lo evidente (una prueba sin aserciones) pero **no** lo sutil (una aserción que no
puede fallar). Por eso se complementa con la **mutación**, que detecta ambas por sus efectos: una prueba que nunca falla no mata ningún mutante.

## 4. Análisis estático con SonarQube

El **análisis estático** examina el código sin ejecutarlo y aplica reglas. Un problema pertenece a un tipo:

| Tipo | Qué es | Ejemplo en la Tienda |
|---|---|---|
| **Bug** | Código que probablemente falla | Promesas sin esperar ni capturar errores en `app.js` |
| **Vulnerabilidad** | Fallo de seguridad explotable | Contraseñas fijas en el código |
| **Punto caliente de seguridad (hotspot)** | Código sensible que requiere revisión humana | Protección CSRF desactivada |
| **Code smell** | Código difícil de mantener | Pruebas sin aserciones |

Cada problema tiene una **gravedad** (bloqueante, crítica, mayor, menor, informativa) y un estado (abierto, confirmado, falso positivo, "no se corregirá", resuelto).

### Triaje: no todo hallazgo es un defecto

Ante cada hallazgo hay que **decidir y justificar**:

| Decisión | Cuándo | Ejemplo de la Tienda |
|---|---|---|
| **Corregir** | Es real y el coste es razonable | Promesas sin capturar en `app.js` |
| **Falso positivo** | La herramienta se equivoca: no puede ver el contexto | S9352: dos beans con el mismo tipo; en ejecución solo existe uno por configuración |
| **Aceptar con justificación** | Es real, pero el riesgo está controlado y documentado | CSRF desactivado en una API sin sesión (solo autenticación `Basic`) |
| **Aceptar para formación** | Dato de demostración deliberado | Contraseñas `ana123` y similares: en un proyecto real serían críticas |

Un buen triaje queda **registrado** en la herramienta (estado y comentario), para que el siguiente que mire sepa por qué.

### La puerta de calidad (Quality Gate)

Es el conjunto de condiciones que un análisis debe cumplir para considerarse aceptable.

- La puerta por defecto (**"Sonar way"**) aplica sus condiciones al **código nuevo** ("limpio mientras codificas"): no introducir
  problemas nuevos, cobertura del código nuevo, duplicación nueva.
- Ventaja: no bloquea por la deuda heredada. Límite: **en el primer análisis no hay referencia**, y en el curso devuelve **OK con 0 condiciones**
  aunque el proyecto tenga bloqueantes. Hay que saberlo.
- Una puerta propia sobre **todo** el código (cobertura mínima, cero vulnerabilidades, cero bloqueantes) es más estricta y útil
  cuando el proyecto parte de cero o se quiere imponer un mínimo.

**La cobertura en la puerta de calidad:** exigir un mínimo de cobertura es razonable **sobre código nuevo** y como señal, junto con otras
condiciones. Exigirlo como único criterio fomenta pruebas vacías.

### Exclusiones: qué entra y qué no en la cobertura

No todo el código merece cobertura: el método `main`, los DTO sin lógica, el código generado, el material didáctico.
Se excluye **explícitamente y con motivo** (`sonar.coverage.exclusions`). Excluir para "subir el número" es hacer trampa; excluir lo que no
es lógica de negocio es higiene.

## 5. Mantenimiento del código de pruebas

El código de pruebas también es código y envejece.

- **Se revisa y se refactoriza** como el de producción: nombres que digan qué regla comprueban, sin duplicación (constructores de datos,
  pruebas parametrizadas), sin lógica condicional dentro de la prueba.
- **Una prueba debe fallar por una sola razón**, y su nombre debe contar qué comportamiento se rompió.
- **Se elimina** lo redundante: una prueba que no mata ningún mutante que otra no mate **y** no documenta nada, sobra.
- **No se desactivan** sin dejar el motivo y una fecha o una incidencia.
- **El análisis estático se aplica también a las pruebas** (`sonar.tests`): sin él, las reglas de calidad de pruebas no se ejecutan.
- **La suite es parte del producto**: si tarda mucho, nadie la ejecuta; si es inestable, nadie se fía.

## 6. Cómo usar todo esto en un proyecto

1. **Mide la cobertura** para encontrar código **sin probar**. Cada línea en rojo en el informe es una pregunta ("¿debería probarse?").
2. **Ejecuta la mutación** sobre el código crítico (cálculos, reglas, permisos) para ver si las pruebas **comprueban** algo. No hace falta sobre todo el proyecto: es lenta.
3. **Pasa el análisis estático** en cada integración, con una puerta de calidad que sea realista.
4. **Revisa los mutantes supervivientes** como se revisa un defecto: cada uno es un caso que falta.
5. **No premies el número**: premia las pruebas que detectan defectos.

## Errores frecuentes

- Fijar un 80 % de cobertura global como objetivo.
- Comparar la cobertura entre proyectos o equipos.
- Añadir pruebas sin aserciones para subir el número.
- Confiar en que una puerta de calidad en verde significa buen código.
- Excluir de la cobertura el código difícil de probar.
- Ignorar un hallazgo sin registrarlo como falso positivo o aceptado.
- No analizar el código de pruebas.

## Preguntas de repaso

1. Una clase tiene 100 % de cobertura de líneas y 25 % de puntuación de mutación. ¿Qué significa?
2. ¿Por qué SonarQube no detecta `assertTrue(true)`, pero la mutación sí lo deja en evidencia?
3. Un mutante `>=` por `>` sobrevive. ¿Qué prueba falta?
4. SonarQube marca un hallazgo que, según tu criterio, no es un problema. ¿Qué haces y qué dejas registrado?
5. ¿Por qué la puerta de calidad por defecto dio "OK" en el primer análisis a pesar de los bloqueantes?
