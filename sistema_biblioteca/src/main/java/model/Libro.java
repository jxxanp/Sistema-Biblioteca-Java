package model;

/** Entidad Libro. Implementa varias interfaces (herencia multiple mediante interfaces). */
public class Libro implements Identificable, Buscable {
    private String id;
    private String titulo;
    private String autor;
    private String categoria;
    private int anio;
    private int ejemplares;

    public Libro(String id, String titulo, String autor, String categoria, int anio, int ejemplares) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.anio = anio;
        this.ejemplares = ejemplares;
    }

    @Override
    public String getId() { return id; }

    @Override
    public boolean coincideCon(String texto) {
        String t = texto.toLowerCase();
        return titulo.toLowerCase().contains(t)
                || autor.toLowerCase().contains(t)
                || categoria.toLowerCase().contains(t);
    }

    public boolean estaDisponible() { return ejemplares > 0; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }
    public int getEjemplares() { return ejemplares; }
    public void setEjemplares(int ejemplares) { this.ejemplares = ejemplares; }

    @Override
    public String toString() {
        return id + " | " + titulo + " | " + autor + " | " + categoria + " | " + anio + " | ejemplares: " + ejemplares;
    }
}
