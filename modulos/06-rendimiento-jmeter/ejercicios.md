# Módulo 06. Ejercicios

Los planes están en `rendimiento/planes/`. Los datos, en `rendimiento/datos/`. Los resultados se guardan en `rendimiento/resultados/`.

**Preparación (una sola vez):**
1. JMeter descomprimido y la variable `JMETER_HOME` apuntando a su carpeta (ver `docs/instalacion-vm.md`).
2. La tienda en marcha: `cd java && java -jar app/target/tienda-app-1.0.0-exec.jar` (puerto 8080; antes `mvn -q -DskipTests install`).
3. Comprueba: `node rendimiento/herramientas/jmeter.mjs rendimiento/planes/06A-lectura.jmx --hilos 1 --duracion 5 --sin-informe`.

**Ejecutar un plan** (desde la carpeta `curso/`):
```bash
node rendimiento/herramientas/jmeter.mjs <plan.jmx> --hilos 10 --subida 5 --duracion 30
```
Opciones útiles: `--criterios "p95<=300,error<=1"`, `--barrido 5,10,20,40`, `--sin-informe`, `--nombre mi-prueba`.

**Abrir un plan en la interfaz gráfica** para editarlo: `$JMETER_HOME/bin/jmeter` y *Archivo > Abrir*.
Recuerda: la interfaz gráfica sirve para **diseñar y depurar**, no para medir.

> **Cifras de ejemplo.** Los valores de estos enunciados son de una máquina de 16 núcleos donde JMeter y la tienda comparten equipo.
> En la tuya serán distintos. Lo importante es la **forma** de los resultados, no el número exacto.

---

## Ejercicio 06-A (básico, 15 min). Ejecutar y leer un plan

Archivo: `rendimiento/planes/06A-lectura.jmx`

1. Ábrelo en la interfaz gráfica. Anota cada elemento del árbol y para qué sirve:
   grupo de hilos, valores por defecto HTTP, gestor de cabeceras, petición, aserción.
2. Ejecuta con 5 usuarios durante 20 s y abre el informe HTML (`resultados/<nombre>/informe/index.html`).
3. Rellena: peticiones totales, media, p90, p95, p99, máximo, rendimiento (peticiones/s) y % de error.
4. **Provócalo:** en la petición, cambia la clave del usuario (en el gestor de cabeceras) por una incorrecta. Vuelve a ejecutar.
   ¿Qué pasa con el % de error y por qué? ¿Qué aserción lo detecta?

**Preguntas:**
- ¿Por qué el p95 es más informativo que la media?
- ¿Qué diferencia hay entre el p99 y el máximo?
- Con 1 usuario obtuviste una media de unos 70 ms y con 5 casi la misma. ¿Qué te dice eso del sistema?

---

## Ejercicio 06-B (intermedio, 20 min). Construir un flujo de compra

Archivo de partida: `rendimiento/planes/06B-flujo-compra-esqueleto.jmx`. **Guarda tu resultado como `rendimiento/planes/06B-flujo-compra.jmx`**: es el plan que usarán los ejercicios 06-C, 06-E y 06-F.

El esqueleto solo crea siempre el mismo pedido. Complétalo para que cada usuario virtual **compre de verdad**:

1. **Datos distintos:** añade un *CSV Data Set* con `datos/usuarios.csv` (variables `usuario,authorization,tipoCliente`) y haz que la cabecera
   `Authorization` use `${authorization}`.
2. **Cuerpo variable:** unidades de 1 a 60 y precio aleatorio (`${__Random(1,60)}`, `${__Random(5,50)}.50`), y el tipo de cliente desde el CSV.
3. **Aserciones:** el crear devuelve 201.
4. **Correlación:** un *Extractor JSON* guarda `$.id` en la variable `pedidoId`.
5. **Pagar** (`POST /api/pedidos/${pedidoId}/pagar`): acepta 200 **o 402** (un pago rechazado por importe es un resultado de negocio válido).
   Marca la aserción con "Ignorar estado" para que el 402 no cuente como error.
6. **Consultar** (`GET /api/pedidos/${pedidoId}`): código 200 y una aserción JSON de que `$.id` es `${pedidoId}`.
7. **Pausas de lectura:** 0,5 a 1,5 s antes de pagar y 0,3 a 0,7 s antes de consultar, con *Uniform Random Timer*.
8. Agrupa los tres pasos en un *Transaction Controller* "Comprar un pedido".
9. Desactiva el árbol de resultados antes de medir. Ejecuta con 10 usuarios y 30 s.

**Trampa que se evalúa:** dónde colocas los temporizadores. Calcula con la ley de Little cuántos ciclos por segundo esperas con 10 usuarios
(ciclo ≈ 1,85 s) y compáralo con lo que mides. Si obtienes aproximadamente el triple de tiempo de ciclo, tus temporizadores están
mal colocados.

**Entrega:** el plan y una tabla con muestras, error y p95 de cada petición y de la transacción.

---

## Ejercicio 06-C (intermedio, 15 min). Criterios de aceptación y capacidad

