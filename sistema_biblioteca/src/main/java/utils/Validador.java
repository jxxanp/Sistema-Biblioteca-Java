package utils;

/** Interfaz funcional propia: valida un valor y responde true si es correcto. */
@FunctionalInterface
public interface Validador<T> {
    boolean validar(T valor);
}
