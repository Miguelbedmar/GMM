package util;

import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;
public final class Consola {
    //Propiedades de la clase
    private static final Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8);

    private Consola() {

    }


    public static String leerInput(String mensaje) {

        System.out.print(mensaje);
        try {
            return sc.nextLine().trim();
        }catch (NoSuchElementException e){
            System.out.println("\n Entrada cerrada saliendo \n");
            System.exit(0);
            return "";
        }


    }

    public static int leerNumeroEntero(String mensaje, int min, int max) {
        return 0;
    }

    public static void pausa() {
        leerInput(" \n Pulse la tecla Entrer si desea volver al menu \n");
    }
}



