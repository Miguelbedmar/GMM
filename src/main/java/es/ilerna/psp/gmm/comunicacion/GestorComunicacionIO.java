package es.ilerna.psp.gmm.comunicacion;

import es.ilerna.psp.gmm.entorno.MonitorEntorno;
import es.ilerna.psp.gmm.util.Consola;
import es.ilerna.psp.gmm.worker.EcoLector;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Módulo 04: Gestión de entrada, salida y registros de subprocesos.
 * Implementa captura de flujos, combinación stdout/stderr, redirección a ficheros,
 * comunicación bidireccional padre-hijo y herencia de consola (inheritIO).
 */
public class GestorComunicacionIO {

    private static final Path DIR_LOGS = Path.of("src", "logs");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void iniciarMenu() {
        int opcion;
        do {
            mostrarOpciones();
            opcion = Consola.leerNumeroEntero("Seleccione una opcion: ", 0, 6);

            if (opcion != 0) {
                procesarOpcion(opcion);
                Consola.pausa();
            }
        } while (opcion != 0);
    }

    private void mostrarOpciones() {
        System.out.println("\n== GESTION DE ENTRADA/SALIDA Y LOGS (MODULO 04) ==");
        System.out.println("[1] M4.1 - Captura de salida estandar (getInputStream)");
        System.out.println("[2] M4.2 - Captura de flujo de errores (getErrorStream)");
        System.out.println("[3] M4.3 - Combinacion de flujos (redirectErrorStream(true))");
        System.out.println("[4] M4.4 - Registro en ficheros (sobrescribir, anadir y log de errores)");
        System.out.println("[5] M4.5 - Comunicacion padre-hijo bidireccional (EcoLector)");
        System.out.println("[6] M4.6 - Herencia de consola (inheritIO)");
        System.out.println("[0] Volver al menu principal\n");
    }

