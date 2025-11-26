package Entidad;

import java.time.LocalDateTime;

public class ClsVerificacion {
    private int idVerificacion;
    private int idInscripcion;
    private LocalDateTime fechaVerificacion;
    private String codigoVerificacion;
    private int verificadorId;

    // Constructor vacío
    public ClsVerificacion() {}

    // Constructor completo
    public ClsVerificacion(int idVerificacion, int idInscripcion, LocalDateTime fechaVerificacion, 
                          String codigoVerificacion, int verificadorId) {
        this.idVerificacion = idVerificacion;
        this.idInscripcion = idInscripcion;
        this.fechaVerificacion = fechaVerificacion;
        this.codigoVerificacion = codigoVerificacion;
        this.verificadorId = verificadorId;
    }

    // Getters y Setters
    public int getIdVerificacion() { return idVerificacion; }
    public void setIdVerificacion(int idVerificacion) { this.idVerificacion = idVerificacion; }

    public int getIdInscripcion() { return idInscripcion; }
    public void setIdInscripcion(int idInscripcion) { this.idInscripcion = idInscripcion; }

    public LocalDateTime getFechaVerificacion() { return fechaVerificacion; }
    public void setFechaVerificacion(LocalDateTime fechaVerificacion) { this.fechaVerificacion = fechaVerificacion; }

    public String getCodigoVerificacion() { return codigoVerificacion; }
    public void setCodigoVerificacion(String codigoVerificacion) { this.codigoVerificacion = codigoVerificacion; }

    public int getVerificadorId() { return verificadorId; }
    public void setVerificadorId(int verificadorId) { this.verificadorId = verificadorId; }

    @Override
    public String toString() {
        return "clsVerificacion{" +
                "idVerificacion=" + idVerificacion +
                ", idInscripcion=" + idInscripcion +
                ", fechaVerificacion=" + fechaVerificacion +
                ", codigoVerificacion='" + codigoVerificacion + '\'' +
                ", verificadorId=" + verificadorId +
                '}';
    }
}