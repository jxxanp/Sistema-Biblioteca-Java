package persistence;

import model.Identificable;

import java.util.List;

/**
 * Interfaz que el sistema espera para guardar, recuperar, actualizar y eliminar datos.
 * Es la interfaz "objetivo" del patron Adapter.
 */
public interface AlmacenamientoDatos<T extends Identificable> {
    void guardar(T item);
    List<T> cargarTodos();
    void actualizar(T item);
    void eliminar(String id);
}
