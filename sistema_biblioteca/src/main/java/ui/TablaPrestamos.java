package ui;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Libro;
import model.Prestamo;
import model.Socio;
import service.BibliotecaFacade;

import java.time.format.DateTimeFormatter;
import java.util.List;

/** Tabla de prestamos reutilizada en el panel principal y en la pantalla de prestamos. */
public class TablaPrestamos extends TableView<Prestamo> {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TablaPrestamos(BibliotecaFacade fachada) {
        setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY);
        setPlaceholder(new Label("Aún no hay préstamos registrados."));
        setFixedCellSize(40);

        TableColumn<Prestamo, String> estado = Componentes.columna("Estado", 110, 85, Prestamo::getEstado);
        Componentes.columnaInsignia(estado);

        getColumns().add(Componentes.columna("ID", 60, 50, Prestamo::getId));
        getColumns().add(Componentes.columna("Libro", 300, 140,
                p -> fachada.obtenerLibro(p.getIdLibro()).map(Libro::getTitulo).orElse(p.getIdLibro())));
        getColumns().add(Componentes.columna("Socio", 220, 110,
                p -> fachada.obtenerSocio(p.getIdSocio()).map(Socio::getNombre).orElse(p.getIdSocio())));
        getColumns().add(Componentes.columna("Préstamo", 110, 95, p -> p.getFechaPrestamo().format(FORMATO_FECHA)));
        getColumns().add(Componentes.columna("Límite", 110, 95, p -> p.getFechaLimite().format(FORMATO_FECHA)));
        getColumns().add(estado);
    }

    public void mostrar(List<Prestamo> prestamos) {
        getItems().setAll(prestamos);
    }
}
