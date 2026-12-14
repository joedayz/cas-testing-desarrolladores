# Módulo 04. Pruebas de integración

Duración: 2,5 h (aprox. 45 min de teoría y 1 h 45 min de práctica), repartidas entre el 4 y el 9 de diciembre.

## Objetivos

Al terminar el módulo el alumno sabe:
- Seleccionar los puntos de integración que merece la pena probar.
- Probar contra bases de datos, servicios externos y componentes reales o simulados a nivel de protocolo.
- Preparar y limpiar datos para que cada prueba sea repetible.
- Cubrir errores e indisponibilidad de dependencias.
- Distinguir un defecto de la aplicación de un problema del entorno.

## 1. Qué es una prueba de integración

Comprueba que **dos o más piezas reales funcionan juntas**: tu código con la base de datos, con un servicio
HTTP, con una cola, con el sistema de ficheros. Una prueba unitaria con mocks dice "mi lógica es correcta si la
dependencia responde lo que supongo". La de integración dice "la dependencia responde, de verdad, lo que supongo".

| | Unitaria con mocks | Integración |
|---|---|---|
| Detecta | Errores de lógica | Errores de conexión: SQL, mapeo, serialización, protocolo, configuración |
| Velocidad | Milisegundos | Segundos |
| Fallos por entorno | Casi nunca | Posibles |
| Cantidad recomendada | Muchas | Pocas y bien elegidas |

Ejemplo en la Tienda: el mock de `PedidoRepository` nunca detectaría que `findByEstado` está mal mapeado o que un
importe pierde decimales al guardarse. Solo una base de datos real lo ve.

## 2. Selección de puntos de integración

No se prueba cada combinación. Se eligen las **fronteras** donde algo puede romperse y el coste de que ocurra es alto.

Preguntas para decidir si un punto merece una prueba de integración:
1. ¿Hay código nuestro que traduce entre dos mundos (objeto y SQL, objeto y JSON, objeto y mensaje)?
2. ¿Depende de una configuración (cadenas de conexión, credenciales, versiones)?
3. ¿Falló alguna vez en producción?
4. ¿Es una dependencia crítica (pagos, identidad)?
5. ¿Un mock no podría reproducir su comportamiento real (transacciones, bloqueos, timeouts)?

Puntos de integración de la Tienda:

| Punto | Qué se prueba | Herramienta del curso |
|---|---|---|
| Servicio y base de datos | Mapeo, consultas, estados persistidos | `@DataJpaTest` con H2; PostgreSQL real con contenedor |
| Servicio y pasarela de pagos (HTTP) | Contrato JSON, errores, timeouts | WireMock (Java) / servidor falso (TS) |
| API, seguridad, servicio y base de datos | Flujo completo | `@SpringBootTest` con puerto aleatorio |

### Anotaciones que verás en este módulo

Estas anotaciones son de **Spring Boot Test**, de **Testcontainers** y de **WireMock**. Se suman a las de JUnit del módulo 02.

| Anotación | Qué hace | Dónde se usa |
|---|---|---|
| `@SpringBootTest` | Arranca **toda la aplicación** (contexto de Spring) para la prueba. Con `webEnvironment = RANDOM_PORT` levanta también un servidor real en un puerto libre | Prueba de flujo completo |
| `@LocalServerPort` | Inyecta en un campo el puerto que eligió Spring | Para construir la URL de la prueba |
| `@Autowired` | Spring **entrega** el objeto que necesita el campo (un repositorio, un cliente HTTP) | Casi todas las pruebas con Spring |
| `@DataJpaTest` | Arranca **solo la capa de persistencia** con una base en memoria (H2) y **revierte** cada prueba al terminar. Es más rápido que `@SpringBootTest` | Pruebas de repositorios |
| `@Transactional` | La prueba corre dentro de una transacción que se deshace al acabar | Dejar la base limpia sin borrar a mano |
| `@AutoConfigureTestDatabase(replace = NONE)` | «No cambies mi base de datos por H2: usa la que he configurado» | Cuando la base es un PostgreSQL de contenedor |
| `@ContextConfiguration(classes = ...)` | Indica qué clase configura la aplicación | Pruebas de repositorio sin `@SpringBootTest` |
| `@Testcontainers` + `@Container` | JUnit **arranca** el contenedor antes de las pruebas y lo **destruye** después | `PostgreSQLContainer` |
| `@ServiceConnection` | Spring Boot **conecta solo** la aplicación al contenedor, sin escribir URL ni usuario | Junto a `@Container` |
| `@DynamicPropertySource` | Método `static` que fija propiedades de configuración **al arrancar**, cuando ya se conoce el puerto aleatorio | Apuntar la aplicación al servidor falso |
| `@RegisterExtension` | Registra una extensión de JUnit creada en un campo, por ejemplo `WireMockExtension` (el servidor falso) | Servicios externos simulados |

