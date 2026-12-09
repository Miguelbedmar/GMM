package es.ilerna.psp.gmm.planificacion;

import es.ilerna.psp.gmm.util.Consola;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Módulo 07: Simulador de Algoritmos de Planificación de CPU.
 * Soporta FCFS, SJF, SRTF, Round Robin, Prioridades sin expropiación y Prioridades con expropiación.
 */
public class SimuladorPlanificacion {

    private static final Path DIR_EVIDENCIAS = Path.of("src", "evidencias");

    /**
     * Representa un tramo continuo de ejecución (o inactividad) en el diagrama de Gantt.
     */
    private record TramoGantt(String etiqueta, int inicio, int fin, boolean inactivo, boolean interrumpido) {
    }

    /**
     * Encapsula el resultado completo de simular un algoritmo sobre un conjunto de procesos.
     */
    private record ResultadoSimulacion(
            String nombreAlgoritmo,
            List<ProcesoPlanificacion> procesos,
            List<TramoGantt> gantt,
            double mediaRetorno,
            double mediaEspera,
            double mediaRespuesta,
            int cambiosProceso
    ) {
    }

    public void iniciarMenu() {
        int opcion;
        do {
            System.out.println("\n== SIMULADOR DE PLANIFICACION DE CPU (MODULO 07) ==");
            System.out.println("[1] Ejecutar Banco de Pruebas Oficial (Pruebas 01 a 08 + 2 propias)");
            System.out.println("[2] Seleccionar una prueba concreta del Banco de Pruebas");
            System.out.println("[3] Comparar todos los algoritmos sobre un conjunto de procesos");
            System.out.println("[4] Introducir procesos manualmente y simular");
            System.out.println("[5] Exportar los 8 ejercicios + 2 propios a src/evidencias/");
            System.out.println("[0] Volver al menu principal\n");

            opcion = Consola.leerNumeroEntero("Seleccione una opcion: ", 0, 5);

            switch (opcion) {
                case 1 -> {
                    ejecutarTodasLasPruebas();
                    Consola.pausa();
                }
                case 2 -> {
                    ejecutarPruebaIndividual();
                    Consola.pausa();
                }
                case 3 -> {
                    ejecutarComparadorInteractivo();
                    Consola.pausa();
                }
                case 4 -> {
                    ejecutarEntradaManual();
                    Consola.pausa();
                }
                case 5 -> {
                    exportarEvidenciasPlanificacion();
                    Consola.pausa();
                }
            }
        } while (opcion != 0);
    }

    // ==================== BANCO DE PRUEBAS (M7.5) ====================

    private void ejecutarTodasLasPruebas() {
        StringBuilder sb = new StringBuilder();
        for (int num = 1; num <= 10; num++) {
            sb.append(ejecutarCasoPrueba(num));
        }
        System.out.println(sb);
    }

    private void ejecutarPruebaIndividual() {
        System.out.println("\n--- BANCO DE PRUEBAS DISPONIBLE ---");
        System.out.println("[1] Prueba 01: FCFS -> P1(0,4), P2(1,3), P3(2,2), P4(3,1)");
        System.out.println("[2] Prueba 02: SJF vs FCFS -> P1(0,7), P2(2,4), P3(4,1), P4(5,4)");
        System.out.println("[3] Prueba 03: Round Robin (q=2) -> P1(0,5), P2(1,4), P3(2,2)");
        System.out.println("[4] Prueba 04: Prioridades sin expropiacion -> P1(0,4,3), P2(1,3,1), P3(2,1,4), P4(3,2,2)");
        System.out.println("[5] Prueba 05: Prioridades con expropiacion -> P1(0,7,3), P2(2,4,1), P3(4,3,2)");
        System.out.println("[6] Prueba 06: Round Robin (q=3) -> P1(0,9), P2(1,5), P3(2,3), P4(3,5)");
        System.out.println("[7] Prueba 07: FCFS frente a SJF (llegadas tardias) -> P1(0,6), P2(5,2), P3(6,1)");
        System.out.println("[8] Prueba 08: SRTF -> P1(0,10), P2(1,4), P3(2,2), P4(6,1)");
        System.out.println("[9] Prueba Propia 09 (CPU Inactiva): P1(0,3), P2(6,4), P3(12,2)");
        System.out.println("[10] Prueba Propia 10 (Llegada simultanea en t=0): P1(0,6,3), P2(0,2,1), P3(0,4,2)");

        int caso = Consola.leerNumeroEntero("Seleccione prueba (1-10): ", 1, 10);
        System.out.println(ejecutarCasoPrueba(caso));
    }

