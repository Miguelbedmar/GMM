package es.ilerna.psp.gmm.entorno;

import java.util.Locale;

public class MonitorEntorno {
    private static final String NO_DISPONIBLE = "(no disponible)";


    public void informe() {

    }

    private void propiedadeSistema() {

    }

    private void jvm() {

    }

    private void variablesEntorno() {

    }

    private void mostrarPlataforma() {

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
