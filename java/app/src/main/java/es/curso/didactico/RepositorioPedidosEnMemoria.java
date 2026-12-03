package es.curso.didactico;

import es.curso.tienda.dominio.EstadoPedido;
import es.curso.tienda.dominio.Pedido;
import es.curso.tienda.dominio.PedidoRepository;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * FAKE: repositorio funcional en memoria. Se construye con un proxy porque JpaRepository tiene decenas de
 * metodos. Solo implementa save, findById, findAll, findByCliente y findByEstado.
 * Util para pruebas rapidas de servicio; NO sustituye a probar contra una base de datos real (modulo 04).
 */
public final class RepositorioPedidosEnMemoria {

    private RepositorioPedidosEnMemoria() {
    }

    public static PedidoRepository crear() {
        Map<Long, Pedido> datos = new LinkedHashMap<>();
        AtomicLong secuencia = new AtomicLong();
        return (PedidoRepository) Proxy.newProxyInstance(
                PedidoRepository.class.getClassLoader(),
                new Class<?>[]{PedidoRepository.class},
                (proxy, metodo, args) -> {
                    if (metodo.getDeclaringClass() == Object.class) {
                        return switch (metodo.getName()) {
                            case "toString" -> "RepositorioPedidosEnMemoria";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> throw new UnsupportedOperationException(metodo.getName());
                        };
                    }
                    int n = args == null ? 0 : args.length;
                    switch (metodo.getName()) {
                        case "save" -> {
                            Pedido p = (Pedido) args[0];
                            if (p.getId() == null) {
                                asignarId(p, secuencia.incrementAndGet());
                            }
                            datos.put(p.getId(), p);
                            return p;
                        }
                        case "findById" -> {
                            return Optional.ofNullable(datos.get((Long) args[0]));
                        }
                        case "findAll" -> {
                            if (n == 0) {
                                return new ArrayList<>(datos.values());
                            }
                        }
                        case "findByCliente" -> {
                            List<Pedido> r = new ArrayList<>();
                            datos.values().stream().filter(p -> p.getCliente().equals(args[0])).forEach(r::add);
                            return r;
                        }
                        case "findByEstado" -> {
                            List<Pedido> r = new ArrayList<>();
                            datos.values().stream().filter(p -> p.getEstado() == (EstadoPedido) args[0]).forEach(r::add);
                            return r;
                        }
                        default -> { }
                    }
                    throw new UnsupportedOperationException("El fake no implementa " + metodo.getName());
                });
    }

    private static void asignarId(Pedido p, long id) throws ReflectiveOperationException {
        Field f = Pedido.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(p, id);
    }
}
