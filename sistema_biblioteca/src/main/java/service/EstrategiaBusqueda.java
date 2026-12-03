package service;

import model.Libro;

import java.util.List;

/** Patron Strategy: familia de algoritmos de busqueda intercambiables. */
@FunctionalInterface
public interface EstrategiaBusqueda {
    List<Libro> buscar(List<Libro> libros, String texto);
}
