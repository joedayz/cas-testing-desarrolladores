# Módulo 01. Fundamentos y estrategia de testing

Duración: 3 h (aprox. 1 h 15 min de teoría y 1 h 45 min de práctica).

## Objetivos

Al terminar el módulo el alumno sabe:
- Elegir qué probar y con qué profundidad según riesgo y criticidad.
- Distinguir los niveles de prueba y decidir en cuál conviene cubrir cada comportamiento.
- Aplicar cuatro técnicas de diseño de casos y derivar casos de una regla de negocio.
- Redactar criterios de aceptación comprobables y trazarlos hasta los casos de prueba.

## 1. Por qué se prueba

Probar no demuestra que no hay defectos: reduce el riesgo de que un defecto llegue a producción y
reduce el coste de encontrarlo. Un defecto detectado en el diseño cuesta menos que uno detectado en
producción, porque cada fase posterior añade trabajo y personas implicadas.

Una prueba útil responde a una pregunta concreta: *si este comportamiento se rompe, ¿lo detectaré?*
Una prueba que nunca puede fallar no aporta información.

Términos que se usan en todo el curso:

| Término | Significado |
|---|---|
| Defecto (bug) | Error en el código o la configuración |
| Fallo | Comportamiento incorrecto observado cuando el defecto se ejecuta |
| Caso de prueba | Condiciones previas, entradas, pasos y resultado esperado |
| Oráculo | Lo que permite saber si el resultado es correcto (especificación, regla, contrato) |
| Regresión | Algo que funcionaba y deja de funcionar tras un cambio |

## 2. Selección del enfoque según riesgo

No se prueba todo igual. El esfuerzo se reparte según el riesgo:

```
riesgo = probabilidad de fallo x impacto del fallo
```

Factores que aumentan la **probabilidad**: código nuevo o muy modificado, lógica compleja, muchas
dependencias, equipo con poca experiencia en esa área, historial de defectos.

Factores que aumentan el **impacto**: dinero, datos personales, seguridad, obligaciones legales,
número de usuarios afectados, dificultad para corregir en producción.

Matriz de decisión práctica:

| Impacto \ Probabilidad | Baja | Media | Alta |
|---|---|---|---|
| **Alto** | Pruebas dirigidas | Pruebas en varios niveles | Pruebas exhaustivas y revisión |
| **Medio** | Una prueba por regla | Pruebas dirigidas | Pruebas en varios niveles |
| **Bajo** | Sin pruebas dedicadas | Una prueba por regla | Pruebas dirigidas |

Ejemplo en la Tienda: el cálculo de importes (RN-01, RN-02) y el cobro tienen impacto alto
(dinero) y lógica con condiciones; merecen pruebas exhaustivas. El texto de un mensaje en pantalla
tiene impacto bajo; basta una comprobación.

## 3. Niveles de prueba

| Nivel | Qué verifica | Dependencias reales | Velocidad |
|---|---|---|---|
| **Unitaria** | Una clase o función con sus reglas | Ninguna | Milisegundos |
| **Componente** | Un módulo completo aislado de lo externo | Solo internas | Decenas de ms |
| **Integración** | Que dos partes reales funcionan juntas (BD, servicio, cola) | Las que se integran | Segundos |
| **API / contrato** | Que el servicio cumple su interfaz pública | La aplicación arrancada | Segundos |
| **Funcional** | Que un caso de uso cumple el criterio de aceptación | Normalmente toda | Segundos a minutos |
| **Extremo a extremo (E2E)** | Un flujo de usuario completo, con navegador | Todo el sistema | Decenas de segundos |
| **Smoke (humo)** | Que lo imprescindible arranca y responde | Sistema desplegado | Segundos |
| **Regresión** | Que lo que funcionaba sigue funcionando | Según nivel | Variable |

Smoke y regresión no son niveles sino **propósitos**: una batería de regresión puede estar formada
por pruebas unitarias, de API y E2E.

## 4. Pirámide de testing y criterios de automatización

```
          /\        pocas, lentas, caras, frágiles   (E2E)
         /  \
        /----\      algunas                           (API, integración)
       /      \
      /--------\    muchas, rápidas, baratas          (unitarias)
```

Más pruebas en la base porque son rápidas, precisas al señalar el fallo y baratas de mantener.
La alternativa mal llamada "cono de helado" (muchas pruebas manuales y E2E, pocas unitarias)
produce ciclos lentos y pruebas inestables.

**Regla de decisión:** cubre cada comportamiento en el nivel **más bajo** que pueda detectar el
fallo. Las pruebas de niveles superiores comprueban que las piezas están bien conectadas, no que
cada regla es correcta.

Criterios para automatizar una prueba (cuantos más se cumplan, más conviene):

1. Se repetirá muchas veces (regresión, cada cambio).
2. El resultado es objetivo y comprobable por máquina.
3. Cubre una funcionalidad crítica o de riesgo alto.
4. Es estable: el comportamiento y la interfaz cambian poco.
5. Manualmente es lento, tedioso o propenso a error.
6. Necesita muchas combinaciones de datos.

No conviene automatizar: algo que se ejecutará una sola vez, una interfaz que cambia cada semana,
una comprobación subjetiva (¿se ve bien?) o un flujo cuya preparación cuesta más que ejecutarlo a mano.

