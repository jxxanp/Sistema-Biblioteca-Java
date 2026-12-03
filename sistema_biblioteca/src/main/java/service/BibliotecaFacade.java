package service;

import model.Libro;
import model.Prestamo;
import model.Socio;
import model.Usuario;
import persistence.GsonJsonAdapter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Patron Facade: unica puerta de entrada para la interfaz grafica. Oculta los servicios,
 * la persistencia y el orden de las llamadas.
 */
public class BibliotecaFacade {
    private final LibroService libroService;
    private final SocioService socioService;
    private final PrestamoService prestamoService;
    private final UsuarioService usuarioService;
    private final Map<String, EstrategiaBusqueda> criterios = new LinkedHashMap<>();

    public BibliotecaFacade() {
        this("data");
    }

    public BibliotecaFacade(String carpetaDatos) {
        this.libroService = new LibroService(new GsonJsonAdapter<>(carpetaDatos + "/libros.json", Libro.class));
        this.socioService = new SocioService(new GsonJsonAdapter<>(carpetaDatos + "/socios.json", Socio.class));
        this.prestamoService = new PrestamoService(
                new GsonJsonAdapter<>(carpetaDatos + "/prestamos.json", Prestamo.class), libroService, socioService);
        this.usuarioService = new UsuarioService(new GsonJsonAdapter<>(carpetaDatos + "/usuarios.json", Usuario.class));
        criterios.put("Título", new BusquedaPorTitulo());
        criterios.put("Autor", new BusquedaPorAutor());
        criterios.put("Categoría", new BusquedaPorCategoria());
    }

    // ----- Login -----
    /** Devuelve true si el usuario y la contraseña son correctos. */
    public boolean iniciarSesion(String usuario, String contrasena) {
        return usuarioService.validarCredenciales(usuario, contrasena);
    }

    /** Agrega un usuario nuevo (disponible para ampliar el login). */
    public Usuario registrarUsuario(String usuario, String contrasena) {
        return usuarioService.registrarUsuario(usuario, contrasena);
    }

    // ----- Libros -----
    /** Registra un libro nuevo con id automático. */
    public Libro registrarLibro(String titulo, String autor, String categoria, int anio, int ejemplares) {
        return libroService.registrar(titulo, autor, categoria, anio, ejemplares);
    }

    /** Actualiza los datos de un libro existente. */
    public void actualizarLibro(Libro libro) {
        libroService.actualizar(libro);
    }

    /** Elimina un libro; no se permite si tiene préstamos sin devolver. */
    public void eliminarLibro(String id) {
        if (prestamoService.tieneActivosDeLibro(id)) {
            throw new IllegalStateException("No se puede eliminar: el libro tiene préstamos activos.");
        }
        libroService.eliminar(id);
    }

    /** Devuelve todos los libros. */
    public List<Libro> listarLibros() {
        return libroService.listar();
    }

    /** Busca un libro por su id. */
    public Optional<Libro> obtenerLibro(String id) {
        return libroService.buscarPorId(id);
    }

    /** Nombres de los criterios para llenar el ComboBox "Buscar por". */
    public List<String> criteriosBusqueda() {
        return new ArrayList<>(criterios.keySet());
    }

    /** Cambia la estrategia segun el criterio elegido y busca (Strategy, sin if/else). */
    public List<Libro> buscarLibros(String criterio, String texto) {
        libroService.setEstrategia(criterios.getOrDefault(criterio, new BusquedaPorTitulo()));
        return libroService.buscar(texto);
    }

    // ----- Socios -----
    /** Registra un socio nuevo con id automático. */
    public Socio registrarSocio(String nombre, String documento, String correo, String telefono) {
        return socioService.registrar(nombre, documento, correo, telefono);
    }

    /** Actualiza los datos de un socio existente. */
    public void actualizarSocio(Socio socio) {
        socioService.actualizar(socio);
    }

    /** Elimina un socio; no se permite si tiene préstamos sin devolver. */
    public void eliminarSocio(String id) {
        if (prestamoService.tieneActivosDeSocio(id)) {
            throw new IllegalStateException("No se puede eliminar: el socio tiene préstamos activos.");
        }
        socioService.eliminar(id);
    }

    /** Devuelve todos los socios. */
    public List<Socio> listarSocios() {
        return socioService.listar();
    }

    /** Busca un socio por su id. */
    public Optional<Socio> obtenerSocio(String id) {
        return socioService.buscarPorId(id);
    }

    /** Busca socios por nombre o documento. */
    public List<Socio> buscarSocios(String texto) {
        return socioService.buscar(texto);
    }

    // ----- Prestamos -----
    /** Registra un préstamo de 14 días y descuenta un ejemplar del libro. */
    public Prestamo prestarLibro(String idSocio, String idLibro) {
        return prestamoService.registrarPrestamo(idSocio, idLibro);
    }

    /** Registra la devolución de un préstamo y suma el ejemplar al libro. */
    public void devolverLibro(String idPrestamo) {
        prestamoService.registrarDevolucion(idPrestamo);
    }

    /** Devuelve todos los préstamos (los vencidos se marcan automáticamente). */
    public List<Prestamo> listarPrestamos() {
        return prestamoService.listar();
    }

    /** Devuelve los préstamos que aún no se han devuelto. */
    public List<Prestamo> listarPrestamosActivos() {
        return prestamoService.listarActivos();
    }
}
