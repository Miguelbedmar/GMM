package es.ilerna.psp.gmm.bernstein;

import es.ilerna.psp.gmm.util.Consola;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Módulo 06: Analizador de Dependencias de Bernstein.
 * Evalúa las tres condiciones de Bernstein entre parejas de tareas para determinar
 * si pueden ejecutarse en paralelo o presentan conflictos RAW, WAR o WAW.
 */
public class AnalizadorBernstein {

    public void iniciarMenu() {
        int opcion;
        do {
            System.out.println("\n== ANALIZADOR DE DEPENDENCIAS DE BERNSTEIN (MODULO 06) ==");
            System.out.println("[1] Ejecutar analisis con conjunto de ejemplo (5 tareas)");
            System.out.println("[2] Introducir tareas manualmente y analizar (minimo 4 tareas)");
            System.out.println("[0] Volver al menu principal\n");

            opcion = Consola.leerNumeroEntero("Seleccione una opcion: ", 0, 2);

            switch (opcion) {
                case 1 -> {
                    analizarConjunto(crearEjemploPredefinido());
                    Consola.pausa();
                }
                case 2 -> {
                    List<TareaBernstein> personalizadas = solicitarTareasUsuario();
                    if (!personalizadas.isEmpty()) {
                        analizarConjunto(personalizadas);
                    }
                    Consola.pausa();
                }
            }
        } while (opcion != 0);
    }

    /**
     * Conjunto predefinido de 5 tareas que combina parejas paralelizables y conflictos RAW, WAR y WAW.
     */
    private List<TareaBernstein> crearEjemploPredefinido() {
        List<TareaBernstein> tareas = new ArrayList<>();
        tareas.add(new TareaBernstein("T1", Set.of("A", "B"), Set.of("C")));
        tareas.add(new TareaBernstein("T2", Set.of("C", "D"), Set.of("E")));
        tareas.add(new TareaBernstein("T3", Set.of("B"), Set.of("A")));
        tareas.add(new TareaBernstein("T4", Set.of("F"), Set.of("C")));
        tareas.add(new TareaBernstein("T5", Set.of("G"), Set.of("H")));
        return tareas;
    }

    /**
     * M6.1: Permite al usuario definir sus propias tareas con conjuntos L(P) y E(P).
     */
    private List<TareaBernstein> solicitarTareasUsuario() {
        int total = Consola.leerNumeroEntero("Numero de tareas a evaluar (entre 4 y 10): ", 4, 10);
        List<TareaBernstein> tareas = new ArrayList<>();

        System.out.println("Introduce las variables separadas por comas (o '-' si el conjunto es vacio):");
        for (int i = 1; i <= total; i++) {
            String id = Consola.leerInput("\nIdentificador de tarea #" + i + " (ej. T" + i + "): ");
            if (id.isBlank()) {
                id = "T" + i;
            }
            String rawLectura = Consola.leerInput("  Variables que LEE L(" + id + ") (ej. A, B): ");
            String rawEscritura = Consola.leerInput("  Variables que ESCRIBE E(" + id + ") (ej. C): ");

            tareas.add(new TareaBernstein(id, parsearVariables(rawLectura), parsearVariables(rawEscritura)));
        }
        return tareas;
    }

    private Set<String> parsearVariables(String entrada) {
        Set<String> conjunto = new LinkedHashSet<>();
        if (entrada == null || entrada.isBlank() || "-".equals(entrada.trim())) {
            return conjunto;
        }
        for (String token : entrada.split(",")) {
            String limpia = token.trim().toUpperCase();
            if (!limpia.isEmpty()) {
                conjunto.add(limpia);
            }
        }
        return conjunto;
    }

