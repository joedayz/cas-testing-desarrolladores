# language: es
Característica: Cancelar un pedido
  Como cliente
  Quiero cancelar mi pedido mientras no se haya enviado
  Para no recibir algo que ya no necesito

  Escenario: Cancelar un pedido recién creado
    Dado un pedido en estado CREADO
    Cuando el cliente solicita cancelarlo
    Entonces el pedido pasa a estado CANCELADO

  Escenario: No se puede cancelar un pedido enviado
    Dado un pedido en estado ENVIADO
    Cuando el cliente solicita cancelarlo
    Entonces el sistema responde con un error de estado inválido
    Y el pedido sigue en estado ENVIADO
