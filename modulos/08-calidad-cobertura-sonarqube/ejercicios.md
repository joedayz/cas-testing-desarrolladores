# Módulo 08. Ejercicios

**Material de trabajo: la suite heredada de la Tienda**, escrita "para subir la cobertura". Está ahí para que la analices y la mejores.

| | Java | TypeScript |
|---|---|---|
| Suite heredada | `java/app/src/test/java/es/curso/tienda/heredada/` (4 clases, 22 pruebas) | `ts/heredada/` (4 ficheros, 22 pruebas) |
| Código que prueba | `es.curso.tienda.dominio.*` y `PedidoService` | `src/dominio/*` y `src/servicio/pedidoService.ts` |
| Cobertura | `mvn -pl app clean test` y abre `app/target/site/jacoco/index.html` | `npm run test:calidad:cobertura` y abre `coverage/index.html` |
| Mutación | `mvn -pl app org.pitest:pitest-maven:mutationCoverage` y abre `app/target/pit-reports/index.html` | `npm run mutacion` y abre `reports/mutation/index.html` |
| SonarQube | Ver `docs/sonarqube.md` (proyecto `curso-tienda`) | `npm run sonar` (proyecto `curso-tienda-ts`) |

**Preparación:** `node scripts/sonar.mjs iniciar` y `node scripts/sonar.mjs configurar` (desde `curso/`). La primera vez descarga ~1,4 GB y tarda unos 90 s.
Si no puedes usar contenedores, haz los ejercicios 08-A, 08-D, 08-E y 08-F, que no necesitan SonarQube.

**Para restaurar la suite heredada** si la modificas: `git checkout -- java/app/src/test/java/es/curso/tienda/heredada ts/heredada`.

> **Importante.** La suite heredada **no es un ejemplo a seguir**: está llena de errores a propósito. Los números de estos enunciados son
> los de la máquina del instructor; tus valores de cobertura y mutación deberían coincidir, y los tiempos no.

---

## Ejercicio 08-A (básico, 25 min). Leer un informe de cobertura

1. Ejecuta la cobertura (tabla de arriba) y abre el informe HTML.
2. Rellena una tabla con la cobertura de **líneas** y de **ramas** de: `CalculadoraDescuento`, `TarifaEnvio`, `Pedido` y `PedidoService`
   (en TypeScript, `descuento.ts`, `tarifaEnvio.ts`, `pedido.ts` y `pedidoService.ts`).
3. En `PedidoService`, localiza las líneas **en rojo** (sin ejecutar) y las **amarillas** (rama sin cubrir). ¿Qué casos de uso son?
4. Hay clases con **0 %** (`PedidoController`, `SeguridadConfig`...). ¿Significa que no se prueban? Revisa los módulos 04 y 05.

**Preguntas:**
- ¿Qué diferencia hay entre cobertura de líneas y de ramas? Pon un ejemplo con un `if (u >= 10)`.
- `CalculadoraDescuento` tiene un 100 %. ¿Qué *no* te dice ese número?
- Si el jefe pide "80 % de cobertura global", ¿qué problemas ves?

**Valores de referencia (Java):** descuento 100 %, tarifa 95 %, pedido 95 %, servicio 75 %.

---

## Ejercicio 08-B (básico, 35 min). SonarQube: analizar y leer el panel

1. Inicia SonarQube, configúralo y lanza el análisis de tu pista (`docs/sonarqube.md`). Abre <http://localhost:9000>.
2. Anota del panel: líneas de código, cobertura, bugs, vulnerabilidades, puntos calientes, problemas de mantenimiento (*code smells*),
   duplicación y la puerta de calidad.
3. Entra en **Issues** y completa esta tabla con los problemas del proyecto Java:

| Tipo | Gravedad | Regla | Fichero y línea | ¿Código de producción o de pruebas? |
|---|---|---|---|---|
| | | | | |

4. ¿Cuántos problemas hay en las **pruebas** y qué regla se repite?

**Preguntas:**
- ¿Por qué SonarQube marca como *bloqueante* una prueba sin aserciones?
- ¿Qué ve SonarQube en `assertTrue(true)`? ¿Y en `assertNotNull(entero)`?

**Resultado de referencia (Java):** 11 problemas: 5 de pruebas sin aserciones (`java:S2699`), 2 de contraseñas fijas (`java:S6437`),
1 de CSRF desactivado (`java:S4502`), 1 de dos *beans* ambiguos (`java:S9352`) y 2 promesas sin capturar en JavaScript (`javascript:S9383`).
En TypeScript: 6 problemas, todos `typescript:S2699`.

