package es.ilerna.psp.gmm.procesos;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Encapsula toda la información resultante de ejecutar un subproceso:
 * comando, directorio, tiempos, PID, salida estándar, errores y estado final.
 */
public class ResultadoProceso {

    public enum Estado {
        COMPLETADO,
        ERROR_INICIO,
        ERROR_EJECUCION,
        TIMEOUT,
        CANCELADO
    }

    //PROPIEDADES
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final long pid;
    private final List<String> comando;

    private final String directorioTrabajo;
    private final LocalDateTime inicio;
    private final LocalDateTime fin;
    private final Integer codigoSalida;

    private final String salidaEstandar;
    private final String salidaError;
    private final Estado estado;
    private final String mensajeDiagnostico;

    public ResultadoProceso(long pid,
                            List<String> comando,
                            String directorioTrabajo,
                            LocalDateTime inicio,
                            LocalDateTime fin,
                            Integer codigoSalida,
                            String salidaEstandar,
                            String salidaError,
                            Estado estado,
                            String mensajeDiagnostico) {
        this.pid = pid;
        this.comando = List.copyOf(comando);
        this.directorioTrabajo = directorioTrabajo;
        this.inicio = inicio;
        this.fin = fin;
        this.codigoSalida = codigoSalida;
        this.salidaEstandar = salidaEstandar != null ? salidaEstandar : "";
        this.salidaError = salidaError != null ? salidaError : "";
        this.estado = estado;
        this.mensajeDiagnostico = mensajeDiagnostico != null ? mensajeDiagnostico : "";
    }

    public void imprimirResumen() {
        System.out.println("\n---- RESULTADO DE EJECUCION ---");
        System.out.println("Comando : " + getComandoFormateado());
        System.out.println("Directorio : " + directorioTrabajo);
        System.out.println("PID : " + (pid > 0 ? pid : "(no asignado)"));
        if (inicio != null && fin != null) {
            System.out.println("Inicio/Fin : " + inicio.format(FORMATO_HORA) + "-> " + fin.format(FORMATO_HORA)
                    + "(" + getDuracionMs() + "ms)");
        }
        System.out.println("Estado : " + estado);
        System.out.println("Codigo de salida : " + (codigoSalida != null ? codigoSalida : "(sin codigo)"));
        if (!mensajeDiagnostico.isBlank()) {
            System.out.println("Diagnostico : " + mensajeDiagnostico);

        }
        if (!salidaEstandar.isBlank()) {
            System.out.println(" \n[SALIDA ESTANDAR]");
            System.out.println(salidaEstandar.stripTrailing());
        }
        if (!salidaError.isBlank()) {
            System.out.println("\n[SALIDA ERROR]");
            System.out.println(salidaError.stripTrailing());
        }
        System.out.println("---------------------------------------");

    }

    /**
     * GETTER DE PROPIEDADES DE CLASE
     */
    public long getPid() {
        return pid;
    }

    public List<String> getComando() {
        return comando;
    }

    public String getComandoFormateado() {
        return String.join(" ", comando);
    }

    public String getDirectorioTrabajo() {
        return directorioTrabajo;
    }

    public long getDuracionMs() {
        if (inicio == null || fin == null) {
            return 0;
        }
        return Duration.between(inicio, fin).toMillis();
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public Integer getCodigoSalida() {
        return codigoSalida;
    }

    public String getSalidaEstandar() {
        return salidaEstandar;
    }

    public String getSalidaError() {
        return salidaError;
    }

    public Estado getEstado() {
        return estado;
    }

    public String getMensajeDiagnostico() {
        return mensajeDiagnostico;
    }

    public boolean esExitoso() {
        return estado == Estado.COMPLETADO && codigoSalida != null && codigoSalida == 0;
    }
}
