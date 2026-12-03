package service;

import model.Libro;

import java.util.List;
import java.util.stream.Collectors;

public class BusquedaPorCategoria implements EstrategiaBusqueda {
    @Override
    public List<Libro> buscar(List<Libro> libros, String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return libros.stream()
                .filter(l -> l.getCategoria().toLowerCase().contains(t))
                .collect(Collectors.toList());
    }
}
