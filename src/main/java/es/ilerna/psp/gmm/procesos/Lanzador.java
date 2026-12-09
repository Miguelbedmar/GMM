package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.util.Consola;
import es.ilerna.psp.gmm.worker.ProcesaFichero;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Módulo 05: Procesamiento paralelo de ficheros mediante Lanzador y ProcesadorFichero.
 * Reparte el conteo de las 5 vocales entre 5 procesos Java independientes,
 * compara tiempos secuenciales vs concurrentes y valida contra un conteo de referencia.
 */
public class Lanzador {

    private static final char[] VOCALES = {'A', 'E', 'I', 'O', 'U'};
    private static final Path FICHERO_POR_DEFECTO = Path.of("src", "datos", "texto_prueba.txt");
    private static final Path DIR_RESULTADOS = Path.of("src", "resultados");

    public void iniciarMenu() {
        int opcion;
        do {
            System.out.println("\n== PROCESAMIENTO PARALELO DE FICHEROS (MODULO 05) ==");
            System.out.println("[1] Ejecutar analisis paralelo y comparativa (texto_prueba.txt por defecto)");
            System.out.println("[2] Ejecutar analisis indicando ruta personalizada de fichero");
            System.out.println("[3] Generar contenido de prueba extenso en src/datos/texto_prueba.txt");
            System.out.println("[0] Volver al menu principal\n");

            opcion = Consola.leerNumeroEntero("Seleccione una opcion: ", 0, 3);

            switch (opcion) {
                case 1 -> {
                    ejecutarAnalisisCompleto(FICHERO_POR_DEFECTO);
                    Consola.pausa();
                }
                case 2 -> {
                    String ruta = Consola.leerInput("Introduce la ruta del fichero UTF-8: ");
                    if (!ruta.isBlank()) {
                        ejecutarAnalisisCompleto(Path.of(ruta));
                    }
                    Consola.pausa();
                }
                case 3 -> {
                    generarFicheroPruebaExtenso();
                    Consola.pausa();
                }
            }
        } while (opcion != 0);
    }

