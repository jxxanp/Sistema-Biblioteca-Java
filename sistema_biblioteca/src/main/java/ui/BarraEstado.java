package ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;

/** Barra inferior para mostrar mensajes al usuario (informacion, exito o error). */
public class BarraEstado extends HBox {

    public enum Tipo { INFO, OK, ERROR }

    private final Circle punto = new Circle(4);
    private final Label texto = new Label();

    public BarraEstado() {
        getStyleClass().add("barra-estado");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);
        getChildren().addAll(punto, texto);
        mostrar("Listo.", Tipo.INFO);
    }

    public void mostrar(String mensaje, Tipo tipo) {
        texto.setText(mensaje);
        punto.getStyleClass().setAll("punto", "punto-" + tipo.name().toLowerCase());
    }
}