## 3. Pruebas con bases de datos

### H2 embebida frente a motor real

| | H2 (embebida) | PostgreSQL real (contenedor) |
|---|---|---|
| Arranque | Instantáneo | Segundos (la primera vez, minutos por la descarga) |
| Requisitos | Ninguno | Podman o Docker |
| Fidelidad | Parcial: dialecto y tipos propios | Total |
| Cuándo | Cada commit; mapeos y consultas simples | Antes de integrar; SQL específico, tipos, concurrencia |

Regla: si en producción usas PostgreSQL, **al menos una batería debe ejecutarse contra PostgreSQL**. H2 en
"modo compatibilidad" imita, pero no es el mismo motor.

### Contrato de persistencia compartido

Escribe las pruebas una vez como **contrato** y ejecútalas contra varios motores. En el curso,
`PedidoRepositoryContrato` corre sobre H2 y sobre PostgreSQL. Si pasa en ambos, el código no depende de un motor.

### Trampas habituales

- **Caché de primer nivel de JPA:** guardas y lees en la misma sesión y JPA devuelve el objeto de memoria sin ir a la
  base de datos. Solución: `flush()` y `clear()` antes de leer.
- **Escala de `BigDecimal`:** la base puede devolver `61.47` o `61.4700`. Compara con `compareTo`.
- **Transacción de la prueba:** `@DataJpaTest` revierte al terminar cada prueba. Con `@SpringBootTest` y servidor real,
  el servidor corre en otro hilo y **no** comparte esa transacción: hay que limpiar a mano.
- **`@Transactional` en clases abstractas:** Spring busca la anotación en la clase donde se declara el método de prueba.
  Si los métodos están en una clase base, la anotación va en esa clase base.

## 4. Servicios externos

Probar contra el servicio real es lento, caro, no determinista y a veces imposible (no puedes forzar un timeout).
En su lugar se levanta un **servidor HTTP falso** que habla el protocolo de verdad:

```java
stubFor(post("/cobros").willReturn(aResponse().withStatus(200).withBody("{\"estado\":\"APROBADO\"}")));
```

A diferencia de un mock de la interfaz, aquí se ejecuta tu cliente HTTP completo: serialización, cabeceras,
códigos de estado, timeouts y tratamiento de errores.

Escenarios que siempre hay que cubrir en un cliente de servicio externo:

| Escenario | Qué debe ocurrir |
|---|---|
| Respuesta correcta | Se interpreta bien |
| Rechazo de negocio | Se distingue de un fallo técnico |
| Error 5xx | Error controlado de "no disponible" |
| Respuesta mal formada | Error controlado, no `NullPointerException` |
| Valor desconocido | Error controlado |
| Respuesta lenta | Timeout configurado y respetado |
| Servicio caído | Error controlado, sin colgarse |
| Cuerpo enviado | Cumple el contrato (se verifica la petición) |

### Cuando la dependencia es AWS

No es obligatorio usar LocalStack ni un emulador para toda prueba que llame a AWS. La elección depende de qué
se quiera verificar. Los mocks son rápidos para lógica de negocio, pero no validan por sí solos el contrato real
del SDK o del servicio. Para integración local, configura el endpoint del SDK hacia un emulador; reserva pruebas
en una cuenta AWS aislada para validar comportamiento gestionado, IAM, cuotas e infraestructura real.

