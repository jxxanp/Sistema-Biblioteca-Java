package service;

import model.Libro;
import persistence.AlmacenamientoDatos;
import utils.GeneradorId;
import utils.Validaciones;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Reglas de negocio de libros. Es el "contexto" del patron Strategy (criterio de busqueda). */
public class LibroService {
    private final AlmacenamientoDatos<Libro> almacenamiento;
    private EstrategiaBusqueda estrategia = new BusquedaPorTitulo();

    public LibroService(AlmacenamientoDatos<Libro> almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    /** Valida los datos, genera el id (L001, L002...) y guarda el libro nuevo. */
    public Libro registrar(String titulo, String autor, String categoria, int anio, int ejemplares) {
        validar(titulo, autor, categoria, anio, ejemplares);
        Libro libro = new Libro(GeneradorId.siguiente("L", almacenamiento.cargarTodos()),
                titulo.trim(), autor.trim(), categoria.trim(), anio, ejemplares);
        almacenamiento.guardar(libro);
        return libro;
    }

    /** Valida y reemplaza el libro que tenga el mismo id. */
    public void actualizar(Libro libro) {
        validar(libro.getTitulo(), libro.getAutor(), libro.getCategoria(), libro.getAnio(), libro.getEjemplares());
        almacenamiento.actualizar(libro);
    }

    /** Elimina el libro con ese id (la fachada comprueba antes que no tenga préstamos sin devolver). */
    public void eliminar(String id) {
        almacenamiento.eliminar(id);
    }

    /** Devuelve todos los libros guardados. */
    public List<Libro> listar() {
        return almacenamiento.cargarTodos();
    }

    /** Lista ordenada con cualquier Comparator (por ejemplo Comparator.comparing(Libro::getTitulo)). */
    public List<Libro> listar(Comparator<Libro> orden) {
        return listar().stream().sorted(orden).collect(Collectors.toList());
    }

    /** Busca un libro por su id. */
    public Optional<Libro> buscarPorId(String id) {
        return listar().stream().filter(l -> l.getId().equals(id)).findFirst();
    }

    /** Cambia en ejecución el criterio de búsqueda (patrón Strategy). */
    public void setEstrategia(EstrategiaBusqueda estrategia) {
        this.estrategia = estrategia;
    }

    /** Busca libros usando la estrategia actual. */
    public List<Libro> buscar(String texto) {
        return estrategia.buscar(listar(), texto);
    }

    private void validar(String titulo, String autor, String categoria, int anio, int ejemplares) {
        Validaciones.exigir(Validaciones.NO_VACIO, titulo, "El título es obligatorio.");
        Validaciones.exigir(Validaciones.NO_VACIO, autor, "El autor es obligatorio.");
        Validaciones.exigir(Validaciones.NO_VACIO, categoria, "La categoría es obligatoria.");
        Validaciones.exigir(Validaciones.ANIO_VALIDO, anio, "El año de publicación no es válido.");
        Validaciones.exigir(Validaciones.NO_NEGATIVO, ejemplares, "Los ejemplares no pueden ser negativos.");
    }
}
