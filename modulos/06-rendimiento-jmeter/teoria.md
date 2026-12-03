# Módulo 06. Rendimiento con JMeter

Duración: 1 h (aprox. 20 min de teoría y 40 min de práctica). 9 de diciembre.

> Este módulo no figura en el temario original. Se imparte en el tiempo mínimo y se apoya en la API del módulo 05.
> Trata de cómo **diseñar, ejecutar e interpretar** una prueba de carga básica, no de ajustar sistemas.

## Objetivos

Al terminar el módulo el alumno sabe:
- Distinguir los tipos de prueba de rendimiento y las métricas que importan.
- Construir un plan de JMeter con datos variables, correlación, aserciones y pausas realistas.
- Ejecutarlo en modo consola y evaluar criterios de aceptación.
- Leer los resultados, reconocer la saturación y localizar un cuello de botella con un experimento.

## 1. Qué mide una prueba de rendimiento

Una prueba funcional pregunta "¿hace lo correcto?". Una de rendimiento pregunta "¿lo hace con la rapidez y la
estabilidad necesarias cuando hay mucha gente a la vez?". Un sistema puede ser perfectamente correcto y fallar bajo carga.

| Tipo | Pregunta | Carga |
|---|---|---|
| **Humo** | ¿Aguanta una carga mínima sin errores? | 1 a 5 usuarios, pocos minutos |
| **Carga** | ¿Cumple los criterios con la carga esperada? | La del uso real previsto |
| **Estrés** | ¿Dónde se rompe y cómo? | Se sube por encima de lo esperado hasta el fallo |
| **Pico** | ¿Soporta una subida brusca? | Salto repentino de usuarios |
| **Resistencia** | ¿Se degrada con el tiempo (memoria, conexiones)? | Carga moderada durante horas |

## 2. Métricas

| Métrica | Qué es | Cuidado |
|---|---|---|
| **Tiempo de respuesta** | Tiempo desde la petición hasta la respuesta completa | Se reporta con **percentiles**, no con la media |
| **Percentil (p90, p95, p99)** | El valor por debajo del cual está ese porcentaje de peticiones | p95 = 300 ms: el 95 % tardó 300 ms o menos |
| **Rendimiento (throughput)** | Peticiones por segundo que el sistema atiende | Es un **resultado**, no un requisito |
| **Tasa de error** | Porcentaje de peticiones fallidas | Define qué cuenta como error (aserciones) |
| **Usuarios concurrentes** | Usuarios activos a la vez | Un usuario virtual sin pausas ≠ un usuario real |

**Por qué percentiles y no la media.** La media oculta a quien lo pasa mal. Si 95 usuarios tardan 100 ms y 5 tardan
3 s, la media es 245 ms y parece aceptable, pero 1 de cada 20 usuarios espera 3 s. El p95 y el p99 lo muestran.

### La ley de Little

```
usuarios (N) = rendimiento (X) × tiempo de ciclo (R + Z)
```
`R` es el tiempo de respuesta y `Z` el tiempo de pausa del usuario. Sirve para **dimensionar la prueba**:

> 60 compradores, cada uno con un ciclo de 1,85 s (3 peticiones + pausas) → 60 / 1,85 ≈ 32 ciclos/s ≈ 97 peticiones/s.

Y para detectar errores del plan: si el rendimiento medido no coincide con lo que predice la ley, las pausas están
mal puestas (ver la sección 4).

### Usuarios virtuales y usuarios reales

Un usuario real lee, piensa y escribe: **pausa** entre acciones. Un hilo de JMeter sin pausas dispara peticiones
sin parar. Con 8 hilos sin pausas se puede saturar un sistema que atendería sin problema a 100 personas reales.

| Plan | 8 hilos | Qué representa |
|---|---|---|
| Sin pausas | ~110 peticiones/s | Un cliente de máquina a máquina (batch, integración) |
| Con pausas de lectura | ~16 peticiones/s con 10 usuarios | Personas navegando |

Elegir el modelo de carga equivocado da conclusiones equivocadas, aunque la herramienta funcione bien.

## 3. Criterios de aceptación de rendimiento

Un criterio útil tiene **carga, métrica, umbral y condiciones**:

> Con 60 compradores simultáneos durante 10 minutos, el p95 de cada petición es ≤ 300 ms y la tasa de error ≤ 1 %.

Malos criterios: "la web debe ser rápida" (no medible); "≥ 20 peticiones/s" (el rendimiento depende de cuánta carga
generes, no es una propiedad que el sistema deba cumplir por sí misma).

Cuando no hay requisito de negocio, se usa una **línea base**: se mide ahora y se exige que no empeore más de un X %.

## 4. JMeter: elementos y reglas

Un plan es un árbol. Cada elemento tiene un **ámbito** (sus hermanos y descendientes).

| Elemento | Para qué |
|---|---|
| Plan de pruebas | Raíz; variables globales |
| **Grupo de hilos** | Cuántos usuarios, cuánto tarda en subir la carga (*ramp-up*), cuánto dura |
| Valores por defecto HTTP | Servidor y puerto en un solo sitio |
| Gestor de cabeceras | `Content-Type`, `Authorization`... |
| **CSV Data Set** | Datos distintos por usuario (credenciales, productos) |
| Muestreador HTTP | Una petición |
| **Extractor JSON** | Guarda un valor de la respuesta (el id creado) para usarlo después (*correlación*) |
| **Aserciones** | Deciden si una respuesta es correcta (código, contenido) |
| **Temporizadores** | Pausas entre peticiones |
| Controlador de transacción | Agrupa pasos y mide el flujo completo |
| Listeners | Muestran o guardan resultados |