| Opción | Útil para | Límites importantes |
|---|---|---|
| AWS Emulator (oficial de AWS) | Probar localmente operaciones soportadas a través de AWS CLI o SDK; no requiere cuenta AWS | Nuevo en 2026; la fidelidad cambia por servicio/API y se consulta por release. No evalúa políticas IAM, no es para pruebas de seguridad o carga y mantiene el estado en memoria |
| LocalStack | Flujos locales con varios servicios AWS y herramientas compatibles con sus endpoints | La cobertura depende del servicio, operación y edición; revisar documentación y requisitos vigentes |
| AWS SAM CLI `sam local` | Ejecutar y depurar funciones Lambda en un runtime local | No emula todo AWS: por defecto, las llamadas del SDK a otros servicios llegan a recursos AWS reales |
| Cuenta AWS temporal/de pruebas | Validar servicios administrados reales, permisos, configuración, cuotas y eventos | Requiere aprovisionar/limpiar recursos, credenciales protegidas y control de costos |

Recomendación: combinar niveles. Muchos tests unitarios con mocks, integración local contra el emulador cuando
la operación esté soportada, y una suite pequeña en AWS real para las diferencias que el emulador no cubre.
Antes de habilitar una prueba local, configura explícitamente el endpoint para evitar llamadas accidentales a
una cuenta real. Testcontainers puede administrar el ciclo de vida de LocalStack, pero Testcontainers no es un
emulador de AWS.

