import { readFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import Ajv from 'ajv';
import type { EstadoPedido } from '../src/dominio/tipos';

const CLAVES: Record<string, string> = { ana: 'ana123', luis: 'luis123', admin: 'admin123' };

export interface Respuesta {
  estado: number;
  /** Cuerpo interpretado como JSON (undefined si no lo es o esta vacio). */
  json: any;
  /** Cuerpo sin interpretar. */
  texto: string;
  cabeceras: Headers;
}

export type Cuerpo = Record<string, unknown>;

/** Cuerpo de un pedido valido: 2 x 20,00, 1 kg, nacional, cliente estandar -> total 44,00. */
export function pedidoValido(): Cuerpo {
  return { producto: 'Teclado', unidades: 2, precioUnitario: 20.0, pesoKg: 1.0, zona: 'NACIONAL', express: false, tipoCliente: 'ESTANDAR' };
}

/**
 * Cliente reutilizable de la API de la tienda: concentra la URL base, la autenticacion y las operaciones habituales
 * para que las pruebas lean como escenarios y no repitan detalles de HTTP.
 */
export class TiendaApi {
  constructor(private readonly base: string) {}

  async llamar(usuario: string | null, metodo: string, ruta: string, opciones: { cuerpo?: unknown; cabeceras?: Record<string, string>; clave?: string } = {}): Promise<Respuesta> {
    const cabeceras: Record<string, string> = { ...opciones.cabeceras };
    if (usuario !== null) {
      const clave = opciones.clave ?? CLAVES[usuario];
      cabeceras.Authorization = 'Basic ' + Buffer.from(`${usuario}:${clave}`).toString('base64');
    }
    let body: string | undefined;
    if (opciones.cuerpo !== undefined) {
      body = typeof opciones.cuerpo === 'string' ? opciones.cuerpo : JSON.stringify(opciones.cuerpo);
      cabeceras['Content-Type'] ??= 'application/json';
    }
    const r = await fetch(`${this.base}${ruta}`, { method: metodo, headers: cabeceras, body });
    const texto = await r.text();
    let json: unknown;
    try { json = texto ? JSON.parse(texto) : undefined; } catch { json = undefined; }
    return { estado: r.status, json, texto, cabeceras: r.headers };
  }

  crear(usuario: string, cuerpo: Cuerpo) { return this.llamar(usuario, 'POST', '/api/pedidos', { cuerpo }); }
  obtener(usuario: string, id: number) { return this.llamar(usuario, 'GET', `/api/pedidos/${id}`); }
  listar(usuario: string) { return this.llamar(usuario, 'GET', '/api/pedidos'); }
  accion(usuario: string, id: number, accion: string) { return this.llamar(usuario, 'POST', `/api/pedidos/${id}/${accion}`); }

  /** Crea un pedido valido y devuelve su id (comprobando que el servidor responde 201). */
  async crearPedido(usuario: string, cuerpo: Cuerpo = pedidoValido()): Promise<number> {
    const r = await this.crear(usuario, cuerpo);
    if (r.estado !== 201) throw new Error(`crearPedido: se esperaba 201 y llego ${r.estado}: ${r.texto}`);
    return r.json.id;
  }

  /** Lleva un pedido nuevo de ana al estado indicado usando solo la API (quien puede, en cada paso). */
  async pedidoEnEstado(estado: EstadoPedido): Promise<number> {
    const id = await this.crearPedido('ana');
    const pasos: Record<EstadoPedido, [string, string][]> = {
      CREADO: [],
      PAGADO: [['ana', 'pagar']],
      ENVIADO: [['ana', 'pagar'], ['admin', 'enviar']],
      ENTREGADO: [['ana', 'pagar'], ['admin', 'enviar'], ['admin', 'entregar']],
      CANCELADO: [['ana', 'cancelar']],
    };
    for (const [quien, accion] of pasos[estado]) {
      const r = await this.accion(quien, id, accion);
      if (r.estado !== 200) throw new Error(`pedidoEnEstado(${estado}): ${accion} devolvio ${r.estado}`);
    }
    return id;
  }
}

// ---- Validacion contra el contrato (esquemas JSON compartidos con la pista Java) ----

const DIR_CONTRATO = resolve(dirname(fileURLToPath(import.meta.url)), '../../contrato');
const ajv = new Ajv({ strict: false });
const validadores = new Map<string, ReturnType<typeof ajv.compile>>();

/** Devuelve la lista de problemas (vacia si el dato cumple el esquema). nombre: 'pedido' o 'error'. */
export function incumplimientos(nombre: 'pedido' | 'error', datos: unknown): string[] {
  let validar = validadores.get(nombre);
  if (!validar) {
    validar = ajv.compile(JSON.parse(readFileSync(resolve(DIR_CONTRATO, `${nombre}.schema.json`), 'utf8')));
    validadores.set(nombre, validar);
  }
  validar(datos);
  return (validar.errors ?? []).map((e) => `${e.instancePath || '/'} ${e.message}`);
}
