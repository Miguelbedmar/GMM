package es.ilerna.psp.gmm.planificacion;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de proceso para el simulador de planificación de CPU (M7.1 y M7.3).
 * Prioridad: el valor numérico 1 representa la prioridad más alta.
 */
public class ProcesoPlanificacion {

    private final String id;
    private final int tiempoLlegada;
    private final int rafagaCpu;
    private final int prioridad;

    // Estado dinámico durante la simulación
    private int tiempoRestante;
    private Integer tiempoPrimeraEjecucion;
    private Integer tiempoFinalizacion;

    public ProcesoPlanificacion(String id, int tiempoLlegada, int rafagaCpu, int prioridad) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador del proceso no puede estar vacio.");
        }
        if (tiempoLlegada < 0) {
            throw new IllegalArgumentException("El tiempo de llegada no puede ser negativo (" + id + ").");
        }
        if (rafagaCpu <= 0) {
            throw new IllegalArgumentException("La rafaga de CPU debe ser mayor que cero (" + id + ").");
        }
        if (prioridad < 1) {
            throw new IllegalArgumentException("La prioridad debe ser >= 1, siendo 1 la mas alta (" + id + ").");
        }

        this.id = id.trim();
        this.tiempoLlegada = tiempoLlegada;
        this.rafagaCpu = rafagaCpu;
        this.prioridad = prioridad;
        reiniciar();
    }

    public ProcesoPlanificacion(String id, int tiempoLlegada, int rafagaCpu) {
        this(id, tiempoLlegada, rafagaCpu, 1);
    }

    public void reiniciar() {
        this.tiempoRestante = this.rafagaCpu;
        this.tiempoPrimeraEjecucion = null;
        this.tiempoFinalizacion = null;
    }

    public ProcesoPlanificacion clonar() {
        return new ProcesoPlanificacion(id, tiempoLlegada, rafagaCpu, prioridad);
    }

    public static List<ProcesoPlanificacion> clonarLista(List<ProcesoPlanificacion> originales) {
        List<ProcesoPlanificacion> copia = new ArrayList<>(originales.size());
        for (ProcesoPlanificacion p : originales) {
            copia.add(p.clonar());
        }
        return copia;
    }

    public void registrarEjecucionEn(int instanteActual) {
        if (this.tiempoPrimeraEjecucion == null) {
            this.tiempoPrimeraEjecucion = instanteActual;
        }
        this.tiempoRestante--;
    }

    public boolean estaTerminado() {
        return this.tiempoRestante == 0;
    }

    /**
     * T_retorno = T_finalización - T_llegada
     */
    public int getTiempoRetorno() {
        if (tiempoFinalizacion == null) {
            return 0;
        }
        return tiempoFinalizacion - tiempoLlegada;
    }

    /**
     * T_espera = T_retorno - T_ráfaga
     */
    public int getTiempoEspera() {
        return getTiempoRetorno() - rafagaCpu;
    }

    /**
     * T_respuesta = T_primera_ejecución - T_llegada
     */
    public int getTiempoRespuesta() {
        if (tiempoPrimeraEjecucion == null) {
            return 0;
        }
        return tiempoPrimeraEjecucion - tiempoLlegada;
    }

    public String getId() {
        return id;
    }

    public int getTiempoLlegada() {
        return tiempoLlegada;
    }

    public int getRafagaCpu() {
        return rafagaCpu;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public int getTiempoRestante() {
        return tiempoRestante;
    }

    public Integer getTiempoPrimeraEjecucion() {
        return tiempoPrimeraEjecucion;
    }

    public Integer getTiempoFinalizacion() {
        return tiempoFinalizacion;
    }

    public void setTiempoFinalizacion(int tiempoFinalizacion) {
        this.tiempoFinalizacion = tiempoFinalizacion;
    }
}