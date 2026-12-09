package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.entorno.MonitorEntorno;
import es.ilerna.psp.gmm.util.Consola;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Módulo 02: Ejecutor de comandos multiplataforma.
 * Permite lanzar comandos equivalentes en Windows y Linux mediante ProcessBuilder,
 * configurando directorio de trabajo, argumentos dinámicos separados y diagnóstico de errores.
 */
public class EjecutorMultiplataforma {

    private static final String CLASE_AUXILIAR = "es.ilerna.psp.gmm.worker.ClaseAuxiliar";

    public void iniciarMenu() {
        if (!MonitorEntorno.esWindows() && !MonitorEntorno.esLinux()) {
            Consola.showMessage("Sistema operativo no soportado para el ejecutor multiplataforma.");
            return;
        }

        int opcion;
        do {
            mostrarOpciones();
            opcion = Consola.leerNumeroEntero("Seleccione una operacion: ", 0, 6);

            if (opcion != 0) {
                procesarOpcion(opcion);
                Consola.pausa();
            }
        } while (opcion != 0);
    }

    private void mostrarOpciones() {
        String so = MonitorEntorno.esWindows() ? "Windows" : "Linux";
        System.out.println("\n== EJECUTOR MULTIPLATAFORMA (" + so + ") ==");
        System.out.println("[1] Listar archivos del directorio");
        System.out.println("[2] Mostrar informacion de red");
        System.out.println("[3] Obtener nombre del equipo");
        System.out.println("[4] Consultar version de Java");
        System.out.println("[5] Ejecutar clase Java auxiliar (con argumentos dinamicos)");
        System.out.println("[6] Prueba de error (comando inexistente en el sistema)");
        System.out.println("[0] Volver al menu principal\n");
    }

    private void procesarOpcion(int opcion) {
        File directorioTrabajo = solicitarDirectorioTrabajo();
        if (directorioTrabajo == null) {
            return;
        }

        List<String> comando = construirComando(opcion);
        if (comando.isEmpty()) {
            return;
        }

        System.out.println("\nEjecutando comando: " + String.join(" ", comando));
        System.out.println("Directorio de trabajo: " + directorioTrabajo.getAbsolutePath());

        ResultadoProceso resultado = ejecutar(comando, directorioTrabajo);
        resultado.imprimirResumen();
    }

    /**
     * Solicita y valida que el directorio de trabajo exista, sea una carpeta y sea accesible.
     */
    private File solicitarDirectorioTrabajo() {
        String rutaActual = System.getProperty("user.dir");
        System.out.println("\nDirectorio actual por defecto: " + rutaActual);
        String entrada = Consola.leerInput("Introduce directorio de trabajo (Enter para usar el actual): ");

        Path ruta = entrada.isBlank() ? Path.of(rutaActual) : Path.of(entrada);

        if (!Files.exists(ruta)) {
            Consola.showMessage("Error: El directorio indicado no existe -> " + ruta.toAbsolutePath());
            return null;
        }
        if (!Files.isDirectory(ruta)) {
            Consola.showMessage("Error: La ruta indicada no es un directorio -> " + ruta.toAbsolutePath());
            return null;
        }
        if (!Files.isReadable(ruta)) {
            Consola.showMessage("Error: No hay permisos de lectura sobre el directorio -> " + ruta.toAbsolutePath());
            return null;
        }

        return ruta.toAbsolutePath().toFile();
    }

    /**
     * Construye la lista de comando y argumentos separados según el sistema operativo (M2.1 y M2.2).
     */
    private List<String> construirComando(int opcion) {
        boolean windows = MonitorEntorno.esWindows();

        return switch (opcion) {
            case 1 -> windows
                    ? List.of("cmd.exe", "/c", "dir")
                    : List.of("ls", "-la");
            case 2 -> windows
                    ? List.of("ipconfig")
                    : obtenerComandoRedLinux();
            case 3 -> List.of("hostname");
            case 4 -> List.of("java", "-version");
            case 5 -> construirComandoClaseAuxiliar();
            case 6 -> List.of("comando_inexistente_gmm_test");
            default -> List.of();
        };
    }

    private List<String> obtenerComandoRedLinux() {
        if (Files.isExecutable(Path.of("/usr/bin/ip")) || Files.isExecutable(Path.of("/sbin/ip"))
                || Files.isExecutable(Path.of("/bin/ip"))) {
            return List.of("ip", "addr");
        }
        return List.of("ifconfig");
    }

