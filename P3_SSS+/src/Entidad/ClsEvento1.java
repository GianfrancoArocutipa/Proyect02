package Entidad;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class ClsEvento1 {
    private int idEvento;
    private String tipoEvento;
    private String nombreEvento;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private LocalDateTime fechaLimiteInscripcion;
    private int aforoMaximo;
    private int aforoActual;
    private int idEstado;
    private String nombreEstado;
    private LocalDateTime fechaCreacion;
    private boolean notificacionEnviada;
    
    // Constructor vacío
    public ClsEvento1() {}
    
    // Constructor completo
    public ClsEvento1(int idEvento, String tipoEvento, String nombreEvento, 
                     LocalDate fechaInicio, LocalDate fechaFin, 
                     LocalTime horaInicio, LocalTime horaFin,
                     LocalDateTime fechaLimiteInscripcion, int aforoMaximo, 
                     int aforoActual, int idEstado, String nombreEstado,
                     LocalDateTime fechaCreacion, boolean notificacionEnviada) {
        this.idEvento = idEvento;
        this.tipoEvento = tipoEvento;
        this.nombreEvento = nombreEvento;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.fechaLimiteInscripcion = fechaLimiteInscripcion;
        this.aforoMaximo = aforoMaximo;
        this.aforoActual = aforoActual;
        this.idEstado = idEstado;
        this.nombreEstado = nombreEstado;
        this.fechaCreacion = fechaCreacion;
        this.notificacionEnviada = notificacionEnviada;
    }
    
    // Getters y Setters
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }
    
    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }
    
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
    
    public String getNombreEstado() { return nombreEstado; }
    public void setNombreEstado(String nombreEstado) { this.nombreEstado = nombreEstado; }
    
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    public boolean isNotificacionEnviada() { return notificacionEnviada; }
    public void setNotificacionEnviada(boolean notificacionEnviada) { 
        this.notificacionEnviada = notificacionEnviada; 
    }
    
    // Métodos auxiliares para la presentación
    public String getNombre() { return nombreEvento; }
    
    public LocalDate getFecha() { return fechaInicio; }
    
    public String getDescripcion() { return tipoEvento; }
    
    public int getCapacidad() { return aforoMaximo; }
    
    public int getInscritos() { return aforoActual; }
    
    public String getEstadoDisplay() {
        // Lógica para mostrar el estado de manera amigable
        LocalDateTime ahora = LocalDateTime.now();
        
        if (fechaLimiteInscripcion != null && ahora.isAfter(fechaLimiteInscripcion)) {
            return "Inscripciones Cerradas";
        }
        
        if (aforoActual >= aforoMaximo) {
            return "Lleno";
        }
        
        return "Disponible";
    }
}