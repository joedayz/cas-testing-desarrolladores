# Módulo 03. Ejercicios

Reglas implicadas: RN-04, RN-05, RN-06 (`PedidoService`) y RN-08 (reloj).

**Java:** `java/ejercicios/src/test/java/es/curso/ejercicios/m03/`. Quita `@Disabled`.
`mvn -pl ejercicios test -Dtest=Ejercicio03A*`
**TypeScript:** `ts/ejercicios/m03/`. Cambia `describe.skip` por `describe`. `npm run test:ejercicios`

---

## Ejercicio 03-A (básico, 30 min). Aislar `PedidoService` con Mockito

Archivo: `Ejercicio03A_PagoConMockitoTest.java` / `ejercicio03A03B.mocks.test.ts`

1. **Pago aprobado.** El pedido queda `PAGADO` y el notificador se llama **una vez** con ese pedido.
2. **Pago rechazado (RN-04).** Se lanza `PagoRechazadoException`, el pedido sigue `CREADO`, no se guarda y no se notifica.

Preguntas:
- ¿Por qué se comprueba también lo que **no** ocurrió?
- Cambia a propósito el stub de la pasarela a `APROBADO` en la prueba de rechazo. ¿Qué falla y qué mensaje da?

---

## Ejercicio 03-B (intermedio, 45 min). Simular fallos

Archivo: `Ejercicio03B_EscenariosDeFalloTest.java` (misma pareja TS que 03-A)

| # | Escenario | Qué debe ocurrir |
|---|---|---|
| 1 | La pasarela lanza `PasarelaNoDisponibleException` | Error de disponibilidad; pedido sigue `CREADO`; no se notifica |
| 2 | El notificador lanza `RuntimeException` (RN-05) | El pago se mantiene: `PAGADO` |
| 3 | Luis intenta pagar el pedido de Ana (RN-06) | `AccesoDenegadoException`; **no** se llama a la pasarela |
| 4 | Pedido inexistente | `PedidoNoEncontradoException`; no se cobra |
| 5 | Importe cobrado | Con `ArgumentCaptor`: se cobra exactamente 44,00 |
| 6 | `crear(...)` | Captura el `Pedido` guardado: descuento 24,00, envío 0,00, total 216,00 |

Observa el comportamiento de los **strict stubs**: si preparas un stub y el código no lo usa, la prueba falla.
Anota qué te dice eso del camino que recorre el código.

---

## Ejercicio 03-C (intermedio, 45 min). Fakes en lugar de mocks

Archivo: `Ejercicio03C_FakesTest.java` / `ejercicio03C.fakes.test.ts`

Hay un repositorio en memoria ya hecho. Completa `PasarelaFalsa` y `NotificadorEspia` y escribe 5 pruebas de
**flujo**: ciclo completo, pago rechazado, fallo al notificar, visibilidad por usuario (RN-06) y envío sin pago.

**Compara** con los ejercicios 03-A y 03-B en una tabla:

| | Mocks | Fakes |
|---|---|---|
| Líneas de preparación | | |
| ¿Qué comprueba? (llamadas / resultados) | | |
| Si refactorizo `pagar()` para guardar antes de cobrar, ¿se rompe? | | |
| Esfuerzo de escribir los dobles | | |

Conclusión escrita: ¿cuándo eliges cada uno?

Nota: el repositorio falso no prueba que la persistencia JPA funcione. Esa parte se verá con base de datos real en el módulo 04.

---

## Ejercicio 03-D (avanzado, 60 min, autónomo). Detecta la sobre-simulación

Archivo: `Ejercicio03D_SobreSimulacionTest.java` / `ejercicio03D.sobreSimulacion.test.ts`

Hay dos implementaciones de "cobrar un pedido": `CobradorCorrecto` y `CobradorDefectuoso`. La segunda tiene **dos defectos de negocio**.

1. Ejecuta `malaPrueba` contra ambas. Pasa con las dos.
2. Explica por qué. Lista al menos **3 olores** (pista: la entidad simulada, la excepción tragada, solo llamadas verificadas).
3. Escribe `buenaPrueba`: con un `Pedido` **real**, comprueba el estado resultante en el rechazo (RN-04) y con un notificador que falla (RN-05).
   Debe pasar con `CobradorCorrecto` y **fallar** con `CobradorDefectuoso`.
4. Reflexiona: ¿cuántos dobles usa tu prueba? ¿Sobreviviría a un refactor del cobrador?

Criterio de revisión: la prueba falla por la **razón correcta** (el estado del pedido), no por un detalle de llamadas.

---

## Ejercicio 03-E (extra, 30 min). La dependencia oculta del reloj

Archivo: `Ejercicio03E_RelojTest.java` / `ejercicio03E.reloj.test.ts`

`PromocionNavidad` suma 5 puntos del 1 al 24 de diciembre (RN-08) pero usa `LocalDate.now()` / `new Date()`.

1. Ejecuta la prueba de observación varios días (o cambia la fecha del sistema): el resultado cambia.
2. **Java:** crea `PromocionNavidadTestable` con un `Clock` inyectado y prueba con `Clock.fixed(...)`.
3. **TypeScript:** prueba las dos formas: `vi.useFakeTimers()` y recibir la fecha como parámetro.
4. Fechas: 30-nov, 1-dic, 15-dic, 24-dic, 25-dic, 1-ene y una de verano.

Pregunta: ¿por qué no conviene simular el reloj con Mockito?

---

## Ejercicio 03-F (extra, 30 min). Revisa pruebas ajenas

Revisa este fragmento. Para cada problema indica el olor y cómo lo corregirías.

```java
@Test
void pagar() {
    Pedido pedido = mock(Pedido.class);
    when(pedido.getTotal()).thenReturn(BigDecimal.TEN);
    when(pedido.getCliente()).thenReturn("ana");
    when(pedido.getId()).thenReturn(1L);
    when(repo.findById(1L)).thenReturn(Optional.of(pedido));
    when(pasarela.cobrar(any(), any())).thenReturn(ResultadoPago.APROBADO);

    servicio.pagar(new Actor("ana", false), 1L);

    verify(repo).findById(1L);
    verify(pasarela).cobrar(1L, BigDecimal.TEN);
    verify(pedido).pagar();
    verify(repo).save(pedido);
    verifyNoMoreInteractions(repo, pasarela, notificador);
}
```

---

## Ejercicio 03-G (extra, 45 min). Aplícalo a tu código

Elige una clase de tu proyecto con al menos dos dependencias.
1. Clasifica cada dependencia: ¿es frontera externa (simular) o interna (usar real)?
2. Escribe la prueba del camino de éxito y de dos fallos de dependencias.
3. Introduce un defecto en la regla de negocio. ¿Falla alguna prueba? Si no, la prueba está sobre-simulada.
4. Si la clase crea sus dependencias con `new`, refactorízala para inyectarlas y explica el cambio.
