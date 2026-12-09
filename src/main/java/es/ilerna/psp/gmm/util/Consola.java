package es.ilerna.psp.gmm.util;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class Consola {
    //Propiedades de la clase
    private static final Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);

    private Consola() {

    }

    /**METODOS AUXILIARES **/
    public static String leerInput(String mensaje) {

        System.out.print(mensaje);
        try {
            return sc.nextLine().trim();
        } catch (NoSuchElementException e) {
            System.out.println("\n Entrada cerrada saliendo \n" + e.getMessage());
            System.exit(0);
            return "";
        }
    }
    /**Pedimos un numero entero y validamos entre un minimo
     * y un maximo  si supera el maximo repetimos
     *  el procedimiento hasta que se encuentre dentro de los margenes y sea valido.**/
    public static int leerNumeroEntero(String mensaje, int min, int max) {
        while (true) {
            try {
                String texto = leerInput(mensaje);
                int valor = Integer.parseInt(texto);
                if (valor > min && valor < max) return valor;
            } catch (NumberFormatException e) {
                System.out.println("ERROR!" + e.getMessage());
            }
        }

    }

    public static void pausa() { // Indicamos al usuario  si dessea salir al menu
        leerInput(" \n Pulse la tecla Entrer si desea volver al menu \n");
    }
}



