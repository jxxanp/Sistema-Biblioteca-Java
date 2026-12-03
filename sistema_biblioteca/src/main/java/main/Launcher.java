package main;

/**
 * Ejecutar ESTA clase desde IntelliJ. JavaFX no arranca bien si la clase con main
 * extiende Application cuando las librerias estan en el classpath (sin modulos).
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
