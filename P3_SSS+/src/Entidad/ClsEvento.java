package Entidad;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ClsEvento {
    private int idEvento;
    private String tipoEvento;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private LocalDateTime fechaLimiteInscripcion;
    private int aforoMaximo;
    private int aforoActual;
    private int idEstado;
    private Integer idEventoPadre;
    private LocalDateTime fechaCreacion;
    private boolean notificacionEnviada;
    private boolean eventoPago;
    private String ponente;
    private String lugar;
    private String direccion;
    private String referencia;
    private Integer presupuesto;
    private Boolean firmaDecano;  // NUEVO CAMPO
    private Boolean firmaDirector; // NUEVO CAMPO

    // Constructores
    public ClsEvento() {
        this.aforoActual = 0;
        this.notificacionEnviada = false;
        this.fechaCreacion = LocalDateTime.now();
        this.idEstado = 4; // Estado por defecto: Pendiente
        this.eventoPago = false;
        this.firmaDecano = false; // Valor por defecto
        this.firmaDirector = false; // Valor por defecto
    }

    // Getters y Setters (completos)
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    public LocalDateTime getFechaLimiteInscripcion() { return fechaLimiteInscripcion; }
    public void setFechaLimiteInscripcion(LocalDateTime fechaLimiteInscripcion) { 
        this.fechaLimiteInscripcion = fechaLimiteInscripcion; 
    }

    public int getAforoMaximo() { return aforoMaximo; }
    public void setAforoMaximo(int aforoMaximo) { this.aforoMaximo = aforoMaximo; }

    public int getAforoActual() { return aforoActual; }
    public void setAforoActual(int aforoActual) { this.aforoActual = aforoActual; }

    public int getIdEstado() { return idEstado; }
    public void setIdEstado(int idEstado) { this.idEstado = idEstado; }

    public Integer getIdEventoPadre() { return idEventoPadre; }
    public void setIdEventoPadre(Integer idEventoPadre) { this.idEventoPadre = idEventoPadre; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public boolean isNotificacionEnviada() { return notificacionEnviada; }
    public void setNotificacionEnviada(boolean notificacionEnviada) { 
        this.notificacionEnviada = notificacionEnviada; 
    }

    public boolean isEventoPago() { return eventoPago; }
    public void setEventoPago(boolean eventoPago) { this.eventoPago = eventoPago; }

    public String getPonente() { return ponente; }
    public void setPonente(String ponente) { this.ponente = ponente; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public Integer getPresupuesto() { return presupuesto; }
    public void setPresupuesto(Integer presupuesto) { this.presupuesto = presupuesto; }

    // NUEVOS GETTERS Y SETTERS PARA FIRMAS
    public Boolean getFirmaDecano() { return firmaDecano; }
    public void setFirmaDecano(Boolean firmaDecano) { this.firmaDecano = firmaDecano; }

    public Boolean getFirmaDirector() { return firmaDirector; }
    public void setFirmaDirector(Boolean firmaDirector) { this.firmaDirector = firmaDirector; }

    // ✅ MÉTODO ES VALIDO - CORREGIDO
    public boolean esValido() {
        return tipoEvento != null && !tipoEvento.trim().isEmpty() &&
               nombre != null && !nombre.trim().isEmpty() &&
               fechaInicio != null;
    }

    @Override
    public String toString() {
        return "Evento{" +
                "id=" + idEvento +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipoEvento + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estado=" + idEstado +
                '}';
    }
}