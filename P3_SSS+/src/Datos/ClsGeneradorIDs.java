package Datos;

import java.sql.*;

public class ClsGeneradorIDs {
    
    // Método genérico para obtener próximo ID de cualquier tabla (OPTIMIZADO)
    public static int obtenerProximoId(String nombreTabla, String nombreColumnaId) {
        String sql = "SELECT COALESCE(MAX(" + nombreColumnaId + "), 0) + 1 FROM " + nombreTabla;
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo próximo ID para " + nombreTabla + ": " + e.getMessage());
            e.printStackTrace();
        }
        return 1; // Valor por defecto en caso de error
    }
    
    // Métodos específicos para cada una de tus tablas
    
    // EVENTOS
    public static int obtenerProximoIdEvento() {
        return obtenerProximoId("eventos", "id_evento");
    }
    
    public static int obtenerProximoIdRelacion() {
        return obtenerProximoId("eventos_relacionados", "id_relacion");
    }
    
    // INSCRIPCIONES Y VERIFICACIONES
    public static int obtenerProximoIdInscripcion() {
        return obtenerProximoId("inscripciones", "id_inscripcion");
    }
    
    public static int obtenerProximoIdVerificacion() {
        return obtenerProximoId("verificaciones_asistencia", "id_verificacion");
    }
    
    // USUARIOS Y DISPOSITIVOS
    public static int obtenerProximoIdUsuario() {
        return obtenerProximoId("usuarios", "id_usuario");
    }
    
    public static int obtenerProximoIdDispositivo() {
        return obtenerProximoId("dispositivos_usuario", "id_dispositivo");
    }
    
    public static int obtenerProximoIdSolicitud() {
        return obtenerProximoId("solicitudes_dispositivos", "id_solicitud");
    }
    
    public static int obtenerProximoIdCodigoVerificacion() {
        return obtenerProximoId("codigos_verificacion_dispositivos", "id_codigo");
    }
    
    // SEGURIDAD
    public static int obtenerProximoIdToken() {
        return obtenerProximoId("tokens_invalidados", "id_token");
    }
}