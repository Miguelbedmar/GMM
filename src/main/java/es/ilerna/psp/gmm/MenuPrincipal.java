package es.ilerna.psp.gmm;

import es.ilerna.psp.gmm.util.Consola;
import es.ilerna.psp.gmm.util.Modulo;
public class MenuPrincipal {
    private static final String LINEA = "=".repeat(52);

    private static final String[] OPCIONES = {
            "Informacion del sitema",
            "Ejecutor multiplataforma de comandos",
            "Control y supervision de procesos",
            "Gestion de entrada/salida y logs",
            "Procesamiento paralelo de ficheros",
            "Analisis de dependencias de Bernstein",
            "Simulador planificador de CPU",
            "Consultar registros de ejecución"
    };

    private final Modulo[] modulos = new Modulo[OPCIONES.length];

    public void menuPrincipal (){

    }



}
