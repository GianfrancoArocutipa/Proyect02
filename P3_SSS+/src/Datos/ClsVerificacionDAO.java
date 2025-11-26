package Datos;

import Entidad.ClsVerificacion;
import java.sql.*;

public class ClsVerificacionDAO {
    
    public ClsVerificacionDAO() {
        // No necesita inicializar conexion
    }
    
    public int obtenerIdInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "SELECT id_inscripcion FROM inscripciones " +
                    "WHERE id_usuario = ? AND id_evento = ? " +
                    "ORDER BY fecha_inscripcion DESC LIMIT 1";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_inscripcion");
                }
            }
        }
        
        return 0;
    }
    
    public boolean existeCodigoVerificacion(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia WHERE codigo_verificacion = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    public boolean guardarCodigoVerificacion(int idInscripcion, String codigoVerificacion, int idUsuario) throws SQLException {
        String sql = "INSERT INTO verificaciones_asistencia (id_verificacion, id_inscripcion, " +
                    "fecha_verificacion, codigo_verificacion, verificador_id) " +
                    "VALUES (?, ?, NOW(), ?, ?)";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            int idVerificacion = generarIdVerificacion();
            stmt.setInt(1, idVerificacion);
            stmt.setInt(2, idInscripcion);
            stmt.setString(3, codigoVerificacion);
            stmt.setInt(4, idUsuario);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // NUEVO MÉTODO: Para crear verificación con objeto ClsVerificacion
    public boolean crearVerificacion(ClsVerificacion verificacion) throws SQLException {
        String sql = "INSERT INTO verificaciones_asistencia (id_verificacion, id_inscripcion, " +
                    "fecha_verificacion, codigo_verificacion, verificador_id) " +
                    "VALUES (?, ?, NOW(), ?, ?)"; // Usamos NOW() para la fecha actual
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, generarIdVerificacion());
            stmt.setInt(2, verificacion.getIdInscripcion());
            stmt.setString(3, verificacion.getCodigoVerificacion());
            stmt.setInt(4, verificacion.getVerificadorId());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    // NUEVO MÉTODO: Para verificar código de asistencia
    public boolean verificarCodigoAsistencia(int idInscripcion, String codigoVerificacion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia " +
                    "WHERE id_inscripcion = ? AND codigo_verificacion = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idInscripcion);
            stmt.setString(2, codigoVerificacion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    // NUEVO MÉTODO: Para obtener verificación por código
    public ClsVerificacion obtenerVerificacionPorCodigo(String codigoVerificacion) throws SQLException {
        String sql = "SELECT * FROM verificaciones_asistencia WHERE codigo_verificacion = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, codigoVerificacion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearVerificacion(rs);
                }
            }
        }
        
        return null;
    }
    
    // NUEVO MÉTODO: Para eliminar verificación si existe
    public boolean eliminarVerificacionSiExiste(int idInscripcion) throws SQLException {
        String sql = "DELETE FROM verificaciones_asistencia WHERE id_inscripcion = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idInscripcion);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas >= 0; // Retorna true incluso si no había registro
        }
    }
    
    // MÉTODO ADICIONAL: Para verificar si ya existe una verificación para una inscripción
    public boolean existeVerificacionParaInscripcion(int idInscripcion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM verificaciones_asistencia WHERE id_inscripcion = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idInscripcion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    private ClsVerificacion mapearVerificacion(ResultSet rs) throws SQLException {
        ClsVerificacion verificacion = new ClsVerificacion();
        verificacion.setIdVerificacion(rs.getInt("id_verificacion"));
        verificacion.setIdInscripcion(rs.getInt("id_inscripcion"));
        verificacion.setFechaVerificacion(rs.getTimestamp("fecha_verificacion").toLocalDateTime());
        verificacion.setCodigoVerificacion(rs.getString("codigo_verificacion"));
        verificacion.setVerificadorId(rs.getInt("verificador_id"));
        return verificacion;
    }
    
    private int generarIdVerificacion() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_verificacion), 0) + 1 FROM verificaciones_asistencia";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        
        return 1;
    }
}