package main;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import service.BibliotecaFacade;
import ui.Navegador;

/** Punto de entrada de la aplicacion JavaFX. */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        BibliotecaFacade fachada;
        try {
            fachada = new BibliotecaFacade();
        } catch (RuntimeException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "No se pudieron leer los archivos de datos:\n" + e.getMessage(), ButtonType.OK);
            alerta.setHeaderText("Error al iniciar");
            alerta.showAndWait();
            Platform.exit();
            return;
        }
        Navegador navegador = new Navegador(stage, fachada);
        stage.setTitle("Sistema de Biblioteca");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        navegador.mostrarLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
