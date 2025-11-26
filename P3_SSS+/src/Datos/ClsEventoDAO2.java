package Datos;

import Entidad.ClsEvento2;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClsEventoDAO2 {
    private Connection connection;
    
    public ClsEventoDAO2() {
        this.connection = ClsConexion.getConnection();
    }
    
    // Obtener todos los eventos
    public List<ClsEvento2> obtenerTodosEventos() throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos ORDER BY fecha_inicio";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }
        }
        return eventos;
    }
    
    // Obtener solo eventos principales (sin id_evento_padre)
    public List<ClsEvento2> obtenerEventosPrincipales() throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos WHERE id_evento_padre IS NULL ORDER BY fecha_inicio";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }
        }
        return eventos;
    }
    
    // ✅ NUEVO: Obtener solo eventos principales con estado "Pendiente" (id_estado = 4)
    public List<ClsEvento2> obtenerEventosPrincipalesPendientes() throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = """
            SELECT e.*, es.nombre_estado 
            FROM eventos e 
            INNER JOIN estado es ON e.id_estado = es.id_estado 
            WHERE e.id_evento_padre IS NULL 
            AND e.id_estado = 4  -- Solo eventos pendientes
            ORDER BY e.fecha_inicio, e.hora_inicio
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }
        }
        return eventos;
    }
    
    // Obtener sub-eventos de un evento padre
    public List<ClsEvento2> obtenerSubEventos(int idEventoPadre) throws SQLException {
        List<ClsEvento2> subEventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos WHERE id_evento_padre = ? ORDER BY fecha_inicio, hora_inicio";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEventoPadre);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    subEventos.add(mapearEvento(rs));
                }
            }
        }
        return subEventos;
    }
    
    // Buscar eventos por criterio
    public List<ClsEvento2> buscarEventos(String criterio) throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos WHERE nombre_evento LIKE ? OR tipo_evento LIKE ? ORDER BY fecha_inicio";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String likeCriterio = "%" + criterio + "%";
            pstmt.setString(1, likeCriterio);
            pstmt.setString(2, likeCriterio);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    eventos.add(mapearEvento(rs));
                }
            }
        }
        return eventos;
    }
    
    // Buscar solo en eventos principales
    public List<ClsEvento2> buscarEventosPrincipales(String texto) throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos WHERE id_evento_padre IS NULL AND " +
                    "(nombre_evento LIKE ? OR tipo_evento LIKE ?) ORDER BY fecha_inicio";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String likeTexto = "%" + texto + "%";
            pstmt.setString(1, likeTexto);
            pstmt.setString(2, likeTexto);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    eventos.add(mapearEvento(rs));
                }
            }
        }
        return eventos;
    }
    
    // ✅ NUEVO: Buscar solo en eventos principales con estado "Pendiente" (id_estado = 4)
    public List<ClsEvento2> buscarEventosPrincipalesPendientes(String texto) throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = """
            SELECT e.*, es.nombre_estado 
            FROM eventos e 
            INNER JOIN estado es ON e.id_estado = es.id_estado 
            WHERE e.id_evento_padre IS NULL 
            AND e.id_estado = 4  -- Solo eventos pendientes
            AND (e.nombre_evento LIKE ? OR e.tipo_evento LIKE ?)
            ORDER BY e.fecha_inicio, e.hora_inicio
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String likeTexto = "%" + texto + "%";
            pstmt.setString(1, likeTexto);
            pstmt.setString(2, likeTexto);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    eventos.add(mapearEvento(rs));
                }
            }
        }
        return eventos;
    }
    
    // Obtener evento por ID
    public ClsEvento2 obtenerEventoPorId(int idEvento) throws SQLException {
        String sql = "SELECT * FROM eventos WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapearEvento(rs);
                }
            }
        }
        return null;
    }
    
    // ✅ NUEVO: Marcar evento como "Eliminado" (id_estado = 3) - Eliminación lógica
    public boolean marcarEventoComoEliminado(int idEvento) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = 3 WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // ✅ NUEVO: Marcar sub-eventos como eliminados cuando se elimina el evento padre
    public boolean marcarSubEventosComoEliminados(int idEventoPadre) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = 3 WHERE id_evento_padre = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEventoPadre);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // ✅ NUEVO: Eliminación lógica completa (evento padre + sub-eventos)
    public boolean eliminarEventoLogicamente(int idEvento) throws SQLException {
        Connection conn = null;
        try {
            conn = ClsConexion.getConnection();
            conn.setAutoCommit(false); // Iniciar transacción
            
            // 1. Verificar si tiene sub-eventos
            boolean tieneSubEventos = tieneSubEventos(idEvento);
            
            // 2. Marcar evento principal como eliminado
            String sqlPrincipal = "UPDATE eventos SET id_estado = 3 WHERE id_evento = ?";
            try (PreparedStatement pstmtPrincipal = conn.prepareStatement(sqlPrincipal)) {
                pstmtPrincipal.setInt(1, idEvento);
                int filasAfectadas = pstmtPrincipal.executeUpdate();
                
                if (filasAfectadas == 0) {
                    conn.rollback();
                    return false;
                }
            }
            
            // 3. Si tiene sub-eventos, marcarlos también como eliminados
            if (tieneSubEventos) {
                String sqlSubEventos = "UPDATE eventos SET id_estado = 3 WHERE id_evento_padre = ?";
                try (PreparedStatement pstmtSubEventos = conn.prepareStatement(sqlSubEventos)) {
                    pstmtSubEventos.setInt(1, idEvento);
                    pstmtSubEventos.executeUpdate();
                }
            }
            
            conn.commit(); // Confirmar transacción
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Revertir en caso de error
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }
    
    // Actualizar evento básico (para tabla simple)
    public boolean actualizarEvento(ClsEvento2 evento) throws SQLException {
        String sql = "UPDATE eventos SET nombre_evento = ?, fecha_inicio = ?, tipo_evento = ?, aforo_maximo = ? WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, evento.getNombre());
            pstmt.setDate(2, Date.valueOf(evento.getFecha()));
            pstmt.setString(3, evento.getTipoEvento());
            pstmt.setInt(4, evento.getCapacidad());
            pstmt.setInt(5, evento.getIdEvento());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // Actualizar evento completo (todos los campos)
    public boolean actualizarEventoCompleto(ClsEvento2 evento) throws SQLException {
        String sql = "UPDATE eventos SET tipo_evento = ?, nombre_evento = ?, " +
                    "fecha_inicio = ?, fecha_fin = ?, hora_inicio = ?, hora_fin = ?, " +
                    "fecha_limite_inscripcion = ?, aforo_maximo = ?, aforo_actual = ?, " +
                    "id_estado = ? WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, evento.getTipoEvento());
            pstmt.setString(2, evento.getNombre());
            pstmt.setDate(3, Date.valueOf(evento.getFechaInicio()));
            pstmt.setDate(4, evento.getFechaFin() != null ? Date.valueOf(evento.getFechaFin()) : null);
            pstmt.setTime(5, evento.getHoraInicio() != null ? Time.valueOf(evento.getHoraInicio()) : null);
            pstmt.setTime(6, evento.getHoraFin() != null ? Time.valueOf(evento.getHoraFin()) : null);
            pstmt.setTimestamp(7, evento.getFechaLimiteInscripcion() != null ? 
                              Timestamp.valueOf(evento.getFechaLimiteInscripcion()) : null);
            pstmt.setInt(8, evento.getCapacidad());
            pstmt.setInt(9, evento.getInscritos());
            pstmt.setInt(10, evento.getIdEstado());
            pstmt.setInt(11, evento.getIdEvento());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // Eliminar evento físicamente (mantener por compatibilidad, pero usar eliminación lógica)
    public boolean eliminarEvento(int idEvento) throws SQLException {
        // Primero verificar si tiene sub-eventos
        if (tieneSubEventos(idEvento)) {
            throw new SQLException("No se puede eliminar el evento porque tiene sub-eventos asociados");
        }
        
        // Verificar si hay inscripciones
        if (tieneInscripciones(idEvento)) {
            throw new SQLException("No se puede eliminar el evento porque tiene inscripciones asociadas");
        }
        
        String sql = "DELETE FROM eventos WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // Verificar si un evento tiene sub-eventos
    public boolean tieneSubEventos(int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM eventos WHERE id_evento_padre = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    // Verificar si un evento tiene inscripciones
    private boolean tieneInscripciones(int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    // ✅ NUEVO: Verificar si un evento está en estado "Pendiente"
    public boolean esEventoPendiente(int idEvento) throws SQLException {
        String sql = "SELECT id_estado FROM eventos WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_estado") == 4; // 4 = Pendiente
                }
            }
        }
        return false;
    }
    
    // ✅ NUEVO: Restaurar evento eliminado (cambiar estado a Pendiente)
    public boolean restaurarEvento(int idEvento) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = 4 WHERE id_evento = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // ✅ NUEVO: Obtener eventos eliminados (para administración)
    public List<ClsEvento2> obtenerEventosEliminados() throws SQLException {
        List<ClsEvento2> eventos = new ArrayList<>();
        String sql = """
            SELECT e.*, es.nombre_estado 
            FROM eventos e 
            INNER JOIN estado es ON e.id_estado = es.id_estado 
            WHERE e.id_estado = 3  -- Solo eventos eliminados
            ORDER BY e.fecha_inicio DESC
        """;
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }
        }
        return eventos;
    }
    
    // Mapear ResultSet a objeto ClsEvento2
    private ClsEvento2 mapearEvento(ResultSet rs) throws SQLException {
        ClsEvento2 evento = new ClsEvento2();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setTipoEvento(rs.getString("tipo_evento"));
        evento.setNombre(rs.getString("nombre_evento"));
        
        // Fecha inicio (obligatoria)
        Date fechaInicio = rs.getDate("fecha_inicio");
        if (fechaInicio != null) {
            evento.setFechaInicio(fechaInicio.toLocalDate());
            evento.setFecha(fechaInicio.toLocalDate()); // Para compatibilidad
        }
        
        // Campos opcionales
        Date fechaFin = rs.getDate("fecha_fin");
        if (fechaFin != null) evento.setFechaFin(fechaFin.toLocalDate());
        
        Time horaInicio = rs.getTime("hora_inicio");
        if (horaInicio != null) evento.setHoraInicio(horaInicio.toLocalTime());
        
        Time horaFin = rs.getTime("hora_fin");
        if (horaFin != null) evento.setHoraFin(horaFin.toLocalTime());
        
        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        if (fechaLimite != null) evento.setFechaLimiteInscripcion(fechaLimite.toLocalDateTime());
        
        evento.setCapacidad(rs.getInt("aforo_maximo"));
        evento.setInscritos(rs.getInt("aforo_actual"));
        evento.setIdEstado(rs.getInt("id_estado"));
        
        // ✅ NUEVO: Campos adicionales de tu base de datos
        evento.setEventoPago(rs.getBoolean("evento_pago"));
        evento.setPonente(rs.getString("ponente"));
        evento.setLugar(rs.getString("lugar"));
        evento.setDireccion(rs.getString("direccion"));
        evento.setReferencia(rs.getString("referencia"));
        evento.setPresupuesto(rs.getInt("presupuesto"));
        
        return evento;
    }
    
    // ✅ Actualizar aforo del evento padre y propagar a todos los sub-eventos
    public boolean actualizarAforoEventoPadre(int idEventoPadre, int nuevoAforo) throws SQLException {
        Connection connection = null;
        try {
            connection = ClsConexion.getConnection();
            connection.setAutoCommit(false); // Iniciar transacción

            // 1. Actualizar aforo del evento padre
            String sqlPadre = "UPDATE eventos SET aforo_maximo = ? WHERE id_evento = ?";
            try (PreparedStatement pstmtPadre = connection.prepareStatement(sqlPadre)) {
                pstmtPadre.setInt(1, nuevoAforo);
                pstmtPadre.setInt(2, idEventoPadre);
                pstmtPadre.executeUpdate();
            }

            // 2. Actualizar aforo de todos los sub-eventos
            String sqlHijos = "UPDATE eventos SET aforo_maximo = ? WHERE id_evento_padre = ?";
            try (PreparedStatement pstmtHijos = connection.prepareStatement(sqlHijos)) {
                pstmtHijos.setInt(1, nuevoAforo);
                pstmtHijos.setInt(2, idEventoPadre);
                pstmtHijos.executeUpdate();
            }

            connection.commit(); // Confirmar transacción
            return true;

        } catch (SQLException e) {
            if (connection != null) {
                connection.rollback(); // Revertir en caso de error
            }
            throw e;
        } finally {
            if (connection != null) {
                connection.setAutoCommit(true);
            }
        }
    }
    
    // ✅ NUEVO: Eliminación lógica para sub-eventos
    public boolean marcarSubEventoComoEliminado(int idSubEvento) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = 3 WHERE id_evento = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idSubEvento);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    // ✅ NUEVO: Cambiar estado a Publicado (id_estado = 5)
    public boolean marcarEventoComoPublicado(int idEvento) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = 5 WHERE id_evento = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
        }
    }

    // ✅ NUEVO: Cambiar estado a Cancelado (id_estado = 6)
    public boolean marcarEventoComoCancelado(int idEvento) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = 6 WHERE id_evento = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
        }
    }

    // ✅ NUEVO: Cambiar estado de sub-evento
    public boolean cambiarEstadoSubEvento(int idSubEvento, int nuevoEstado) throws SQLException {
        String sql = "UPDATE eventos SET id_estado = ? WHERE id_evento = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, nuevoEstado);
            pstmt.setInt(2, idSubEvento);
            return pstmt.executeUpdate() > 0;
        }
    }
}