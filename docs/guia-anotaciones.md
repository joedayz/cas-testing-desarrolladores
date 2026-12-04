# Guía rápida de anotaciones y piezas de las herramientas de pruebas

Para quien no conoce (o no recuerda) una anotación. Cada fila dice **qué hace** y **dónde la verás en el curso**.
Una **anotación** (`@Algo`) es una marca sobre una clase o un método. Por sí sola no ejecuta nada: le indica a una herramienta
(JUnit, Mockito, Spring...) qué hacer con ese código.

## 1. JUnit 5 (módulo 02 en adelante)

| Anotación | Qué hace | Detalle |
|---|---|---|
| `@Test` | Marca un método como prueba | Sin ella, el método no se ejecuta |
| `@DisplayName("...")` | Nombre legible en el informe | Admite espacios y tildes |
| `@BeforeEach` | Se ejecuta antes de **cada** prueba | Deja el estado conocido y crea objetos nuevos |
| `@AfterEach` | Se ejecuta después de **cada** prueba | Cierra recursos; corre aunque la prueba falle |
| `@BeforeAll` / `@AfterAll` | Una vez para toda la clase | El método debe ser `static` |
| `@ParameterizedTest` | Repite la prueba con varios datos | **Sustituye** a `@Test`: no se ponen las dos |
| `@CsvSource({...})` | Datos en filas de texto separadas por comas | Cada fila es una ejecución. JUnit convierte las columnas al tipo del parámetro |
| `@ValueSource(...)` | Una lista de valores simples (un parámetro) | `@ValueSource(ints = {0, -1})` |
| `@EnumSource(X.class)` | Todos los valores de un `enum` | Para recorrer todos los estados o tipos |
| `@MethodSource("nombre")` | Datos que genera un método | Para objetos complejos |
| `@Disabled("motivo")` | Salta la prueba o la clase | En los ejercicios: quítala cuando empieces |
| `@Tag("nombre")` | Etiqueta para incluir o excluir grupos | `contenedores`, `ui`, `defecto-conocido`; se excluyen con `-Dexcluded.groups=...` |
| `@Nested` | Agrupa pruebas en una clase interna | Separar situaciones |
| `@TestMethodOrder` + `@Order(n)` | Fijan el orden de ejecución | Casi nunca. Las pruebas deben ser independientes |
| `@ExtendWith(X.class)` | Añade una **extensión** (un complemento) a JUnit | `MockitoExtension` activa Mockito |
| `@RegisterExtension` | Registra una extensión creada en un campo | `WireMockExtension`, `CapturaAlFallar` |

**Ciclo de vida:** `@BeforeAll` (una vez) → por cada prueba: `@BeforeEach` → `@Test` → `@AfterEach` → `@AfterAll` (una vez).
JUnit crea una instancia **nueva** de la clase por cada prueba: los campos no se comparten entre pruebas.

**Aserciones** (`org.junit.jupiter.api.Assertions`):

| Aserción | Comprueba |
|---|---|
| `assertEquals(esperado, real)` | Igualdad. **Primero el esperado** |
| `assertTrue(c)` / `assertFalse(c)` | Condición verdadera / falsa |
| `assertNull(x)` / `assertNotNull(x)` | Nulo / no nulo |
| `assertThrows(Tipo.class, () -> codigo)` | Que se lance esa excepción. Devuelve la excepción |
| `assertAll(...)` | Varias comprobaciones, todas se ejecutan aunque falle una |

## 2. Mockito (módulo 03)

| Pieza | Qué hace |
|---|---|
| `@ExtendWith(MockitoExtension.class)` | Activa Mockito en JUnit: crea los mocks, los limpia y avisa de stubs sin usar |
| `@Mock` | Crea un doble falso. Devuelve `null`, `0`, `false` o vacío salvo que le digas otra cosa |
| `@InjectMocks` | Crea el objeto a probar e inyecta los `@Mock`. Opcional; en el curso se construye a mano |
| `@Spy` | Envuelve un objeto real y permite cambiar o registrar llamadas sueltas |
| `@Captor` / `ArgumentCaptor` | Captura el argumento con que se llamó al doble |
| `when(x.m()).thenReturn(v)` | «Cuando se llame a `x.m()`, devuelve `v`» (stub) |
| `when(x.m()).thenThrow(e)` | «Cuando se llame, lanza `e`» |
| `doThrow(e).when(x).m()` | Lo mismo para métodos `void` |
| `verify(x).m(a)` | Comprueba que se llamó una vez a `m(a)` |
| `times(n)` / `never()` | Cuántas veces: exactamente `n` / ninguna |
| `any()` / `eq(v)` | Matchers: cualquier valor / este valor exacto. Si uno usa matcher, todos los argumentos de la llamada deben usarlos |
| `verifyNoInteractions(x)` | No se tocó el doble |

