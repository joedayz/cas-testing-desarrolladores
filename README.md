# Testing y Calidad de Software para Desarrolladores

Curso práctico de 22 horas (60 % práctica, 40 % teoría) para desarrolladores de nivel intermedio.
Todos los módulos trabajan sobre el mismo sistema: una **Tienda de pedidos** con reglas de negocio, API REST con seguridad,
base de datos y una pequeña interfaz web. Verás cómo un mismo sistema se prueba en cada nivel, como en un proyecto real.

Puedes seguir el curso en **Java** (Spring Boot, JUnit 5, Mockito, REST Assured, Selenium) o en **TypeScript** (Vitest,
selenium-webdriver). Las reglas y los ejercicios son los mismos.

## Contenido
**Guías visuales:** abre `visual/index.html` con el navegador (sin instalar nada). Resumen gráfico de cada módulo, pensado para todos los perfiles (dev, QA, líder técnico, manager).


| Módulo | Tema | Carpeta |
|---|---|---|
| 01 | Fundamentos y estrategia de testing | `modulos/01-fundamentos-estrategia/` |
| 02 | Pruebas unitarias | `modulos/02-pruebas-unitarias/` |
| 03 | Mocking y dependencias | `modulos/03-mocking-dependencias/` |
| 04 | Pruebas de integración | `modulos/04-pruebas-integracion/` |
| 05 | Pruebas de APIs | `modulos/05-pruebas-api/` |
| 06 | Rendimiento con JMeter | `modulos/06-rendimiento-jmeter/` |
| 07 | Testing funcional y Selenium | `modulos/07-testing-funcional-selenium/` |
| 08 | Calidad del código y cobertura (SonarQube) | `modulos/08-calidad-cobertura-sonarqube/` |
| 09 | Regresión y Jenkins | *Se publicará durante el curso* |
| 10 | Taller final | *Se publicará durante el curso* |

Cada módulo tiene `teoria.md` y `ejercicios.md`. Los ejercicios tienen tres niveles de dificultad, más ejercicios extra:

- **Básico:** guiado, en clase.
- **Intermedio:** en clase, con menos pistas y casos de negocio reales.
- **Avanzado:** código heredado, defectos ocultos o pruebas mal diseñadas. Trabajo autónomo.
- **Extra:** retos para aplicar lo aprendido a tu propio proyecto.

## Estructura del repositorio

| Carpeta | Contenido |
|---|---|
| `modulos/` | Teoría y enunciados de los ejercicios |
| `java/` | La aplicación (`app/`) y los esqueletos de ejercicios en Java (`ejercicios/`). Maven |
| `ts/` | La pista TypeScript: código de la tienda y esqueletos de ejercicios (`ejercicios/`). Vitest |
| `contrato/` | Contrato de la API (OpenAPI y esquemas JSON) |
| `plantillas/` | Plantillas de casos de prueba, criterios de aceptación, trazabilidad e informe de defecto |
| `rendimiento/` | Planes de JMeter, datos y herramienta de ejecución |
| `scripts/` | Utilidades: contenedores con Podman y SonarQube |
| `docs/` | Agenda, instalación del entorno, contenedores y SonarQube |

## Antes de empezar

1. Instala lo necesario siguiendo **[docs/instalacion-vm.md](docs/instalacion-vm.md)**: JDK 21, Maven, Node.js, Git, Chrome y, para algunos
   ejercicios, Podman o Docker.
2. Comprueba el entorno (todo debe terminar sin errores):

```bash
# Java
cd java
mvn test                                # BUILD SUCCESS

# TypeScript
cd ts
npm install
npm test                                # los ejercicios aparecen como omitidos hasta que los actives
```

## Cómo se trabaja

**Java.** Los esqueletos están en `java/ejercicios/src/test/java/es/curso/ejercicios/mNN/`. Cada ejercicio es una clase con la
anotación `@Disabled`: quítala cuando empieces y completa los `TODO`.

```bash
cd java
mvn -pl ejercicios test -Dtest=Ejercicio02A*
```

**TypeScript.** Los esqueletos están en `ts/ejercicios/mNN/`. Cambia `describe.skip` por `describe` y completa los `TODO`.

```bash
cd ts
npm run test:ejercicios                 # pruebas unitarias e integración
npm run test:api:ejercicios             # pruebas de API (arranca la tienda Java sola)
npm run test:ui:ejercicios              # pruebas de navegador
```

Para las pruebas de API y de navegador de la pista TypeScript hace falta compilar la tienda una vez: `cd java && mvn -q -DskipTests install`.

**La tienda.** Para explorarla a mano:

```bash
cd java
mvn -q -DskipTests install
java -jar app/target/tienda-app-1.0.0-exec.jar      # http://localhost:8080
```

Usuarios de ejemplo (solo para el curso): `ana/ana123`, `luis/luis123` (usuarios) y `admin/admin123` (administrador).

## Reglas de negocio de la Tienda

| Id | Regla |
|---|---|
| RN-01 | Descuento por volumen y tipo de cliente |
| RN-02 | Tarifa de envío (tabla de decisión) |
| RN-03 | Ciclo de vida del pedido (estados) |
| RN-04 | Pago rechazado o pasarela caída: el pedido sigue `CREADO` |
| RN-05 | Un fallo al notificar no deshace el pago |
| RN-06 | Cada usuario ve y opera solo sus pedidos; el administrador ve todos |
| RN-07 | Puntos de fidelidad (código heredado) |

El detalle de cada regla está en el código (`CalculadoraDescuento`, `TarifaEnvio`, `Pedido`, `PedidoService`) y en la teoría de cada módulo.

## Herramientas del curso

| Herramienta | Módulo | Guía |
|---|---|---|
| Podman o Docker (contenedores) | 04, 08 | [docs/contenedores-podman.md](docs/contenedores-podman.md) |
| Apache JMeter | 06 | [rendimiento/README.md](rendimiento/README.md) |
| Selenium WebDriver | 07 | [docs/instalacion-vm.md](docs/instalacion-vm.md) |
| SonarQube, JaCoCo, Pitest, Stryker | 08 | [docs/sonarqube.md](docs/sonarqube.md) |

Agenda del curso: [docs/agenda.md](docs/agenda.md).
