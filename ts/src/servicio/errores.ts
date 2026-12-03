export class PedidoNoEncontradoError extends Error {
  constructor(id: number) { super(`Pedido ${id} no encontrado`); this.name = 'PedidoNoEncontradoError'; }
}
export class AccesoDenegadoError extends Error {
  constructor() { super('No tiene permiso sobre este pedido'); this.name = 'AccesoDenegadoError'; }
}
export class PagoRechazadoError extends Error {
  constructor(id: number | undefined) { super(`El pago del pedido ${id} fue rechazado`); this.name = 'PagoRechazadoError'; }
}
export class PasarelaNoDisponibleError extends Error {
  constructor() { super('La pasarela de pagos no esta disponible'); this.name = 'PasarelaNoDisponibleError'; }
}
