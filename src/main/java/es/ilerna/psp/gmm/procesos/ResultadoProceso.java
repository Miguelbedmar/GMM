package es.ilerna.psp.gmm.procesos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

}
