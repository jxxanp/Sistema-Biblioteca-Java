package utils;

import java.time.LocalDate;

/** Validadores listos para usar, escritos como lambdas sobre la interfaz funcional Validador. */
public final class Validaciones {
    private Validaciones() { }

    public static final Validador<String> NO_VACIO =
            s -> s != null && !s.trim().isEmpty();
    public static final Validador<String> CORREO_VALIDO =
            s -> s != null && s.matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
    public static final Validador<String> DOCUMENTO_VALIDO =
            s -> s != null && s.matches("\\d{6,12}");
    public static final Validador<String> TELEFONO_VALIDO =
            s -> s != null && s.matches("\\d{7,10}");
    public static final Validador<Integer> ANIO_VALIDO =
            a -> a != null && a >= 1000 && a <= LocalDate.now().getYear();
    public static final Validador<Integer> NO_NEGATIVO =
            n -> n != null && n >= 0;

    /** Lanza IllegalArgumentException con el mensaje dado si el valor no cumple el validador. */
    public static <T> void exigir(Validador<T> validador, T valor, String mensaje) {
        if (!validador.validar(valor)) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
