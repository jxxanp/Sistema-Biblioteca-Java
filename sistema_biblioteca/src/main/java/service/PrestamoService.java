package service;

import model.Libro;
import model.Prestamo;
import model.Socio;
import persistence.AlmacenamientoDatos;
import utils.GeneradorId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Reglas de negocio de prestamos y devoluciones. */
public class PrestamoService {
    public static final int DIAS_PRESTAMO = 14;

    private final AlmacenamientoDatos<Prestamo> almacenamiento;
    private final LibroService libroService;
    private final SocioService socioService;

    public PrestamoService(AlmacenamientoDatos<Prestamo> almacenamiento,
                           LibroService libroService, SocioService socioService) {
        this.almacenamiento = almacenamiento;
        this.libroService = libroService;
        this.socioService = socioService;
    }

    /** Presta un libro a un socio por 14 días, descuenta un ejemplar y guarda el préstamo como ACTIVO. */
    public Prestamo registrarPrestamo(String idSocio, String idLibro) {
        Socio socio = socioService.buscarPorId(idSocio)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un socio válido."));
        Libro libro = libroService.buscarPorId(idLibro)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un libro válido."));
        if (!libro.estaDisponible()) {
            throw new IllegalStateException("El libro \"" + libro.getTitulo() + "\" no tiene ejemplares disponibles.");
        }
        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = new Prestamo(GeneradorId.siguiente("P", almacenamiento.cargarTodos()),
                libro.getId(), socio.getId(), hoy, hoy.plusDays(DIAS_PRESTAMO), Prestamo.ACTIVO);
        almacenamiento.guardar(prestamo);
        libro.setEjemplares(libro.getEjemplares() - 1);
        libroService.actualizar(libro);
        return prestamo;
    }

    /** Marca el préstamo como DEVUELTO y devuelve el ejemplar al libro. */
    public void registrarDevolucion(String idPrestamo) {
        Prestamo prestamo = buscarPorId(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un préstamo de la tabla."));
        if (Prestamo.DEVUELTO.equals(prestamo.getEstado())) {
            throw new IllegalStateException("Este préstamo ya fue devuelto.");
        }
        prestamo.setEstado(Prestamo.DEVUELTO);
        almacenamiento.actualizar(prestamo);
        libroService.buscarPorId(prestamo.getIdLibro()).ifPresent(libro -> {
            libro.setEjemplares(libro.getEjemplares() + 1);
            libroService.actualizar(libro);
        });
    }

    /** Lista todos los prestamos; los ACTIVO con fecha limite pasada se marcan como VENCIDO. */
    public List<Prestamo> listar() {
        LocalDate hoy = LocalDate.now();
        List<Prestamo> lista = almacenamiento.cargarTodos();
        lista.stream()
                .filter(p -> Prestamo.ACTIVO.equals(p.getEstado()) && p.getFechaLimite().isBefore(hoy))
                .forEach(p -> {
                    p.setEstado(Prestamo.VENCIDO);
                    almacenamiento.actualizar(p);
                });
        return lista;
    }

    /** Devuelve los préstamos que aún no se han devuelto (activos y vencidos). */
    public List<Prestamo> listarActivos() {
        return listar().stream()
                .filter(p -> !Prestamo.DEVUELTO.equals(p.getEstado()))
                .collect(Collectors.toList());
    }

    /** Busca un préstamo por su id. */
    public Optional<Prestamo> buscarPorId(String id) {
        return listar().stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    /** Indica si el libro tiene préstamos sin devolver. */
    public boolean tieneActivosDeLibro(String idLibro) {
        return listarActivos().stream().anyMatch(p -> p.getIdLibro().equals(idLibro));
    }

    /** Indica si el socio tiene préstamos sin devolver. */
    public boolean tieneActivosDeSocio(String idSocio) {
        return listarActivos().stream().anyMatch(p -> p.getIdSocio().equals(idSocio));
    }
}
