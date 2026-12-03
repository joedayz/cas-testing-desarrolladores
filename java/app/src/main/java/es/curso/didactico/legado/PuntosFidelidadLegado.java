package es.curso.didactico.legado;

/**
 * CODIGO HEREDADO (a proposito poco limpio). No se modifica hasta tener pruebas.
 *
 * Regla de negocio RN-07 (puntos de fidelidad), segun la especificacion funcional:
 * <ul>
 *   <li>1 punto por cada 10 EUR completos del total (se descartan decimales).</li>
 *   <li>Cliente "PREMIUM": los puntos anteriores se duplican.</li>
 *   <li>Primera compra: +50 puntos.</li>
 *   <li>Total mayor o IGUAL a 500 EUR: +100 puntos.</li>
 *   <li>Maximo 1000 puntos.</li>
 *   <li>Total menor o igual a 0: 0 puntos.</li>
 * </ul>
 * Incidencia INC-212: "los clientes que compran exactamente 500 EUR no reciben el bonus".
 */
public class PuntosFidelidadLegado {

    public int calcular(double total, String tipo, boolean primeraCompra) {
        int p = 0;
        if (total > 0) {
            p = (int) (total / 10);
            if (tipo != null) {
                if (tipo.equals("PREMIUM")) {
                    p = p * 2;
                }
            }
            if (primeraCompra == true) {
                p = p + 50;
            }
            if (total > 500) {
                p = p + 100;
            }
            if (p > 1000) {
                p = 1000;
            }
        } else {
            p = 0;
        }
        return p;
    }
}
