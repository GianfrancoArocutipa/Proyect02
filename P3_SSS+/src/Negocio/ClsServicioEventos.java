package Negocio;

import Datos.ClsEventoDAO;
import Entidad.ClsEvento;
import java.util.List;
import java.util.stream.Collectors;

public class ClsServicioEventos {
    private final ClsEventoDAO eventoDAO;
    
    public ClsServicioEventos() {
        this.eventoDAO = new ClsEventoDAO();
    }
    
    public boolean crearEventoSimple(ClsEvento evento) {
        // Validaciones de negocio
        if (!evento.esValido()) {
            throw new IllegalArgumentException("El evento no es válido. Verifique los datos.");
        }
        
        if (eventoDAO.existeEventoPorNombre(evento.getNombre())) {
            throw new IllegalArgumentException("Ya existe un evento con ese nombre.");
        }
        
        return eventoDAO.crearEvento(evento);
    }
    
    public boolean crearEventoCompuesto(ClsEvento eventoPrincipal, List<ClsEvento> subEventos) {
        // Validaciones de negocio
        if (!eventoPrincipal.esValido()) {
            throw new IllegalArgumentException("El evento principal no es válido.");
        }
        
        if (eventoDAO.existeEventoPorNombre(eventoPrincipal.getNombre())) {
            throw new IllegalArgumentException("Ya existe un evento con ese nombre.");
        }
        
        if (subEventos == null || subEventos.isEmpty()) {
            throw new IllegalArgumentException("Un evento compuesto debe tener al menos un sub-evento.");
        }
        
        // Validar que todos los subeventos sean válidos
        for (ClsEvento subEvento : subEventos) {
            if (!subEvento.esValido()) {
                throw new IllegalArgumentException("Uno o más sub-eventos no son válidos.");
            }
            
            if (eventoDAO.existeEventoPorNombre(subEvento.getNombre())) {
                throw new IllegalArgumentException("Ya existe un evento con el nombre: " + subEvento.getNombre());
            }
        }
        
        return eventoDAO.crearEventoCompuesto(eventoPrincipal, subEventos);
    }
    
    public boolean existeEvento(String nombre) {
        return eventoDAO.existeEventoPorNombre(nombre);
    }
    
    public List<ClsEvento> listarEventos() {
        return eventoDAO.listarEventos();
    }
    
    public boolean actualizarEvento(ClsEvento evento) {
        if (!evento.esValido()) {
            throw new IllegalArgumentException("El evento no es válido.");
        }
        return eventoDAO.actualizarEvento(evento);
    }
    
    public boolean eliminarEvento(int idEvento) {
        return eventoDAO.eliminarEvento(idEvento);
    }
    
    public ClsEvento buscarEventoPorId(int idEvento) {
        List<ClsEvento> eventos = eventoDAO.listarEventos();
        return eventos.stream()
                     .filter(e -> e.getIdEvento() == idEvento)
                     .findFirst()
                     .orElse(null);
    }
    
    public List<ClsEvento> buscarEventosPorTipo(String tipo) {
        List<ClsEvento> eventos = eventoDAO.listarEventos();
        return eventos.stream()
                     .filter(e -> e.getTipoEvento() != null && e.getTipoEvento().equalsIgnoreCase(tipo))
                     .collect(Collectors.toList());
    }
    
    public List<ClsEvento> buscarEventosPorEstado(int idEstado) {
        List<ClsEvento> eventos = eventoDAO.listarEventos();
        return eventos.stream()
                     .filter(e -> e.getIdEstado() == idEstado)
                     .collect(Collectors.toList());
    }
}