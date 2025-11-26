package Negocio;

import Datos.ClsVerificacionDAO;
import Entidad.ClsVerificacion;

public class ClsServicioVerificacion {
    private ClsVerificacionDAO verificacionDAO;

    public ClsServicioVerificacion() {
        this.verificacionDAO = new ClsVerificacionDAO();
    }

    public boolean registrarVerificacion(ClsVerificacion verificacion) {
        try {
            return verificacionDAO.crearVerificacion(verificacion);
        } catch (Exception e) {
            System.err.println("Error al registrar verificación: " + e.getMessage());
            return false;
        }
    }
    
    // Métodos adicionales para mayor funcionalidad
    public boolean registrarVerificacion(int idInscripcion, String codigoVerificacion, int verificadorId) {
        try {
            return verificacionDAO.guardarCodigoVerificacion(idInscripcion, codigoVerificacion, verificadorId);
        } catch (Exception e) {
            System.err.println("Error al registrar verificación: " + e.getMessage());
            return false;
        }
    }
    
    public boolean verificarCodigoAsistencia(int idInscripcion, String codigoVerificacion) {
        try {
            return verificacionDAO.verificarCodigoAsistencia(idInscripcion, codigoVerificacion);
        } catch (Exception e) {
            System.err.println("Error al verificar código: " + e.getMessage());
            return false;
        }
    }
    
    public boolean eliminarVerificacionSiExiste(int idInscripcion) {
        try {
            return verificacionDAO.eliminarVerificacionSiExiste(idInscripcion);
        } catch (Exception e) {
            System.err.println("Error al eliminar verificación: " + e.getMessage());
            return false;
        }
    }
}