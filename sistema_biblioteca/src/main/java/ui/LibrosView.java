package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Libro;
import service.BibliotecaFacade;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Pantalla 3: gestion de libros (busqueda con Strategy, formulario y tabla). */
public class LibrosView extends VBox {

    private static final List<String> CATEGORIAS_BASE =
            List.of("Novela", "Cuentos", "Clásico", "Programación", "Ciencia", "Historia");

    private final BibliotecaFacade fachada;
    private final BarraEstado barra;

    private final TableView<Libro> tabla = new TableView<>();
    private final ComboBox<String> comboCriterio = new ComboBox<>();
    private final TextField campoBusqueda = new TextField();
    private final TextField campoTitulo = new TextField();
    private final TextField campoAutor = new TextField();
    private final ComboBox<String> comboCategoria = new ComboBox<>();
    private final TextField campoAnio = new TextField();
    private final TextField campoEjemplares = new TextField();
    private final Label errorFormulario = Componentes.etiquetaError();

    public LibrosView(BibliotecaFacade fachada, BarraEstado barra) {
        this.fachada = fachada;
        this.barra = barra;
        getStyleClass().add("contenido");
        setSpacing(20);
        setPadding(new Insets(24, 28, 24, 28));

        configurarTabla();
        comboCategoria.setEditable(true);
        comboCategoria.setPromptText("Selecciona o escribe");
        campoBusqueda.setPromptText("Escribe el texto a buscar...");
        comboCriterio.getItems().setAll(fachada.criteriosBusqueda());
        comboCriterio.getSelectionModel().selectFirst();

        getChildren().addAll(
                Componentes.encabezado("Gestión de libros", "Registra, busca, actualiza y elimina libros del catálogo."),
                crearBusqueda(),
                crearPrincipal());
        refrescar();
    }

    private HBox crearBusqueda() {
        VBox criterio = Componentes.campo("Buscar por", comboCriterio);
        criterio.setPrefWidth(180);
        criterio.setMinWidth(180);
        VBox texto = Componentes.campo("Término de búsqueda", campoBusqueda);
        HBox.setHgrow(texto, Priority.ALWAYS);

        Button buscar = Componentes.boton("Buscar", "boton-primario");
        Button todos = Componentes.boton("Mostrar todos", "boton-secundario");
        buscar.setOnAction(e -> buscar());
        campoBusqueda.setOnAction(e -> buscar());
        todos.setOnAction(e -> {
            refrescar();
            barra.mostrar("Mostrando todos los libros.", BarraEstado.Tipo.INFO);
        });

        HBox fila = new HBox(12, criterio, texto, buscar, todos);
        fila.setAlignment(Pos.BOTTOM_LEFT);
        fila.getStyleClass().add("tarjeta");
        return fila;
    }

    private HBox crearPrincipal() {
        Button guardar = Componentes.boton("Guardar", "boton-primario");
        Button actualizar = Componentes.boton("Actualizar", "boton-secundario");
        Button eliminar = Componentes.boton("Eliminar", "boton-peligro");
        Button limpiar = Componentes.boton("Limpiar", "boton-secundario");
        guardar.setOnAction(e -> guardar());
        actualizar.setOnAction(e -> actualizar());
        eliminar.setOnAction(e -> eliminar());
        limpiar.setOnAction(e -> limpiar());

        VBox formulario = new VBox(12,
                Componentes.subtitulo("Datos del libro"),
                Componentes.campo("Título", campoTitulo),
                Componentes.campo("Autor", campoAutor),
                Componentes.campo("Categoría", comboCategoria),
                Componentes.campo("Año de publicación", campoAnio),
                Componentes.campo("Ejemplares", campoEjemplares),
                errorFormulario,
                Componentes.filaBotones(guardar, actualizar),
                Componentes.filaBotones(eliminar, limpiar));
        formulario.getStyleClass().add("tarjeta");
        formulario.setPrefWidth(300);
        formulario.setMinWidth(300);
        formulario.setMaxWidth(300);
        formulario.setMaxHeight(Region.USE_PREF_SIZE);

        HBox principal = new HBox(20, tabla, formulario);
        principal.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(tabla, Priority.ALWAYS);
        VBox.setVgrow(principal, Priority.ALWAYS);
        return principal;
    }

    private void configurarTabla() {
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("No hay libros para mostrar."));
        tabla.setFixedCellSize(40);

