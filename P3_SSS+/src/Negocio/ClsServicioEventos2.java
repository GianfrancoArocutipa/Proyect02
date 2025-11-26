package Negocio;

import Entidad.ClsEvento2;
import Datos.ClsEventoDAO2;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ClsServicioEventos2 {
    private final ClsEventoDAO2 eventoDAO;
    
    // Formateadores para conversión
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public ClsServicioEventos2() {
        this.eventoDAO = new ClsEventoDAO2();
    }
    
    public List<ClsEvento2> obtenerTodosEventos() throws Exception {
        return eventoDAO.obtenerTodosEventos();
    }
    
    // ✅ Obtener solo eventos principales (sin id_evento_padre)
    public List<ClsEvento2> obtenerEventosPrincipales() throws Exception {
        return eventoDAO.obtenerEventosPrincipales();
    }
    
    // ✅ Obtener sub-eventos de un evento padre
    public List<ClsEvento2> obtenerSubEventos(int idEventoPadre) throws Exception {
        if (idEventoPadre <= 0) {
            throw new Exception("ID de evento padre no válido");
        }
        return eventoDAO.obtenerSubEventos(idEventoPadre);
    }
    
    public List<ClsEvento2> buscarEventos(String criterio) throws Exception {
        if (criterio == null || criterio.trim().isEmpty()) {
            throw new Exception("El criterio de búsqueda no puede estar vacío");
        }
        return eventoDAO.buscarEventos(criterio.trim());
    }
    
    // ✅ Buscar solo en eventos principales
    public List<ClsEvento2> buscarEventosPrincipales(String texto) throws Exception {
        if (texto == null || texto.trim().isEmpty()) {
            throw new Exception("El criterio de búsqueda no puede estar vacío");
        }
        return eventoDAO.buscarEventosPrincipales(texto.trim());
    }
    
    // ✅ Obtener evento por ID
    public ClsEvento2 obtenerEventoPorId(int idEvento) throws Exception {
        if (idEvento <= 0) {
            throw new Exception("ID de evento no válido");
        }
        return eventoDAO.obtenerEventoPorId(idEvento);
    }
    
    public boolean actualizarEvento(ClsEvento2 evento) throws Exception {
        validarEvento(evento);
        return eventoDAO.actualizarEvento(evento);
    }
    
    // ✅ Actualizar evento completo (todos los campos)
    public boolean actualizarEventoCompleto(ClsEvento2 evento) throws Exception {
        validarEventoCompleto(evento);
        return eventoDAO.actualizarEventoCompleto(evento);
    }
    
    // ✅ Actualizar aforo del evento padre y propagar a sub-eventos
    public boolean actualizarAforoEventoPadre(int idEventoPadre, int nuevoAforo) throws Exception {
        if (idEventoPadre <= 0) {
            throw new Exception("ID de evento padre no válido");
        }
        if (nuevoAforo <= 0) {
            throw new Exception("El aforo debe ser mayor a 0");
        }
        
        return eventoDAO.actualizarAforoEventoPadre(idEventoPadre, nuevoAforo);
    }
    
    public boolean eliminarEvento(int idEvento) throws Exception {
        if (idEvento <= 0) {
            throw new Exception("ID de evento no válido");
        }
        return eventoDAO.eliminarEvento(idEvento);
    }
    
    // ✅ Verificar si un evento tiene sub-eventos
    public boolean tieneSubEventos(int idEvento) throws Exception {
        if (idEvento <= 0) {
            throw new Exception("ID de evento no válido");
        }
        return eventoDAO.tieneSubEventos(idEvento);
    }
    
    private void validarEvento(ClsEvento2 evento) throws Exception {
        if (evento.getNombre() == null || evento.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre del evento es obligatorio");
        }
        
        if (evento.getFecha() == null) {
            throw new Exception("La fecha del evento es obligatoria");
        }
        
        if (evento.getFecha().isBefore(LocalDate.now())) {
            throw new Exception("La fecha del evento no puede ser anterior a la fecha actual");
        }
        
        if (evento.getTipoEvento() == null || evento.getTipoEvento().trim().isEmpty()) {
            throw new Exception("El tipo de evento es obligatorio");
        }
        
        if (evento.getCapacidad() <= 0) {
            throw new Exception("La capacidad debe ser mayor a 0");
        }
    }
    
    // ✅ Validación completa para evento
    private void validarEventoCompleto(ClsEvento2 evento) throws Exception {
        // Validaciones básicas
        if (evento.getNombre() == null || evento.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre del evento es obligatorio");
        }
        
        if (evento.getTipoEvento() == null || evento.getTipoEvento().trim().isEmpty()) {
            throw new Exception("El tipo de evento es obligatorio");
        }
        
        if (evento.getCapacidad() <= 0) {
            throw new Exception("La capacidad debe ser mayor a 0");
        }
        
        // Validar fecha de inicio
        if (evento.getFechaInicio() == null) {
            throw new Exception("La fecha de inicio es obligatoria");
        }
        
        if (evento.getFechaInicio().isBefore(LocalDate.now())) {
            throw new Exception("La fecha de inicio no puede ser anterior a la fecha actual");
        }
        
        // Validar coherencia de fechas
        if (evento.getFechaFin() != null && evento.getFechaFin().isBefore(evento.getFechaInicio())) {
            throw new Exception("La fecha fin no puede ser menor que la fecha inicio");
        }
        
        // Validar coherencia de horas
        if (evento.getHoraInicio() != null && evento.getHoraFin() != null) {
            if (evento.getHoraFin().isBefore(evento.getHoraInicio())) {
                throw new Exception("La hora fin no puede ser menor que la hora inicio");
            }
        }
        
        // Validar fecha límite de inscripción
        if (evento.getFechaLimiteInscripcion() != null) {
            LocalDateTime ahora = LocalDateTime.now();
            if (evento.getFechaLimiteInscripcion().isBefore(ahora)) {
                throw new Exception("La fecha límite de inscripción no puede ser anterior a la fecha actual");
            }
        }
    }
    
    public boolean validarFormatoFecha(String fechaStr) {
        if (fechaStr == null || fechaStr.trim().isEmpty()) return false;
        try {
            LocalDate.parse(fechaStr.trim(), dateFormatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    // ✅ Validar formato de hora
    public boolean validarFormatoHora(String horaStr) {
        if (horaStr == null || horaStr.trim().isEmpty()) return true;
        try {
            LocalTime.parse(horaStr.trim(), timeFormatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    // ✅ Validar formato de fecha y hora
    public boolean validarFormatoFechaHora(String fechaHoraStr) {
        if (fechaHoraStr == null || fechaHoraStr.trim().isEmpty()) return true;
        try {
            LocalDateTime.parse(fechaHoraStr.trim(), dateTimeFormatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    public LocalDate convertirFecha(String fechaStr) throws Exception {
        if (fechaStr == null || fechaStr.trim().isEmpty()) {
            throw new Exception("La fecha es obligatoria");
        }
        
        try {
            return LocalDate.parse(fechaStr.trim(), dateFormatter);
        } catch (DateTimeParseException e) {
            throw new Exception("Formato de fecha incorrecto. Use dd/mm/aaaa");
        }
    }
    
    // ✅ Convertir hora
    public LocalTime convertirHora(String horaStr) throws Exception {
        if (horaStr == null || horaStr.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalTime.parse(horaStr.trim(), timeFormatter);
        } catch (DateTimeParseException e) {
            throw new Exception("Formato de hora incorrecto. Use HH:mm (24 horas)");
        }
    }
    
    // ✅ Convertir fecha y hora
    public LocalDateTime convertirFechaHora(String fechaHoraStr) throws Exception {
        if (fechaHoraStr == null || fechaHoraStr.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDateTime.parse(fechaHoraStr.trim(), dateTimeFormatter);
        } catch (DateTimeParseException e) {
            throw new Exception("Formato de fecha/hora incorrecto. Use dd/mm/aaaa HH:mm");
        }
    }
    
    /**
     * Obtiene solo eventos principales con estado "Pendiente" (id_estado = 4)
     */
    public List<ClsEvento2> obtenerEventosPrincipalesPendientes() {
        try {
            return eventoDAO.obtenerEventosPrincipalesPendientes();
        } catch (Exception e) {
            System.err.println("Error al obtener eventos principales pendientes: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Busca eventos principales con estado "Pendiente" (id_estado = 4)
     */
    public List<ClsEvento2> buscarEventosPrincipalesPendientes(String texto) {
        try {
            return eventoDAO.buscarEventosPrincipalesPendientes(texto);
        } catch (Exception e) {
            System.err.println("Error al buscar eventos principales pendientes: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Marca un evento como "Eliminado" (id_estado = 3) en lugar de eliminarlo físicamente
     */
    public boolean marcarEventoComoEliminado(int idEvento) {
        try {
            return eventoDAO.marcarEventoComoEliminado(idEvento);
        } catch (Exception e) {
            System.err.println("Error al marcar evento como eliminado: " + e.getMessage());
            return false;
        }
    }
    
    // ✅ NUEVO: Verificar si un evento está pendiente
    public boolean esEventoPendiente(int idEvento) {
        try {
            return eventoDAO.esEventoPendiente(idEvento);
        } catch (Exception e) {
            System.err.println("Error al verificar estado del evento: " + e.getMessage());
            return false;
        }
    }
    
    // ✅ NUEVO: Restaurar evento eliminado
    public boolean restaurarEvento(int idEvento) {
        try {
            return eventoDAO.restaurarEvento(idEvento);
        } catch (Exception e) {
            System.err.println("Error al restaurar evento: " + e.getMessage());
            return false;
        }
    }
    
    // ✅ NUEVO: Obtener eventos eliminados
    public List<ClsEvento2> obtenerEventosEliminados() {
        try {
            return eventoDAO.obtenerEventosEliminados();
        } catch (Exception e) {
            System.err.println("Error al obtener eventos eliminados: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean marcarSubEventoComoEliminado(int idSubEvento) {
        try {
            return eventoDAO.marcarSubEventoComoEliminado(idSubEvento);
        } catch (Exception e) {
            System.err.println("Error al marcar sub-evento como eliminado: " + e.getMessage());
            return false;
        }
    }
    
    // ✅ NUEVO: Marcar evento como Publicado
    public boolean marcarEventoComoPublicado(int idEvento) {
        try {
            return eventoDAO.marcarEventoComoPublicado(idEvento);
        } catch (Exception e) {
            System.err.println("Error al marcar evento como publicado: " + e.getMessage());
            return false;
        }
    }

    // ✅ NUEVO: Marcar evento como Cancelado
    public boolean marcarEventoComoCancelado(int idEvento) {
        try {
            return eventoDAO.marcarEventoComoCancelado(idEvento);
        } catch (Exception e) {
            System.err.println("Error al marcar evento como cancelado: " + e.getMessage());
            return false;
        }
    }

    // ✅ NUEVO: Cambiar estado de sub-evento
    public boolean cambiarEstadoSubEvento(int idSubEvento, int nuevoEstado) {
        try {
            return eventoDAO.cambiarEstadoSubEvento(idSubEvento, nuevoEstado);
        } catch (Exception e) {
            System.err.println("Error al cambiar estado del sub-evento: " + e.getMessage());
            return false;
        }
    }
}