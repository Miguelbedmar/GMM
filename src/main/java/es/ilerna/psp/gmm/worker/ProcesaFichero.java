package es.ilerna.psp.gmm.worker;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Proceso secundario (M5.2) que cuenta las apariciones de una vocal concreta
 * en un fichero UTF-8 y guarda el resultado en un fichero independiente.
 * <p>
 * Argumentos esperados:
 * args[0] -> Ruta del fichero de entrada
 * args[1] -> Vocal a contar (A, E, I, O, U)
 * args[2] -> Ruta del fichero de salida (ej. src/resultados/Resultado_A.txt)
 * args[3] -> Ruta del fichero de errores (ej. src/resultados/Errores_A.txt)
 */
public class ProcesaFichero {

    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Uso: ProcesadorFichero <ficheroEntrada> <vocal> <ficheroResultado> <ficheroErrores>");
            System.exit(1);
        }

        Path rutaEntrada = Path.of(args[0]);
        char vocalObjetivo = Character.toLowerCase(args[1].trim().charAt(0));
        Path rutaResultado = Path.of(args[2]);
        Path rutaErrores = Path.of(args[3]);

        try {
            if (!Files.exists(rutaEntrada) || !Files.isRegularFile(rutaEntrada)) {
                throw new IOException("El fichero de entrada no existe o no es valido: " + rutaEntrada);
            }

            long contador = contarVocal(rutaEntrada, vocalObjetivo);

            if (rutaResultado.getParent() != null) {
                Files.createDirectories(rutaResultado.getParent());
            }

            String contenidoResultado = String.format(
                    "Vocal: %c%nFichero: %s%nApariciones: %d%nPID proceso: %d%n",
                    Character.toUpperCase(vocalObjetivo),
                    rutaEntrada.getFileName(),
                    contador,
                    ProcessHandle.current().pid()
            );

            Files.writeString(rutaResultado, contenidoResultado, StandardCharsets.UTF_8);

        } catch (Exception e) {
            registrarError(rutaErrores, e.getMessage());
            System.err.println("Error procesando vocal " + Character.toUpperCase(vocalObjetivo) + ": " + e.getMessage());
            System.exit(2);
        }
    }

    private static long contarVocal(Path fichero, char vocalMinuscula) throws IOException {
        long total = 0;
        try (BufferedReader br = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            int caracter;
            while ((caracter = br.read()) != -1) {
                if (Character.toLowerCase((char) caracter) == vocalMinuscula) {
                    total++;
                }
            }
        }
        return total;
    }

    private static void registrarError(Path rutaErrores, String mensaje) {
        try {
            if (rutaErrores.getParent() != null) {
                Files.createDirectories(rutaErrores.getParent());
            }
            Files.writeString(rutaErrores, "ERROR: " + mensaje + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException ioEx) {
            System.err.println("No se pudo escribir el fichero de errores: " + ioEx.getMessage());
        }
    }
}