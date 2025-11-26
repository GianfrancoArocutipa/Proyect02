package Negocio;

import Datos.ClsEventoDAO3;

public class ClsServicioEventos3 {
    private final ClsEventoDAO3 eventoDAO;
    
    
    public ClsServicioEventos3() {
        this.eventoDAO = new ClsEventoDAO3();
    }
    
    public Integer obtenerIdEventoPorNombre(String nombreEvento) {
        return eventoDAO.obtenerIdPorNombre(nombreEvento);
    }
    
    public String obtenerFechaEvento(Integer idEvento) {
        return eventoDAO.obtenerFechaPorId(idEvento);
    }
    
    public Integer obtenerIdEventoFinalizadoPorNombre(String nombreEvento) {
        return eventoDAO.obtenerIdEventoFinalizadoPorNombre(nombreEvento);
    }

    public String obtenerNombreEvento(int idEvento) {
        return eventoDAO.obtenerNombreEvento(idEvento);
    }
}