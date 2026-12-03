package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.UncheckedIOException;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Function;

/** Piezas de interfaz reutilizables por todas las pantallas. */
public final class Componentes {
    private Componentes() { }

    public static VBox encabezado(String titulo, String subtitulo) {
        Label t = new Label(titulo);
        t.getStyleClass().add("titulo-pagina");
        Label s = new Label(subtitulo);
        s.getStyleClass().add("texto-secundario");
        return new VBox(2, t, s);
    }

    public static Label subtitulo(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("subtitulo");
        return l;
    }

    public static VBox campo(String etiqueta, Control control) {
        Label l = new Label(etiqueta);
        l.getStyleClass().add("etiqueta-campo");
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, l, control);
    }

    public static Button boton(String texto, String claseCss) {
        Button b = new Button(texto);
        b.getStyleClass().add(claseCss);
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    public static HBox filaBotones(Button a, Button b) {
        HBox fila = new HBox(10, a, b);
        HBox.setHgrow(a, Priority.ALWAYS);
        HBox.setHgrow(b, Priority.ALWAYS);
        return fila;
    }

    /** Etiqueta roja oculta que se muestra bajo un formulario cuando hay un error de validacion. */
    public static Label etiquetaError() {
        Label l = new Label();
        l.getStyleClass().add("texto-error");
        l.setWrapText(true);
        ocultar(l);
        return l;
    }

    public static void mostrar(Label etiqueta, String mensaje) {
        etiqueta.setText(mensaje);
        etiqueta.setManaged(true);
        etiqueta.setVisible(true);
    }

    public static void ocultar(Label etiqueta) {
        etiqueta.setManaged(false);
        etiqueta.setVisible(false);
    }

    public static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    /** Ejecuta una accion y entrega el mensaje de las excepciones de validacion o de reglas de negocio. */
    public static void ejecutar(Runnable accion, Consumer<String> alError) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            alError.accept(e.getMessage());
        } catch (UncheckedIOException e) {
            alError.accept("No se pudo acceder a los archivos de datos.");
        }
    }

    public static <T> TableColumn<T, String> columna(String titulo, double ancho, double minimo,
                                                      Function<T, String> valor) {
        TableColumn<T, String> columna = new TableColumn<>(titulo);
        columna.setPrefWidth(ancho);
        columna.setMinWidth(minimo);
        columna.setSortable(false);
        columna.setReorderable(false);
        columna.setCellValueFactory(datos -> new SimpleStringProperty(valor.apply(datos.getValue())));
        return columna;
    }

    /** Muestra el valor de la columna como una insignia de color (Activo, Vencido, Disponible...). */
    public static <T> void columnaInsignia(TableColumn<T, String> columna) {
        columna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setGraphic(null);
                    return;
                }
                Label insignia = new Label(valor.charAt(0) + valor.substring(1).toLowerCase());
                insignia.getStyleClass().addAll("badge", "badge-" + valor.toLowerCase());
                setGraphic(insignia);
            }
        });
    }
}
