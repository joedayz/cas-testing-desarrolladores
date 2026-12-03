# Contenedores con Podman (o Docker) en el curso

Los contenedores se usan en los ejercicios de **integración** (PostgreSQL real), en **SonarQube** (opcional) y en
**Jenkins** (opcional). Todo ejercicio con contenedores tiene una alternativa sin contenedores, y las pruebas
marcadas con la etiqueta `contenedores` no se ejecutan por defecto.

## Instalación y comprobación

| Sistema | Instalación | Comprobación |
|---|---|---|
| macOS | `brew install podman` y luego `podman machine init && podman machine start` | `podman run --rm hello-world` |
| Linux (Ubuntu) | `sudo apt install podman` | `podman run --rm hello-world` |
| Windows | Podman Desktop o instalador oficial. Requiere WSL2 o Hyper-V | `podman run --rm hello-world` |

**Máquinas virtuales:** en Windows, Podman crea su propia máquina virtual. Si el alumno trabaja ya dentro de una VM,
necesita **virtualización anidada** habilitada. Hay que probarlo en una VM antes del curso. Si no funciona,
los ejercicios 04-C usan H2 como alternativa y el resto del curso no depende de contenedores.

## Conectar Testcontainers con Podman

Testcontainers espera un motor compatible con Docker. Podman ofrece un socket compatible; solo hay que indicarle
dónde está.

**macOS y Linux**

```bash
source scripts/podman-env.sh
mvn -pl ejercicios test -Dexcluded.groups=ui
```

El script define `DOCKER_HOST` con el socket de Podman y `TESTCONTAINERS_RYUK_DISABLED=true`.

**Windows (PowerShell)**

```powershell
. .\scripts\podman-env.ps1
mvn -pl ejercicios test "-Dexcluded.groups=ui"
```

**Docker:** si el motor es Docker, no hace falta nada: Testcontainers lo detecta solo.

### Por qué se desactiva Ryuk

Testcontainers arranca un contenedor auxiliar (Ryuk) que borra los contenedores si la JVM muere. Con Podman suele
fallar al arrancar porque necesita montar el socket del motor. Los `pom.xml` del curso ya fijan
`TESTCONTAINERS_RYUK_DISABLED=true` en las pruebas. La consecuencia: si matas la ejecución de Maven a la fuerza,
puede quedar un contenedor sin borrar. Límpialo con `podman ps -a` y `podman rm -f <id>`.

## Cómo ejecutar cada grupo de pruebas

| Quiero ejecutar | Comando |
|---|---|
| Lo habitual (sin navegador ni contenedores) | `mvn test` |
| Incluir contenedores (sin navegador) | `mvn test -Dexcluded.groups=ui` |
| Incluir navegador (sin contenedores ni defectos conocidos) | `mvn test -Dexcluded.groups=contenedores,defecto-conocido` |
| Todo (navegador, contenedores y pruebas de defectos conocidos que hayas escrito) | `mvn test -Dexcluded.groups=none` |

## Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Could not find a valid Docker environment` | `DOCKER_HOST` no definido o apunta a un socket inexistente | `source scripts/podman-env.sh`; comprueba `podman info` |
| `Container startup failed for image testcontainers/ryuk` | Ryuk activo con Podman | Comprueba `TESTCONTAINERS_RYUK_DISABLED=true` |
| La primera ejecución tarda minutos | Se descarga la imagen `postgres:16-alpine` | Normal. Descárgala antes: `podman pull postgres:16-alpine` |
| `Cannot connect to Podman` en macOS | La máquina de Podman está parada | `podman machine start` |
| Aviso `Surefire is going to kill self fork JVM` al terminar | La JVM tarda en cerrar los hilos del cliente de contenedores | Es cosmético: los resultados de las pruebas son correctos |
| No hay red para descargar la imagen | Proxy o restricción de salida | Pedir a TI un registro interno o cargar la imagen con `podman load` |

## Trabajo sin acceso a Internet

Si las VM no pueden descargar imágenes, el instructor prepara un archivo con las imágenes necesarias:

```bash
podman pull postgres:16-alpine
podman save -o imagenes-curso.tar postgres:16-alpine
# En cada VM:
podman load -i imagenes-curso.tar
```