    public void ejecutarAnalisisCompleto(Path ficheroEntrada) {
        if (!Files.exists(ficheroEntrada) || !Files.isRegularFile(ficheroEntrada)) {
            Consola.showMessage("Error: El fichero no existe -> " + ficheroEntrada.toAbsolutePath());
            return;
        }

        try {
            Files.createDirectories(DIR_RESULTADOS);
            long tamanoBytes = Files.size(ficheroEntrada);
            System.out.println("\nPreparando analisis sobre: " + ficheroEntrada.toAbsolutePath()
                    + " (" + tamanoBytes + " bytes)");

            // 1. Ejecución SECUENCIAL: lanzar y esperar uno a uno
            System.out.println("-> Ejecutando modalidad SECUENCIAL (5 procesos uno tras otro)...");
            long inicioSec = System.nanoTime();
            Map<Character, Integer> exitSecuencial = ejecutarSecuencial(ficheroEntrada);
            long tiempoSecNs = System.nanoTime() - inicioSec;

            // 2. Ejecución CONCURRENTE: lanzar los 5 antes de esperar a ninguno
            System.out.println("-> Ejecutando modalidad CONCURRENTE (5 procesos simultaneos)...");
            long inicioConc = System.nanoTime();
            Map<Character, Integer> exitConcurrente = ejecutarConcurrente(ficheroEntrada);
            long tiempoConcNs = System.nanoTime() - inicioConc;

            // 3. Lectura de resultados almacenados y comprobación de referencia
            Map<Character, Long> resultadosProcesos = leerResultadosFicheros();
            Map<Character, Long> referenciaLocal = contarReferenciaSecuencial(ficheroEntrada);

            boolean todosOk = exitConcurrente.values().stream().allMatch(code -> code == 0)
                    && exitSecuencial.values().stream().allMatch(code -> code == 0);
            boolean coincidenConteos = resultadosProcesos.equals(referenciaLocal);

            // 4. Presentar resumen final (formato M5.4)
            imprimirResumenFinal(
                    ficheroEntrada,
                    exitConcurrente,
                    resultadosProcesos,
                    referenciaLocal,
                    tiempoSecNs,
                    tiempoConcNs,
                    todosOk && coincidenConteos
            );

        } catch (IOException e) {
            Consola.showMessage("Error de E/S durante el procesamiento: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Consola.showMessage("Ejecucion interrumpida: " + e.getMessage());
        }
    }

    /**
     * Inicia y espera cada proceso antes de lanzar el siguiente.
     */
    private Map<Character, Integer> ejecutarSecuencial(Path ficheroEntrada)
            throws IOException, InterruptedException {
        Map<Character, Integer> codigosSalida = new LinkedHashMap<>();

        for (char vocal : VOCALES) {
            ProcessBuilder pb = construirProcessBuilder(ficheroEntrada, vocal);
            Process proceso = pb.start();
            int exitCode = proceso.waitFor();
            codigosSalida.put(vocal, exitCode);
        }
        return codigosSalida;
    }

    /**
     * Inicia los 5 procesos antes de comenzar a esperar su finalización para permitir solapamiento.
     */
    private Map<Character, Integer> ejecutarConcurrente(Path ficheroEntrada)
            throws IOException, InterruptedException {
        Map<Character, Process> procesosActivos = new LinkedHashMap<>();
        Map<Character, Integer> codigosSalida = new LinkedHashMap<>();

        // Fase 1: Lanzamiento simultáneo de los 5 procesos
        for (char vocal : VOCALES) {
            ProcessBuilder pb = construirProcessBuilder(ficheroEntrada, vocal);
            procesosActivos.put(vocal, pb.start());
        }

        // Fase 2: Espera y recogida de códigos de salida
        for (Map.Entry<Character, Process> entrada : procesosActivos.entrySet()) {
            int exitCode = entrada.getValue().waitFor();
            codigosSalida.put(entrada.getKey(), exitCode);
        }

        return codigosSalida;
    }

    private ProcessBuilder construirProcessBuilder(Path ficheroEntrada, char vocal) {
        String classpath = System.getProperty("java.class.path");
        Path ficheroResultado = DIR_RESULTADOS.resolve("Resultado_" + vocal + ".txt");
        Path ficheroErrores = DIR_RESULTADOS.resolve("Errores_" + vocal + ".txt");

        List<String> comando = new ArrayList<>();
        comando.add("java");
        comando.add("-cp");
        comando.add(classpath);
        comando.add(ProcesaFichero.class.getName());
        comando.add(ficheroEntrada.toAbsolutePath().toString());
        comando.add(String.valueOf(vocal));
        comando.add(ficheroResultado.toAbsolutePath().toString());
        comando.add(ficheroErrores.toAbsolutePath().toString());

        return new ProcessBuilder(comando);
    }

    private Map<Character, Long> leerResultadosFicheros() throws IOException {
        Map<Character, Long> conteos = new LinkedHashMap<>();

        for (char vocal : VOCALES) {
            Path ficheroRes = DIR_RESULTADOS.resolve("Resultado_" + vocal + ".txt");
            long valor = 0L;
            if (Files.exists(ficheroRes)) {
                for (String linea : Files.readAllLines(ficheroRes, StandardCharsets.UTF_8)) {
                    if (linea.startsWith("Apariciones:")) {
                        valor = Long.parseLong(linea.substring("Apariciones:".length()).trim());
                    }
                }
            }
            conteos.put(vocal, valor);
        }
        return conteos;
    }

    /**
     * Comprobación secuencial de referencia en el proceso principal para validar exactitud.
     */
    private Map<Character, Long> contarReferenciaSecuencial(Path ficheroEntrada) throws IOException {
        Map<Character, Long> ref = new LinkedHashMap<>();
        for (char v : VOCALES) {
            ref.put(v, 0L);
        }

        try (BufferedReader br = Files.newBufferedReader(ficheroEntrada, StandardCharsets.UTF_8)) {
            int c;
            while ((c = br.read()) != -1) {
                char mayus = Character.toUpperCase((char) c);
                if (ref.containsKey(mayus)) {
                    ref.put(mayus, ref.get(mayus) + 1);
                }
            }
        }
        return ref;
    }

    private void imprimirResumenFinal(Path ficheroEntrada,
                                      Map<Character, Integer> exitCodes,
                                      Map<Character, Long> resultadosProcesos,
                                      Map<Character, Long> referencia,
                                      long tiempoSecNs,
                                      long tiempoConcNs,
                                      boolean operacionExitosa) {

        double msSec = tiempoSecNs / 1_000_000.0;
        double msConc = tiempoConcNs / 1_000_000.0;

        System.out.println("\n==================================================");
        System.out.println("ANALISIS DEL FICHERO");
        System.out.println("Fichero: " + ficheroEntrada.getFileName());
        System.out.println("Procesos lanzados: " + VOCALES.length);

        for (char vocal : VOCALES) {
            int code = exitCodes.getOrDefault(vocal, -1);
            String estadoTexto = (code == 0) ? "Finalizado" : "Error (exit " + code + ")";
            long conteoProceso = resultadosProcesos.getOrDefault(vocal, 0L);
            long conteoRef = referencia.getOrDefault(vocal, 0L);

            System.out.printf("%c -> Resultado_%c.txt | %-10s | Conteo: %d (Ref: %d)%n",
                    vocal, vocal, estadoTexto, conteoProceso, conteoRef);
        }

        System.out.printf("%nTiempo secuencial : %.2f ms%n", msSec);
        System.out.printf("Tiempo concurrente: %.2f ms%n", msConc);
        System.out.println("Validacion contra referencia: "
                + (resultadosProcesos.equals(referencia) ? "COINCIDE EXACTAMENTE" : "DISCREPANCIA"));
        System.out.println("Estado de la operacion: " + (operacionExitosa ? "COMPLETADA" : "CON INCIDENCIAS"));
        System.out.println("==================================================");

        System.out.println("\n--- ANALISIS DE RENDIMIENTO (M5.4) ---");
        System.out.println("* Arrancar 5 JVM independientes conlleva una sobrecarga inicial (creacion de");
        System.out.println("  procesos en el SO, carga de clases y reserva de memoria).");
        System.out.println("* Si el fichero es pequeno, ese coste de arranque domina sobre el tiempo de");
        System.out.println("  lectura y la ejecucion concurrente puede tardar parecido o mas que la secuencial.");
        System.out.println("* Con ficheros grandes y varios nucleos disponibles ("
                + Runtime.getRuntime().availableProcessors() + " en este equipo), el solapamiento");
        System.out.println("  temporal aprovecha el paralelismo real y reduce el tiempo total.");
    }

    private void generarFicheroPruebaExtenso() {
        String bloqueBase = "Programacion de Servicios y Procesos en Java: gestion de procesos, "
                + "comunicacion mediante flujos de entrada y salida, planificacion de CPU y "
                + "analisis de dependencias de Bernstein en sistemas Windows y Linux.\n";
        try {
            if (FICHERO_POR_DEFECTO.getParent() != null) {
                Files.createDirectories(FICHERO_POR_DEFECTO.getParent());
            }
            StringBuilder sb = new StringBuilder(bloqueBase.length() * 5000);
            for (int i = 0; i < 5000; i++) {
                sb.append(bloqueBase);
            }
            Files.writeString(FICHERO_POR_DEFECTO, sb.toString(), StandardCharsets.UTF_8);
            System.out.println("Fichero generado correctamente en " + FICHERO_POR_DEFECTO.toAbsolutePath()
                    + " (" + Files.size(FICHERO_POR_DEFECTO) + " bytes).");
        } catch (IOException e) {
            Consola.showMessage("No se pudo generar el fichero de prueba: " + e.getMessage());
        }
    }
}