    private String ejecutarCasoPrueba(int numeroCaso) {
        StringBuilder salida = new StringBuilder();
        salida.append("\n====================================================================\n");

        switch (numeroCaso) {
            case 1 -> {
                salida.append("PRUEBA 01 | FCFS | P1(0,4), P2(1,3), P3(2,2), P4(3,1)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 4),
                        new ProcesoPlanificacion("P2", 1, 3),
                        new ProcesoPlanificacion("P3", 2, 2),
                        new ProcesoPlanificacion("P4", 3, 1)
                );
                salida.append(formatearResultado(simularFCFS(datos)));
            }
            case 2 -> {
                salida.append("PRUEBA 02 | SJF (comparado con FCFS) | P1(0,7), P2(2,4), P3(4,1), P4(5,4)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 7),
                        new ProcesoPlanificacion("P2", 2, 4),
                        new ProcesoPlanificacion("P3", 4, 1),
                        new ProcesoPlanificacion("P4", 5, 4)
                );
                ResultadoSimulacion sjf = simularSJF(datos);
                ResultadoSimulacion fcfs = simularFCFS(datos);
                salida.append(formatearResultado(sjf));
                salida.append(formatearTablaComparativa(List.of(fcfs, sjf)));
            }
            case 3 -> {
                salida.append("PRUEBA 03 | Round Robin (q=2) | P1(0,5), P2(1,4), P3(2,2)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 5),
                        new ProcesoPlanificacion("P2", 1, 4),
                        new ProcesoPlanificacion("P3", 2, 2)
                );
                salida.append(formatearResultado(simularRoundRobin(datos, 2)));
            }
            case 4 -> {
                salida.append("PRUEBA 04 | Prioridades sin expropiacion | P1(0,4,3), P2(1,3,1), P3(2,1,4), P4(3,2,2)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 4, 3),
                        new ProcesoPlanificacion("P2", 1, 3, 1),
                        new ProcesoPlanificacion("P3", 2, 1, 4),
                        new ProcesoPlanificacion("P4", 3, 2, 2)
                );
                salida.append(formatearResultado(simularPrioridadesNoExpropiativo(datos)));
            }
            case 5 -> {
                salida.append("PRUEBA 05 | Prioridades con expropiacion | P1(0,7,3), P2(2,4,1), P3(4,3,2)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 7, 3),
                        new ProcesoPlanificacion("P2", 2, 4, 1),
                        new ProcesoPlanificacion("P3", 4, 3, 2)
                );
                salida.append(formatearResultado(simularPrioridadesExpropiativo(datos)));
            }
            case 6 -> {
                salida.append("PRUEBA 06 | Round Robin (q=3) | P1(0,9), P2(1,5), P3(2,3), P4(3,5)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 9),
                        new ProcesoPlanificacion("P2", 1, 5),
                        new ProcesoPlanificacion("P3", 2, 3),
                        new ProcesoPlanificacion("P4", 3, 5)
                );
                salida.append(formatearResultado(simularRoundRobin(datos, 3)));
            }
            case 7 -> {
                salida.append("PRUEBA 07 | FCFS frente a SJF (llegadas tardias) | P1(0,6), P2(5,2), P3(6,1)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 6),
                        new ProcesoPlanificacion("P2", 5, 2),
                        new ProcesoPlanificacion("P3", 6, 1)
                );
                ResultadoSimulacion fcfs = simularFCFS(datos);
                ResultadoSimulacion sjf = simularSJF(datos);
                salida.append(formatearResultado(fcfs));
                salida.append(formatearResultado(sjf));
                salida.append(formatearTablaComparativa(List.of(fcfs, sjf)));
            }
            case 8 -> {
                salida.append("PRUEBA 08 | SRTF | P1(0,10), P2(1,4), P3(2,2), P4(6,1)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 10),
                        new ProcesoPlanificacion("P2", 1, 4),
                        new ProcesoPlanificacion("P3", 2, 2),
                        new ProcesoPlanificacion("P4", 6, 1)
                );
                salida.append(formatearResultado(simularSRTF(datos)));
            }
            case 9 -> {
                salida.append("PRUEBA PROPIA 09 (Intervalos de CPU inactiva) | P1(0,3), P2(6,4), P3(12,2)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 3),
                        new ProcesoPlanificacion("P2", 6, 4),
                        new ProcesoPlanificacion("P3", 12, 2)
                );
                salida.append(formatearResultado(simularFCFS(datos)));
            }
            case 10 -> {
                salida.append("PRUEBA PROPIA 10 (Llegadas simultaneas en t=0) | P1(0,6,3), P2(0,2,1), P3(0,4,2)\n");
                List<ProcesoPlanificacion> datos = List.of(
                        new ProcesoPlanificacion("P1", 0, 6, 3),
                        new ProcesoPlanificacion("P2", 0, 2, 1),
                        new ProcesoPlanificacion("P3", 0, 4, 2)
                );
                salida.append(formatearTablaComparativa(ejecutarTodosLosAlgoritmos(datos, 2)));
            }
        }
        return salida.toString();
    }

