package model;

/** Entidad Socio. Implementa varias interfaces (herencia multiple mediante interfaces). */
public class Socio implements Identificable, Buscable {
    private String id;
    private String nombre;
    private String documento;
    private String correo;
    private String telefono;

    public Socio(String id, String nombre, String documento, String correo, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
        this.telefono = telefono;
    }

    @Override
    public String getId() { return id; }

    @Override
    public boolean coincideCon(String texto) {
        String t = texto.toLowerCase();
        return nombre.toLowerCase().contains(t) || documento.contains(t);
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return id + " | " + nombre + " | " + documento + " | " + correo + " | " + telefono;
    }
}
