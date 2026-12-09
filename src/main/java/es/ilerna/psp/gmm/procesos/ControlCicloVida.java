package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.entorno.MonitorEntorno;
import es.ilerna.psp.gmm.util.Consola;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Módulo 03: Control del ciclo de vida de los procesos.
 * Gestiona esperas síncronas y acotadas por tiempo, verificación de estado antes
 * de consultar exitValue(), cancelación escalonada (destroy -> destroyForcibly)
 * y registro de resultados en el historial.
 */
public class ControlCicloVida {

    private static final String CLASE_AUXILIAR = "es.ilerna.psp.gmm.worker.ClaseAuxiliar";

    public void iniciarMenu() {
        int opcion;
        do {
            mostrarOpciones();
            opcion = Consola.leerNumeroEntero("Seleccione una opcion: ", 0, 5);

            if (opcion != 0) {
                procesarOpcion(opcion);
                Consola.pausa();
            }
        } while (opcion != 0);
    }

    private void mostrarOpciones() {
        System.out.println("\n== CONTROL DEL CICLO DE VIDA DE PROCESOS ==");
        System.out.println("[1] Ejecutar bateria completa de 6 pruebas (M3.1 - M3.4)");
        System.out.println("[2] Lanzar proceso con espera normal - waitFor()");
        System.out.println("[3] Lanzar proceso con timeout y cancelacion - waitFor(timeout)");
        System.out.println("[4] Lanzar ClaseAuxiliar con System.exit(n)");
        System.out.println("[5] Consultar historial de ejecuciones");
        System.out.println("[0] Volver al menu principal\n");
    }

