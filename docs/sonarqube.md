# SonarQube en el curso

Se usa **SonarQube Community Build** como herramienta de referencia de calidad y cobertura. Verificado con la versión 26.11 en macOS con Podman.

## Cómo se ejecuta

En un **contenedor** (Podman o Docker). Es la vía que recomienda el fabricante; la instalación por ZIP está marcada como obsoleta y
exige un **JDK 21 completo**. La imagen del contenedor incluye su propio Java, así que no depende del JDK de la máquina.

```bash
# desde la carpeta curso/
node scripts/sonar.mjs iniciar        # arranca el contenedor y espera a que esté listo (unos 90 s; la primera vez descarga ~1,4 GB)
node scripts/sonar.mjs configurar     # cambia la clave inicial y crea un token de análisis (se guarda en .sonar-token)
```

Acceso web: <http://localhost:9000> con usuario `admin` y clave `Curso2026!Sonar` (clave de formación; nunca la uses fuera del curso).

| Comando | Qué hace |
|---|---|
| `node scripts/sonar.mjs iniciar` | Crea o arranca el contenedor y espera a que responda |
| `node scripts/sonar.mjs configurar` | Cambia la clave inicial `admin/admin` y genera el token. Se puede repetir |
| `node scripts/sonar.mjs estado` | Estado del contenedor, del servidor y del token |
| `node scripts/sonar.mjs parar` | Detiene el contenedor y **conserva** los datos |
| `node scripts/sonar.mjs eliminar` | Borra el contenedor y todos los análisis |
| `node scripts/sonar-resumen.mjs <proyecto> [--hallazgos]` | Muestra en la consola las métricas, la puerta de calidad y los problemas |

## Analizar

**Java** (proyecto `curso-tienda`):
```bash
cd java
mvn -pl .,app clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar -Dsonar.token=$(cat ../.sonar-token)
# Windows (PowerShell): -Dsonar.token=$(Get-Content ..\.sonar-token)
```
`clean verify` ejecuta las pruebas y genera el informe de cobertura de JaCoCo, que SonarQube lee automáticamente
(`app/target/site/jacoco/jacoco.xml`). Hay que incluir la raíz (`.`) en `-pl`: el plugin lo exige.

**TypeScript** (proyecto `curso-tienda-ts`):
```bash
cd ts
npm run sonar        # genera la cobertura (lcov) de la suite heredada y lanza el análisis
```

Después, mira el resultado en la web o con `node scripts/sonar-resumen.mjs curso-tienda --hallazgos`.
El análisis lo procesa el servidor en segundo plano; el resumen espera a que termine.

## Requisitos de recursos (medidos)

| Recurso | Valor |
|---|---|
| Disco | Imagen de 1,4 GB |
| Memoria del contenedor en reposo | ~2,3 GB |
| Memoria de la máquina de Podman | Al menos 4 GB (`podman machine set --memory 4096`, con la máquina parada) |
| Tiempo de arranque | ~90 s |
| Tiempo de un análisis del proyecto | de decenas de segundos a 1 min |

En una VM del curso con Podman hace falta virtualización anidada (ver `docs/contenedores-podman.md`) y al menos **8 GB** de RAM en la VM.

## Si no se pueden usar contenedores

Alternativas, de más a menos recomendable:
1. **SonarQube compartido** en un servidor del cliente (cada alumno analiza con su propio token). Es lo más habitual en un proyecto real.
2. **Instalación por ZIP** en una máquina con **JDK 21**. Descarga: <https://www.sonarsource.com/products/sonarqube/downloads/>.
   Marcada como obsoleta por el fabricante; sirve para formación.
3. Sin SonarQube: la cobertura (JaCoCo, Vitest) y la mutación (Pitest, Stryker) se ejecutan localmente y cubren la parte
   práctica; solo se pierde el panel web y el análisis estático de reglas.

## Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Maven session does not declare a top level project` | Se usó `-pl app` sin la raíz | Usar `-pl .,app` |
| `Insufficient privileges` al consultar la API con el token | El token de análisis solo sirve para analizar | Consultar con `admin` o un token de usuario; `sonar-resumen.mjs` ya lo hace |
| La puerta de calidad sale OK sin condiciones | Primer análisis: la puerta por defecto mira el código **nuevo** y no hay referencia | Ver el ejercicio 08-C: puerta propia sobre todo el código |
| `Quality gate` o métricas no aparecen enseguida | El servidor aún procesa el análisis | Esperar unos segundos; `sonar-resumen.mjs` espera |
| El contenedor no arranca o se reinicia | Poca memoria en la máquina de Podman | Subir la memoria a 4 GB o más |
| `Not authorized` en el análisis | Token incorrecto o caducado | `node scripts/sonar.mjs configurar` |
| Aviso `SCM provider autodetection failed` | El proyecto no está en un repositorio Git | Es informativo. Con Git se atribuyen los problemas a su autor |