    /**
     * Construye el lanzamiento de ClaseAuxiliar pasando cada argumento por separado en la lista.
     */
    private List<String> construirComandoClaseAuxiliar() {
        String classpath = System.getProperty("java.class.path");
        String entradaArgs = Consola.leerInput(
                "Introduce argumentos separados por espacios (ej: hola mundo --exit=0): ");

        List<String> comando = new ArrayList<>();
        comando.add("java");
        comando.add("-cp");
        comando.add(classpath);
        comando.add(CLASE_AUXILIAR);

        if (!entradaArgs.isBlank()) {
            for (String arg : entradaArgs.trim().split("\\s+")) {
                comando.add(arg);
            }
        }
        return comando;
    }

    /**
     * Componente reutilizable para lanzar subprocesos, capturar flujos,
     * diagnosticar errores y registrar cada resultado en HistorialProcesos.
     */
    public ResultadoProceso ejecutar(List<String> comando, File directorioTrabajo) {
        ProcessBuilder pb = new ProcessBuilder(comando);
        if (directorioTrabajo != null) {
            pb.directory(directorioTrabajo);
        }

        Charset charsetConsola = MonitorEntorno.esWindows()
                ? Charset.defaultCharset()
                : StandardCharsets.UTF_8;

        LocalDateTime inicio = LocalDateTime.now();
        String dirTexto = (directorioTrabajo != null)
                ? directorioTrabajo.getAbsolutePath()
                : System.getProperty("user.dir");

        ResultadoProceso resultado;

        try {
            Process proceso = pb.start();
            long pid = proceso.pid();

            CompletableFuture<String> futuroStdout = CompletableFuture.supplyAsync(
                    () -> leerFlujo(proceso.getInputStream(), charsetConsola));
            CompletableFuture<String> futuroStderr = CompletableFuture.supplyAsync(
                    () -> leerFlujo(proceso.getErrorStream(), charsetConsola));

            int exitCode = proceso.waitFor();
            LocalDateTime fin = LocalDateTime.now();

            String stdout = futuroStdout.get();
            String stderr = futuroStderr.get();

            if (exitCode == 0) {
                resultado = new ResultadoProceso(
                        pid, comando, dirTexto, inicio, fin, exitCode,
                        stdout, stderr, ResultadoProceso.Estado.COMPLETADO,
                        "Proceso finalizado correctamente."
                );
            } else {
                resultado = new ResultadoProceso(
                        pid, comando, dirTexto, inicio, fin, exitCode,
                        stdout, stderr, ResultadoProceso.Estado.ERROR_EJECUCION,
                        "El proceso se inicio correctamente pero finalizo con codigo de error (" + exitCode + ")."
                );
            }

        } catch (IOException e) {
            LocalDateTime fin = LocalDateTime.now();
            resultado = new ResultadoProceso(
                    -1, comando, dirTexto, inicio, fin, null,
                    "", e.getMessage(), ResultadoProceso.Estado.ERROR_INICIO,
                    "No se pudo iniciar el programa o el comando no esta disponible en el sistema."
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LocalDateTime fin = LocalDateTime.now();
            resultado = new ResultadoProceso(
                    -1, comando, dirTexto, inicio, fin, null,
                    "", e.getMessage(), ResultadoProceso.Estado.CANCELADO,
                    "La espera del subproceso fue interrumpida."
            );
        } catch (ExecutionException e) {
            LocalDateTime fin = LocalDateTime.now();
            resultado = new ResultadoProceso(
                    -1, comando, dirTexto, inicio, fin, null,
                    "", e.getMessage(), ResultadoProceso.Estado.ERROR_EJECUCION,
                    "Error al leer los flujos de salida del subproceso."
            );
        }

        // Registra el resultado en el historial global compartido con la Opción 8
        HistorialProcesos.registrar(resultado);
        return resultado;
    }

    private String leerFlujo(InputStream flujo, Charset charset) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(flujo, charset))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea).append(System.lineSeparator());
            }
        } catch (IOException e) {
            sb.append("[Error leyendo flujo: ").append(e.getMessage()).append("]");
        }
        return sb.toString();
    }
}