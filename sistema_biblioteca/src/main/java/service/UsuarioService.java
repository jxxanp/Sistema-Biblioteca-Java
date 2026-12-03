package service;

import model.Usuario;
import persistence.AlmacenamientoDatos;
import utils.GeneradorId;
import utils.Validaciones;

/** Login simple: usuarios y contrasenas guardados en usuarios.json (texto plano, decision del equipo). */
public class UsuarioService {
    private final AlmacenamientoDatos<Usuario> almacenamiento;

    public UsuarioService(AlmacenamientoDatos<Usuario> almacenamiento) {
        this.almacenamiento = almacenamiento;
        if (almacenamiento.cargarTodos().isEmpty()) {
            almacenamiento.guardar(new Usuario("U001", "admin", "admin123"));
        }
    }

    /** Agrega un usuario nuevo (el id se genera solo). La interfaz actual usa un único administrador. */
    public Usuario registrarUsuario(String nombreUsuario, String contrasena) {
        Validaciones.exigir(Validaciones.NO_VACIO, nombreUsuario, "El usuario es obligatorio.");
        Validaciones.exigir(Validaciones.NO_VACIO, contrasena, "La contraseña es obligatoria.");
        boolean existe = almacenamiento.cargarTodos().stream()
                .anyMatch(u -> u.getNombreUsuario().equalsIgnoreCase(nombreUsuario.trim()));
        if (existe) {
            throw new IllegalArgumentException("Ese usuario ya existe.");
        }
        Usuario usuario = new Usuario(GeneradorId.siguiente("U", almacenamiento.cargarTodos()),
                nombreUsuario.trim(), contrasena);
        almacenamiento.guardar(usuario);
        return usuario;
    }

    /** Devuelve true si existe un usuario con ese nombre y esa contraseña. */
    public boolean validarCredenciales(String nombreUsuario, String contrasena) {
        if (nombreUsuario == null || contrasena == null) {
            return false;
        }
        return almacenamiento.cargarTodos().stream()
                .anyMatch(u -> u.getNombreUsuario().equals(nombreUsuario.trim())
                        && u.getContrasena().equals(contrasena));
    }
}