Requisito: *"La tienda debe soportar 60 compradores simultáneos con un p95 ≤ 300 ms y un 1 % de error como máximo."*

1. Con la ley de Little, calcula cuántas peticiones por segundo debe sostener el sistema con esa carga (pista: 3 peticiones por ciclo).
2. Ejecuta el plan `06B-flujo-compra.jmx` con 60 usuarios, `--subida 10 --duracion 40` y los criterios `p95<=300,error<=1`.
   ¿Cuál es el código de salida de la herramienta? (`echo $?` / `echo %ERRORLEVEL%`)
3. Busca **tu capacidad**: usa `--barrido` con cargas crecientes (por ejemplo 20,40,60,80,100) y anota el máximo de compradores que todavía cumple.
4. Un compañero propone el criterio `rps>=100`. Ejecuta con 20 compradores: la herramienta lo marca como incumplido (ronda 32 peticiones/s).
   ¿Es un fallo del sistema o del criterio? Justifícalo con la ley de Little. ¿Qué criterio propondrías en su lugar?

**Cifras de ejemplo (máquina del instructor):** 60 compradores → p95 ≈ 240 ms (cumple); 100 compradores → p95 ≈ 770 ms (no cumple).

---

## Ejercicio 06-D (avanzado, 45 min, autónomo). Encuentra el cuello de botella

Archivo: `rendimiento/planes/06A-lectura.jmx`

Observas que un listado trivial va lento y se satura pronto. **No tienes que mirar el código.**

1. **Mide la curva.** `--barrido 1,8,32,64 --subida 2 --duracion 15`. Anota rendimiento, media, p95 y errores.
   Ejemplo (instructor): 1 usuario 72 ms y 14 peticiones/s; 32 usuarios 136 peticiones/s y p95 272 ms; 64 usuarios 121 peticiones/s y p95 593 ms.
   Identifica la rodilla y la meseta.
2. **Aísla con experimentos.** Con `curl` (o con planes que crees tú) compara el tiempo de:
   - un recurso estático (`/index.html`),
   - la API con credenciales correctas,
   - la API con una clave **incorrecta**,
   - la API **sin** credenciales.
   Pista para medir: `curl -s -o /dev/null -w "%{time_total}\n" -u ana:ana123 http://localhost:8080/api/pedidos`.
3. **Formula una hipótesis** (una frase) sobre dónde se gasta el tiempo y qué dato la sostiene.
4. **Pon a prueba una solución sin tocar el código.** La tienda tiene un parámetro para el coste del cifrado de claves:
   `java -jar app/target/tienda-app-1.0.0-exec.jar --tienda.seguridad.coste-bcrypt=4`
   Repite el barrido del paso 1. ¿Cuánto mejora? ¿Cuál es el nuevo límite?
5. **Descarta una idea.** Prueba a que el cliente conserve cookies: añade un *HTTP Cookie Manager* al plan y mide de nuevo.
   ¿Mejora? ¿Por qué? (Pista: mira las cabeceras de la respuesta con `curl -i`.)
6. **Conclusiones por escrito:** causa, evidencia, qué pasaría en producción si aplicas el paso 4 tal cual y qué alternativas reales propones.

**Importante:** bajar el coste del cifrado solo sirve para **medir**; en producción es un riesgo de seguridad.
La pregunta de fondo es qué arquitectura evita pagar ese coste en cada petición.

---

## Ejercicio 06-E (extra, 20 min). Usuarios virtuales frente a usuarios reales

1. Ejecuta `06A-lectura.jmx` (sin pausas) con 8 usuarios y `06B-flujo-compra.jmx` (con pausas) con 8 usuarios. Compara el rendimiento.
2. Explica con la ley de Little por qué el mismo número de hilos produce cargas tan distintas.
3. ¿Cuántos usuarios virtuales de cada plan hacen falta para generar 100 peticiones/s?
4. Responde: un cliente de nuestra API es (a) un navegador con una persona, (b) un proceso batch nocturno. ¿Qué plan usarías para cada uno?

---

## Ejercicio 06-F (extra, 30 min). Prueba de humo de rendimiento para el pipeline

1. Escribe el comando que ejecuta `06B-flujo-compra.jmx` con 3 usuarios durante 30 s y exige `p95<=300,error<=0`.
2. Haz que **falle a propósito** (por ejemplo, con `--criterios "p95<=5"`) y comprueba el código de salida.
3. Escribe, en lenguaje natural, cómo usaría un pipeline ese código de salida y qué hace falta para que el resultado sea comparable entre ejecuciones
   (misma máquina, misma carga, línea base guardada).
4. ¿Qué dos cosas **no** debe medir una prueba de humo de rendimiento?

---

## Ejercicio 06-G (extra, 45 min). Aplícalo a tu servicio

1. Elige un endpoint o un flujo de tu proyecto y escribe su criterio de aceptación de rendimiento con carga, métrica, umbral y duración.
2. Calcula con la ley de Little qué carga hay que generar.
3. Construye el plan con datos variables y aserciones, y ejecútalo.
4. Si no cumple, aplica el método de la sección 6: observa, compara, hipótesis, un cambio, nueva medición.
