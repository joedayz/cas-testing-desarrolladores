# Módulo 03. Mocking y dependencias

Duración: 2 h (aprox. 45 min de teoría y 1 h 15 min de práctica). 4 de diciembre.

## Objetivos

Al terminar el módulo el alumno sabe:
- Distinguir dummy, stub, spy, mock y fake, y elegir el adecuado.
- Aislar una clase de sus dependencias con Mockito (Java) o `vi.fn()` (TypeScript).
- Decidir cuándo simular una dependencia y cuándo probar la integración real.
- Diseñar código fácil de probar y detectar pruebas con exceso de simulaciones.

## 1. Por qué aislar dependencias

Una prueba unitaria de `PedidoService.pagar(...)` no debería necesitar una base de datos real, una
pasarela de pagos ni un servidor de correo. Simular esas dependencias permite:
- Rapidez: sin red ni disco.
- Determinismo: el resultado no depende de que el servicio externo esté disponible.
- **Provocar situaciones difíciles**: pasarela caída, timeout, correo que falla, respuesta rechazada.
  Esta es la razón más valiosa. Es casi imposible provocar un timeout de la pasarela con la real.

## 2. Tipos de dobles de prueba

| Tipo | Qué hace | Ejemplo en la Tienda |
|---|---|---|
| **Dummy** | Se pasa pero nunca se usa; rellena un parámetro | Un `Notificador` que no se llama en esa prueba |
| **Stub** | Devuelve respuestas fijas preparadas | La pasarela siempre responde `APROBADO` |
| **Spy** | Registra cómo se usó (y puede delegar en el real) | `NotificadorEspia` que guarda los pedidos notificados |
| **Mock** | Stub + verificación de interacciones esperadas | `verify(notificador).pedidoPagado(pedido)` |
| **Fake** | Implementación simple pero **funcional** | Repositorio en memoria con un `Map` |

Clave: un stub aporta **entradas** a lo que se prueba; un mock verifica **salidas** (llamadas que debe hacer).
En la práctica Mockito crea objetos que hacen ambas cosas, pero conviene saber en qué papel los usas.

## 3. Mockito: lo imprescindible

```java
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
    @Mock PedidoRepository repositorio;
    @Mock PasarelaPago pasarela;
    @Mock Notificador notificador;

    @Test
    void pagoAprobado() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido));          // stub
        when(pasarela.cobrar(1L, new BigDecimal("44.00"))).thenReturn(APROBADO);

        servicio.pagar(ana, 1L);                                                  // act

        verify(notificador).pedidoPagado(pedido);                                 // verificación
    }
}
```

| Necesito... | Java (Mockito) | TypeScript (Vitest) |
|---|---|---|
| Respuesta fija | `when(x.m()).thenReturn(v)` | `fn.mockResolvedValue(v)` |
| Lanzar excepción | `when(x.m()).thenThrow(e)` | `fn.mockRejectedValue(e)` |
| Método `void` que falla | `doThrow(e).when(x).m()` | `fn.mockRejectedValue(e)` |
| Comprobar que se llamó | `verify(x).m(a)` | `expect(fn).toHaveBeenCalledWith(a)` |
| Comprobar que NO se llamó | `verify(x, never()).m(any())` / `verifyNoInteractions(x)` | `expect(fn).not.toHaveBeenCalled()` |
| Capturar lo que se pasó | `ArgumentCaptor` | `fn.mock.calls[0][0]` |
| Devolver lo recibido | `returnsFirstArg()` | `vi.fn(async p => p)` |

**Strict stubs.** Con `MockitoExtension`, un stub que no se usa hace fallar la prueba. Avisa de preparación
innecesaria o de que el código no recorre el camino que crees.

**Matchers.** Si usas un matcher (`any()`, `eq()`) en un argumento, todos los argumentos de esa llamada
deben usar matchers: `cobrar(eq(1L), any())`.

### 3.1 Qué es cada pieza de Mockito

