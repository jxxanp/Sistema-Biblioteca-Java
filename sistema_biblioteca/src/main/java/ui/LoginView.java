package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import service.BibliotecaFacade;
import utils.Validaciones;

/** Pantalla 1: inicio de sesion simple (usuario y contrasena). */
public class LoginView extends HBox {

    private final TextField campoUsuario = new TextField();
    private final PasswordField campoContrasena = new PasswordField();
    private final Label etiquetaError = new Label();
    private final BarraEstado barra;

    public LoginView(BibliotecaFacade fachada, BarraEstado barra, Runnable alIngresar) {
        this.barra = barra;
        barra.mostrar("Ingresa tu usuario y contraseña para continuar.", BarraEstado.Tipo.INFO);

        // Panel izquierdo con la marca
        Label marca = new Label("Biblioteca");
        marca.getStyleClass().add("login-marca");
        Label curso = new Label("Programación III");
        curso.getStyleClass().add("login-curso");
        Label lema = new Label("Gestión de libros, socios y préstamos.");
        lema.getStyleClass().add("login-lema");
        VBox panelMarca = new VBox(12, marca, curso, lema);
        panelMarca.getStyleClass().add("panel-marca");
        panelMarca.setAlignment(Pos.CENTER_LEFT);
        panelMarca.setPadding(new Insets(0, 64, 0, 64));
        panelMarca.prefWidthProperty().bind(widthProperty().multiply(0.5));

        // Tarjeta de login
        Label titulo = new Label("Iniciar sesión");
        titulo.getStyleClass().add("login-titulo");
        Label subtitulo = new Label("Ingresa tus credenciales para continuar.");
        subtitulo.getStyleClass().add("texto-secundario");

        campoUsuario.setPromptText("Escribe tu usuario");
        campoContrasena.setPromptText("Escribe tu contraseña");
        etiquetaError.getStyleClass().add("texto-error");
        etiquetaError.setManaged(false);
        etiquetaError.setVisible(false);

        Button botonIngresar = new Button("Ingresar");
        botonIngresar.getStyleClass().add("boton-primario");
        botonIngresar.setMaxWidth(Double.MAX_VALUE);
        botonIngresar.setDefaultButton(true);

        Runnable intentar = () -> {
            String usuario = campoUsuario.getText();
            String contrasena = campoContrasena.getText();
            if (!Validaciones.NO_VACIO.validar(usuario) || !Validaciones.NO_VACIO.validar(contrasena)) {
                mostrarError("Ingresa tu usuario y contraseña.");
            } else if (fachada.iniciarSesion(usuario, contrasena)) {
                alIngresar.run();
            } else {
                mostrarError("Usuario o contraseña incorrectos.");
            }
        };
        botonIngresar.setOnAction(e -> intentar.run());
        campoUsuario.textProperty().addListener((obs, antes, ahora) -> limpiarError());
        campoContrasena.textProperty().addListener((obs, antes, ahora) -> limpiarError());

        VBox tarjeta = new VBox(8,
                titulo, subtitulo,
                etiqueta("Usuario"), campoUsuario,
                etiqueta("Contraseña"), campoContrasena,
                etiquetaError, botonIngresar);
        tarjeta.getStyleClass().add("tarjeta");
        tarjeta.setPadding(new Insets(32));
        tarjeta.setMaxWidth(380);
        tarjeta.setMinWidth(380);
        tarjeta.setMaxHeight(VBox.USE_PREF_SIZE);
        VBox.setMargin(botonIngresar, new Insets(8, 0, 0, 0));

        StackPane panelLogin = new StackPane(tarjeta);
        panelLogin.getStyleClass().add("contenido");
        HBox.setHgrow(panelLogin, Priority.ALWAYS);

        getChildren().addAll(panelMarca, panelLogin);
    }

    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("etiqueta-campo");
        VBox.setMargin(l, new Insets(8, 0, 0, 0));
        return l;
    }

    private void mostrarError(String mensaje) {
        etiquetaError.setText(mensaje);
        etiquetaError.setManaged(true);
        etiquetaError.setVisible(true);
        campoUsuario.getStyleClass().add("campo-error");
        campoContrasena.getStyleClass().add("campo-error");
        barra.mostrar(mensaje, BarraEstado.Tipo.ERROR);
    }

    private void limpiarError() {
        etiquetaError.setManaged(false);
        etiquetaError.setVisible(false);
        campoUsuario.getStyleClass().remove("campo-error");
        campoContrasena.getStyleClass().remove("campo-error");
    }
}
