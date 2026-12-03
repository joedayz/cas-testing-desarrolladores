# Instalación de la máquina virtual del alumno

Sistema: Windows 10/11 (también válido Ubuntu 22.04 o superior). La VM debe tener al menos 4 vCPU,
8 GB de RAM y 30 GB de disco libres.

## Software necesario

| Software | Versión | Para qué |
|---|---|---|
| JDK (Temurin u otro) | **21** (recomendado) | Pista Java, JMeter y Jenkins. El código se compila para Java 17 y el curso completo se ha verificado con JDK 21 y 25. **Jenkins LTS (2.555.1 o posterior) no funciona con Java 17**: exige 21 o 25. SonarQube va en contenedor con su propio Java |
| Apache Maven | 3.9 o superior | Compilar y ejecutar pruebas Java |
| Node.js LTS | 20 o superior (incluye npm) | Pista TypeScript |
| Git | cualquiera reciente | Descargar el material |
| Google Chrome o Microsoft Edge | actual | Selenium |
| IDE: IntelliJ IDEA Community o VS Code | actual | Editar y depurar |
| SonarQube Community Build | 26.11 (imagen `sonarqube:community`) | Módulo 08. Se ejecuta en contenedor con Podman o Docker (~2,3 GB de RAM). Ver [sonarqube.md](sonarqube.md) |
| SonarScanner | vía el plugin de Maven y el paquete npm `@sonar/scan` (ya incluidos en el proyecto) | Módulo 08 |
| Apache JMeter | 5.6.3 (zip, sin instalador) | Módulo 06. Descomprimir y definir `JMETER_HOME`. Ver [rendimiento/README.md](../rendimiento/README.md) |
| Jenkins | LTS (archivo `jenkins.war`) | Módulo 09 |
| Podman o Docker | actual (la máquina de Podman con al menos 4 GB de RAM para SonarQube) | Ejercicios de integración con PostgreSQL real. Ver [contenedores-podman.md](contenedores-podman.md) |

**Los ejercicios no dependen de contenedores para completarse.** Usan base de datos embebida (H2) y WireMock.
Con Podman o Docker se añade la prueba contra PostgreSQL real (ejercicio 04-C). Si la VM no admite
virtualización anidada, ese ejercicio se sustituye por la versión con H2.

## Acceso a red durante la instalación

Estos destinos deben estar accesibles, o bien hay que preinstalar un repositorio local:

- `repo.maven.apache.org` (dependencias Java)
- `registry.npmjs.org` (dependencias de Node)
- Selenium Manager descarga el controlador del navegador la primera vez. Si no hay acceso, instalar
  ChromeDriver/EdgeDriver a mano y definir `webdriver.chrome.driver`.

## Verificación del entorno

Cada alumno ejecuta esto antes del primer día. Todos los comandos deben terminar sin errores.

```bash
java -version          # 17 o superior
mvn -version
node -v                # 20 o superior
npm -v
git --version
```

```bash
cd curso/java
mvn test               # debe terminar con BUILD SUCCESS
cd ../ts
npm install
npm test               # debe mostrar todas las pruebas en verde
npm run test:api:ejercicios   # arranca la tienda Java sola; requiere haber ejecutado mvn -DskipTests install en java/
```

Prueba de la aplicación:

```bash
cd curso/java
mvn -q -DskipTests install
java -jar app/target/tienda-app-1.0.0-exec.jar
# En otra terminal o en el navegador: http://localhost:8080
```

Prueba de JMeter (con la tienda arrancada):

```bash
export JMETER_HOME=/ruta/a/apache-jmeter-5.6.3     # Windows: setx JMETER_HOME C:\Tools\apache-jmeter-5.6.3
node rendimiento/herramientas/jmeter.mjs rendimiento/planes/06A-lectura.jmx --hilos 1 --duracion 5 --sin-informe
```

Prueba del navegador (Selenium), con Chrome instalado y red para que Selenium Manager descargue el controlador la primera vez:

```bash
cd java && mvn -q -pl ejercicios test -Dexcluded.groups=contenedores,defecto-conocido -Dtest=VerificacionNavegadorTest   # Java
cd ts && npm run test:ui:ejercicios                                                                              # TypeScript
```

Si la VM no tiene salida a Internet, instalar a mano ChromeDriver con la **misma versión mayor** que Chrome y definir
`webdriver.chrome.driver` (Java) o añadirlo al `PATH` (TypeScript).

## Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `release version 17 not supported` | JDK anterior a 17 | Instalar JDK 21 y apuntar `JAVA_HOME` |
| `Could not transfer artifact` | Sin acceso a Maven Central o proxy | Configurar el proxy en `settings.xml` o usar el repositorio interno |
| `npm ERR! network` | Sin acceso a npm o proxy | `npm config set proxy` / `registry` del repositorio interno |
| Mockito: `Could not modify all classes` | JDK más nuevo que el que conoce la librería | Ya resuelto en los `pom.xml` (`-Dnet.bytebuddy.experimental=true`). Si aparece, usar JDK 17 o 21 |
| Puerto 8080 ocupado | Otro servicio usa el puerto | `--server.port=8081` al arrancar |