    private void ejecutarComparadorInteractivo() {
        System.out.println("\nComparador global sobre conjunto: P1(0,7,3), P2(2,4,1), P3(4,1,4), P4(5,4,2)");
        int quantum = Consola.leerNumeroEntero("Quantum para Round Robin (ej. 2): ", 1, 20);
        List<ProcesoPlanificacion> datos = List.of(
                new ProcesoPlanificacion("P1", 0, 7, 3),
                new ProcesoPlanificacion("P2", 2, 4, 1),
                new ProcesoPlanificacion("P3", 4, 1, 4),
                new ProcesoPlanificacion("P4", 5, 4, 2)
        );

        List<ResultadoSimulacion> resultados = ejecutarTodosLosAlgoritmos(datos, quantum);
        for (ResultadoSimulacion r : resultados) {
            System.out.println(formatearResultado(r));
        }
        System.out.println(formatearTablaComparativa(resultados));
    }

    private void ejecutarEntradaManual() {
        int n = Consola.leerNumeroEntero("Numero de procesos a introducir (2-12): ", 2, 12);
        List<ProcesoPlanificacion> lista = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            String id = Consola.leerInput("\nID del proceso #" + i + " (Enter para P" + i + "): ");
            if (id.isBlank()) {
                id = "P" + i;
            }
            int llegada = Consola.leerNumeroEntero("  Tiempo de llegada (>= 0): ", 0, 1000);
            int rafaga = Consola.leerNumeroEntero("  Rafaga de CPU (> 0): ", 1, 1000);
            int prioridad = Consola.leerNumeroEntero("  Prioridad (1 = maxima, por defecto 1): ", 1, 100);
            lista.add(new ProcesoPlanificacion(id, llegada, rafaga, prioridad));
        }

