package service;

import model.Socio;
import persistence.AlmacenamientoDatos;
import utils.GeneradorId;
import utils.Validaciones;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Reglas de negocio de socios. */
public class SocioService {
    private final AlmacenamientoDatos<Socio> almacenamiento;

    public SocioService(AlmacenamientoDatos<Socio> almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    /** Valida los datos (incluido el documento único), genera el id (S001...) y guarda el socio. */
    public Socio registrar(String nombre, String documento, String correo, String telefono) {
        validar(null, nombre, documento, correo, telefono);
        Socio socio = new Socio(GeneradorId.siguiente("S", almacenamiento.cargarTodos()),
                nombre.trim(), documento.trim(), correo.trim(), telefono.trim());
        almacenamiento.guardar(socio);
        return socio;
    }

    /** Valida y reemplaza el socio que tenga el mismo id. */
    public void actualizar(Socio socio) {
        validar(socio.getId(), socio.getNombre(), socio.getDocumento(), socio.getCorreo(), socio.getTelefono());
        almacenamiento.actualizar(socio);
    }

    /** Elimina el socio con ese id (la fachada comprueba antes que no tenga préstamos sin devolver). */
    public void eliminar(String id) {
        almacenamiento.eliminar(id);
    }

    /** Devuelve todos los socios guardados. */
    public List<Socio> listar() {
        return almacenamiento.cargarTodos();
    }

    /** Busca un socio por su id. */
    public Optional<Socio> buscarPorId(String id) {
        return listar().stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    /** Busqueda con lambda sobre la interfaz Buscable (nombre o documento). */
    public List<Socio> buscar(String texto) {
        String t = texto == null ? "" : texto.trim();
        return listar().stream().filter(s -> s.coincideCon(t)).collect(Collectors.toList());
    }

    private void validar(String idActual, String nombre, String documento, String correo, String telefono) {
        Validaciones.exigir(Validaciones.NO_VACIO, nombre, "El nombre es obligatorio.");
        Validaciones.exigir(Validaciones.DOCUMENTO_VALIDO, documento, "El documento debe tener entre 6 y 12 números.");
        Validaciones.exigir(Validaciones.CORREO_VALIDO, correo, "Correo no válido (ej. nombre@correo.com).");
        Validaciones.exigir(Validaciones.TELEFONO_VALIDO, telefono, "El teléfono debe tener entre 7 y 10 números.");
        boolean duplicado = listar().stream()
                .anyMatch(s -> s.getDocumento().equals(documento.trim()) && !s.getId().equals(idActual));
        if (duplicado) {
            throw new IllegalArgumentException("Ya existe un socio con ese documento.");
        }
    }
}
