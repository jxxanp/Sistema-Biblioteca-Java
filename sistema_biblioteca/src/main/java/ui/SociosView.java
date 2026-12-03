package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Socio;
import service.BibliotecaFacade;

import java.util.List;

/** Pantalla 4: gestion de socios (busqueda con lambda sobre Buscable, formulario y tabla). */
public class SociosView extends VBox {

    private final BibliotecaFacade fachada;
    private final BarraEstado barra;

    private final TableView<Socio> tabla = new TableView<>();
    private final ComboBox<String> comboCriterio = new ComboBox<>();
    private final TextField campoBusqueda = new TextField();
    private final TextField campoNombre = new TextField();
    private final TextField campoDocumento = new TextField();
    private final TextField campoCorreo = new TextField();
    private final TextField campoTelefono = new TextField();
    private final Label errorFormulario = Componentes.etiquetaError();

    public SociosView(BibliotecaFacade fachada, BarraEstado barra) {
        this.fachada = fachada;
        this.barra = barra;
        getStyleClass().add("contenido");
        setSpacing(20);
        setPadding(new Insets(24, 28, 24, 28));

        configurarTabla();
        campoBusqueda.setPromptText("Escribe el nombre o el documento...");
        comboCriterio.getItems().setAll("Nombre");
        comboCriterio.getSelectionModel().selectFirst();

        getChildren().addAll(
                Componentes.encabezado("Gestión de socios", "Registra y administra los socios de la biblioteca."),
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
            barra.mostrar("Mostrando todos los socios.", BarraEstado.Tipo.INFO);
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
                Componentes.subtitulo("Datos del socio"),
                Componentes.campo("Nombre completo", campoNombre),
                Componentes.campo("Documento", campoDocumento),
                Componentes.campo("Correo electrónico", campoCorreo),
                Componentes.campo("Teléfono", campoTelefono),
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
        tabla.setPlaceholder(new Label("No hay socios para mostrar."));
        tabla.setFixedCellSize(40);

        tabla.getColumns().add(Componentes.columna("ID", 55, 50, Socio::getId));
        tabla.getColumns().add(Componentes.columna("Nombre", 160, 120, Socio::getNombre));
        tabla.getColumns().add(Componentes.columna("Documento", 110, 95, Socio::getDocumento));
        tabla.getColumns().add(Componentes.columna("Correo", 220, 170, Socio::getCorreo));
        tabla.getColumns().add(Componentes.columna("Teléfono", 110, 95, Socio::getTelefono));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, socio) -> {
            if (socio != null) {
                campoNombre.setText(socio.getNombre());
                campoDocumento.setText(socio.getDocumento());
                campoCorreo.setText(socio.getCorreo());
                campoTelefono.setText(socio.getTelefono());
                Componentes.ocultar(errorFormulario);
            }
        });
    }

    private void guardar() {
        Componentes.ejecutar(() -> {
            Socio socio = fachada.registrarSocio(campoNombre.getText(), campoDocumento.getText(),
                    campoCorreo.getText(), campoTelefono.getText());
            limpiar();
            refrescar();
            barra.mostrar("Socio " + socio.getId() + " registrado correctamente.", BarraEstado.Tipo.OK);
        }, this::mostrarError);
    }

    private void actualizar() {
        Socio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un socio de la tabla.");
            return;
        }
        Componentes.ejecutar(() -> {
            Socio cambios = new Socio(seleccionado.getId(), campoNombre.getText().trim(),
                    campoDocumento.getText().trim(), campoCorreo.getText().trim(), campoTelefono.getText().trim());
            fachada.actualizarSocio(cambios);
            limpiar();
            refrescar();
            barra.mostrar("Socio " + cambios.getId() + " actualizado correctamente.", BarraEstado.Tipo.OK);
        }, this::mostrarError);
    }

    private void eliminar() {
        Socio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un socio de la tabla.");
            return;
        }
        if (!Componentes.confirmar("¿Eliminar al socio \"" + seleccionado.getNombre() + "\"?")) {
            return;
        }
        Componentes.ejecutar(() -> {
            fachada.eliminarSocio(seleccionado.getId());
            limpiar();
            refrescar();
            barra.mostrar("Socio eliminado correctamente.", BarraEstado.Tipo.OK);
        }, this::mostrarError);
    }

    private void buscar() {
        List<Socio> resultados = fachada.buscarSocios(campoBusqueda.getText());
        tabla.getItems().setAll(resultados);
        barra.mostrar(resultados.isEmpty()
                        ? "No se encontraron socios."
                        : resultados.size() + " resultado(s) encontrados.",
                BarraEstado.Tipo.INFO);
    }

    private void limpiar() {
        campoNombre.clear();
        campoDocumento.clear();
        campoCorreo.clear();
        campoTelefono.clear();
        tabla.getSelectionModel().clearSelection();
        Componentes.ocultar(errorFormulario);
    }

    private void refrescar() {
        tabla.getItems().setAll(fachada.listarSocios());
        campoBusqueda.clear();
    }

    private void mostrarError(String mensaje) {
        Componentes.mostrar(errorFormulario, mensaje);
        barra.mostrar(mensaje, BarraEstado.Tipo.ERROR);
    }
}
