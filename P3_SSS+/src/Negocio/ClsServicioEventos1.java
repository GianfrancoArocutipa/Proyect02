package Negocio;

import Datos.ClsInscripcionDAO;
import Datos.ClsVerificacionDAO;
import Datos.ClsEventoDAO1;
import Entidad.ClsEvento1;
import java.util.List;
import java.util.ArrayList; // Añadir esta importación

public class ClsServicioEventos1 {
    private ClsInscripcionDAO inscripcionDAO;
    private ClsVerificacionDAO verificacionDAO;
    private ClsEventoDAO1 eventoDAO;
    
    public ClsServicioEventos1() {
        this.inscripcionDAO = new ClsInscripcionDAO();
        this.verificacionDAO = new ClsVerificacionDAO();
        this.eventoDAO = new ClsEventoDAO1();
    }
    
    public boolean estaInscrito(int idUsuario, int idEvento) {
        try {
            return eventoDAO.verificarInscripcion(idUsuario, idEvento);
        } catch (Exception e) {
            System.err.println("Error al verificar inscripción: " + e.getMessage());
            return false;
        }
    }
    
    public String generarYGuardarCodigoVerificacion(int idUsuario, int idEvento) throws Exception {
        try {
            // Obtener el id_inscripcion
            int idInscripcion = verificacionDAO.obtenerIdInscripcion(idUsuario, idEvento);
            
            if (idInscripcion == 0) {
                throw new Exception("No se encontró la inscripción para el usuario " + idUsuario + " en el evento " + idEvento);
            }

            // Generar código único
            String codigoVerificacion;
            do {
                codigoVerificacion = generarCodigoUnico();
            } while (verificacionDAO.existeCodigoVerificacion(codigoVerificacion));

            // Guardar código de verificación
            boolean guardado = verificacionDAO.guardarCodigoVerificacion(idInscripcion, codigoVerificacion, idUsuario);
            
            if (!guardado) {
                throw new Exception("Error al guardar el código de verificación");
            }

            return codigoVerificacion;

        } catch (Exception e) {
            System.err.println("Error en generarYGuardarCodigoVerificacion: " + e.getMessage());
            throw e;
        }
    }

    private String generarCodigoUnico() {
        java.util.Random random = new java.util.Random();
        int numero = 100000 + random.nextInt(900000);
        return String.valueOf(numero);
    }

    public boolean inscribirUsuarioEnEvento(int idUsuario, int idEvento) {
        // Verificar si el usuario ya está inscrito
        if (estaInscrito(idUsuario, idEvento)) {
            throw new RuntimeException("El usuario ya está inscrito en este evento");
        }
        
        try {
            // Verificar si hay cupos disponibles y fecha límite
            if (!eventoDAO.tieneCuposDisponibles(idEvento)) {
                throw new RuntimeException("El evento no tiene cupos disponibles");
            }
            
            if (eventoDAO.haPasadoFechaLimite(idEvento)) {
                throw new RuntimeException("La fecha límite de inscripción ha pasado");
            }
            
            // Realizar la inscripción (incluyendo subeventos)
            boolean inscripcionExitosa = eventoDAO.inscribirUsuarioEnEventoConSubeventos(idUsuario, idEvento);
            
            return inscripcionExitosa;
            
        } catch (Exception e) {
            throw new RuntimeException("Error al realizar la inscripción: " + e.getMessage());
        }
    }

    public List<ClsEvento1> obtenerTodosEventos() {
        try {
            return eventoDAO.obtenerTodosEventos();
        } catch (Exception e) {
            System.err.println("Error al obtener eventos: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
    
    public List<ClsEvento1> obtenerEventosDisponibles() {
        try {
            return eventoDAO.obtenerEventosDisponibles();
        } catch (Exception e) {
            System.err.println("Error al obtener eventos disponibles: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
    
    public List<ClsEvento1> obtenerEventosInscritos(int idUsuario) {
        try {
            return eventoDAO.obtenerEventosPorUsuario(idUsuario);
        } catch (Exception e) {
            System.err.println("Error al obtener eventos inscritos: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
    
    // NUEVOS MÉTODOS PARA MANEJAR ESTADOS AUTOMÁTICOS
    
    /**
     * Actualiza automáticamente los estados de los eventos
     * - Cambia a "Activo" si es la fecha del evento
     * - Cambia a "Finalizado" si pasó un día después del evento
     */
    public void actualizarEstadosEventos() {
        try {
            eventoDAO.actualizarEstadosAutomaticamente();
        } catch (Exception e) {
            System.err.println("Error al actualizar estados de eventos: " + e.getMessage());
        }
    }
    
    /**
     * Obtiene solo eventos con estado Activo o Pendiente
     */
    public List<ClsEvento1> obtenerEventosActivosYPendientes() {
        try {
            return eventoDAO.obtenerEventosActivosYPendientes();
        } catch (Exception e) {
            System.err.println("Error al obtener eventos activos y pendientes: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Obtiene los subeventos de un evento compuesto
     */
    public List<ClsEvento1> obtenerSubeventos(int idEvento) {
        try {
            return eventoDAO.obtenerSubeventos(idEvento); // CORRECCIÓN: usar idEvento en lugar de idEventoPadre
        } catch (Exception e) {
            System.err.println("Error al obtener subeventos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Verifica si un evento tiene subeventos
     */
    public boolean tieneSubeventos(int idEvento) {
        try {
            List<ClsEvento1> subeventos = eventoDAO.obtenerSubeventos(idEvento);
            return !subeventos.isEmpty();
        } catch (Exception e) {
            System.err.println("Error al verificar subeventos: " + e.getMessage());
            return false;
        }
    }
}