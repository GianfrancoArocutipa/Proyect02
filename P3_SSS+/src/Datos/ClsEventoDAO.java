package Datos;

import Entidad.ClsEvento;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClsEventoDAO {
    
    public boolean crearEvento(ClsEvento evento) {
        String sql = "INSERT INTO eventos (tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                    "hora_inicio, hora_fin, fecha_limite_inscripcion, aforo_maximo, aforo_actual, " +
                    "id_estado, id_evento_padre, fecha_creacion, notificacion_enviada, evento_pago, " +
                    "ponente, lugar, direccion, referencia, presupuesto, firma_decano, firma_director) " + // NUEVOS CAMPOS
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setString(1, evento.getTipoEvento());
            pstmt.setString(2, evento.getNombre());
            pstmt.setDate(3, Date.valueOf(evento.getFechaInicio()));
            
            if (evento.getFechaFin() != null) {
                pstmt.setDate(4, Date.valueOf(evento.getFechaFin()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            
            if (evento.getHoraInicio() != null) {
                pstmt.setTime(5, Time.valueOf(evento.getHoraInicio()));
            } else {
                pstmt.setNull(5, Types.TIME);
            }
            
            if (evento.getHoraFin() != null) {
                pstmt.setTime(6, Time.valueOf(evento.getHoraFin()));
            } else {
                pstmt.setNull(6, Types.TIME);
            }
            
            if (evento.getFechaLimiteInscripcion() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(evento.getFechaLimiteInscripcion()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }
            
            pstmt.setInt(8, evento.getAforoMaximo());
            pstmt.setInt(9, evento.getAforoActual());
            pstmt.setInt(10, evento.getIdEstado());
            
            if (evento.getIdEventoPadre() != null) {
                pstmt.setInt(11, evento.getIdEventoPadre());
            } else {
                pstmt.setNull(11, Types.INTEGER);
            }
            
            pstmt.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setBoolean(13, evento.isNotificacionEnviada());
            
            // Campos existentes
            pstmt.setBoolean(14, evento.isEventoPago());
            
            if (evento.getPonente() != null && !evento.getPonente().isEmpty()) {
                pstmt.setString(15, evento.getPonente());
            } else {
                pstmt.setNull(15, Types.VARCHAR);
            }
            
            if (evento.getLugar() != null && !evento.getLugar().isEmpty()) {
                pstmt.setString(16, evento.getLugar());
            } else {
                pstmt.setNull(16, Types.VARCHAR);
            }
            
            if (evento.getDireccion() != null && !evento.getDireccion().isEmpty()) {
                pstmt.setString(17, evento.getDireccion());
            } else {
                pstmt.setNull(17, Types.VARCHAR);
            }
            
            if (evento.getReferencia() != null && !evento.getReferencia().isEmpty()) {
                pstmt.setString(18, evento.getReferencia());
            } else {
                pstmt.setNull(18, Types.VARCHAR);
            }
            
            if (evento.getPresupuesto() != null) {
                pstmt.setInt(19, evento.getPresupuesto());
            } else {
                pstmt.setNull(19, Types.INTEGER);
            }
            
            // NUEVOS CAMPOS - FIRMAS
            if (evento.getFirmaDecano() != null) {
                pstmt.setBoolean(20, evento.getFirmaDecano());
            } else {
                pstmt.setNull(20, Types.BOOLEAN);
            }
            
            if (evento.getFirmaDirector() != null) {
                pstmt.setBoolean(21, evento.getFirmaDirector());
            } else {
                pstmt.setNull(21, Types.BOOLEAN);
            }
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        evento.setIdEvento(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al crear evento: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean crearEventoCompuesto(ClsEvento eventoPrincipal, List<ClsEvento> subEventos) {
        Connection conn = null;
        try {
            conn = ClsConexion.getConnection();
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            conn.setAutoCommit(false);
            
            // 1. Crear evento principal
            if (!crearEventoTransaccional(conn, eventoPrincipal)) {
                conn.rollback();
                return false;
            }
            
            int idEventoPrincipal = eventoPrincipal.getIdEvento();
            
            // 2. Crear sub-eventos y relaciones
            for (ClsEvento subEvento : subEventos) {
                // Establecer el evento padre
                subEvento.setIdEventoPadre(idEventoPrincipal);
                
                if (!crearEventoTransaccional(conn, subEvento)) {
                    conn.rollback();
                    return false;
                }
                
                // Crear relación en eventos_relacionados
                if (!crearRelacionEvento(conn, idEventoPrincipal, subEvento.getIdEvento())) {
                    conn.rollback();
                    return false;
                }
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error en transacción de evento compuesto: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error al cerrar conexión: " + e.getMessage());
                }
            }
        }
    }
    
    private boolean crearEventoTransaccional(Connection conn, ClsEvento evento) throws SQLException {
        String sql = "INSERT INTO eventos (tipo_evento, nombre_evento, fecha_inicio, fecha_fin, " +
                    "hora_inicio, hora_fin, fecha_limite_inscripcion, aforo_maximo, aforo_actual, " +
                    "id_estado, id_evento_padre, fecha_creacion, notificacion_enviada, evento_pago, " +
                    "ponente, lugar, direccion, referencia, presupuesto, firma_decano, firma_director) " + // NUEVOS CAMPOS
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, evento.getTipoEvento());
            pstmt.setString(2, evento.getNombre());
            pstmt.setDate(3, Date.valueOf(evento.getFechaInicio()));
            
            if (evento.getFechaFin() != null) {
                pstmt.setDate(4, Date.valueOf(evento.getFechaFin()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            
            if (evento.getHoraInicio() != null) {
                pstmt.setTime(5, Time.valueOf(evento.getHoraInicio()));
            } else {
                pstmt.setNull(5, Types.TIME);
            }
            
            if (evento.getHoraFin() != null) {
                pstmt.setTime(6, Time.valueOf(evento.getHoraFin()));
            } else {
                pstmt.setNull(6, Types.TIME);
            }
            
            if (evento.getFechaLimiteInscripcion() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(evento.getFechaLimiteInscripcion()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }
            
            pstmt.setInt(8, evento.getAforoMaximo());
            pstmt.setInt(9, evento.getAforoActual());
            pstmt.setInt(10, evento.getIdEstado());
            
            if (evento.getIdEventoPadre() != null) {
                pstmt.setInt(11, evento.getIdEventoPadre());
            } else {
                pstmt.setNull(11, Types.INTEGER);
            }
            
            pstmt.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setBoolean(13, evento.isNotificacionEnviada());
            
            // Campos existentes
            pstmt.setBoolean(14, evento.isEventoPago());
            
            if (evento.getPonente() != null && !evento.getPonente().isEmpty()) {
                pstmt.setString(15, evento.getPonente());
            } else {
                pstmt.setNull(15, Types.VARCHAR);
            }
            
            if (evento.getLugar() != null && !evento.getLugar().isEmpty()) {
                pstmt.setString(16, evento.getLugar());
            } else {
                pstmt.setNull(16, Types.VARCHAR);
            }
            
            if (evento.getDireccion() != null && !evento.getDireccion().isEmpty()) {
                pstmt.setString(17, evento.getDireccion());
            } else {
                pstmt.setNull(17, Types.VARCHAR);
            }
            
            if (evento.getReferencia() != null && !evento.getReferencia().isEmpty()) {
                pstmt.setString(18, evento.getReferencia());
            } else {
                pstmt.setNull(18, Types.VARCHAR);
            }
            
            if (evento.getPresupuesto() != null) {
                pstmt.setInt(19, evento.getPresupuesto());
            } else {
                pstmt.setNull(19, Types.INTEGER);
            }
            
            // NUEVOS CAMPOS - FIRMAS
            if (evento.getFirmaDecano() != null) {
                pstmt.setBoolean(20, evento.getFirmaDecano());
            } else {
                pstmt.setNull(20, Types.BOOLEAN);
            }
            
            if (evento.getFirmaDirector() != null) {
                pstmt.setBoolean(21, evento.getFirmaDirector());
            } else {
                pstmt.setNull(21, Types.BOOLEAN);
            }
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        evento.setIdEvento(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }
    
    private boolean crearRelacionEvento(Connection conn, int idEventoPadre, int idEventoHijo) throws SQLException {
        String sql = "INSERT INTO eventos_relacionados (id_evento_padre, id_evento_hijo, fecha_creacion) " +
                    "VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idEventoPadre);
            pstmt.setInt(2, idEventoHijo);
            pstmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public List<ClsEvento> listarEventos() {
        List<ClsEvento> eventos = new ArrayList<>();
        String sql = "SELECT * FROM eventos ORDER BY fecha_inicio DESC";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return eventos;
            }
            
            while (rs.next()) {
                eventos.add(mapearEvento(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error al listar eventos: " + e.getMessage());
            e.printStackTrace();
        }
        return eventos;
    }
    
    private ClsEvento mapearEvento(ResultSet rs) throws SQLException {
        ClsEvento evento = new ClsEvento();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setTipoEvento(rs.getString("tipo_evento"));
        evento.setNombre(rs.getString("nombre_evento"));
        
        // Fecha inicio (obligatoria)
        evento.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        
        // Fecha fin (puede ser nula)
        Date fechaFin = rs.getDate("fecha_fin");
        if (fechaFin != null && !rs.wasNull()) {
            evento.setFechaFin(fechaFin.toLocalDate());
        }
        
        // Hora inicio (puede ser nula)
        Time horaInicio = rs.getTime("hora_inicio");
        if (horaInicio != null && !rs.wasNull()) {
            evento.setHoraInicio(horaInicio.toLocalTime());
        }
        
        // Hora fin (puede ser nula)
        Time horaFin = rs.getTime("hora_fin");
        if (horaFin != null && !rs.wasNull()) {
            evento.setHoraFin(horaFin.toLocalTime());
        }
        
        // Fecha límite inscripción (puede ser nula)
        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        if (fechaLimite != null && !rs.wasNull()) {
            evento.setFechaLimiteInscripcion(fechaLimite.toLocalDateTime());
        }
        
        evento.setAforoMaximo(rs.getInt("aforo_maximo"));
        evento.setAforoActual(rs.getInt("aforo_actual"));
        evento.setIdEstado(rs.getInt("id_estado"));
        
        // Evento padre (puede ser nulo)
        int idEventoPadre = rs.getInt("id_evento_padre");
        if (!rs.wasNull()) {
            evento.setIdEventoPadre(idEventoPadre);
        }
        
        // Fecha creación
        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            evento.setFechaCreacion(fechaCreacion.toLocalDateTime());
        }
        
        evento.setNotificacionEnviada(rs.getBoolean("notificacion_enviada"));
        
        // Campos existentes
        evento.setEventoPago(rs.getBoolean("evento_pago"));
        evento.setPonente(rs.getString("ponente"));
        evento.setLugar(rs.getString("lugar"));
        evento.setDireccion(rs.getString("direccion"));
        evento.setReferencia(rs.getString("referencia"));
        
        int presupuesto = rs.getInt("presupuesto");
        if (!rs.wasNull()) {
            evento.setPresupuesto(presupuesto);
        }
        
        // NUEVOS CAMPOS - FIRMAS
        boolean firmaDecano = rs.getBoolean("firma_decano");
        if (!rs.wasNull()) {
            evento.setFirmaDecano(firmaDecano);
        }
        
        boolean firmaDirector = rs.getBoolean("firma_director");
        if (!rs.wasNull()) {
            evento.setFirmaDirector(firmaDirector);
        }
        
        return evento;
    }
    
    public boolean actualizarEvento(ClsEvento evento) {
        String sql = "UPDATE eventos SET tipo_evento = ?, nombre_evento = ?, fecha_inicio = ?, " +
                    "fecha_fin = ?, hora_inicio = ?, hora_fin = ?, fecha_limite_inscripcion = ?, " +
                    "aforo_maximo = ?, aforo_actual = ?, id_estado = ?, evento_pago = ?, ponente = ?, " +
                    "lugar = ?, direccion = ?, referencia = ?, presupuesto = ?, firma_decano = ?, firma_director = ? " + // NUEVOS CAMPOS
                    "WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setString(1, evento.getTipoEvento());
            pstmt.setString(2, evento.getNombre());
            pstmt.setDate(3, Date.valueOf(evento.getFechaInicio()));
            
            if (evento.getFechaFin() != null) {
                pstmt.setDate(4, Date.valueOf(evento.getFechaFin()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            
            if (evento.getHoraInicio() != null) {
                pstmt.setTime(5, Time.valueOf(evento.getHoraInicio()));
            } else {
                pstmt.setNull(5, Types.TIME);
            }
            
            if (evento.getHoraFin() != null) {
                pstmt.setTime(6, Time.valueOf(evento.getHoraFin()));
            } else {
                pstmt.setNull(6, Types.TIME);
            }
            
            if (evento.getFechaLimiteInscripcion() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(evento.getFechaLimiteInscripcion()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }
            
            pstmt.setInt(8, evento.getAforoMaximo());
            pstmt.setInt(9, evento.getAforoActual());
            pstmt.setInt(10, evento.getIdEstado());
            
            // Campos existentes
            pstmt.setBoolean(11, evento.isEventoPago());
            
            if (evento.getPonente() != null && !evento.getPonente().isEmpty()) {
                pstmt.setString(12, evento.getPonente());
            } else {
                pstmt.setNull(12, Types.VARCHAR);
            }
            
            if (evento.getLugar() != null && !evento.getLugar().isEmpty()) {
                pstmt.setString(13, evento.getLugar());
            } else {
                pstmt.setNull(13, Types.VARCHAR);
            }
            
            if (evento.getDireccion() != null && !evento.getDireccion().isEmpty()) {
                pstmt.setString(14, evento.getDireccion());
            } else {
                pstmt.setNull(14, Types.VARCHAR);
            }
            
            if (evento.getReferencia() != null && !evento.getReferencia().isEmpty()) {
                pstmt.setString(15, evento.getReferencia());
            } else {
                pstmt.setNull(15, Types.VARCHAR);
            }
            
            if (evento.getPresupuesto() != null) {
                pstmt.setInt(16, evento.getPresupuesto());
            } else {
                pstmt.setNull(16, Types.INTEGER);
            }
            
            // NUEVOS CAMPOS - FIRMAS
            if (evento.getFirmaDecano() != null) {
                pstmt.setBoolean(17, evento.getFirmaDecano());
            } else {
                pstmt.setNull(17, Types.BOOLEAN);
            }
            
            if (evento.getFirmaDirector() != null) {
                pstmt.setBoolean(18, evento.getFirmaDirector());
            } else {
                pstmt.setNull(18, Types.BOOLEAN);
            }
            
            pstmt.setInt(19, evento.getIdEvento());
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar evento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean eliminarEvento(int idEvento) {
        String sql = "DELETE FROM eventos WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setInt(1, idEvento);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al eliminar evento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean existeEventoPorNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM eventos WHERE nombre_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                System.err.println("Error: No se pudo establecer conexión con la base de datos");
                return false;
            }
            
            pstmt.setString(1, nombre);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de evento: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}