        int quantum = Consola.leerNumeroEntero("\nQuantum para Round Robin: ", 1, 50);
        List<ResultadoSimulacion> resultados = ejecutarTodosLosAlgoritmos(lista, quantum);
        for (ResultadoSimulacion r : resultados) {
            System.out.println(formatearResultado(r));
        }
        System.out.println(formatearTablaComparativa(resultados));
    }

    private void exportarEvidenciasPlanificacion() {
        try {
            Files.createDirectories(DIR_EVIDENCIAS);
            Path ficheroSalida = DIR_EVIDENCIAS.resolve("resultados_planificacion_M07.txt");
            StringBuilder contenido = new StringBuilder();
            contenido.append("EVIDENCIAS MODULO 07 - SIMULADOR DE PLANIFICACION DE CPU\n");
            for (int i = 1; i <= 10; i++) {
                contenido.append(ejecutarCasoPrueba(i));
            }
            Files.writeString(ficheroSalida, contenido.toString(), StandardCharsets.UTF_8);
            System.out.println("Evidencias exportadas correctamente en: " + ficheroSalida.toAbsolutePath());
        } catch (IOException e) {
            Consola.showMessage("Error al exportar evidencias: " + e.getMessage());
        }
    }

    private List<ResultadoSimulacion> ejecutarTodosLosAlgoritmos(List<ProcesoPlanificacion> datos, int quantum) {
        return List.of(
                simularFCFS(datos),
                simularSJF(datos),
                simularSRTF(datos),
                simularRoundRobin(datos, quantum),
                simularPrioridadesNoExpropiativo(datos),
                simularPrioridadesExpropiativo(datos)
        );
    }

    // ==================== ALGORITMOS DE PLANIFICACIÓN (M7.2) ====================

    public ResultadoSimulacion simularFCFS(List<ProcesoPlanificacion> originales) {
        return simularPlanificacionGenerica(
                "FCFS (First-Come, First-Served)",
                originales,
                false,
                Comparator.comparingInt(ProcesoPlanificacion::getTiempoLlegada)
                        .thenComparing(ProcesoPlanificacion::getId)
        );
    }

    public ResultadoSimulacion simularSJF(List<ProcesoPlanificacion> originales) {
        return simularPlanificacionGenerica(
                "SJF (Shortest Job First - No Expropiativo)",
                originales,
                false,
                Comparator.comparingInt(ProcesoPlanificacion::getRafagaCpu)
                        .thenComparingInt(ProcesoPlanificacion::getTiempoLlegada)
                        .thenComparing(ProcesoPlanificacion::getId)
        );
    }

    public ResultadoSimulacion simularSRTF(List<ProcesoPlanificacion> originales) {
        return simularPlanificacionGenerica(
                "SRTF (Shortest Remaining Time First - Expropiativo)",
                originales,
                true,
                Comparator.comparingInt(ProcesoPlanificacion::getTiempoRestante)
                        .thenComparingInt(ProcesoPlanificacion::getTiempoLlegada)
                        .thenComparing(ProcesoPlanificacion::getId)
        );
    }

    public ResultadoSimulacion simularPrioridadesNoExpropiativo(List<ProcesoPlanificacion> originales) {
        return simularPlanificacionGenerica(
                "Prioridades sin expropiacion (1 = maxima)",
                originales,
                false,
                Comparator.comparingInt(ProcesoPlanificacion::getPrioridad)
                        .thenComparingInt(ProcesoPlanificacion::getTiempoLlegada)
                        .thenComparing(ProcesoPlanificacion::getId)
        );
    }

    public ResultadoSimulacion simularPrioridadesExpropiativo(List<ProcesoPlanificacion> originales) {
        return simularPlanificacionGenerica(
                "Prioridades con expropiacion (1 = maxima)",
                originales,
                true,
                Comparator.comparingInt(ProcesoPlanificacion::getPrioridad)
                        .thenComparingInt(ProcesoPlanificacion::getTiempoLlegada)
                        .thenComparing(ProcesoPlanificacion::getId)
        );
    }

    /**
     * Motor tick-a-tick para algoritmos basados en criterio de selección (FCFS, SJF, SRTF, Prioridades).
     */
    private ResultadoSimulacion simularPlanificacionGenerica(
            String nombreAlgoritmo,
            List<ProcesoPlanificacion> originales,
            boolean expropiativo,
            Comparator<ProcesoPlanificacion> criterioSeleccion) {

        List<ProcesoPlanificacion> procesos = ProcesoPlanificacion.clonarLista(originales);
        List<TramoGantt> gantt = new ArrayList<>();

        int totalProcesos = procesos.size();
        int terminados = 0;
        int tiempo = 0;

        ProcesoPlanificacion actual = null;
        int inicioTramo = 0;
        String etiquetaTramo = null;

        while (terminados < totalProcesos) {
            final int tActual = tiempo;

            List<ProcesoPlanificacion> preparados = procesos.stream()
                    .filter(p -> !p.estaTerminado() && p.getTiempoLlegada() <= tActual)
                    .sorted(criterioSeleccion)
                    .toList();

            ProcesoPlanificacion elegido = null;
            if (!preparados.isEmpty()) {
                if (!expropiativo && actual != null && !actual.estaTerminado()) {
                    elegido = actual;
                } else {
                    elegido = preparados.get(0);
                }
            }

            String nuevaEtiqueta = (elegido == null) ? "IDLE" : elegido.getId();

            // Si cambia lo que ocupa la CPU, cerramos el tramo anterior del Gantt
            if (etiquetaTramo != null && !etiquetaTramo.equals(nuevaEtiqueta)) {
                boolean fueInterrumpido = actual != null && !actual.estaTerminado() && !"IDLE".equals(etiquetaTramo);
                gantt.add(new TramoGantt(etiquetaTramo, inicioTramo, tiempo, "IDLE".equals(etiquetaTramo), fueInterrumpido));
                inicioTramo = tiempo;
            } else if (etiquetaTramo == null) {
                inicioTramo = tiempo;
            }

            etiquetaTramo = nuevaEtiqueta;
            actual = elegido;

            if (actual != null) {
                actual.registrarEjecucionEn(tiempo);
                if (actual.estaTerminado()) {
                    actual.setTiempoFinalizacion(tiempo + 1);
                    terminados++;
                    gantt.add(new TramoGantt(actual.getId(), inicioTramo, tiempo + 1, false, false));
                    etiquetaTramo = null;
                    actual = null;
                }
            }

            tiempo++;
        }

        if (etiquetaTramo != null) {
            gantt.add(new TramoGantt(etiquetaTramo, inicioTramo, tiempo, "IDLE".equals(etiquetaTramo), false));
        }

        return construirResultado(nombreAlgoritmo, procesos, gantt);
    }

    /**
     * Round Robin (M7.2): encola primero los procesos que llegan en el instante de fin de quantum
     * antes de reencolar el proceso que acaba de consumir su quantum.
     */
    public ResultadoSimulacion simularRoundRobin(List<ProcesoPlanificacion> originales, int quantum) {
        if (quantum <= 0) {
            throw new IllegalArgumentException("El quantum debe ser mayor que cero.");
        }

        List<ProcesoPlanificacion> procesos = ProcesoPlanificacion.clonarLista(originales);
        procesos.sort(Comparator.comparingInt(ProcesoPlanificacion::getTiempoLlegada)
                .thenComparing(ProcesoPlanificacion::getId));

        Queue<ProcesoPlanificacion> colaListos = new ArrayDeque<>();
        Set<String> yaEncolados = new HashSet<>();
        List<TramoGantt> gantt = new ArrayList<>();

        int tiempo = 0;
        int terminados = 0;
        int totalProcesos = procesos.size();

        encolarLlegadasHasta(procesos, colaListos, yaEncolados, tiempo);

        while (terminados < totalProcesos) {
            if (colaListos.isEmpty()) {
                int inicioIdle = tiempo;
                while (colaListos.isEmpty() && terminados < totalProcesos) {
                    tiempo++;
                    encolarLlegadasHasta(procesos, colaListos, yaEncolados, tiempo);
                }
                gantt.add(new TramoGantt("IDLE", inicioIdle, tiempo, true, false));
                continue;
            }

            ProcesoPlanificacion actual = colaListos.poll();
            int inicioTramo = tiempo;
            int ticksConsumidos = 0;

            while (ticksConsumidos < quantum && !actual.estaTerminado()) {
                actual.registrarEjecucionEn(tiempo);
                tiempo++;
                ticksConsumidos++;

                // Primero encolamos los procesos nuevos que lleguen en este instante
                encolarLlegadasHasta(procesos, colaListos, yaEncolados, tiempo);
            }

            if (actual.estaTerminado()) {
                actual.setTiempoFinalizacion(tiempo);
                terminados++;
                gantt.add(new TramoGantt(actual.getId(), inicioTramo, tiempo, false, false));
            } else {
                // Agotó su quantum y vuelve al final de la cola (tras los recién llegados)
                gantt.add(new TramoGantt(actual.getId(), inicioTramo, tiempo, false, true));
                colaListos.offer(actual);
            }
        }

        return construirResultado("Round Robin (q=" + quantum + ")", procesos, gantt);
    }

    private void encolarLlegadasHasta(List<ProcesoPlanificacion> procesos,
                                      Queue<ProcesoPlanificacion> cola,
                                      Set<String> yaEncolados,
                                      int instante) {
        for (ProcesoPlanificacion p : procesos) {
            if (!p.estaTerminado() && p.getTiempoLlegada() <= instante && yaEncolados.add(p.getId())) {
                cola.offer(p);
            }
        }
    }

    private ResultadoSimulacion construirResultado(String nombreAlgoritmo,
                                                   List<ProcesoPlanificacion> procesos,
                                                   List<TramoGantt> gantt) {
        procesos.sort(Comparator.comparing(ProcesoPlanificacion::getId));

        double sumaRetorno = 0;
        double sumaEspera = 0;
        double sumaRespuesta = 0;

        for (ProcesoPlanificacion p : procesos) {
            sumaRetorno += p.getTiempoRetorno();
            sumaEspera += p.getTiempoEspera();
            sumaRespuesta += p.getTiempoRespuesta();
        }

        int n = procesos.size();
        int cambiosProceso = 0;
        String anteriorActivo = null;
        for (TramoGantt tramo : gantt) {
            if (!tramo.inactivo()) {
                if (anteriorActivo != null && !anteriorActivo.equals(tramo.etiqueta())) {
                    cambiosProceso++;
                }
                anteriorActivo = tramo.etiqueta();
            }
        }

        return new ResultadoSimulacion(
                nombreAlgoritmo,
                procesos,
                gantt,
                sumaRetorno / n,
                sumaEspera / n,
                sumaRespuesta / n,
                cambiosProceso
        );
    }

    // ==================== PRESENTACIÓN DE RESULTADOS (M7.3 - M7.5) ====================

    private String formatearResultado(ResultadoSimulacion res) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- ALGORITMO: ").append(res.nombreAlgoritmo()).append(" ---\n");

        // 1. Diagrama de Gantt textual (M7.4)
        sb.append("\n[DIAGRAMA DE GANTT]\n");
        StringBuilder barra = new StringBuilder("|");
        StringBuilder marcas = new StringBuilder("0");

        Set<String> vistos = new HashSet<>();
        List<String> eventos = new ArrayList<>();

        for (TramoGantt t : res.gantt()) {
            String bloque = String.format(" %s (%d-%d) |", t.etiqueta(), t.inicio(), t.fin());
            barra.append(bloque);
            marcas.append(" ".repeat(Math.max(1, bloque.length() - String.valueOf(t.fin()).length())))
                    .append(t.fin());

            if (t.inactivo()) {
                eventos.add(String.format("  * [%d -> %d] CPU INACTIVA (IDLE)", t.inicio(), t.fin()));
            } else {
                boolean esReanudacion = !vistos.add(t.etiqueta());
                String tipoInicio = esReanudacion ? "Reanudacion" : "Inicio";
                String sufijo = t.interrumpido() ? " -> EXPROPIADO / FIN QUANTUM" : " -> Finaliza";
                eventos.add(String.format("  * [%d -> %d] %s (%s%s)",
                        t.inicio(), t.fin(), t.etiqueta(), tipoInicio, sufijo));
            }
        }

        sb.append(barra).append("\n");
        sb.append(marcas).append("\n\n");
        sb.append("Detalle de tramos, interrupciones y reanudaciones:\n");
        for (String ev : eventos) {
            sb.append(ev).append("\n");
        }

        // 2. Tabla de métricas por proceso (M7.3)
        sb.append("\n[METRICAS POR PROCESO]\n");
        sb.append(String.format("%-6s | %-7s | %-6s | %-5s | %-7s | %-9s | %-9s | %-11s%n",
                "ID", "LLEGADA", "RAFAGA", "PRIO", "FIN", "T_RETORNO", "T_ESPERA", "T_RESPUESTA"));
        sb.append("-".repeat(78)).append("\n");

        for (ProcesoPlanificacion p : res.procesos()) {
            sb.append(String.format("%-6s | %-7d | %-6d | %-5d | %-7d | %-9d | %-9d | %-11d%n",
                    p.getId(),
                    p.getTiempoLlegada(),
                    p.getRafagaCpu(),
                    p.getPrioridad(),
                    p.getTiempoFinalizacion(),
                    p.getTiempoRetorno(),
                    p.getTiempoEspera(),
                    p.getTiempoRespuesta()));
        }

        sb.append("-".repeat(78)).append("\n");
        sb.append(String.format("MEDIAS -> T_retorno medio: %.2f | T_espera medio: %.2f | T_respuesta medio: %.2f | Cambios de proceso: %d%n",
                res.mediaRetorno(), res.mediaEspera(), res.mediaRespuesta(), res.cambiosProceso()));
        sb.append("Nota: T_retorno mide el tiempo total desde la llegada hasta completar el proceso,\n");
        sb.append("mientras que T_respuesta mide solo la espera hasta que obtiene CPU por primera vez.\n");

        return sb.toString();
    }

    private String formatearTablaComparativa(List<ResultadoSimulacion> resultados) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n==================== COMPARATIVA DE ALGORITMOS (M7.5) ====================\n");
        sb.append(String.format("%-46s | %-10s | %-10s | %-11s | %-8s%n",
                "ALGORITMO", "T.ESPERA", "T.RETORNO", "T.RESPUESTA", "CAMBIOS"));
        sb.append("-".repeat(96)).append("\n");

        for (ResultadoSimulacion r : resultados) {
            sb.append(String.format("%-46s | %-10.2f | %-10.2f | %-11.2f | %-8d%n",
                    r.nombreAlgoritmo(),
                    r.mediaEspera(),
                    r.mediaRetorno(),
                    r.mediaRespuesta(),
                    r.cambiosProceso()));
        }
        sb.append("-".repeat(96)).append("\n");
        sb.append("* Ningun algoritmo es optimo para todos los escenarios: SJF/SRTF minimizan la espera\n");
        sb.append("  media pero pueden provocar inanicion en rafagas largas; Round Robin mejora el tiempo\n");
        sb.append("  de primera respuesta a costa de incrementar los cambios de contexto.\n");
        return sb.toString();
    }
}