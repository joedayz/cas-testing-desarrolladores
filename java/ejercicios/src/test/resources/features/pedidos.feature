# language: es
Característica: Ciclo de vida de un pedido en la Tienda
  Como cliente de la Tienda
  quiero que mi pedido tenga el importe correcto y siga las reglas de cada estado
  para pagar lo que corresponde y que nadie más pueda tocar mi pedido

  # Escenarios de ejemplo (ya funcionan con los pasos de PasosTienda.java)

  Escenario: Un cliente premium con 12 unidades recibe un 10 % de descuento
    Cuando "ana" crea un pedido de 12 unidades a 20,00 para un cliente PREMIUM
    Entonces el pedido está en estado CREADO
    Y el descuento es 24,00

  Escenario: Pagar un pedido lo deja en estado PAGADO
    Dado que existe un pedido de ana en estado CREADO
    Cuando "ana" intenta pagar el pedido
    Entonces la respuesta es 200
    Y el pedido está en estado PAGADO

  # PARTE B: este escenario necesita los pasos "el envío es" y "el total es" (están pendientes en PasosTienda.java)

  Escenario: Un pedido nacional de 2 unidades a 20,00 cuesta 44,00
    Cuando "ana" crea un pedido con los datos habituales
    Entonces el descuento es 0,00
    Y el envío es 4,00
    Y el total es 44,00

  # PARTE A: añade aquí los escenarios del enunciado (ejercicios.md, ejercicio 07-I)
