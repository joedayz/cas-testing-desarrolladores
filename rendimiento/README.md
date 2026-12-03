# Rendimiento con JMeter

Material del módulo 06 (`modulos/06-rendimiento-jmeter/`).

| Carpeta | Contenido |
|---|---|
| `planes/` | Planes de JMeter (`.jmx`) |
| `datos/` | Datos de prueba (`usuarios.csv`) |
| `herramientas/` | `jmeter.mjs`: ejecuta un plan, calcula percentiles y evalúa criterios. `jtl.mjs`: análisis de resultados |
| `resultados/` | Salida de cada ejecución (resultados `.jtl` e informe HTML). No se versiona |

## Planes

| Plan | Qué hace | Ejercicio |
|---|---|---|
| `06A-lectura.jmx` | N usuarios consultan el listado sin pausas | 06-A, 06-D, 06-E |
| `06B-flujo-compra-esqueleto.jmx` | Punto de partida para el alumno | 06-B |
| `06B-flujo-compra.jmx` | El plan que construyes en el ejercicio 06-B (flujo crear, pagar y consultar con datos variables, correlación, aserciones y pausas); guárdalo con este nombre | 06-B, 06-C, 06-E, 06-F |

Todos aceptan por parámetro `-Jhost`, `-Jpuerto`, `-Jhilos`, `-Jsubida` y `-Jduracion`; el flujo acepta además `-Jdatos`.

## Instalación de JMeter

1. Descargar `apache-jmeter-5.6.3.zip` de <https://downloads.apache.org/jmeter/binaries/> (Windows, Linux y macOS usan el mismo `.zip`).
2. Verificar la suma SHA-512 con el fichero `.sha512` publicado junto al zip.
3. Descomprimir (por ejemplo en `C:\Tools` o `~/Tools`) y definir `JMETER_HOME` con la carpeta resultante.
4. Requiere Java 8 o superior; se recomienda el JDK 21 del curso.

Comprobación: `$JMETER_HOME/bin/jmeter --version` (en Windows, `%JMETER_HOME%\bin\jmeter.bat --version`).

## Ejecutar

Desde la carpeta `curso/` y con la tienda en marcha:

```bash
node rendimiento/herramientas/jmeter.mjs rendimiento/planes/06B-flujo-compra.jmx --hilos 60 --subida 10 --duracion 40 --criterios "p95<=300,error<=1"
node rendimiento/herramientas/jmeter.mjs rendimiento/planes/06A-lectura.jmx --barrido 1,8,32,64 --subida 2 --duracion 15
```

Códigos de salida: `0` cumple, `1` incumple algún criterio, `2` error de ejecución.

## Notas

- Las pruebas se ejecutan en el mismo equipo que la tienda. Es válido para aprender, no para medir capacidad real.
- La herramienta no necesita contenedores. JMeter se ejecuta desde su carpeta local.
- Verificado en macOS con JMeter 5.6.3 y JDK 25. **No verificado en Windows:** en esa plataforma la herramienta llama a `jmeter.bat`
  a través del intérprete de comandos; probarlo en una VM antes del curso.
- La interfaz gráfica de JMeter no se ha probado en este entorno automatizado; los planes se verificaron en modo consola
  y su XML está bien formado.
