package ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Prestamo;
import service.BibliotecaFacade;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Pantalla 2: panel principal con resumen, accesos rapidos y ultimos prestamos. */
public class MenuPrincipalView extends VBox {

    private final Navegador navegador;

    public MenuPrincipalView(BibliotecaFacade fachada, Navegador navegador) {
        this.navegador = navegador;
        getStyleClass().add("contenido");
        setSpacing(20);
        setPadding(new Insets(24, 28, 24, 28));

        List<Prestamo> prestamos = fachada.listarPrestamos();
        long activos = prestamos.stream().filter(p -> Prestamo.ACTIVO.equals(p.getEstado())).count();
        long vencidos = prestamos.stream().filter(p -> Prestamo.VENCIDO.equals(p.getEstado())).count();

        HBox resumen = new HBox(16,
                tarjetaResumen("Libros registrados", fachada.listarLibros().size(), ""),
                tarjetaResumen("Socios registrados", fachada.listarSocios().size(), ""),
                tarjetaResumen("Préstamos activos", activos, "valor-azul"),
                tarjetaResumen("Préstamos vencidos", vencidos, "valor-rojo"));

        HBox accesos = new HBox(16,
                tarjetaAcceso("Libros", "Catálogo: altas, bajas y búsqueda.", "Abrir libros", Navegador.Pantalla.LIBROS),
                tarjetaAcceso("Socios", "Registro y datos de los socios.", "Abrir socios", Navegador.Pantalla.SOCIOS),
                tarjetaAcceso("Préstamos", "Control de préstamos y devoluciones.", "Abrir préstamos", Navegador.Pantalla.PRESTAMOS));

        TablaPrestamos tabla = new TablaPrestamos(fachada);
        double alto = 38 + 4 * 40 + 14;
        tabla.setPrefHeight(alto);
        tabla.setMinHeight(alto);
        tabla.mostrar(prestamos.stream()
                .sorted(Comparator.comparing(Prestamo::getFechaPrestamo).reversed())
                .limit(4)
                .collect(Collectors.toList()));

        getChildren().addAll(
                Componentes.encabezado("Panel principal", "Resumen del sistema y accesos rápidos."),
                resumen,
                Componentes.subtitulo("Accesos rápidos"),
                accesos,
                Componentes.subtitulo("Últimos préstamos"),
                tabla);
    }

    private VBox tarjetaResumen(String etiqueta, long valor, String claseValor) {
        Label e = new Label(etiqueta);
        e.getStyleClass().add("texto-secundario");
        Label v = new Label(String.valueOf(valor));
        v.getStyleClass().add("stat-valor");
        if (!claseValor.isEmpty()) {
            v.getStyleClass().add(claseValor);
        }
        VBox tarjeta = new VBox(4, e, v);
        tarjeta.getStyleClass().add("tarjeta");
        igualarAncho(tarjeta);
        return tarjeta;
    }

    private VBox tarjetaAcceso(String titulo, String descripcion, String textoBoton, Navegador.Pantalla destino) {
        Label d = new Label(descripcion);
        d.getStyleClass().add("texto-secundario");
        Button boton = Componentes.boton(textoBoton, "boton-primario");
        boton.setOnAction(e -> navegador.irA(destino));
        VBox tarjeta = new VBox(8, Componentes.subtitulo(titulo), d, boton);
        tarjeta.getStyleClass().add("tarjeta");
        igualarAncho(tarjeta);
        return tarjeta;
    }

    private void igualarAncho(VBox tarjeta) {
        HBox.setHgrow(tarjeta, Priority.ALWAYS);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        tarjeta.setPrefWidth(100);
    }
}
