package Datos;

import Entidad.ClsEvento1;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClsInscripcionDAO {
    
    public boolean verificarInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    public boolean crearInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "INSERT INTO inscripciones (id_inscripcion, id_usuario, id_evento, fecha_inscripcion) " +
                   "VALUES (?, ?, ?, NOW())";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Obtener próximo ID
            int nextId = obtenerProximoId();
            
            stmt.setInt(1, nextId);
            stmt.setInt(2, idUsuario);
            stmt.setInt(3, idEvento);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<ClsEvento1> obtenerEventosInscritosPorUsuario(int idUsuario) throws SQLException {
        List<ClsEvento1> eventos = new ArrayList<>();
        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "INNER JOIN inscripciones i ON e.id_evento = i.id_evento " +
                    "WHERE i.id_usuario = ? " +
                    "ORDER BY e.fecha_inicio, e.hora_inicio";

        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    eventos.add(mapearEvento(rs));
                }
            }
        }
        return eventos;
    }
    
    public int obtenerTotalInscripcionesPorEvento(int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
    
    public boolean eliminarInscripcion(int idUsuario, int idEvento) throws SQLException {
        String sql = "DELETE FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private ClsEvento1 mapearEvento(ResultSet rs) throws SQLException {
        ClsEvento1 evento = new ClsEvento1();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setTipoEvento(rs.getString("tipo_evento"));
        evento.setNombreEvento(rs.getString("nombre_evento"));
        evento.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        evento.setFechaFin(rs.getDate("fecha_fin").toLocalDate());
        evento.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        evento.setHoraFin(rs.getTime("hora_fin").toLocalTime());
        
        // Manejar posibles valores nulos
        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        if (fechaLimite != null) {
            evento.setFechaLimiteInscripcion(fechaLimite.toLocalDateTime());
        }
        
        evento.setAforoMaximo(rs.getInt("aforo_maximo"));
        evento.setAforoActual(rs.getInt("aforo_actual"));
        
        // CORRECCIÓN: Usar setNombreEstado en lugar de setEstado
        evento.setNombreEstado(rs.getString("nombre_estado"));
        
        // CORRECCIÓN: Verificar si existe la columna id_evento_padre antes de usarla
        try {
            int idEventoPadre = rs.getInt("id_evento_padre");
            if (!rs.wasNull()) {
                // Si tu clase ClsEvento1 tiene setIdEventoPadre, úsalo
                // Si no, comenta esta línea
                // evento.setIdEventoPadre(idEventoPadre);
            }
        } catch (SQLException e) {
            // La columna id_evento_padre no existe, ignorar
        }
        
        evento.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        evento.setNotificacionEnviada(rs.getBoolean("notificacion_enviada"));
        
        return evento;
    }
    
    // CORRECCIÓN: Método simplificado sin parámetros Connection
    private int obtenerProximoId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_inscripcion), 0) + 1 FROM inscripciones";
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