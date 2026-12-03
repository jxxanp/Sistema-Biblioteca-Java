package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import service.BibliotecaFacade;

import java.util.EnumMap;
import java.util.Map;

/** Controla la navegacion entre el login y las pantallas del sistema (menu lateral + contenido). */
public class Navegador {

    public enum Pantalla {
        INICIO("Inicio"), LIBROS("Libros"), SOCIOS("Socios"), PRESTAMOS("Préstamos");

        private final String titulo;

        Pantalla(String titulo) { this.titulo = titulo; }

        public String getTitulo() { return titulo; }
    }

    private final Stage stage;
    private final BibliotecaFacade fachada;
    private final StackPane contenido = new StackPane();
    private final Map<Pantalla, Button> botonesMenu = new EnumMap<>(Pantalla.class);
    private BarraEstado barraEstado;

    public Navegador(Stage stage, BibliotecaFacade fachada) {
        this.stage = stage;
        this.fachada = fachada;
    }

    public BarraEstado getBarraEstado() { return barraEstado; }

    public void mostrarLogin() {
        BarraEstado barra = new BarraEstado();
        BorderPane raiz = new BorderPane(new LoginView(fachada, barra, this::mostrarPrincipal));
        raiz.setBottom(barra);
        ponerEscena(raiz);
    }

    public void mostrarPrincipal() {
        barraEstado = new BarraEstado();
        BorderPane raiz = new BorderPane();
        raiz.setLeft(crearMenuLateral());
        raiz.setCenter(contenido);
        raiz.setBottom(barraEstado);
        ponerEscena(raiz);
        irA(Pantalla.INICIO);
        barraEstado.mostrar("Sesión iniciada. Datos cargados desde los archivos JSON.", BarraEstado.Tipo.OK);
    }

    public void irA(Pantalla pantalla) {
        Node vista;
        String error = null;
        try {
            vista = crearVista(pantalla);
        } catch (RuntimeException e) {
            error = e.getMessage() != null ? e.getMessage() : "No se pudo cargar la pantalla.";
            vista = vistaError(error);
        }
        contenido.getChildren().setAll(vista);
        if (error == null) {
            barraEstado.mostrar("Listo.", BarraEstado.Tipo.INFO);
        } else {
            barraEstado.mostrar(error, BarraEstado.Tipo.ERROR);
        }
        botonesMenu.forEach((p, boton) -> {
            boton.getStyleClass().remove("nav-activo");
            if (p == pantalla) {
                boton.getStyleClass().add("nav-activo");
            }
        });
    }

    private Node vistaError(String mensaje) {
        Label titulo = new Label("No se pudo cargar la pantalla");
        titulo.getStyleClass().add("titulo-pagina");
        Label detalle = new Label(mensaje);
        detalle.getStyleClass().add("texto-error");
        detalle.setWrapText(true);
        VBox caja = new VBox(8, titulo, detalle);
        caja.getStyleClass().add("contenido");
        caja.setPadding(new Insets(24, 28, 24, 28));
        return caja;
    }

    private Node crearVista(Pantalla pantalla) {
        return switch (pantalla) {
            case INICIO -> new MenuPrincipalView(fachada, this);
            case LIBROS -> new LibrosView(fachada, barraEstado);
            case SOCIOS -> new SociosView(fachada, barraEstado);
            case PRESTAMOS -> new PrestamosView(fachada, barraEstado);
        };
    }

    private VBox crearMenuLateral() {
        Label marca = new Label("Biblioteca");
        marca.getStyleClass().add("marca-titulo");
        Label curso = new Label("Programación III");
        curso.getStyleClass().add("marca-sub");
        VBox encabezado = new VBox(2, marca, curso);
        encabezado.setPadding(new Insets(0, 0, 20, 0));

        VBox menu = new VBox(6, encabezado);
        for (Pantalla pantalla : Pantalla.values()) {
            Button boton = new Button(pantalla.getTitulo());
            boton.getStyleClass().add("nav-item");
            boton.setMaxWidth(Double.MAX_VALUE);
            boton.setAlignment(Pos.CENTER_LEFT);
            boton.setOnAction(e -> irA(pantalla));
            botonesMenu.put(pantalla, boton);
            menu.getChildren().add(boton);
        }

        Region espacio = new Region();
        VBox.setVgrow(espacio, Priority.ALWAYS);
        Button cerrarSesion = new Button("Cerrar sesión");
        cerrarSesion.getStyleClass().add("nav-item");
        cerrarSesion.setMaxWidth(Double.MAX_VALUE);
        cerrarSesion.setAlignment(Pos.CENTER_LEFT);
        cerrarSesion.setOnAction(e -> mostrarLogin());
        menu.getChildren().addAll(espacio, cerrarSesion);

        menu.getStyleClass().add("menu-lateral");
        menu.setPadding(new Insets(24, 16, 24, 16));
        menu.setPrefWidth(220);
        menu.setMinWidth(220);
        return menu;
    }

    private void ponerEscena(BorderPane raiz) {
        Scene escena = new Scene(raiz, 1280, 760);
        escena.getStylesheets().add(getClass().getResource("/estilos.css").toExternalForm());
        stage.setScene(escena);
        stage.centerOnScreen();
    }
}