---

## Ejercicio 08-C (intermedio, 35 min). La puerta de calidad

1. Mira la puerta de calidad del proyecto. Debería decir **OK**. Abre sus condiciones: ¿cuántas se evaluaron?
2. Explica por qué una puerta en verde convive con 3 vulnerabilidades y 7 problemas bloqueantes.
   (Pista: *Quality Gates > Sonar way* y *New Code*. ¿Qué compara en un primer análisis?)
3. Crea **tu propia puerta** ("Mi puerta") desde la interfaz con condiciones sobre **todo el código** (*Overall Code*):
   - cobertura menor de 70 %,
   - vulnerabilidades mayor que 0,
   - bugs mayor que 0,
   - problemas bloqueantes mayor que 0,
   - duplicación mayor de 3 %.
   Asígnala al proyecto y **vuelve a analizar**.
4. Anota qué condiciones fallan y con qué valores.
5. Decide qué condiciones mantendrías en un proyecto real y por qué. ¿Cuál es peligrosa si es la única?

**Resultado de referencia (Java):** puerta en **ERROR**: cobertura 54,2 % (mínimo 70), 7 bloqueantes, 3 bugs, 3 vulnerabilidades; duplicación correcta.

**Exclusiones.** El proyecto excluye `**/didactico/**` de la cobertura (material de formación). Piensa: ¿qué número aparecería sin esa exclusión?
¿Es legítimo excluirlo? ¿Cómo distingues una exclusión legítima de "esconder código sin pruebas"?

---

## Ejercicio 08-D (intermedio, 45 min). Detecta las pruebas que no prueban

Archivos: las 4 clases de la suite heredada (tabla de arriba).

1. **Auditoría manual.** Para cada prueba, indica si tiene alguno de estos olores y cuál:
   sin aserciones · `assertTrue(true)` / `expect(true)` · aserción que no puede fallar (`assertNotNull` de un entero, `toBeDefined`) ·
   aserción demasiado débil (`>= 0`) · excepción tragada (`try/catch` vacío) · resultado esperado copiado de producción ·
   duplicada · nombre sin significado (`test1`) · desactivada sin motivo · todo simulado, solo `verify` · espera fija.
2. Marca cuáles detecta **SonarQube** (ejercicio 08-B). Debería detectar **5** de más de 12 pruebas problemáticas.
3. Ejecuta la **mutación** y abre el informe. Para `CalculadoraDescuento` apunta cuántos mutantes sobreviven y **cuáles son**.
4. Para cada superviviente, escribe en una frase **la prueba que falta** (por ejemplo: "ninguna prueba comprueba que 10 unidades den 5 %").

**Resultado de referencia:**

| | Java (Pitest) | TypeScript (Stryker) |
|---|---|---|
| Mutantes generados | 65 | 142 |
| Detectados por la suite heredada | **29 (45 %)** | **50 (35 %)** |

**Preguntas:**
- ¿Por qué `test3` (con `assertTrue(true)`) **no** aparece en SonarQube pero **sí** deja mutantes vivos?
- ¿Qué herramienta es más fiable para saber si una prueba comprueba algo? ¿Y cuál es más barata de ejecutar?
- La mutación tarda mucho más que las pruebas. ¿Dónde la aplicarías y dónde no?

---

## Ejercicio 08-E (avanzado, 75 min, autónomo). Reescribe la suite

Mejora la suite heredada **en el mismo sitio** (restaura con `git checkout` si hace falta).

**Objetivos medibles:**

| Medida | Antes | Objetivo |
|---|---|---|
| Puntuación de mutación | 45 % (Java) / 35 % (TS) | **≥ 85 %** |
| Problemas de pruebas en SonarQube (`S2699`) | 5 / 6 | **0** |
| Cobertura de líneas del dominio | 89 % / 95 % | No debe bajar |
| Pruebas redundantes o sin sentido | las que hayas encontrado | **0** |

**Reglas:**
1. Cada prueba comprueba **un comportamiento** y su nombre lo dice. Sin `test1`.
2. Usa **tablas** (pruebas parametrizadas) con valores límite: 9/10, 49/50, peso 1/1,01/5/5,01/30/30,01.
3. Las excepciones se comprueban con `assertThrows` / `toThrow`, nunca con `try/catch` vacío.
4. Los resultados esperados son **literales**, no copias de la fórmula de producción.
5. Para el servicio, comprueba el **estado resultante**, no solo las llamadas.
6. Borra lo que no aporte; justifica cada borrado.