    /**
     * Ejecuta el análisis completo: listado, diagnóstico por parejas, matriz y grafo (M6.2 - M6.5).
     */
    public void analizarConjunto(List<TareaBernstein> tareas) {
        int n = tareas.size();
        boolean[][] compatible = new boolean[n][n];
        List<String> aristasGrafo = new ArrayList<>();

        System.out.println("\n================ DEFINICION DE TAREAS (M6.1) ================");
        for (TareaBernstein t : tareas) {
            System.out.println("  " + t);
        }

        System.out.println("\n=========== DIAGNOSTICO POR PAREJAS (M6.2 y M6.3) ===========");
        for (int i = 0; i < n; i++) {
            compatible[i][i] = false; // Una tarea no se paraleliza consigo misma
            for (int j = i + 1; j < n; j++) {
                TareaBernstein pi = tareas.get(i);
                TareaBernstein pj = tareas.get(j);

                // Condiciones de Bernstein:
                // 1) E(Pi) ∩ L(Pj) = Ø  -> Si no es vacío: conflicto RAW (Read After Write)
                Set<String> raw = interseccion(pi.getEscritura(), pj.getLectura());
                // 2) L(Pi) ∩ E(Pj) = Ø  -> Si no es vacío: conflicto WAR (Write After Read)
                Set<String> war = interseccion(pi.getLectura(), pj.getEscritura());
                // 3) E(Pi) ∩ E(Pj) = Ø  -> Si no es vacío: conflicto WAW (Write After Write)
                Set<String> waw = interseccion(pi.getEscritura(), pj.getEscritura());

                boolean sonCompatibles = raw.isEmpty() && war.isEmpty() && waw.isEmpty();
                compatible[i][j] = sonCompatibles;
                compatible[j][i] = sonCompatibles;

                System.out.printf("%nPareja (%s, %s): ", pi.getId(), pj.getId());
                if (sonCompatibles) {
                    System.out.println("COMPATIBLES (pueden ejecutarse en paralelo)");
                    System.out.println("  -> Cumple las 3 condiciones: E(Pi)nL(Pj)=O, L(Pi)nE(Pj)=O, E(Pi)nE(Pj)=O.");
                } else {
                    System.out.println("INCOMPATIBLES (dependencia detectada)");
                    List<String> detalles = new ArrayList<>();
                    if (!raw.isEmpty()) {
                        System.out.println("  -> Incumple E(" + pi.getId() + ") n L(" + pj.getId()
                                + ") = O | Conflicto RAW en: " + raw);
                        detalles.add("RAW" + raw);
                    }
                    if (!war.isEmpty()) {
                        System.out.println("  -> Incumple L(" + pi.getId() + ") n E(" + pj.getId()
                                + ") = O | Conflicto WAR en: " + war);
                        detalles.add("WAR" + war);
                    }
                    if (!waw.isEmpty()) {
                        System.out.println("  -> Incumple E(" + pi.getId() + ") n E(" + pj.getId()
                                + ") = O | Conflicto WAW en: " + waw);
                        detalles.add("WAW" + waw);
                    }
                    aristasGrafo.add(pi.getId() + " ---> " + pj.getId() + "  [" + String.join(", ", detalles) + "]");
                }
            }
        }

        imprimirMatrizCompatibilidad(tareas, compatible);
        imprimirGrafoDependencias(tareas, aristasGrafo);
        imprimirNotaTeorica();
    }

    private Set<String> interseccion(Set<String> a, Set<String> b) {
        Set<String> resultado = new LinkedHashSet<>(a);
        resultado.retainAll(b);
        return resultado;
    }

    /**
     * M6.4: Matriz simétrica de compatibilidad entre tareas.
     */
    private void imprimirMatrizCompatibilidad(List<TareaBernstein> tareas, boolean[][] compatible) {
        System.out.println("\n============= MATRIZ DE COMPATIBILIDAD (M6.4) ===============");
        System.out.println("Leyenda: [SI] = Paralelizables | [NO] = Dependientes | [--] = Misma tarea\n");

        System.out.printf("%-8s", "");
        for (TareaBernstein t : tareas) {
            System.out.printf("%-8s", t.getId());
        }
        System.out.println();

        for (int i = 0; i < tareas.size(); i++) {
            System.out.printf("%-8s", tareas.get(i).getId());
            for (int j = 0; j < tareas.size(); j++) {
                if (i == j) {
                    System.out.printf("%-8s", "--");
                } else {
                    System.out.printf("%-8s", compatible[i][j] ? "SI" : "NO");
                }
            }
            System.out.println();
        }
    }

    /**
     * M6.5: Representación textual del grafo dirigido de dependencias respetando el orden secuencial.
     */
    private void imprimirGrafoDependencias(List<TareaBernstein> tareas, List<String> aristas) {
        System.out.println("\n=============== GRAFO DE DEPENDENCIAS (M6.5) ================");
        System.out.print("Nodos: ");
        for (int i = 0; i < tareas.size(); i++) {
            System.out.print(tareas.get(i).getId() + (i < tareas.size() - 1 ? ", " : "\n"));
        }

        if (aristas.isEmpty()) {
            System.out.println("Aristas: (ninguna; todas las tareas son independientes entre si)");
        } else {
            System.out.println("Aristas dirigidas (Pi -> Pj indica precedencia obligatoria):");
            for (String arista : aristas) {
                System.out.println("  " + arista);
            }
        }
    }

    private void imprimirNotaTeorica() {
        System.out.println("\n--- ALCANCE DEL MODELO DE BERNSTEIN ---");
        System.out.println("* Las condiciones de Bernstein constituyen un analisis ESTATICO basado en los");
        System.out.println("  conjuntos declarados de lectura y escritura.");
        System.out.println("* Su cumplimiento asegura determinismo a nivel de acceso a variables, pero NO");
        System.out.println("  garantiza por si solo la ausencia de problemas reales en ejecucion (interbloqueos");
        System.out.println("  por recursos externos, punteros/aliasing dinamico o sincronizacion de E/S).");
    }
}