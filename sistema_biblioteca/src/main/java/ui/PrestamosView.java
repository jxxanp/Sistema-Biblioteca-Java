package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.Libro;
import model.Prestamo;
import model.Socio;
import service.BibliotecaFacade;
import service.PrestamoService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Pantalla 5: registro de prestamos y devoluciones, con historial. */
public class PrestamosView extends VBox {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String SIN_SELECCION = "Selecciona un préstamo de la tabla.";

    private final BibliotecaFacade fachada;
    private final BarraEstado barra;

    private final ComboBox<Socio> comboSocio = new ComboBox<>();
    private final ComboBox<Libro> comboLibro = new ComboBox<>();
    private final TextField campoFechaPrestamo = new TextField();
    private final TextField campoFechaLimite = new TextField();
    private final Label errorNuevo = Componentes.etiquetaError();
    private final Label errorDevolucion = Componentes.etiquetaError();
    private final Label seleccion = new Label(SIN_SELECCION);
    private final CheckBox soloActivos = new CheckBox("Solo activos");
    private final TablaPrestamos tabla;

    public PrestamosView(BibliotecaFacade fachada, BarraEstado barra) {
        this.fachada = fachada;
        this.barra = barra;
        this.tabla = new TablaPrestamos(fachada);
        getStyleClass().add("contenido");
        setSpacing(20);
        setPadding(new Insets(24, 28, 24, 28));

        configurarCombos();
        LocalDate hoy = LocalDate.now();
        campoFechaPrestamo.setText(hoy.format(FORMATO_FECHA));
        campoFechaLimite.setText(hoy.plusDays(PrestamoService.DIAS_PRESTAMO).format(FORMATO_FECHA));
        for (TextField campo : List.of(campoFechaPrestamo, campoFechaLimite)) {
            campo.setEditable(false);
            campo.setFocusTraversable(false);
            campo.getStyleClass().add("campo-solo-lectura");
        }
        seleccion.getStyleClass().add("texto-secundario");
        seleccion.setWrapText(true);
        soloActivos.setOnAction(e -> refrescarTabla());
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) ->
                seleccion.setText(p == null ? SIN_SELECCION : "Préstamo seleccionado: " + p.getId()));
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, p) -> Componentes.ocultar(errorDevolucion));

        HBox principal = new HBox(20, crearColumnaFormularios(), crearListado());
        principal.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(principal, Priority.ALWAYS);

        getChildren().addAll(
                Componentes.encabezado("Préstamos y devoluciones", "Solo se pueden prestar libros disponibles."),
                principal);
        refrescar();
    }

    private VBox crearColumnaFormularios() {
        Button registrar = Componentes.boton("Registrar préstamo", "boton-primario");
        registrar.setOnAction(e -> registrarPrestamo());
        VBox nuevo = new VBox(12,
                Componentes.subtitulo("Nuevo préstamo"),
                Componentes.campo("Socio", comboSocio),
                Componentes.campo("Libro disponible", comboLibro),
                Componentes.campo("Fecha de préstamo", campoFechaPrestamo),
                Componentes.campo("Fecha límite", campoFechaLimite),
                errorNuevo,
                registrar);
        nuevo.getStyleClass().add("tarjeta");

        Button devolver = Componentes.boton("Registrar devolución", "boton-secundario");
        devolver.setOnAction(e -> registrarDevolucion());
        VBox devolucion = new VBox(12, Componentes.subtitulo("Devolución"), seleccion, errorDevolucion, devolver);
        devolucion.getStyleClass().add("tarjeta");

        VBox columna = new VBox(20, nuevo, devolucion);
        columna.setPrefWidth(300);
        columna.setMinWidth(300);
        columna.setMaxWidth(300);
        columna.setMaxHeight(Region.USE_PREF_SIZE);
        return columna;
    }

    private VBox crearListado() {
        Label titulo = Componentes.subtitulo("Historial de préstamos");
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox filtro = new HBox(8, titulo, espacio, soloActivos);
        filtro.setAlignment(Pos.CENTER_LEFT);

        VBox listado = new VBox(12, filtro, tabla);
        VBox.setVgrow(tabla, Priority.ALWAYS);
        HBox.setHgrow(listado, Priority.ALWAYS);
        return listado;
    }

    private void configurarCombos() {
        configurarCombo(comboSocio, "Selecciona un socio", s -> s.getNombre() + " - " + s.getDocumento());
        configurarCombo(comboLibro, "Selecciona un libro", l -> l.getTitulo() + " (" + l.getEjemplares() + " disp.)");
    }

    /** Muestra el texto de ayuda cuando no hay seleccion y el texto de cada elemento con una lambda. */
    private <T> void configurarCombo(ComboBox<T> combo, String ayuda, Function<T, String> texto) {
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(T elemento) {
                return elemento == null ? "" : texto.apply(elemento);
            }

            @Override
            public T fromString(String valor) {
                return null;
            }
        });
        combo.setCellFactory(lista -> celda(texto, null));
        combo.setButtonCell(celda(texto, ayuda));
    }

    private <T> ListCell<T> celda(Function<T, String> texto, String ayuda) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T elemento, boolean vacio) {
                super.updateItem(elemento, vacio);
                setText(vacio || elemento == null ? ayuda : texto.apply(elemento));
            }
        };
    }

    private void registrarPrestamo() {
        Socio socio = comboSocio.getValue();
        Libro libro = comboLibro.getValue();
        if (socio == null || libro == null) {
            mostrarError(errorNuevo, "Selecciona un socio y un libro.");
            return;
        }
        Componentes.ejecutar(() -> {
            Prestamo prestamo = fachada.prestarLibro(socio.getId(), libro.getId());
            refrescar();
            barra.mostrar("Préstamo " + prestamo.getId() + " registrado. Vence el "
                    + prestamo.getFechaLimite().format(FORMATO_FECHA) + ".", BarraEstado.Tipo.OK);
        }, mensaje -> mostrarError(errorNuevo, mensaje));
    }

    private void registrarDevolucion() {
        Prestamo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError(errorDevolucion, SIN_SELECCION);
            return;
        }
        Componentes.ejecutar(() -> {
            fachada.devolverLibro(seleccionado.getId());
            refrescar();
            barra.mostrar("Devolución del préstamo " + seleccionado.getId() + " registrada.", BarraEstado.Tipo.OK);
        }, mensaje -> mostrarError(errorDevolucion, mensaje));
    }

    private void refrescar() {
        comboSocio.getItems().setAll(fachada.listarSocios());
        comboSocio.setValue(null);
        comboLibro.getItems().setAll(fachada.listarLibros().stream()
                .filter(Libro::estaDisponible)
                .collect(Collectors.toList()));
        comboLibro.setValue(null);
        Componentes.ocultar(errorNuevo);
        Componentes.ocultar(errorDevolucion);
        refrescarTabla();
    }

    private void refrescarTabla() {
        List<Prestamo> lista = soloActivos.isSelected() ? fachada.listarPrestamosActivos() : fachada.listarPrestamos();
        tabla.mostrar(lista.stream()
                .sorted(Comparator.comparing(Prestamo::getId).reversed())
                .collect(Collectors.toList()));
    }

    private void mostrarError(Label destino, String mensaje) {
        Componentes.mostrar(destino, mensaje);
        barra.mostrar(mensaje, BarraEstado.Tipo.ERROR);
    }
}