    private void procesarOpcion(int opcion) {
        try {
            switch (opcion) {
                case 1 -> capturarSalidaEstandar();
                case 2 -> capturarErroresControlados();
                case 3 -> demostrarCombinacionFlujos();
                case 4 -> registrarEnFicheros();
                case 5 -> comunicacionPadreHijo();
                case 6 -> demostrarHerenciaConsola();
            }
        } catch (IOException e) {
            Consola.showMessage("Error de E/S en el modulo 04: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Consola.showMessage("Ejecucion interrumpida: " + e.getMessage());
        }
    }

    /**
     * M4.1: Captura de salida estándar mediante getInputStream(), InputStreamReader y BufferedReader.
     */
    private void capturarSalidaEstandar() throws IOException, InterruptedException {
        List<String> comando = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "echo", "Salida estandar capturada correctamente en Windows")
                : List.of("sh", "-c", "echo 'Salida estandar capturada correctamente en Linux'");

        ProcessBuilder pb = new ProcessBuilder(comando);
        Process proceso = pb.start();

        System.out.println("\n[Contenido recibido desde getInputStream()]");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(proceso.getInputStream(), obtenerCharsetConsola()))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                System.out.println("  >> " + linea);
            }
        }

        int exitCode = proceso.waitFor();
        System.out.println("Proceso finalizado con codigo: " + exitCode);
    }

    /**
     * M4.2: Captura independiente del flujo de errores mediante getErrorStream().
     */
    private void capturarErroresControlados() throws IOException, InterruptedException {
        List<String> comando = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "dir", "ruta_inexistente_gmm_m04_error")
                : List.of("ls", "/ruta_inexistente_gmm_m04_error");

        ProcessBuilder pb = new ProcessBuilder(comando);
        Process proceso = pb.start();

        System.out.println("\n[Contenido recibido desde getErrorStream()]");
        try (BufferedReader brErr = new BufferedReader(
                new InputStreamReader(proceso.getErrorStream(), obtenerCharsetConsola()))) {
            String linea;
            while ((linea = brErr.readLine()) != null) {
                System.out.println("  [ERR] " + linea);
            }
        }

        int exitCode = proceso.waitFor();
        System.out.println("Proceso finalizado con codigo de error controlado: " + exitCode);
    }

    /**
     * M4.3: Demostración de redirectErrorStream(true) y explicación teórica.
     */
    private void demostrarCombinacionFlujos() throws IOException, InterruptedException {
        List<String> comando = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "echo Mensaje normal por STDOUT & dir ruta_inexistente_m04")
                : List.of("sh", "-c", "echo 'Mensaje normal por STDOUT'; ls /ruta_inexistente_m04");

        ProcessBuilder pb = new ProcessBuilder(comando);
        // Unifica stderr dentro de stdout para leer ambos cronológicamente por un único flujo
        pb.redirectErrorStream(true);

        Process proceso = pb.start();

        System.out.println("\n[Flujo unificado (STDOUT + STDERR) a traves de getInputStream()]");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(proceso.getInputStream(), obtenerCharsetConsola()))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                System.out.println("  [UNIFICADO] " + linea);
            }
        }

        proceso.waitFor();

        System.out.println("\n--- DIFERENCIA TECNICA (M4.3) ---");
        System.out.println("* Captura separada (redirectErrorStream(false)): mantiene dos tuberias independientes");
        System.out.println("  (getInputStream y getErrorStream). Permite filtrar errores por separado, pero exige");
        System.out.println("  leer ambos flujos concurrentemente para evitar bloqueos por llenado de buffer.");
        System.out.println("* Flujos combinados (redirectErrorStream(true)): redirige stderr al mismo canal que");
        System.out.println("  stdout, preservando el orden cronologico exacto en que se emitieron los mensajes");
        System.out.println("  y simplificando la lectura a un unico BufferedReader.");
    }

    /**
     * M4.4: Redirección a ficheros: sobrescritura, añadido (append) y fichero de errores separado.
     */
    private void registrarEnFicheros() throws IOException, InterruptedException {
        Files.createDirectories(DIR_LOGS);

        File ficheroSobrescribir = DIR_LOGS.resolve("salida_sobrescrita.log").toFile();
        File ficheroAnadir = DIR_LOGS.resolve("salida_acumulada.log").toFile();
        File ficheroErrores = DIR_LOGS.resolve("errores_independientes.log").toFile();

        String marcaTiempo = LocalDateTime.now().format(FORMATO_HORA);

        // 1. Modo sobrescritura: Redirect.to(...)
        List<String> cmd1 = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "echo", "[" + marcaTiempo + "] Registro sobrescrito (Redirect.to)")
                : List.of("sh", "-c", "echo '[" + marcaTiempo + "] Registro sobrescrito (Redirect.to)'");

        ProcessBuilder pbSobrescribir = new ProcessBuilder(cmd1);
        pbSobrescribir.redirectOutput(ProcessBuilder.Redirect.to(ficheroSobrescribir));
        pbSobrescribir.start().waitFor();

        // 2. Modo añadir: Redirect.appendTo(...)
        List<String> cmd2 = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "echo", "[" + marcaTiempo + "] Nueva linea anadida (Redirect.appendTo)")
                : List.of("sh", "-c", "echo '[" + marcaTiempo + "] Nueva linea anadida (Redirect.appendTo)'");

        ProcessBuilder pbAnadir = new ProcessBuilder(cmd2);
        pbAnadir.redirectOutput(ProcessBuilder.Redirect.appendTo(ficheroAnadir));
        pbAnadir.start().waitFor();

        // 3. Errores en fichero independiente: redirectError(Redirect.to(...))
        List<String> cmd3 = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "dir", "carpeta_que_no_existe_log")
                : List.of("ls", "/carpeta_que_no_existe_log");

        ProcessBuilder pbErrores = new ProcessBuilder(cmd3);
        pbErrores.redirectError(ProcessBuilder.Redirect.to(ficheroErrores));
        pbErrores.start().waitFor();

        System.out.println("\nRegistros generados en " + DIR_LOGS.toAbsolutePath() + ":");
        mostrarContenidoFichero("1) Sobrescritura (salida_sobrescrita.log)", ficheroSobrescribir.toPath());
        mostrarContenidoFichero("2) Acumulado (salida_acumulada.log)", ficheroAnadir.toPath());
        mostrarContenidoFichero("3) Errores separados (errores_independientes.log)", ficheroErrores.toPath());
    }

    /**
     * M4.5: Comunicación bidireccional padre-hijo con EcoLector mediante getOutputStream() y PrintWriter.
     */
    private void comunicacionPadreHijo() throws IOException, InterruptedException {
        String classpath = System.getProperty("java.class.path");
        List<String> comando = List.of("java", "-cp", classpath, EcoLector.class.getName());

        ProcessBuilder pb = new ProcessBuilder(comando);
        Process hijo = pb.start();

        System.out.println("\nIniciando dialogo bidireccional con EcoLector (escribe 'FIN' para terminar):");

        try (BufferedReader desdeHijo = new BufferedReader(
                new InputStreamReader(hijo.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter haciaHijo = new PrintWriter(
                     new OutputStreamWriter(hijo.getOutputStream(), StandardCharsets.UTF_8), true)) {

            // Leemos el saludo inicial del proceso hijo
            String saludo = desdeHijo.readLine();
            if (saludo != null) {
                System.out.println("Hijo  -> " + saludo);
            }

            while (true) {
                String mensaje = Consola.leerInput("Padre -> Envia texto al hijo (o 'FIN' para cerrar): ");
                if ("FIN".equalsIgnoreCase(mensaje)) {
                    haciaHijo.println("SALIR");
                    String despedida = desdeHijo.readLine();
                    if (despedida != null) {
                        System.out.println("Hijo  -> " + despedida);
                    }
                    break;
                }

                haciaHijo.println(mensaje);
                String respuesta = desdeHijo.readLine();
                if (respuesta != null) {
                    System.out.println("Hijo  -> " + respuesta);
                }
            }
        } // Al salir del try-with-resources se cierra automáticamente el OutputStream del padre

        int exitCode = hijo.waitFor();
        System.out.println("EcoLector finalizo limpiamente con codigo: " + exitCode);
    }

    /**
     * M4.6: Demostración independiente de inheritIO() (incompatible con redirecciones a pipe o fichero).
     */
    private void demostrarHerenciaConsola() throws IOException, InterruptedException {
        System.out.println("\nLanzando subproceso con inheritIO() (el hijo escribe directamente en esta consola):");
        List<String> comando = MonitorEntorno.esWindows()
                ? List.of("cmd.exe", "/c", "echo", "[HERENCIA DIRECTA] Este texto sale directo por la consola padre sin BufferedReader.")
                : List.of("sh", "-c", "echo '[HERENCIA DIRECTA] Este texto sale directo por la consola padre sin BufferedReader.'");

        ProcessBuilder pb = new ProcessBuilder(comando);
        pb.inheritIO();

        Process proceso = pb.start();
        int exitCode = proceso.waitFor();
        System.out.println("Subproceso heredado finalizado con codigo: " + exitCode);
    }

    private void mostrarContenidoFichero(String titulo, Path ruta) throws IOException {
        System.out.println("\n--- " + titulo + " ---");
        if (Files.exists(ruta)) {
            String contenido = Files.readString(ruta, obtenerCharsetConsola());
            System.out.print(contenido.isBlank() ? "(vacio)\n" : contenido);
        }
    }

    private Charset obtenerCharsetConsola() {
        return MonitorEntorno.esWindows() ? Charset.defaultCharset() : StandardCharsets.UTF_8;
    }
}