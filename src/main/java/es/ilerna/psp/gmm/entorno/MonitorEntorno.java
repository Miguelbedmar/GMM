package es.ilerna.psp.gmm.entorno;

import java.util.Locale;
import java.util.Map;

public class MonitorEntorno {
    private static final String NO_DISPONIBLE = "(no disponible)";


    public void informe() {
        propiedadeSistema();
        jvm();
        variablesEntorno();
        mostrarPlataforma();
    }

    private void propiedadeSistema() {

    }

    private void jvm() {
        Runtime rtjvm = Runtime.getRuntime();
        System.out.print("\n == JVM ==");
        imprimirEtiqueta("Procesadores disponibles", String.valueOf(rtjvm.availableProcessors()));
        imprimirEtiqueta("Memoria total del heap", aMega((rtjvm.totalMemory())));
        imprimirEtiqueta("Memoria libre del heap", aMega(rtjvm.freeMemory()));
        imprimirEtiqueta("Memoria máxima del jvm", aMega(rtjvm.maxMemory()));
        System.out.print("Nota : valores de la memoria gestionada por la propia JVM");
        System.out.print("No tiene por que ser la memoria total del dispositivo");

    }

    private void variablesEntorno() {
        Map<String, String> entorno = new ProcessBuilder().environment();
        System.out.print("\n == VARIABLES DE ENTORNO ==");
        imprimirEtiqueta("PATH", entorno.get("PATH"));
        imprimirEtiqueta("JAVA_HOME", entorno.get("JAVA_HOME"));

        if (esWindows()) {
            imprimirEtiqueta("TEMP", entorno.get("TEMP"));
            imprimirEtiqueta("TMP", entorno.get("TMP"));
        }
        if (esLinux()) {
            imprimirEtiqueta("HOME", entorno.get("HOME"));
        }
    }

    private void mostrarPlataforma() {
        System.out.println("\n== PLATAFORMA ==");
        if (esWindows()) {
            System.out.println("Sistema reconocida : Windows");
        } else if (esLinux()) {
            System.out.println("Plataforma reconocida: Linux");

        } else {
            System.out.println("Error!  Sistema no soportado para la ejecucion de comandos específicos");
        }
    }

    public static boolean esWindows() {
        return getNombreSistema().contains("win");
    }

    public static boolean esLinux() {
        return getNombreSistema().contains("nux");
    }

    private static String getNombreSistema() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    }

    private void imprimirEtiqueta(String etiqueta, String valor) {
        System.out.println(etiqueta + ": " + (valor == null || valor.isBlank() ? NO_DISPONIBLE : valor));
    }

    private String aMega(long bytes) {
        return (bytes / (1024 * 1024) + " MB ");
    }
}
