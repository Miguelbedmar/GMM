package es.ilerna.psp.gmm.worker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Proceso auxiliar (M4.5) que recibe mensajes desde el proceso padre
 * a través de su entrada estándar (System.in) y devuelve respuestas procesadas.
 */
public class EcoLector {

    public static void main(String[] args) {
        System.out.println("[EcoLector PID " + ProcessHandle.current().pid() + "] Listo para recibir mensajes.");
        System.out.flush();

        int contador = 0;

        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            String linea;
            while ((linea = lector.readLine()) != null) {
                String texto = linea.trim();

                if ("SALIR".equalsIgnoreCase(texto) || "EXIT".equalsIgnoreCase(texto)) {
                    System.out.println("[EcoLector] Orden de finalizacion recibida. Total procesados: " + contador);
                    System.out.flush();
                    break;
                }

                contador++;
                String respuesta = String.format("[ECO #%d] (%d chars) -> %s",
                        contador, texto.length(), texto.toUpperCase());
                System.out.println(respuesta);
                System.out.flush();
            }

            System.out.println("[EcoLector] Flujo de entrada cerrado. Terminando proceso hijo correctamente.");
        } catch (IOException e) {
            System.err.println("[EcoLector] Error leyendo entrada estandar: " + e.getMessage());
            System.exit(1);
        }
    }
}