## 3. Spring Boot Test, Testcontainers y WireMock (módulos 04 y 05)

| Anotación | Qué hace |
|---|---|
| `@SpringBootTest` | Arranca toda la aplicación. Con `webEnvironment = RANDOM_PORT`, también un servidor en un puerto libre |
| `@LocalServerPort` | Inyecta el puerto elegido |
| `@Autowired` | Spring entrega el objeto que necesita el campo |
| `@DataJpaTest` | Arranca solo la capa de persistencia con H2 y revierte cada prueba |
| `@Transactional` | La prueba corre en una transacción que se deshace al final |
| `@AutoConfigureTestDatabase(replace = NONE)` | No sustituyas la base por H2: usa la configurada |
| `@ContextConfiguration(classes = ...)` | Qué clase configura la aplicación |
| `@Testcontainers` + `@Container` | JUnit arranca y destruye el contenedor |
| `@ServiceConnection` | Spring Boot conecta la aplicación al contenedor sin escribir URL |
| `@DynamicPropertySource` | Método `static` que fija propiedades al arrancar (por ejemplo, un puerto aleatorio) |

## 4. REST Assured (módulo 05)

`given()` (cómo es la petición) → `.when()` (la acción: `get`, `post`...) → `.then()` (lo que debe cumplirse: `statusCode`, `header`, `body`).
`.extract().jsonPath().getLong("id")` saca un valor de la respuesta. `.log().ifValidationFails()` imprime petición y respuesta solo si falla.

## 5. Selenium (módulo 07)

| Pieza | Qué hace |
|---|---|
| `@BeforeEach` / `@AfterEach` | Abren y cierran el navegador por prueba |
| `@Tag("ui")` | Marca las pruebas de navegador |
| `@RegisterExtension CapturaAlFallar` | Captura de pantalla cuando la prueba falla |
| `WebDriver`, `By`, `WebDriverWait` | El navegador, el localizador de elementos y la espera por condición |

## 6. Cucumber (módulo 07, ejercicio 07-I)

| Pieza | Qué hace |
|---|---|
| `.feature` | Escenarios en lenguaje natural (`# language: es`): `Característica`, `Escenario`, `Dado`, `Cuando`, `Entonces`, `Y` |
| `Esquema del escenario` + `Ejemplos` | El mismo escenario con una tabla de datos |
| `@Dado` / `@Cuando` / `@Entonces` | Conectan una frase del `.feature` con un método Java |
| `{string}`, `{int}`, `{word}` | Parámetros que Cucumber extrae de la frase |
| `@ParameterType` | Define un parámetro propio (en el curso, `{importe}` con coma decimal) |
| `@CucumberContextConfiguration` | Dónde arranca Cucumber el contexto de Spring |
| `@Suite` + `@IncludeEngines("cucumber")` + `@SelectClasspathResource` | Puerta de entrada que lanza los `.feature` desde JUnit |

## 7. Equivalencias en Vitest (pista TypeScript)

En TypeScript no hay anotaciones: se importan funciones de `vitest`.

| JUnit / Mockito | Vitest |
|---|---|
| `@Test` + `@DisplayName` | `it('texto', () => {})` |
| clase de prueba o `@Nested` | `describe('texto', () => {})` |
| `@BeforeEach` / `@AfterEach` | `beforeEach` / `afterEach` |
| `@BeforeAll` / `@AfterAll` | `beforeAll` / `afterAll` |
| `@ParameterizedTest` | `it.each([...])` |
| `@Disabled` | `it.skip` / `describe.skip` |
| `assertEquals(e, r)` | `expect(r).toBe(e)` / `toEqual` |
| `assertThrows` | `expect(() => ...).toThrow()` |
| `@Mock` + `when().thenReturn()` | `vi.fn().mockResolvedValue(v)` |
| `verify(x).m(a)` | `expect(fn).toHaveBeenCalledWith(a)` |