**Entrega:** tabla antes/después con cobertura, mutación, problemas de SonarQube, número de pruebas y tiempo de ejecución,
y una nota de **qué prueba mató qué mutante**.

**Pista:** no empieces de cero. **Tus** pruebas de los módulos 02 y 03 (descuento, tarifa de envío, estados del pedido y servicio con dobles) ya sirven; adáptalas e intégralas. Con ellas la mutación sube a **94 % (Java) y 92 % (TS)**.

---

## Ejercicio 08-F (avanzado, 45 min). Mata a los supervivientes

Partiendo de tu suite del 08-E, abre el informe de mutación y lista los **mutantes que siguen vivos**.

1. Para cada uno decide: **(a)** falta una prueba, **(b)** es un mutante **equivalente** (el cambio no altera el comportamiento observable)
   o **(c)** es código de poco valor (mensajes de depuración). Justifícalo.
2. Escribe las pruebas de los casos tipo (a) hasta llegar al **100 %** o explica por qué no.

**Pregunta de fondo:** ¿qué enseña un mutante superviviente sobre cómo elegir los datos de prueba?

---

## Ejercicio 08-G (avanzado, 45 min). Triaje de hallazgos de producción

En SonarQube, el código de **producción** de la Tienda tiene estos hallazgos. Para **cada uno** decide y justifica:
*corregir*, *falso positivo*, *aceptar con justificación* o *aceptar solo en formación*.

| Regla | Dónde | Lo que dice SonarQube |
|---|---|---|
| `java:S9352` | `PedidoService` (constructor) | Hay varios *beans* que encajan: `pasarelaHttp`, `pasarelaSimulada` |
| `java:S4502` | `SeguridadConfig` | Comprueba que desactivar la protección CSRF es seguro |
| `java:S6437` ×2 | `SeguridadConfig` | Contraseña comprometida (fija en el código) |
| `javascript:S9383` ×2 | `app.js` | Promesa sin `await` ni `catch` (`recargar()`) |

**Pistas para decidir:**
- Para S9352: mira las anotaciones `@ConditionalOnProperty` de las dos clases. ¿Pueden existir a la vez?
- Para S4502: ¿la API usa sesiones o cookies? ¿Qué es lo que explota un ataque CSRF?
- Para S6437: ¿de dónde vienen esas contraseñas y para qué sirven en el curso? ¿Y en un proyecto real?
- Para S9383: ¿qué ve el usuario si la recarga falla?

**Tareas:**
1. Marca en SonarQube el **falso positivo** y el **aceptado**, con un comentario que explique el motivo.
2. **Corrige** los dos de JavaScript (añade `await` a `recargar()` en `crear` y `accion`), vuelve a analizar y comprueba que desaparecen
   (verificado: los 3 bugs bajan a 1).
3. Después de corregir: ¿hay que añadir una prueba? ¿De qué nivel? (Pista: módulo 07.)

---

## Ejercicio 08-H (extra, 20 min). Subir la cobertura sin comprobar nada

Demuestra el problema de fondo. En 10 minutos:

1. Añade a `PedidoServiceTest` pruebas **sin aserciones** que ejecuten **todas** las líneas que faltan de `PedidoService`.
2. Mide: ¿qué hace la **cobertura**? ¿Y los **problemas de SonarQube**? ¿Y la **puntuación de mutación**?
3. Redacta en tres líneas por qué "cobertura al 100 %" no debe ser un objetivo.

**Resultado esperado:** la cobertura sube, aparecen más problemas `S2699`, y la mutación **no mejora**.

---

## Ejercicio 08-I (extra, 45 min). Aplícalo a tu proyecto

1. Elige una clase con reglas de negocio de tu proyecto y mide su **cobertura** y su **puntuación de mutación** (Pitest o Stryker, según tu lenguaje).
2. ¿Qué diferencia hay? ¿Qué mutantes sobreviven y qué dicen de tus pruebas?
3. Ejecuta el análisis estático sobre **las pruebas** (activa `sonar.tests`). ¿Qué olores aparecen?
4. Propón una política de calidad para tu equipo con **tres** condiciones medibles y razona por qué ninguna es "X % de cobertura global".
