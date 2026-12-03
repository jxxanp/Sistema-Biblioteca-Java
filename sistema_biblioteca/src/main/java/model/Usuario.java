package model;

/** Entidad de apoyo para el login simple. */
public class Usuario implements Identificable {
    private String id;
    private String nombreUsuario;
    private String contrasena;

    public Usuario(String id, String nombreUsuario, String contrasena) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
    }

    @Override
    public String getId() { return id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public String getContrasena() { return contrasena; }

    @Override
    public String toString() { return id + " | " + nombreUsuario; }
}