## 5. Técnicas de diseño de casos

Probar "unos cuantos valores" al azar deja huecos. Estas técnicas dan cobertura sistemática.

### 5.1 Particiones de equivalencia

Se dividen las entradas en grupos en los que el sistema debería comportarse igual. Basta un valor por grupo.

RN-01 (unidades, cliente estándar):

| Partición | Rango | Valor representativo | Resultado |
|---|---|---|---|
| Inválida | ≤ 0 | -3 | Error |
| Sin descuento | 1 a 9 | 5 | 0 % |
| Descuento medio | 10 a 49 | 25 | 5 % |
| Descuento alto | ≥ 50 | 80 | 10 % |

Se prueban también las particiones inválidas: el comportamiento ante errores es parte de la especificación.

### 5.2 Valores límite

Los defectos se concentran en los bordes (`>` frente a `>=`). Se prueba el valor del borde y sus vecinos.

Para RN-01: 0, 1, 9, 10, 11, 49, 50, 51. El valor 10 distingue `>= 10` de `> 10`.

### 5.3 Tablas de decisión

Cuando el resultado depende de combinaciones de condiciones, se enumeran en una tabla.
RN-02 (tarifa de envío), simplificada a condiciones de recargo:

| Condición | R1 | R2 | R3 | R4 |
|---|---|---|---|---|
| Zona internacional | no | no | sí | sí |
| Express | no | sí | no | sí |
| **Recargo** | ninguno | +6 | x3 | x3 y +6 |

Cada columna es un caso de prueba. Con N condiciones booleanas hay hasta 2^N columnas; se
reducen combinando columnas que producen el mismo resultado independientemente de una condición.

### 5.4 Transiciones de estado

Cuando el comportamiento depende del historial (el estado actual), se modela el diagrama y se prueba:
cada transición válida, y los intentos de transiciones **no permitidas**.

RN-03:

```
CREADO --pagar--> PAGADO --enviar--> ENVIADO --entregar--> ENTREGADO
   |                 |
   +--cancelar-------+--> CANCELADO
```

5 estados x 4 acciones = 20 combinaciones: 5 válidas y 15 inválidas. Un error frecuente es probar
solo las 5 válidas.

### Cómo elegir la técnica

| Si la regla depende de... | Usa |
|---|---|
| Un valor numérico o rangos | Partición + valores límite |
| Varias condiciones combinadas | Tabla de decisión |
| El estado previo | Transiciones de estado |
| Todo lo anterior | Combinar: tabla para combinaciones, límites en cada rango |

## 6. Criterios de aceptación

Un criterio de aceptación dice **cuándo una historia está terminada**, en términos que se pueden comprobar.
Buenos criterios son específicos, medibles e independientes de la implementación.

Formato Dado / Cuando / Entonces (Gherkin):

```gherkin
Escenario: Cliente premium con 12 unidades recibe 10 % de descuento
  Dado un cliente PREMIUM
  Y un pedido de 12 unidades a 20,00 EUR cada una
  Cuando crea el pedido
  Entonces el descuento es de 24,00 EUR
  Y el total es de 216,00 EUR
```

Reglas de redacción:
- Un escenario por comportamiento. Si lleva "y además", son dos escenarios.
- Con valores concretos, no "un importe alto".
- Sin detalles de interfaz ("pulsa el botón azul") salvo que sean parte del requisito.
- Incluye los casos negativos y los límites, no solo el camino feliz.

## 7. Gestión de pruebas y trazabilidad

La **trazabilidad** conecta: requisito → criterio de aceptación → caso de prueba → resultado → defecto.
Permite responder: ¿está cubierto este requisito? ¿Qué requisitos se ven afectados si falla esta prueba?

| Módulo en OpenText ALM / Quality Center | Qué contiene | Equivalente en las plantillas del curso |
|---|---|---|
| Requirements | Requisitos y su cobertura | `matriz-trazabilidad.csv` |
| Test Plan | Casos de prueba diseñados | `casos-de-prueba.csv` |
| Test Lab | Ejecuciones y resultados | columnas de ejecución |
| Defects | Incidencias | `plantilla-defecto.md` |

Los mismos conceptos existen en cualquier herramienta de gestión de pruebas. Lo que cambia es la interfaz.

Estados habituales de un caso: Diseñado → Listo → Ejecutado (Pasado / Fallado / Bloqueado) → Cerrado.
Un defecto bien reportado incluye: título concreto, pasos para reproducir, resultado esperado, resultado
obtenido, entorno, severidad y evidencia.

## Errores frecuentes

- Probar solo el camino feliz.
- Automatizar todo por la interfaz de usuario.
- Medir la calidad por el número de pruebas.
- Criterios de aceptación ambiguos ("rápido", "usable") sin un número.
- Casos de prueba sin resultado esperado.

## Preguntas de repaso

1. ¿Por qué se prueba una regla de cálculo de importes en el nivel unitario y no por la interfaz?
2. ¿Qué diferencia hay entre una prueba de humo y una de regresión?
3. Para `unidades >= 50` ¿qué valores probarías y por qué?
4. ¿Qué técnica usarías para la regla "un pedido enviado no se puede cancelar"?
5. Reescribe "el sistema debe responder rápido" como criterio de aceptación comprobable.
