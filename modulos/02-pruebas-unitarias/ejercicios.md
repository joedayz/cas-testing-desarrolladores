# Módulo 02. Ejercicios

Reglas de negocio implicadas: RN-01 (descuento), RN-02 (envío), RN-03 (estados) y RN-07 (puntos).

## Cómo trabajar

**Java** (carpeta `java/`):
- Esqueletos en `ejercicios/src/test/java/es/curso/ejercicios/m02/`.
- Quita `@Disabled` de la clase y completa los `TODO`.
- Ejecuta un ejercicio: `mvn -pl ejercicios test -Dtest=Ejercicio02A*`
- Si ejecutas desde cero la primera vez: `mvn -q install -DskipTests` en la carpeta `java/`.

**TypeScript** (carpeta `ts/`):
- Esqueletos en `ejercicios/m02/`. Cambia `describe.skip` por `describe`.
- `npm install` y luego `npm run test:ejercicios`.

---

## Ejercicio 02-A (básico, 30 min). Descuento por volumen (RN-01)

**Archivo:** `Ejercicio02A_DescuentoTest.java` / `ejercicio02A.descuento.test.ts`

1. Lee la regla en `CalculadoraDescuento` (o `descuento.ts`).
2. Completa la tabla parametrizada con **todos los valores límite** para ESTÁNDAR y PREMIUM (mínimo 14 filas).
3. Añade las pruebas de unidades no válidas (0, -1) y tipo nulo.
4. Comprueba el redondeo del importe: busca un subtotal cuyo descuento tenga más de 2 decimales.

**Autoevaluación:**
- ¿Tus pruebas distinguen `>= 10` de `> 10`?
- ¿Cada fila de la tabla tiene un motivo que sabes explicar?

---

## Ejercicio 02-B (intermedio, 40 min). Tarifa de envío con tabla de decisión (RN-02)

**Archivo:** `Ejercicio02B_TarifaEnvioTest.java` / `ejercicio02B.tarifaEnvio.test.ts`

1. Construye la tabla de decisión (peso x zona x express x gratis) antes de escribir código.
2. Convierte la tabla en una prueba parametrizada con al menos 15 combinaciones.
3. En Java: pasa un valor esperado `4.0` en vez de `4.00` y observa qué pasa con `assertEquals`. Decide y justifica:
   `equals` o `compareTo`.
4. Prueba los límites de peso (0, 30, 30.01) y la zona nula.
5. Pregunta: ¿qué combinaciones de la tabla estarías tentado de omitir y cuál sería el riesgo?

**Pista:** el envío gratis exige tres condiciones a la vez. Para probarlo bien necesitas casos donde falla **cada** condición por separado.

---

## Ejercicio 02-C (intermedio, 40 min). Estados del pedido (RN-03)

**Archivo:** `Ejercicio02C_PedidoEstadosTest.java` / `ejercicio02C.pedidoEstados.test.ts`

1. Dibuja la matriz 5 estados x 4 acciones.
2. Escribe un auxiliar `enEstado(...)` para construir un pedido en cada estado.
3. Prueba las 5 transiciones válidas.
4. Prueba las 15 inválidas: lanzan la excepción esperada **y** el estado no cambia.
5. Comprueba por programa que las dos listas suman 20 combinaciones, para que el compañero que añada un estado nuevo se entere.

**Pregunta de reflexión:** si mañana se añade el estado `DEVUELTO`, ¿cuántas pruebas se rompen y cuántas hay que añadir? ¿Qué diseño de prueba lo hace más fácil?

---

## Ejercicio 02-D (avanzado, 60 min, trabajo autónomo). Rescatar código heredado (RN-07)

**Archivo:** `Ejercicio02D_PuntosFidelidadTest.java` / `ejercicio02D.puntosFidelidad.test.ts`
**Código heredado:** `es.curso.didactico.legado.PuntosFidelidadLegado` / `src/didactico/puntosFidelidadLegado.ts`

Contexto: llega la incidencia **INC-212** ("con exactamente 500 EUR no se aplica el bonus"). El código no tiene
pruebas y nadie se atreve a tocarlo.

1. **Caracterización.** Sin leer la especificación, escribe pruebas que fijen lo que el código hace hoy.
   Usa valores límite (0, 9.99, 10, 499.99, 500, 500.01, tope de 1000 puntos). Si una prueba falla,
   corrige la expectativa, no el código.
2. **Reproducción.** Lee la regla RN-07 en el Javadoc. Escribe una prueba que falle por el defecto.
3. **Corrección.** Cambio mínimo en el código. La prueba del paso 2 pasa.
4. **Refactor.** Simplifica (guard clauses, constantes con nombre, `Math.min`). Las pruebas del paso 1 siguen en verde.
5. **Entrega.** Tabla con: caso, valor antes, valor después, prueba que lo cubre.

**Preguntas:**
- ¿Qué otro defecto latente hay en el código original? (Pista: ¿qué pasa si `tipo` llega como "premium" en minúsculas o con espacios? ¿Lo dice la especificación?)
- ¿Por qué se hace el refactor después de la caracterización y no antes?

---

## Ejercicio 02-E (extra, 30 min). Mata a los mutantes

**Archivo:** `Ejercicio02E_MataMutantesTest.java` / `ejercicio02E.mataMutantes.test.ts`

La clase `DescuentosDefectuosos` (o `descuentosDefectuosos.ts`) contiene 5 variantes de la regla RN-01, cada una
con **un error realista**. Completa `verificar(...)` con las aserciones mínimas para que:

- pase con la implementación original, y
- falle con cada una de las 5 variantes.

Reto: logralo con **8 aserciones o menos**.

El comprobador automático indica qué mutante sobrevive. Una bateria de 100 aserciones que no detecta un
mutante es peor que una de 8 que los detecta todos.

---

## Ejercicio 02-F (extra, 30 min). Detecta las malas pruebas

Revisa estas pruebas y escribe, para cada una, qué defecto no detectaría y cómo la corregirías.

```java
@Test void test1() {
    assertNotNull(CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 10));
}

@Test void test2() {
    int unidades = 50;
    int esperado = unidades >= 50 ? 10 : 5;      // copia la logica de produccion
    assertEquals(esperado, CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, unidades));
}

@Test void test3() {
    try {
        CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 0);
    } catch (IllegalArgumentException e) {
        // ok
    }
}

@Test void test4() {
    assertEquals(0, CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 1));
    assertEquals(5, CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 10));
    assertEquals(10, CalculadoraDescuento.porcentaje(TipoCliente.ESTANDAR, 50));
    assertEquals(5, CalculadoraDescuento.porcentaje(TipoCliente.PREMIUM, 1));
    assertEquals(15, CalculadoraDescuento.porcentaje(TipoCliente.PREMIUM, 50));
}
```

---

## Ejercicio 02-G (extra, 45 min). Aplícalo a tu código

Elige una clase de tu proyecto con reglas de negocio. Sin cambiarla:

1. Escribe su lista de comportamientos esperados en lenguaje de negocio.
2. Diseña 10 casos con una técnica del módulo 01.
3. Escribe las pruebas parametrizadas.
4. Introduce a mano un defecto pequeño (cambia un `>=` por `>`). ¿Falla alguna prueba? Si no, mejora tus pruebas.
