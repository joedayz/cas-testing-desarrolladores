// UI minima de la tienda. Pensada para practicar Selenium: usa data-testid estables.
// Con ?lento=1 los resultados tardan 800 ms en pintarse (sirve para practicar esperas).
let auth = null;
const lento = new URLSearchParams(location.search).get('lento') === '1';
const $ = (id) => document.getElementById(id);

function cabeceras() {
  return { 'Content-Type': 'application/json', 'Authorization': auth };
}

function mostrar(texto, esError) {
  const m = $('mensaje');
  m.textContent = texto;
  m.className = esError ? 'error' : 'ok';
}

async function entrar() {
  auth = 'Basic ' + btoa($('usuario').value + ':' + $('clave').value);
  const r = await fetch('/api/pedidos', { headers: cabeceras() });
  if (r.status === 401) {
    auth = null;
    $('sesion').textContent = 'Credenciales incorrectas';
    $('sesion').className = 'error';
    return;
  }
  $('sesion').textContent = 'Sesion: ' + $('usuario').value;
  $('sesion').className = 'ok';
  $('panel-nuevo').hidden = false;
  pintar(await r.json());
}

async function crear() {
  const cuerpo = {
    producto: $('producto').value,
    unidades: Number($('unidades').value),
    precioUnitario: Number($('precio').value),
    pesoKg: Number($('peso').value),
    zona: $('zona').value,
    express: $('express').checked,
    tipoCliente: $('tipo').value,
  };
  const r = await fetch('/api/pedidos', { method: 'POST', headers: cabeceras(), body: JSON.stringify(cuerpo) });
  if (!r.ok) {
    mostrar('Error: datos de pedido no validos', true);
    return;
  }
  const p = await r.json();
  mostrar('Pedido ' + p.id + ' creado', false);
  recargar();
}

async function accion(id, nombre) {
  const r = await fetch('/api/pedidos/' + id + '/' + nombre, { method: 'POST', headers: cabeceras() });
  if (!r.ok) {
    const e = await r.json().catch(() => ({ mensaje: 'Error ' + r.status }));
    mostrar('Error: ' + e.mensaje, true);
  } else {
    mostrar('Pedido ' + id + ': ' + nombre + ' correcto', false);
  }
  recargar();
}

async function recargar() {
  const r = await fetch('/api/pedidos', { headers: cabeceras() });
  pintar(await r.json());
}

function pintar(pedidos) {
  const dibujar = () => {
    $('filas').innerHTML = pedidos.map((p) =>
      `<tr data-testid="fila-${p.id}">
         <td>${p.id}</td><td>${p.producto}</td>
         <td data-testid="total-${p.id}">${p.total.toFixed(2)}</td>
         <td data-testid="estado-${p.id}">${p.estado}</td>
         <td><button data-testid="pagar-${p.id}" onclick="accion(${p.id},'pagar')">Pagar</button>
             <button data-testid="cancelar-${p.id}" onclick="accion(${p.id},'cancelar')">Cancelar</button></td>
       </tr>`).join('');
  };
  lento ? setTimeout(dibujar, 800) : dibujar();
}

$('btn-entrar').addEventListener('click', entrar);
$('btn-crear').addEventListener('click', crear);
