package es.ilerna.psp.gmm.procesos;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Registro centralizado en memoria de todas las ejecuciones de subprocesos.
 * Compartido entre el Ejecutor, el Control de Ciclo de Vida (M03) y la consulta del menú principal (Opción 8).
 */
public final class HistorialProcesos {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final List<ResultadoProceso> REGISTROS = new CopyOnWriteArrayList<>();

    private HistorialProcesos() {
    }

    public static void registrar(ResultadoProceso resultado) {
        if (resultado != null) {
            REGISTROS.add(resultado);
        }
    }

    public static List<ResultadoProceso> obtenerTodos() {
        return Collections.unmodifiableList(REGISTROS);
    }

    public static boolean estaVacio() {
        return REGISTROS.isEmpty();
    }

    public static void limpiar() {
        REGISTROS.clear();
    }

    public static void mostrarHistorial() {
        System.out.println("\n==================== HISTORIAL DE EJECUCIONES ====================");
        if (REGISTROS.isEmpty()) {
            System.out.println("No hay ejecuciones registradas todavia en esta sesion.");
            System.out.println("==================================================================");
            return;
        }

        int completados = 0;
        int conIncidencias = 0;

        System.out.printf("%-4s | %-8s | %-10s | %-9s | %-8s | %-15s | %s%n",
                "#", "PID", "INICIO-FIN", "DURACION", "EXIT", "ESTADO", "COMANDO");
        System.out.println("-".repeat(95));

        for (int i = 0; i < REGISTROS.size(); i++) {
            ResultadoProceso r = REGISTROS.get(i);

            if (r.esExitoso()) {
                completados++;
            } else {
                conIncidencias++;
            }

            String pidTexto = r.getPid() > 0 ? String.valueOf(r.getPid()) : "N/A";
            String tramoHora = (r.getInicio() != null && r.getFin() != null)
                    ? r.getInicio().format(FORMATO_HORA) + "-" + r.getFin().format(FORMATO_HORA)
                    : "N/A";
            String duracionTexto = r.getDuracionMs() + " ms";
            String exitTexto = r.getCodigoSalida() != null ? String.valueOf(r.getCodigoSalida()) : "-";

            System.out.printf("%-4d | %-8s | %-10s | %-9s | %-8s | %-15s | %s%n",
                    (i + 1),
                    pidTexto,
                    tramoHora,
                    duracionTexto,
                    exitTexto,
                    r.getEstado(),
                    acortar(r.getComandoFormateado(), 38));
        }

        System.out.println("-".repeat(95));
        System.out.printf("Total: %d | Completados sin error: %d | Con incidencias (error/timeout/cancelado): %d%n",
                REGISTROS.size(), completados, conIncidencias);
        System.out.println("==================================================================");
    }

    private static String acortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
    }
}