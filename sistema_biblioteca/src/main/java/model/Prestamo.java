package model;

import java.time.LocalDate;

/** Entidad Prestamo. Guarda los ids del libro y del socio para mantener el JSON simple. */
public class Prestamo implements Identificable {
    public static final String ACTIVO = "ACTIVO";
    public static final String VENCIDO = "VENCIDO";
    public static final String DEVUELTO = "DEVUELTO";

    private String id;
    private String idLibro;
    private String idSocio;
    private LocalDate fechaPrestamo;
    private LocalDate fechaLimite;
    private String estado; // ACTIVO, VENCIDO o DEVUELTO

    public Prestamo(String id, String idLibro, String idSocio,
                    LocalDate fechaPrestamo, LocalDate fechaLimite, String estado) {
        this.id = id;
        this.idLibro = idLibro;
        this.idSocio = idSocio;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimite = fechaLimite;
        this.estado = estado;
    }

    @Override
    public String getId() { return id; }

    public String getIdLibro() { return idLibro; }
    public String getIdSocio() { return idSocio; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return id + " | libro " + idLibro + " | socio " + idSocio + " | " + fechaPrestamo
                + " -> " + fechaLimite + " | " + estado;
    }
}
