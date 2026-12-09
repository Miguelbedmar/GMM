package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.entorno.MonitorEntorno;
import es.ilerna.psp.gmm.util.Consola;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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

    private File solicitarDirectorioTrabajo() {
        String rutaActual = System.getProperty("user.dir");
        System.out.println("\nDirectorio actual por defecto " + rutaActual);
        String entrada = Consola.leerInput("Introduce el directorio de trabajo  \n | Pulse enter para usar el actual");

        Path ruta = entrada.isBlank() ? Path.of(rutaActual) : Path.of(entrada);

        if (!Files.exists(ruta)) {
            Consola.showMessage("Error el directorio" + ruta.toAbsolutePath() + " No existe ");
            return null;
        }
        if (!Files.isDirectory(ruta)) {
            Consola.showMessage("Error:  No es un directorio ");
            return null;
        }
        if (!Files.isReadable(ruta)) {
            Consola.showMessage("Error! en la lectura por porque el directorio no tiene permisos de lectura ");
            return null;
        }

        return ruta.toAbsolutePath().toFile();
    }
    

}