### Reglas que evitan errores típicos

1. **Un temporizador se aplica a todas las peticiones de su ámbito.** Si lo pones como hermano de tres peticiones, la
   pausa se ejecuta **tres veces**. Para retrasar solo una, cuélgalo de esa petición. Se detecta con la ley de Little: si el rendimiento medido es
   mucho menor que el previsto, las pausas se están multiplicando.
2. **Sin aserciones solo se detecta el error de red.** Un 200 con un cuerpo erróneo cuenta como éxito. Comprueba
   código y contenido relevante. Si un código "malo" es un resultado de negocio válido (402 pago rechazado), acéptalo
   expresamente con la aserción.
3. **Datos distintos por usuario.** Si todos piden lo mismo, las cachés falsean el resultado.
4. **GUI para diseñar y depurar; consola para medir.** La interfaz gráfica consume recursos y distorsiona el resultado.
   Los *listeners* pesados (árbol de resultados) se desactivan al medir.
5. **Parametriza** el servidor, la carga y la duración (`-Jhilos=50`) para reutilizar el plan.
6. **Calienta antes de medir** y descarta la fase de subida: los primeros segundos incluyen JIT, conexiones y cachés frías.
7. **El generador de carga no debe ser el cuello de botella.** En el curso JMeter y la tienda comparten máquina: sirve
   para aprender, **no** para sacar cifras de capacidad reales.

## 5. Ejecutar y evaluar

```bash
export JMETER_HOME=/ruta/a/apache-jmeter-5.6.3        # en Windows: set JMETER_HOME=C:\Tools\apache-jmeter-5.6.3
node rendimiento/herramientas/jmeter.mjs rendimiento/planes/06B-flujo-compra.jmx \
     --hilos 60 --subida 10 --duracion 40 --criterios "p95<=300,error<=1"
```

La herramienta del curso:
- Ejecuta JMeter en consola y genera el informe HTML.
- Calcula los percentiles por petición y en total.
- Evalúa los criterios y devuelve código de salida **0** (cumple), **1** (incumple) o **2** (error de ejecución).
  Ese código es lo que permite que un pipeline (módulo 09) rompa la construcción si el rendimiento empeora.
- `--barrido 10,40,80,120` ejecuta una serie de cargas crecientes y resume la curva.

Nota: el p99 puede diferir ligeramente del informe de JMeter, que interpola entre valores; la herramienta usa el
percentil por rango más cercano. p90, p95, media y rendimiento coinciden.

## 6. Interpretar los resultados

### La curva carga-latencia

```
rendimiento                latencia
    │      ┌──────── meseta   │                 /
    │     /                   │               /
    │    /                    │ ____________/   ← la "rodilla"
    └────────────── usuarios  └────────────────── usuarios
```

- **Zona lineal:** al doblar los usuarios se dobla el rendimiento y la latencia no cambia.
- **Rodilla:** el rendimiento deja de crecer y la latencia empieza a subir. Es la **capacidad** útil.
- **Saturación:** más usuarios solo añaden espera (la latencia crece casi en proporción). Si sigues, aparecen errores y timeouts.

### Cómo se localiza un cuello de botella: un experimento, no una intuición

1. **Observa** el síntoma (p. ej. 70 ms con un solo usuario).
2. **Compara** casos que aíslen la causa (con y sin autenticación; clave correcta e incorrecta; recurso estático).
3. **Formula una hipótesis** concreta y comprobable.
4. **Cambia una sola cosa** y vuelve a medir.
5. **Descarta** las hipótesis que no se confirman. Una medición que contradice tu idea vale más que la idea.

Un recurso saturado (CPU, base de datos, hilos, conexiones) produce siempre la misma firma: rendimiento plano y latencia creciente.

## 7. Rendimiento en el desarrollo

- Una prueba de **humo de rendimiento** (1 a 5 usuarios, 30 s) en cada integración detecta regresiones evidentes a coste bajo.
- La prueba de carga completa se ejecuta de forma programada (cada noche) en un entorno estable.
- Los criterios se guardan junto al plan, en el repositorio, para que el pipeline los aplique.
- Un resultado solo tiene sentido **comparado** con una línea base de la misma máquina y la misma carga.

## Errores frecuentes

- Medir con la interfaz gráfica abierta y listeners pesados.
- Usar la media como criterio.
- Un temporizador compartido que multiplica las pausas.
- Todos los usuarios con los mismos datos.
- Medir con generador y sistema bajo prueba en el mismo equipo y publicar las cifras como capacidad real.
- Subir la carga de golpe y sacar conclusiones de los primeros segundos.
- Cambiar tres cosas a la vez y no saber cuál mejoró el resultado.

## Preguntas de repaso

1. ¿Por qué un p95 de 300 ms puede ser aceptable y una media de 245 ms no?
2. Un plan tiene 50 usuarios y pausas de 1 s entre 3 peticiones de 100 ms. ¿Cuántas peticiones por segundo esperas?
3. ¿Qué firma tiene en la curva un recurso saturado?
4. ¿Por qué "≥ 20 peticiones/s" no es un buen criterio de aceptación?
5. Ves que una petición va lenta. ¿Qué haces antes de proponer una solución?