    private void procesarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> ejecutarBateriaSeisPruebas();
            case 2 -> {
                ResultadoProceso res = lanzarConEsperaInfinita(List.of("java", "-version"));
                res.imprimirResumen();
            }
            case 3 -> {
                int esperaProceso = Consola.leerNumeroEntero("Segundos que durara el subproceso (ej. 6): ", 1, 30);
                int timeout = Consola.leerNumeroEntero("Timeout maximo en segundos (ej. 2): ", 1, 15);
                ResultadoProceso res = lanzarConTimeout(
                        comandoClaseAuxiliar("--sleep=" + esperaProceso, "--exit=0"),
                        timeout
                );
                res.imprimirResumen();
            }
            case 4 -> {
                int codigo = Consola.leerNumeroEntero("Codigo de salida para System.exit(n) (0-255): ", 0, 255);
                ResultadoProceso res = lanzarConEsperaInfinita(
                        comandoClaseAuxiliar("--exit=" + codigo)
                );
                res.imprimirResumen();
            }
            case 5 -> HistorialProcesos.mostrarHistorial();
        }
    }

    /**
     * Ejecuta la batería obligatoria de 6 escenarios distintos (M3.1).
     */
    public void ejecutarBateriaSeisPruebas() {
        System.out.println("\nIniciando bateria de 6 pruebas de ciclo de vida...");

        // Prueba 1: Proceso correcto mediante waitFor()
        System.out.println("\n[Prueba 1/6] Proceso correcto (hostname) con espera completa...");
        lanzarConEsperaInfinita(List.of("hostname")).imprimirResumen();

        // Prueba 2: Segundo proceso correcto con ClaseAuxiliar (--exit=0)
        System.out.println("\n[Prueba 2/6] ClaseAuxiliar finalizando correctamente (--exit=0)...");
        lanzarConEsperaInfinita(comandoClaseAuxiliar("tarea_ok", "--exit=0")).imprimirResumen();

        // Prueba 3: Ejecutable inexistente
        System.out.println("\n[Prueba 3/6] Ejecutable inexistente en el sistema...");
        lanzarConEsperaInfinita(List.of("ejecutable_inexistente_gmm_m03")).imprimirResumen();

        // Prueba 4: Proceso del sistema operativo con código de salida distinto de cero
        System.out.println("\n[Prueba 4/6] Proceso del sistema con codigo de salida != 0 (exit 2)...");
        List<String> comandoFalloSo = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "exit", "2")
                : List.of("sh", "-c", "exit 2");
        lanzarConEsperaInfinita(comandoFalloSo).imprimirResumen();

        // Prueba 5: Proceso que supera el tiempo máximo (6s de trabajo vs 2s de timeout)
        System.out.println("\n[Prueba 5/6] Proceso lento (6s) con timeout de 2s y cancelacion...");
        lanzarConTimeout(comandoClaseAuxiliar("--sleep=6", "--exit=0"), 2).imprimirResumen();

        // Prueba 6: Programa Java auxiliar que termina mediante System.exit(5)
        System.out.println("\n[Prueba 6/6] ClaseAuxiliar terminando con System.exit(5)...");
        lanzarConEsperaInfinita(comandoClaseAuxiliar("prueba_exit", "--exit=5")).imprimirResumen();

        HistorialProcesos.mostrarHistorial();
    }

    /**
     * Modalidad 1 (M3.2): Espera bloqueante hasta la finalización con waitFor().
     */
    public ResultadoProceso lanzarConEsperaInfinita(List<String> comando) {
        return ejecutarControlado(comando, null);
    }

    /**
     * Modalidad 2 (M3.2 y M3.3): Espera limitada con waitFor(timeout, TimeUnit.SECONDS)
     * y protocolo de cancelación si excede el tiempo máximo.
     */
    public ResultadoProceso lanzarConTimeout(List<String> comando, long timeoutSegundos) {
        return ejecutarControlado(comando, timeoutSegundos);
    }

    private ResultadoProceso ejecutarControlado(List<String> comando, Long timeoutSegundos) {
        ProcessBuilder pb = new ProcessBuilder(comando);
        Charset charsetConsola = MonitorEntorno.esWindows()
                ? Charset.defaultCharset()
                : StandardCharsets.UTF_8;

        String dirTrabajo = System.getProperty("user.dir");
        LocalDateTime inicio = LocalDateTime.now();

        try {
            Process proceso = pb.start();
            long pid = proceso.pid();

            CompletableFuture<String> futuroStdout = CompletableFuture.supplyAsync(
                    () -> leerFlujo(proceso.getInputStream(), charsetConsola));
            CompletableFuture<String> futuroStderr = CompletableFuture.supplyAsync(
                    () -> leerFlujo(proceso.getErrorStream(), charsetConsola));

            boolean finalizadoATiempo;
            if (timeoutSegundos == null) {
                proceso.waitFor();
                finalizadoATiempo = true;
            } else {
                finalizadoATiempo = proceso.waitFor(timeoutSegundos, TimeUnit.SECONDS);
            }

            // Si superó el tiempo máximo, aplicamos el protocolo M3.3 de cancelación
            if (!finalizadoATiempo) {
                ResultadoProceso resTimeout = gestionarCancelacionPorTimeout(
                        proceso, pid, comando, dirTrabajo, inicio, timeoutSegundos, futuroStdout, futuroStderr
                );
                HistorialProcesos.registrar(resTimeout);
                return resTimeout;
            }

            LocalDateTime fin = LocalDateTime.now();

            // M3.2: Comprobación explícita de finalización antes de consultar exitValue()
            if (proceso.isAlive()) {
                throw new IllegalStateException("El proceso sigue activo tras la espera; no se puede leer exitValue().");
            }

            int exitCode = proceso.exitValue();
            String stdout = obtenerFlujoSeguro(futuroStdout);
            String stderr = obtenerFlujoSeguro(futuroStderr);

            ResultadoProceso.Estado estado = (exitCode == 0)
                    ? ResultadoProceso.Estado.COMPLETADO
                    : ResultadoProceso.Estado.ERROR_EJECUCION;

            String diagnostico = (exitCode == 0)
                    ? "Finalizado correctamente dentro del tiempo previsto."
                    : "Finalizado con codigo de salida distinto de cero (" + exitCode + ").";

            ResultadoProceso resultado = new ResultadoProceso(
                    pid, comando, dirTrabajo, inicio, fin, exitCode,
                    stdout, stderr, estado, diagnostico
            );
            HistorialProcesos.registrar(resultado);
            return resultado;

        } catch (IOException e) {
            LocalDateTime fin = LocalDateTime.now();
            ResultadoProceso resultado = new ResultadoProceso(
                    -1, comando, dirTrabajo, inicio, fin, null,
                    "", e.getMessage(), ResultadoProceso.Estado.ERROR_INICIO,
                    "No se pudo iniciar el proceso (ejecutable inexistente o sin permisos)."
            );
            HistorialProcesos.registrar(resultado);
            return resultado;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LocalDateTime fin = LocalDateTime.now();
            ResultadoProceso resultado = new ResultadoProceso(
                    -1, comando, dirTrabajo, inicio, fin, null,
                    "", e.getMessage(), ResultadoProceso.Estado.CANCELADO,
                    "Hilo principal interrumpido durante la espera del proceso."
            );
            HistorialProcesos.registrar(resultado);
            return resultado;
        }
    }

    /**
     * Implementa los 4 pasos obligatorios de M3.3 al superarse el tiempo máximo:
     * 1. Notificar que sigue ejecutándose.
     * 2. Intentar terminación ordenada con destroy().
     * 3. Si continúa activo, aplicar destroyForcibly().
     * 4. Esperar a confirmar su terminación.
     */
    private ResultadoProceso gestionarCancelacionPorTimeout(Process proceso,
                                                            long pid,
                                                            List<String> comando,
                                                            String dirTrabajo,
                                                            LocalDateTime inicio,
                                                            long timeoutSegundos,
                                                            CompletableFuture<String> futuroStdout,
                                                            CompletableFuture<String> futuroStderr)
            throws InterruptedException {

        // 1. Notificar que el proceso sigue ejecutándose
        Consola.showMessage("[TIMEOUT] El proceso (PID " + pid + ") supera los "
                + timeoutSegundos + "s establecidos y sigue ejecutandose.");

        // 2. Intentar terminación normal mediante destroy()
        System.out.println("-> Paso 1: Solicitando terminacion ordenada con destroy()...");
        proceso.destroy();
        boolean cerrado = proceso.waitFor(500, TimeUnit.MILLISECONDS);

        // 3. Si continúa activo, aplicar destroyForcibly()
        boolean forzado = false;
        if (!cerrado && proceso.isAlive()) {
            System.out.println("-> Paso 2: El proceso sigue activo. Aplicando destroyForcibly()...");
            proceso.destroyForcibly();
            forzado = true;
        }

        // 4. Esperar a confirmar su terminación
        proceso.waitFor(2, TimeUnit.SECONDS);
        LocalDateTime fin = LocalDateTime.now();

        Integer codigoSalida = !proceso.isAlive() ? proceso.exitValue() : null;
        String stdout = obtenerFlujoSeguro(futuroStdout);
        String stderr = obtenerFlujoSeguro(futuroStderr);

        String detalleCierre = forzado
                ? "Timeout tras " + timeoutSegundos + "s. Finalizado mediante destroyForcibly()."
                : "Timeout tras " + timeoutSegundos + "s. Finalizado mediante destroy().";

        return new ResultadoProceso(
                pid, comando, dirTrabajo, inicio, fin, codigoSalida,
                stdout, stderr, ResultadoProceso.Estado.TIMEOUT, detalleCierre
        );
    }

    private List<String> comandoClaseAuxiliar(String... argsExtra) {
        String classpath = System.getProperty("java.class.path");
        java.util.ArrayList<String> cmd = new java.util.ArrayList<>();
        cmd.add("java");
        cmd.add("-cp");
        cmd.add(classpath);
        cmd.add(CLASE_AUXILIAR);
        for (String arg : argsExtra) {
            cmd.add(arg);
        }
        return cmd;
    }

    private String leerFlujo(InputStream flujo, Charset charset) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(flujo, charset))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea).append(System.lineSeparator());
            }
        } catch (IOException e) {
            sb.append("[Flujo cerrado: ").append(e.getMessage()).append("]");
        }
        return sb.toString();
    }

    private String obtenerFlujoSeguro(CompletableFuture<String> futuro) {
        try {
            return futuro.get(1, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        } catch (ExecutionException | java.util.concurrent.TimeoutException e) {
            return "";
        }
    }
}