        TableColumn<Libro, String> estado = Componentes.columna("Estado", 100, 90,
                l -> l.estaDisponible() ? "Disponible" : "Prestado");
        Componentes.columnaInsignia(estado);

        tabla.getColumns().add(Componentes.columna("ID", 55, 50, Libro::getId));
        tabla.getColumns().add(Componentes.columna("Título", 220, 140, Libro::getTitulo));
        tabla.getColumns().add(Componentes.columna("Autor", 190, 130, Libro::getAutor));
        tabla.getColumns().add(Componentes.columna("Categoría", 120, 100, Libro::getCategoria));
        tabla.getColumns().add(Componentes.columna("Año", 55, 50, l -> String.valueOf(l.getAnio())));
        tabla.getColumns().add(estado);

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, libro) -> {
            if (libro != null) {
                campoTitulo.setText(libro.getTitulo());
                campoAutor.setText(libro.getAutor());
                comboCategoria.setValue(libro.getCategoria());
                campoAnio.setText(String.valueOf(libro.getAnio()));
                campoEjemplares.setText(String.valueOf(libro.getEjemplares()));
                Componentes.ocultar(errorFormulario);
            }
        });
    }

    private void guardar() {
        Componentes.ejecutar(() -> {
            Libro libro = fachada.registrarLibro(campoTitulo.getText(), campoAutor.getText(), categoria(),
                    entero(campoAnio.getText(), "El año debe ser un número entero."),
                    entero(campoEjemplares.getText(), "Los ejemplares deben ser un número entero."));
            limpiar();
            refrescar();
            barra.mostrar("Libro " + libro.getId() + " registrado correctamente.", BarraEstado.Tipo.OK);
        }, this::mostrarError);
    }

    private void actualizar() {
        Libro seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un libro de la tabla.");
            return;
        }
        Componentes.ejecutar(() -> {
            Libro cambios = new Libro(seleccionado.getId(), campoTitulo.getText().trim(), campoAutor.getText().trim(),
                    categoria(),
                    entero(campoAnio.getText(), "El año debe ser un número entero."),
                    entero(campoEjemplares.getText(), "Los ejemplares deben ser un número entero."));
            fachada.actualizarLibro(cambios);
            limpiar();
            refrescar();
            barra.mostrar("Libro " + cambios.getId() + " actualizado correctamente.", BarraEstado.Tipo.OK);
        }, this::mostrarError);
    }

    private void eliminar() {
        Libro seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un libro de la tabla.");
            return;
        }
        if (!Componentes.confirmar("¿Eliminar el libro \"" + seleccionado.getTitulo() + "\"?")) {
            return;
        }
        Componentes.ejecutar(() -> {
            fachada.eliminarLibro(seleccionado.getId());
            limpiar();
            refrescar();
            barra.mostrar("Libro eliminado correctamente.", BarraEstado.Tipo.OK);
        }, this::mostrarError);
    }

    private void buscar() {
        List<Libro> resultados = fachada.buscarLibros(comboCriterio.getValue(), campoBusqueda.getText());
        tabla.getItems().setAll(resultados);
        barra.mostrar(resultados.isEmpty()
                        ? "No se encontraron libros."
                        : resultados.size() + " resultado(s) por " + comboCriterio.getValue().toLowerCase() + ".",
                BarraEstado.Tipo.INFO);
    }

    private void limpiar() {
        campoTitulo.clear();
        campoAutor.clear();
        comboCategoria.setValue(null);
        comboCategoria.getEditor().clear();
        campoAnio.clear();
        campoEjemplares.clear();
        tabla.getSelectionModel().clearSelection();
        Componentes.ocultar(errorFormulario);
    }

    private void refrescar() {
        List<Libro> libros = fachada.listarLibros();
        tabla.getItems().setAll(libros);
        campoBusqueda.clear();
        Set<String> categorias = new LinkedHashSet<>(CATEGORIAS_BASE);
        libros.forEach(l -> categorias.add(l.getCategoria()));
        comboCategoria.getItems().setAll(categorias);
    }

    private String categoria() {
        return comboCategoria.getEditor().getText();
    }

    private int entero(String texto, String mensaje) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void mostrarError(String mensaje) {
        Componentes.mostrar(errorFormulario, mensaje);
        barra.mostrar(mensaje, BarraEstado.Tipo.ERROR);
    }
}
