package Entidad;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ClsEvento2 {
    private int idEvento;
    private String tipoEvento;
    private String nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private LocalDateTime fechaLimiteInscripcion;
    private int capacidad;
    private int inscritos;
    private int idEstado;
    
    // ✅ NUEVOS CAMPOS según tu base de datos
    private boolean eventoPago;
    private String ponente;
    private String lugar;
    private String direccion;
    private String referencia;
    private int presupuesto;
    
    // Getters y Setters para todos los campos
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
    
    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }
    
    public int getInscritos() { return inscritos; }
    public void setInscritos(int inscritos) { this.inscritos = inscritos; }
    
    public int getIdEstado() { return idEstado; }
    public void setIdEstado(int idEstado) { this.idEstado = idEstado; }
    
    // ✅ NUEVOS Getters y Setters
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
    
    public int getPresupuesto() { return presupuesto; }
    public void setPresupuesto(int presupuesto) { this.presupuesto = presupuesto; }
    
    // Método para compatibilidad (usa fechaInicio)
    public LocalDate getFecha() { return fechaInicio; }
    public void setFecha(LocalDate fecha) { this.fechaInicio = fecha; }
}