Fuentes oficiales consultadas el 14 de diciembre de 2026: [AWS Emulator: capacidades y límites](https://docs.aws.amazon.com/emulator/latest/userguide/what-is-service.html),
[fidelidad por API](https://docs.aws.amazon.com/emulator/latest/userguide/fidelity.html),
[releases de AWS Emulator](https://github.com/aws/aws-emulator/releases),
[LocalStack](https://docs.localstack.cloud/) y
[guía de pruebas serverless de AWS](https://docs.aws.amazon.com/lambda/latest/dg/testing-guide.html).

**Puerto aleatorio.** Nunca uses un puerto fijo: otra ejecución o otro programa puede estar usándolo. Es una fuente
clásica de pruebas que "fallan a veces".

## 5. Preparación y limpieza de datos

Cada prueba debe:
1. **Partir de un estado conocido** (base vacía o con datos mínimos).
2. **Crear sus propios datos**, sin depender de los de otra.
3. **No dejar residuos** que afecten a la siguiente.

| Técnica | Cómo | Cuándo |
|---|---|---|
| Rollback automático | `@DataJpaTest` / `@Transactional` | Pruebas que corren en el hilo de la prueba |
| Limpieza explícita | `@BeforeEach deleteAll()` / `TRUNCATE` | Servidor real en otro hilo, contenedores compartidos |
| Contenedor nuevo por clase | Testcontainers | Aislamiento total, a cambio de más tiempo |
| Datos únicos | Identificadores generados | Entornos compartidos donde no se puede limpiar |

Un conjunto de pruebas bien aislado pasa en **cualquier orden**. Se comprueba con orden aleatorio.

## 6. Contenedores: Podman y Docker

En una prueba de persistencia interesa que el código de la aplicación hable con **PostgreSQL de verdad**, no con
una imitación. Testcontainers levanta el contenedor desde la prueba (`PostgreSQLContainer`), conecta la aplicación
a su puerto dinámico (`@ServiceConnection`) y lo elimina al terminar. Así se ejercitan las consultas, el driver,
el mapeo y el comportamiento propio del motor, en un entorno desechable y separado de las bases de datos de
desarrollo o de otros equipos.

La prueba sigue siendo una integración acotada: arranca la aplicación y la base de datos necesaria, no todo el
entorno de producción. Si producción usa PostgreSQL, configura la misma versión mayor en el contenedor para
reducir diferencias. No garantiza por sí sola que producción esté bien configurada ni sustituye pruebas contra
servicios externos reales cuando esas pruebas sean necesarias.

| Opción | Qué aporta | Límites y cuándo elegirla |
|---|---|---|
| H2 embebida | Muy rápida, no requiere motor externo | No es PostgreSQL; úsala para pruebas rápidas y consultas/mapeos portables, no como única validación del motor real |
| PostgreSQL compartido o instalado a mano | Motor real sin crear contenedor por prueba | Requiere instalación/configuración y limpieza; datos compartidos, versiones distintas o estado residual pueden volver las pruebas frágiles |
| PostgreSQL gestionado por Docker Compose o CI | Motor real y configuración reutilizable | Hay que arrancarlo, asignar puertos, esperar disponibilidad y limpiarlo por separado; útil si el equipo ya gestiona ese ciclo |
| Mock del repositorio o de la base de datos | Rápido para probar lógica de negocio aislada | No prueba SQL, driver ni mapeo; complementa, pero no sustituye, una prueba de integración de persistencia |

Testcontainers resulta especialmente útil cuando queremos fidelidad del motor y que cada ejecución prepare y
limpie su propia dependencia. Su coste es que requiere Docker o Podman, puede descargar imágenes la primera vez
y tarda más que H2. En CI se puede usar un motor compartido o un servicio gestionado si el pipeline garantiza
versión, disponibilidad, aislamiento y limpieza equivalentes.

En el curso las pruebas con contenedores llevan la etiqueta `contenedores` y no se ejecutan por defecto.
Configuración y problemas frecuentes: [`docs/contenedores-podman.md`](../../docs/contenedores-podman.md).

## 7. Repetibilidad: defecto de la aplicación o problema del entorno

Una prueba de integración puede fallar por dos motivos distintos. Saber cuál es ahorra horas.

| Pista | Apunta a defecto de la aplicación | Apunta a problema del entorno |
|---|---|---|
| ¿Falla siempre igual? | Sí, de forma reproducible | A veces; depende de la hora, la máquina o el orden |
| ¿Falla en otra máquina limpia? | Sí | No |
| Mensaje | Valor distinto al esperado, excepción de tu código | `Connection refused`, `timeout`, `port already in use`, `no space left` |
| Con orden aleatorio | Igual | Cambia |
| Si lo ejecutas aislado | Sigue fallando | Pasa |
| Tras reiniciar el servicio | Sigue fallando | Desaparece |

Procedimiento:
1. **Reproduce** en limpio (otra terminal, base vacía, otro orden).
2. **Aísla**: ejecuta solo esa prueba.
3. **Lee el mensaje**, no solo "falló".
4. **Compara con una ejecución buena**: qué cambió (versión, datos, hora, red).
5. **Decide**: arreglas el código, arreglas la prueba (aislamiento) o arreglas el entorno (y lo documentas).

Las pruebas que fallan "a veces" son defectos de la propia prueba: se corrigen o se aíslan, nunca se ignoran. Las
pruebas inestables se vuelven ruido y la gente deja de fiarse de ellas (se verá en el módulo 09).

## Errores frecuentes

- Sustituir una prueba de integración por un mock del repositorio y creer que se ha probado la persistencia.
- Puertos fijos en servicios simulados.
- Pruebas que dependen del orden o de datos de otras pruebas.
- No probar el timeout ni el servicio caído, solo el camino feliz.
- Usar la base de datos de desarrollo o de un entorno compartido para las pruebas.
- Demasiadas pruebas de integración: lentas y difíciles de diagnosticar. Pocas, bien elegidas.

## Preguntas de repaso

1. ¿Qué detecta una prueba de integración con base de datos que un mock del repositorio no puede detectar?
2. ¿Por qué hace falta `flush()` y `clear()` antes de leer en una prueba de persistencia?
3. ¿Por qué se usa un puerto aleatorio para el servidor simulado?
4. Una prueba pasa en tu máquina y falla en la integración continua con `Connection refused`. ¿Defecto o entorno? ¿Cómo lo investigas?
5. ¿Qué escenarios mínimos cubrirías para un cliente que llama a una API externa?
