# Módulo 01. Ejercicios

Material de apoyo: reglas RN-01 a RN-07 del [README](../../README.md), plantillas en `../../plantillas/`.
Estos ejercicios no necesitan ejecutar código; se entregan como documento o en las plantillas.

---

## Ejercicio 01-A (básico, 25 min). ¿En qué nivel lo pruebo?

Para cada comportamiento, indica el **nivel más bajo** en el que lo cubrirías (unitaria, integración,
API, E2E) y por qué. Compara con tu compañero.

| # | Comportamiento | Nivel | Justificación |
|---|---|---|---|
| 1 | Un cliente premium con 50 unidades recibe un 15 % de descuento | | |
| 2 | Un pedido guardado se recupera con los mismos datos de la base de datos | | |
| 3 | Un usuario sin autenticar recibe 401 al listar pedidos | | |
| 4 | Un usuario puede crear un pedido y verlo en la pantalla | | |
| 5 | El cálculo del envío internacional con express | | |
| 6 | Si la pasarela de pagos no responde, el pedido sigue en CREADO | | |
| 7 | La aplicación arranca y la página principal responde | | |
| 8 | Ana no puede ver los pedidos de Luis | | |

**Pregunta de cierre:** ¿qué pasaría si las 8 se hicieran como E2E con navegador?

---

## Ejercicio 01-B (básico, 30 min). Particiones y límites

Regla RN-01 (descuento). Completa la tabla.

1. Dibuja las particiones de equivalencia de `unidades` para cliente ESTÁNDAR y para PREMIUM.
2. Lista los valores límite de cada borde.
3. Cuántos casos de prueba necesitas en total si combinas ambos tipos de cliente con los valores límite.

Entrega: tabla `tipo | unidades | porcentaje esperado`. Debe tener al menos 20 filas y cubrir las
particiones inválidas.

---

## Ejercicio 01-C (intermedio, 45 min). Del requisito al caso de prueba

Requisito REQ-12: *"El cliente puede cancelar un pedido mientras no haya sido enviado."*

1. Escribe **4 escenarios** de aceptación en formato Dado/Cuando/Entonces con valores concretos.
   Deben incluir un caso negativo y uno que pruebe el límite (el último estado en el que todavía se puede cancelar).
2. Aplica la técnica de transiciones de estado para derivar todos los casos (cuántos son).
3. Rellena `plantillas/casos-de-prueba.csv` con los casos y `plantillas/matriz-trazabilidad.csv` conectando
   REQ-12 con cada caso.
4. Identifica cuántos de esos casos automatizarías y en qué nivel.

**Criterio de revisión:** cada escenario tiene un resultado esperado verificable; no hay escenarios duplicados;
la matriz no deja ningún caso sin requisito.

---

## Ejercicio 01-D (intermedio, 45 min). Tabla de decisión

Regla RN-02 (tarifa de envío). Sin mirar el código de la regla (solo su descripción):

1. Identifica todas las condiciones (peso, zona, express, subtotal).
2. Construye la tabla de decisión completa. Reduce las columnas que dan el mismo resultado.
3. Indica qué condiciones no son booleanas y qué valores límite aportan.
4. Elige 12 casos de prueba finales y explica por qué esos y no otros.

**Pista:** el envío gratuito depende de zona, express y subtotal a la vez. ¿Qué pasa con express y subtotal alto?

---

## Ejercicio 01-E (avanzado, trabajo autónomo, 60 min). Estrategia de pruebas con análisis de riesgo

Eres el responsable de calidad de la Tienda. Se acaba de aprobar la historia: *"Los clientes pagan con
tarjeta a través de la pasarela externa y reciben un correo de confirmación"*.

1. **Riesgos.** Identifica al menos 8 riesgos (negocio, técnicos, seguridad, datos). Puntúa cada uno
   en probabilidad (1-3) e impacto (1-3). Ordénalos por riesgo.
2. **Estrategia.** Para los 5 riesgos más altos, define: nivel de prueba, técnica de diseño de casos,
   si se automatiza y por qué (usa los 6 criterios de automatización).
3. **Plan.** Escribe una tabla con columnas: riesgo, prueba, nivel, automatizada (sí/no), cuándo se ejecuta
   (cada commit, cada noche, antes de liberar).
4. **Presupuesto.** Tienes 2 días de desarrollo para pruebas. ¿Qué dejas fuera y qué riesgo aceptas? Justifícalo.

**Entrega:** documento de 2 páginas. Un buen resultado separa claramente "lo que probaría con ilimitado
tiempo" de "lo que probaría con el tiempo que tengo".

---

## Ejercicio 01-F (extra, 30 min). Aplícalo a tu proyecto

Elige una funcionalidad de tu proyecto actual. Rellena para ella:

- 3 riesgos principales con su puntuación.
- Los niveles de prueba que hay hoy y los que faltan.
- 5 criterios de aceptación en formato Dado/Cuando/Entonces.
- Un caso que hoy solo se prueba a mano y que automatizarías, con tus razones.

Comparte con el grupo en 3 minutos.

---

## Ejercicio 01-G (extra, 20 min). Reporta un defecto

Con la Tienda arrancada, usa el usuario `ana` y crea un pedido de 12 unidades (cliente PREMIUM) con
precio 20,00. Después intenta enviarlo con `ana`. Observa la respuesta.

Escribe el informe del defecto (o del comportamiento esperado, si no es un defecto) con la plantilla
`plantillas/plantilla-defecto.md`. Decide: ¿es un defecto? ¿Cuál es la severidad?

