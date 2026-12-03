# Módulo 02. Pruebas unitarias

Duración: 2,5 h (aprox. 50 min de teoría y 1 h 40 min de práctica), repartidas entre el 3 y el 4 de diciembre.

## Objetivos

Al terminar el módulo el alumno sabe:
- Diseñar pruebas a partir del comportamiento esperado y las reglas de negocio, no de la implementación.
- Elegir casos, datos y aserciones que detectan defectos reales.
- Escribir pruebas parametrizadas legibles y evitar dependencias ocultas.
- Usar pruebas para reproducir un error, corregirlo y refactorizar con seguridad.

## 1. Qué es una prueba unitaria buena

Una prueba unitaria verifica una unidad pequeña de comportamiento (una función, una clase) de forma
aislada. Una buena prueba cumple (acrónimo **FIRST**):

| Propiedad | Significado |
|---|---|
| **F**ast (rápida) | Milisegundos. Se ejecuta en cada cambio |
| **I**solated (aislada) | No depende de otras pruebas, del orden, de la red ni de la hora |
| **R**epeatable | Mismo resultado en cualquier máquina y en cualquier momento |
| **S**elf-validating | Dice pasa o falla sin que nadie interprete la salida |
| **T**imely | Se escribe junto al código, no meses después |

### Probar comportamiento, no implementación

Mal: comprobar que se llamó a un método privado o que se usó un bucle concreto.
Bien: dadas estas entradas, se obtiene esta salida o este efecto observable.

Una prueba que se rompe al refactorizar sin cambiar el comportamiento es una prueba frágil: acopla el
test a la implementación.

## 2. Estructura: Arrange, Act, Assert

```java
@Test
void clientePremiumConDoceUnidadesRecibeDiezPorCiento() {
    // Arrange: preparar
    TipoCliente tipo = TipoCliente.PREMIUM;
    // Act: ejecutar una sola acción
    int pct = CalculadoraDescuento.porcentaje(tipo, 12);
    // Assert: comprobar el resultado
    assertEquals(10, pct);
}
```

Reglas:
- Una acción por prueba. Si necesitas dos `Act`, son dos pruebas.
- El **nombre** describe el comportamiento: `rechazaUnidadesNoPositivas`, no `test1`.
- Una prueba que falla debe explicar sola qué comportamiento se rompió.

## 3. Selección de casos, datos y aserciones

### Casos
Parte de las técnicas del módulo 01: particiones de equivalencia, valores límite, tabla de decisión y
transiciones de estado. Incluye siempre:
- Un caso normal.
- Cada borde y sus vecinos.
- Entradas inválidas (nulos, negativos, vacíos, fuera de rango).
- El comportamiento ante errores (excepción, valor por defecto).

### Datos
- Usa **valores concretos y legibles**. `12` unidades se entiende; `random()` no se puede reproducir.
- Cada dato debe tener un motivo. Si no puedes explicar por qué eliges un valor, quítalo.
- Evita valores "mágicos" repetidos: nombra constantes o usa un constructor de datos de prueba.

### Aserciones
- Compara el **valor completo** que importa, no solo que no sea nulo.
- Una aserción débil (`assertNotNull`, `assertTrue(x > 0)`) deja pasar defectos.
- Importes: con `BigDecimal` en Java, `equals` compara también la escala (`4.0` ≠ `4.00`); `compareTo`
  compara el valor. Decide cuál necesitas y sé coherente. En TypeScript trabaja con enteros (céntimos).
- Excepciones: comprueba el **tipo y, si es parte del contrato, el mensaje**.
- Comprueba también lo que **no** debe cambiar: tras un error, el estado se mantiene.

## 4. Pruebas parametrizadas

Cuando la lógica es la misma y solo cambian los datos, una tabla es más clara que 20 métodos:

```java
@ParameterizedTest(name = "{0} con {1} unidades -> {2}%")
@CsvSource({ "ESTANDAR, 9, 0", "ESTANDAR, 10, 5", "PREMIUM, 50, 15" })
void porcentaje(TipoCliente tipo, int unidades, int esperado) { ... }
```

```ts
it.each([['ESTANDAR', 9, 0], ['ESTANDAR', 10, 5]])('%s con %i -> %i%%', (tipo, u, esperado) => { ... });
```

| Fuente (JUnit 5) | Úsala cuando |
|---|---|
| `@ValueSource` | Un solo parámetro simple |
| `@CsvSource` | Tabla corta de valores primitivos y enums |
| `@EnumSource` | Probar todos los valores de un enum |
| `@MethodSource` | Objetos complejos o datos generados por código |

Consejos: pon `name` con los datos para que el informe se lea; no metas lógica `if` dentro de la
prueba (si la necesitas, son pruebas distintas); no uses el código de producción para calcular el resultado esperado.

## 5. Prevención de dependencias ocultas

Una prueba unitaria no debe depender de: reloj del sistema, números aleatorios, variables de entorno,
archivos, red, base de datos, orden de ejecución ni estado estático compartido.

Cómo se evita:
- Pasa la dependencia como parámetro (un `Clock`, un generador, un repositorio).
- No uses estado global mutable entre pruebas.
- Crea los objetos de cada prueba en la propia prueba (o en `@BeforeEach`), no los compartas.

Señal de alarma: una prueba que pasa sola pero falla en la suite, o a ciertas horas, depende de algo oculto.

## 6. Pruebas para reproducir errores, modificar y refactorizar

### Flujo para corregir un defecto
1. **Reproduce**: escribe una prueba basada en la especificación que falle por el defecto. Si no falla, no lo has entendido.
2. **Corrige** con el cambio mínimo.
3. La prueba pasa. Ejecuta toda la suite.
4. La prueba queda en el repositorio como protección contra regresión.

### Pruebas de caracterización (código heredado)
Cuando el código no tiene pruebas, no se refactoriza a ciegas:
1. Escribe pruebas que **fijan lo que el código hace hoy**, aunque no sepas si es correcto.
2. Con esa red de seguridad, refactoriza en pasos pequeños (la suite siempre verde).
3. Después corrige los defectos conocidos, uno a uno, con su prueba.

### Refactor seguro
Nunca mezcles refactor y cambio de comportamiento en el mismo paso. Primero refactor (las pruebas
no cambian), luego el cambio funcional (cambia una prueba o se añade otra).

## 7. Cuántas pruebas y cuándo parar

El objetivo no es el número de pruebas ni solo el porcentaje de cobertura (se tratará en el módulo 08). El
objetivo es que **un cambio de comportamiento rompa alguna prueba**. Una forma de comprobarlo es la
**mutación**: se introduce un defecto pequeño y se verifica que alguna prueba falla (ejercicio 02-E).

## Errores frecuentes

- Pruebas sin aserciones, o con aserciones que nunca fallan.
- Copiar el algoritmo de producción dentro de la prueba para calcular el esperado.
- Un único test con 15 aserciones: cuando falla no se sabe qué regla se rompió.
- Probar getters y setters sin lógica.
- Pruebas ordenadas: la 2 solo pasa si antes se ejecutó la 1.
- Capturar excepciones con `try/catch` y olvidar el `fail()`.

## Preguntas de repaso

1. ¿Por qué `assertNotNull(resultado)` es una aserción débil?
2. ¿Qué diferencia hay entre `equals` y `compareTo` en `BigDecimal`? ¿Cuál usarías para un importe?
3. ¿Por qué se escribe primero la prueba que reproduce el defecto?
4. ¿Qué es una prueba de caracterización y cuándo se usa?
5. Tu prueba pasa en tu máquina y falla en la integración continua. Nombra tres causas posibles.
