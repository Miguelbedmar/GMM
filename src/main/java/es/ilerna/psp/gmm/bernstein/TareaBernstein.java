package es.ilerna.psp.gmm.bernstein;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Representa una tarea dentro del modelo de Bernstein con su identificador,
 * su conjunto de lectura L(P) y su conjunto de escritura E(P).
 */
public class TareaBernstein {

    private final String id;
    private final Set<String> lectura;   // L(P)
    private final Set<String> escritura; // E(P)

    public TareaBernstein(String id, Set<String> lectura, Set<String> escritura) {
        this.id = id.trim();
        this.lectura = Collections.unmodifiableSet(new LinkedHashSet<>(lectura));
        this.escritura = Collections.unmodifiableSet(new LinkedHashSet<>(escritura));
    }

    public String getId() {
        return id;
    }

    public Set<String> getLectura() {
        return lectura;
    }

    public Set<String> getEscritura() {
        return escritura;
    }

    @Override
    public String toString() {
        return String.format("%s -> L(%s)=%s | E(%s)=%s", id, id, lectura, id, escritura);
    }
}