Si es tu primera vez con Mockito, estas son las piezas que aparecen en el ejemplo y en los ejercicios.

| Pieza | Qué hace | Ejemplo |
|---|---|---|
| `@ExtendWith(MockitoExtension.class)` | Una **extensión** es un complemento de JUnit. Esta activa Mockito: crea los mocks antes de cada prueba, los limpia después y avisa de los stubs sin usar | Va sobre la clase de prueba |
| `@Mock` | Crea un **doble falso** de una interfaz o clase. Por defecto no hace nada: devuelve `null`, `0`, `false` o una lista vacía | `@Mock PasarelaPago pasarela;` |
| `@InjectMocks` | Crea el objeto que se prueba y le pasa los `@Mock` por el constructor. Es opcional. **En el curso lo construimos a mano** (`new PedidoService(...)`) para que se vea qué recibe | `@InjectMocks PedidoService servicio;` |
| `@Spy` | Envuelve un objeto **real**: ejecuta su código, pero deja registrar y cambiar llamadas sueltas. No se usa en los ejercicios | `@Spy List<String> lista = new ArrayList<>();` |
| `@Captor` / `ArgumentCaptor` | Guarda el argumento con que se llamó al doble para poder examinarlo después | `captor.getValue()` |
| `when(x.m()).thenReturn(v)` | Se lee: «**cuando** se llame a `x.m()`, **devuelve** `v`». Es el *stub* | `when(pasarela.cobrar(1L, importe)).thenReturn(APROBADO)` |
| `when(x.m()).thenThrow(e)` | «Cuando se llame, **lanza** esta excepción». Sirve para provocar fallos | `thenThrow(new PasarelaNoDisponibleException())` |
| `doThrow(e).when(x).m()` | Lo mismo para métodos `void`, que no devuelven nada que poner dentro de `when` | `doThrow(...).when(notificador).pedidoPagado(p)` |
| `verify(x).m(a)` | Comprueba que se llamó a `m(a)` **una vez** | `verify(notificador).pedidoPagado(pedido)` |
| `verify(x, times(2))` / `never()` | Comprueba cuántas veces: exactamente dos / ninguna | `verify(notificador, never()).pedidoPagado(any())` |
| `any()` / `eq(v)` | **Matchers**: «cualquier valor» o «exactamente este valor» en un argumento | `cobrar(eq(1L), any())` |
| `verifyNoInteractions(x)` | Comprueba que no se tocó el doble en absoluto | Tras un error de validación, la pasarela no se llama |

En TypeScript no hay anotaciones: `vi.fn()` crea una función falsa y se la pasas al objeto que pruebas
(`import { vi } from 'vitest'`). La tabla del apartado 3 muestra las equivalencias.

**Lo que ocurre en una prueba, paso a paso:**
1. `@ExtendWith` + `@Mock`: Mockito crea `pasarela`, `repositorio` y `notificador` falsos.
2. `when(...).thenReturn(...)`: **preparas** lo que responderán (stub).
3. Llamas al método que pruebas (`servicio.pagar(...)`).
4. `verify(...)`: **compruebas** lo que tu código hizo con ellos (mock) y, sobre todo, `assertEquals` del resultado.

## 4. Fakes: la alternativa a los mocks

Un fake implementa de verdad el comportamiento, de forma simple:

```java
class PasarelaFalsa implements PasarelaPago {
    ResultadoPago respuesta = APROBADO;
    final List<BigDecimal> cobros = new ArrayList<>();
    public ResultadoPago cobrar(Long id, BigDecimal importe) { cobros.add(importe); return respuesta; }
}
```

Ventajas: las pruebas describen **flujos** ("crear, pagar, enviar") y no secuencias de llamadas, así que
**sobreviven a refactors** del código interno. Inconveniente: hay que escribirlos y mantenerlos.

