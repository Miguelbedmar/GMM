package es.ilerna.psp.gmm;

import es.ilerna.psp.gmm.bernstein.AnalizadorBernstein;
import es.ilerna.psp.gmm.comunicacion.GestorComunicacionIO;
import es.ilerna.psp.gmm.entorno.MonitorEntorno;
import es.ilerna.psp.gmm.planificacion.SimuladorPlanificacion;
import es.ilerna.psp.gmm.procesos.ControlCicloVida;
import es.ilerna.psp.gmm.procesos.EjecutorMultiplataforma;
import es.ilerna.psp.gmm.procesos.HistorialProcesos;
import es.ilerna.psp.gmm.procesos.Lanzador;
import es.ilerna.psp.gmm.util.Consola;
import es.ilerna.psp.gmm.util.Modulo;

import static es.ilerna.psp.gmm.util.Consola.showMessage;

public class MenuPrincipal {
    private static final String LINEA = "=".repeat(52);

    private static final String[] OPCIONES = {
            "Informacion del sistema",
            "Ejecutor multiplataforma de comandos",
            "Control y supervision de procesos",
            "Gestion de entrada/salida y logs",
            "Procesamiento paralelo de ficheros",
            "Analisis de dependencias de Bernstein",
            "Simulador planificador de CPU",
            "Consultar registros de ejecución"
    };

    private final Modulo[] modulos = new Modulo[OPCIONES.length];

    public MenuPrincipal() {
        for (int i = 0; i < OPCIONES.length; i++) {
            final String opciones = OPCIONES[i];
            modulos[i] = () -> System.out.println("[" + opciones + "] ->modulo pendiente de implementar");
        }
        modulos[0] = () -> new MonitorEntorno().informeSistema();
        modulos[1] = () -> new EjecutorMultiplataforma().iniciarMenu();
        modulos[2] = () -> new ControlCicloVida().iniciarMenu();
        modulos[3] = () -> new GestorComunicacionIO().iniciarMenu();
        modulos[4] = () -> new Lanzador().iniciarMenu();
        modulos[5] = () -> new AnalizadorBernstein().iniciarMenu();
        modulos[6] = () -> new SimuladorPlanificacion().iniciarMenu();
        modulos[7] = () -> HistorialProcesos.mostrarHistorial();    }

    public void iniciarPrograma() {
        int opcion;

        do {
            imprimirCabecera();
            mostrarOpciones();
            opcion = Consola.leerNumeroEntero("Seleccione una opcion ", 0, OPCIONES.length);

            if (opcion != 0) {
                ejecucionModulo(opcion - 1);
                Consola.pausa();
            }

        } while (opcion != 0);

        System.out.print("Vuelva Pronto......");

    }

    private void ejecucionModulo(int indice) {
        System.out.println("\n --- " + OPCIONES[indice].toUpperCase() + "---");
        try {
            modulos[indice].Ejecutar();
        } catch (Exception e) {
            showMessage("Error en el modulo\n");

            System.out.println(e.getMessage());
        }
    }

    private void imprimirCabecera() {
        System.out.println();
        System.out.println(LINEA);
        System.out.println("GMM-JAVA | GESTOR MULTIPROCESO");
        System.out.println(LINEA);
        System.out.println("Sistema operativo: " + System.getProperty("os.name", "desconocido"));
        System.out.println("Version de java " + System.getProperty("java.version", "desnonocida"));
        System.out.println("Procesadores disponibles: " + Runtime.getRuntime().availableProcessors());
        System.out.println(LINEA);

    }

    private void mostrarOpciones() {
        for (int i = 0; i < OPCIONES.length; i++) {
            System.out.println("[" + (i + 1) + "]" + OPCIONES[i]);
        }
        System.out.println("[0] Salir\n");
    }


}
