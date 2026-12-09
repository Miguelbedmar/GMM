package es.ilerna.psp.gmm.worker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static es.ilerna.psp.gmm.util.Consola.showMessage;

/**
 * Programa Java auxiliar diseñado para ser lanzado como subproceso desde GMM-Java.
 * Permite verificar el classpath, el directorio de trabajo, la recepción de
 * argumentos dinámicos y códigos de salida personalizados.
 */
public class ClaseAuxiliar {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        lanzadorSubProcesos(args);
    }


    private static int parsearCodigoSalida(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            showMessage("Aviso codigo de salida invalido'" + valor + "',se usara 1");
            return 1;
        }
    }


    private static void lanzadorSubProcesos(String[] args) {
        long pid = ProcessHandle.current().pid();

        String horaActual = LocalDateTime.now().format(FORMATO_HORA);

        System.out.println("=== EJECUCION SUBPROCESOS === ");
        System.out.println("Hora de inicio : " + horaActual);
        System.out.println("PID subproceso :" + pid);
        System.out.println("Directorio : " + System.getProperty("user.dir"));
        System.out.println("Argumentos (" + args.length + "):");

        int codigoSalida = 0;
        int segundosEspera = 0;
        if (args.length == 0) {
            showMessage("Ningun argumento recibido");
        } else {
            for (int i = 0; i < args.length; i++) {
                System.out.println("[" + i + "]->" + args[i]);

                if (args[i].startsWith("--exit=")) {
                    codigoSalida = parsearCodigoSalida(args[i].substring("--exit=".length()));
                } else if (args[i].startsWith("--sleep=")) {
                    segundosEspera = parsearCodigoSalida(args[i].substring("--sleep".length()));
                }
            }
        }
        if (segundosEspera > 0) {
            System.out.println("Simulando tarea pesada durante " + segundosEspera + " segundos...");
            try {
                Thread.sleep(segundosEspera * 1000L);
                System.out.println("Espera completada con exito.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Subproceso interrumpido durante la espera.");
                System.exit(130);
            }
        }
        System.out.println("Finalizando  proceso auxiliar con condigo " + codigoSalida);
        if (codigoSalida != 0) {
            System.exit(codigoSalida);
        }


    }
}