| Prefiere... | Cuando |
|---|---|
| **Mock / stub** | Necesitas provocar un fallo concreto o verificar que ocurrió un efecto externo único (se envió un correo) |
| **Fake** | Hay estado y varios pasos (repositorio, caché, cola); varias pruebas reutilizan el doble |
| **Dependencia real** | El valor está justo en la integración (SQL, serialización, protocolo): módulo 04 |

## 5. Cuándo simular y cuándo probar la integración real

**Simula** lo que es externo, lento, no determinista o difícil de provocar: red, correo, pasarelas, reloj, aleatorios.

**No simules**:
- Lo que no controlas el contrato de verdad. Un mock de `PedidoRepository` que devuelve lo que tú dijiste
  no demuestra que la consulta SQL funcione. Eso se prueba con una base de datos real (módulo 04).
- Objetos de valor y entidades simples: crea un `Pedido` real. Mockearlo oculta defectos (ejercicio 03-D).
- Lo que estás probando.
- Lógica propia que ya tiene pruebas unitarias: usa la real.

Regla práctica: **simula las fronteras del sistema, no el interior.**

## 6. Diseño comprobable

El código difícil de probar casi siempre tiene el mismo origen: crea sus propias dependencias.

| Olor en el código | Efecto en las pruebas | Corrección |
|---|---|---|
| `new PasarelaHttp()` dentro del método | No se puede simular | Recibirla por constructor (inyección) |
| `LocalDate.now()` o `new Date()` en la lógica | La prueba depende del día | Inyectar un `Clock` / recibir la fecha |
| Llamadas estáticas a servicios (`Util.enviarCorreo`) | No se pueden sustituir | Convertirlo en una interfaz inyectada |
| Un método que hace cálculo + I/O + formato | Hay que simular todo para probar el cálculo | Separar la lógica pura de las dependencias |
| Constructor con 8 dependencias | Muchos mocks por prueba | La clase hace demasiado: dividirla |

Ya se aplica en la Tienda: `PedidoService` recibe sus tres dependencias por constructor y define interfaces
(`PasarelaPago`, `Notificador`) para las fronteras.

## 7. Detectar simulaciones excesivas

Una prueba está sobre-simulada si:
1. **Hay más líneas de preparación de mocks que de comprobaciones.**
2. **Simula objetos que podrías crear reales** (entidades, objetos de valor, DTOs).
3. **Solo verifica llamadas** y nunca el resultado (estado devuelto o efecto observable).
4. **Repite la implementación**: si cambias el orden de dos llamadas internas, la prueba se rompe sin que cambie el comportamiento.
5. **Pasa aunque rompas la regla de negocio**. Es la señal definitiva: pruébalo introduciendo un defecto.
6. **Mockea el mock**: un mock que devuelve otro mock suele indicar una cadena `a.getB().getC()` con diseño mejorable.
7. **Usa `verifyNoMoreInteractions` por defecto**, acoplando la prueba a todos los detalles internos.

Cómo arreglarlo: prefiere comprobar **el resultado** (estado, valor devuelto) y verificar interacciones
solo cuando la interacción **es** el resultado (se envió el correo, se cobró el importe correcto).

## Errores frecuentes

- Mockear el repositorio y creer que se ha probado la persistencia.
- No simular el fallo y probar solo el camino feliz.
- Stubs sin usar que ocultan que la prueba no recorre el camino esperado.
- Compartir mocks entre pruebas con estado residual (usa `@BeforeEach` o `MockitoExtension`).
- Simular `static` y `final` con herramientas avanzadas cuando bastaba una interfaz.

## Preguntas de repaso

1. ¿Qué diferencia hay entre un stub y un mock?
2. ¿Por qué un fake de pasarela da pruebas más resistentes al refactor que un mock?
3. Tienes que probar una consulta SQL con un `JOIN`. ¿La pruebas con un mock del repositorio? ¿Por qué?
4. ¿Qué haces si una prueba pasa aunque introduzcas un defecto en la regla que dice probar?
5. Una clase usa `LocalDate.now()`. Nombra dos formas de hacerla comprobable.
