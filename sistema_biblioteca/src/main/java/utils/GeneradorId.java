package utils;

import model.Identificable;

import java.util.List;

/** Genera identificadores consecutivos con prefijo: L001, L002, S001, P001... */
public final class GeneradorId {
    private GeneradorId() { }

    /** Calcula el siguiente id: toma el mayor número usado con ese prefijo y le suma 1. */
    public static String siguiente(String prefijo, List<? extends Identificable> existentes) {
        int maximo = existentes.stream()
                .mapToInt(e -> Integer.parseInt(e.getId().substring(prefijo.length())))
                .max()
                .orElse(0);
        return String.format("%s%03d", prefijo, maximo + 1);
    }
}
