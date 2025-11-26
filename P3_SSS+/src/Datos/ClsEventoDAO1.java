package Datos;

import Entidad.ClsEvento1;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClsEventoDAO1 {
    
    public ClsEventoDAO1() {
        // No necesita inicializar conexion ya que es estática
    }
    
    // NUEVOS MÉTODOS PARA MANEJAR ESTADOS AUTOMÁTICOS
    
    /**
     * Actualiza automáticamente los estados de los eventos
     * - Cambia a "Activo" si es la fecha del evento
     * - Cambia a "Finalizado" si pasó un día después del evento
     */
    public void actualizarEstadosAutomaticamente() throws SQLException {
        String sql = """
            UPDATE eventos 
            SET id_estado = CASE 
                WHEN fecha_inicio = CURDATE() THEN 1  -- Activo
                WHEN fecha_inicio < CURDATE() THEN 2  -- Finalizado
                ELSE id_estado 
            END 
            WHERE id_estado IN (1, 4)  -- Solo actualizar Activos o Pendientes
        """;
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }
    
    /**
     * Obtiene solo eventos con estado Activo o Pendiente
     */
    public List<ClsEvento1> obtenerEventosActivosYPendientes() throws SQLException {
        List<ClsEvento1> eventos = new ArrayList<>();
        String sql = """
            SELECT e.*, es.nombre_estado 
            FROM eventos e 
            INNER JOIN estado es ON e.id_estado = es.id_estado 
            WHERE e.id_estado IN (1, 4)  -- Activo (1) o Pendiente (4)
            AND e.id_evento_padre IS NULL  -- Solo eventos principales
            ORDER BY e.fecha_inicio, e.hora_inicio
        """;
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                ClsEvento1 evento = mapearEvento(rs);
                eventos.add(evento);
            }
        }
        return eventos;
    }
    
    // MÉTODOS EXISTENTES (sin cambios)
    
    public List<ClsEvento1> obtenerTodosEventos() {
        List<ClsEvento1> eventos = new ArrayList<>();
        // CAMBIO: Quitamos el filtro por id_estado = 1 para mostrar todos los eventos
        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "WHERE e.id_evento_padre IS NULL " + // SOLO EVENTOS PRINCIPALES
                    "ORDER BY e.fecha_inicio, e.hora_inicio";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                ClsEvento1 evento = mapearEvento(rs);
                eventos.add(evento);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener eventos: " + e.getMessage());
            e.printStackTrace();
        }
        
        return eventos;
    }
    
    public List<ClsEvento1> obtenerSubeventos(int idEventoPadre) throws SQLException {
        List<ClsEvento1> subeventos = new ArrayList<>();
        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "WHERE e.id_evento_padre = ? " +
                    "ORDER BY e.fecha_inicio, e.hora_inicio";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEventoPadre);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ClsEvento1 subevento = mapearEvento(rs);
                    subeventos.add(subevento);
                }
            }
        }
        
        return subeventos;
    }
    
    public List<ClsEvento1> obtenerEventosDisponibles() {
        List<ClsEvento1> eventos = new ArrayList<>();
        // CAMBIO: Quitamos el filtro por id_estado = 1
        String sql = "SELECT e.*, es.nombre_estado " +
                    "FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "WHERE e.id_evento_padre IS NULL " + // SOLO EVENTOS PRINCIPALES
                    "AND e.aforo_actual < e.aforo_maximo " +
                    "AND (e.fecha_limite_inscripcion IS NULL OR e.fecha_limite_inscripcion > NOW()) " +
                    "ORDER BY e.fecha_inicio, e.hora_inicio";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                ClsEvento1 evento = mapearEvento(rs);
                eventos.add(evento);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener eventos disponibles: " + e.getMessage());
            e.printStackTrace();
        }
        
        return eventos;
    }
    
    public List<ClsEvento1> obtenerEventosPorUsuario(int idUsuario) {
        List<ClsEvento1> eventos = new ArrayList<>();
        String sql = "SELECT DISTINCT e.*, es.nombre_estado " +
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
                    ClsEvento1 evento = mapearEvento(rs);
                    eventos.add(evento);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener eventos por usuario: " + e.getMessage());
            e.printStackTrace();
        }
        
        return eventos;
    }
    
    public boolean verificarInscripcion(int idUsuario, int idEvento) {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar inscripción: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public boolean tieneCuposDisponibles(int idEvento) {
        String sql = "SELECT aforo_maximo, aforo_actual FROM eventos WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int aforoMaximo = rs.getInt("aforo_maximo");
                    int aforoActual = rs.getInt("aforo_actual");
                    return aforoActual < aforoMaximo;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar cupos: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public boolean haPasadoFechaLimite(int idEvento) {
        String sql = "SELECT fecha_limite_inscripcion FROM eventos WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
                    if (fechaLimite != null) {
                        return new Timestamp(System.currentTimeMillis()).after(fechaLimite);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar fecha límite: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public boolean inscribirUsuarioEnEvento(int idUsuario, int idEvento) {
        String sql = "INSERT INTO inscripciones (id_inscripcion, id_usuario, id_evento, fecha_inscripcion) " +
                    "VALUES (?, ?, ?, NOW())";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            int idInscripcion = generarIdInscripcion();
            stmt.setInt(1, idInscripcion);
            stmt.setInt(2, idUsuario);
            stmt.setInt(3, idEvento);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al inscribir usuario: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // NUEVO MÉTODO: Inscribir en evento y sus subeventos
    public boolean inscribirUsuarioEnEventoConSubeventos(int idUsuario, int idEvento) {
        Connection conn = null;
        try {
            conn = ClsConexion.getConnection();
            conn.setAutoCommit(false); // Iniciar transacción
            
            // 1. Inscribir en el evento principal
            boolean inscripcionPrincipal = inscribirEnEvento(conn, idUsuario, idEvento);
            
            if (!inscripcionPrincipal) {
                conn.rollback();
                return false;
            }
            
            // 2. Obtener y inscribir en subeventos
            List<ClsEvento1> subeventos = obtenerSubeventos(conn, idEvento);
            for (ClsEvento1 subevento : subeventos) {
                if (!inscribirEnEvento(conn, idUsuario, subevento.getIdEvento())) {
                    conn.rollback();
                    return false;
                }
            }
            
            // 3. Actualizar aforos
            actualizarAforoEvento(conn, idEvento);
            for (ClsEvento1 subevento : subeventos) {
                actualizarAforoEvento(conn, subevento.getIdEvento());
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            System.err.println("Error en inscripción con subeventos: " + e.getMessage());
            e.printStackTrace();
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
    
    private boolean inscribirEnEvento(Connection conn, int idUsuario, int idEvento) throws SQLException {
        // Verificar si ya está inscrito
        if (estaInscritoEnEvento(conn, idUsuario, idEvento)) {
            return true; // Ya está inscrito, no es un error
        }
        
        // Verificar cupos y fecha límite
        if (!tieneCuposDisponiblesEnEvento(conn, idEvento) || 
            haPasadoFechaLimiteEnEvento(conn, idEvento)) {
            return false;
        }
        
        String sql = "INSERT INTO inscripciones (id_inscripcion, id_usuario, id_evento, fecha_inscripcion) " +
                    "VALUES (?, ?, ?, NOW())";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            int idInscripcion = generarIdInscripcion(conn);
            stmt.setInt(1, idInscripcion);
            stmt.setInt(2, idUsuario);
            stmt.setInt(3, idEvento);
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    private boolean estaInscritoEnEvento(Connection conn, int idUsuario, int idEvento) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_usuario = ? AND id_evento = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idEvento);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    private boolean tieneCuposDisponiblesEnEvento(Connection conn, int idEvento) throws SQLException {
        String sql = "SELECT aforo_maximo, aforo_actual FROM eventos WHERE id_evento = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int aforoMaximo = rs.getInt("aforo_maximo");
                    int aforoActual = rs.getInt("aforo_actual");
                    return aforoActual < aforoMaximo;
                }
            }
        }
        return false;
    }
    
    private boolean haPasadoFechaLimiteEnEvento(Connection conn, int idEvento) throws SQLException {
        String sql = "SELECT fecha_limite_inscripcion FROM eventos WHERE id_evento = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
                    if (fechaLimite != null) {
                        return new Timestamp(System.currentTimeMillis()).after(fechaLimite);
                    }
                }
            }
        }
        return false;
    }
    
    private List<ClsEvento1> obtenerSubeventos(Connection conn, int idEventoPadre) throws SQLException {
        List<ClsEvento1> subeventos = new ArrayList<>();
        String sql = "SELECT e.*, es.nombre_estado FROM eventos e " +
                    "INNER JOIN estado es ON e.id_estado = es.id_estado " +
                    "WHERE e.id_evento_padre = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEventoPadre);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    subeventos.add(mapearEvento(rs));
                }
            }
        }
        return subeventos;
    }
    
    public void actualizarAforoEvento(int idEvento) {
        String sql = "UPDATE eventos SET aforo_actual = aforo_actual + 1 WHERE id_evento = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idEvento);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar aforo: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void actualizarAforoEvento(Connection conn, int idEvento) throws SQLException {
        String sql = "UPDATE eventos SET aforo_actual = aforo_actual + 1 WHERE id_evento = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            stmt.executeUpdate();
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
        
        Timestamp fechaLimite = rs.getTimestamp("fecha_limite_inscripcion");
        if (fechaLimite != null) {
            evento.setFechaLimiteInscripcion(fechaLimite.toLocalDateTime());
        }
        
        evento.setAforoMaximo(rs.getInt("aforo_maximo"));
        evento.setAforoActual(rs.getInt("aforo_actual"));
        evento.setIdEstado(rs.getInt("id_estado"));
        evento.setNombreEstado(rs.getString("nombre_estado"));
        
        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            evento.setFechaCreacion(fechaCreacion.toLocalDateTime());
        }
        
        evento.setNotificacionEnviada(rs.getBoolean("notificacion_enviada"));
        
        return evento;
    }
    
    private int generarIdInscripcion() {
        String sql = "SELECT COALESCE(MAX(id_inscripcion), 0) + 1 FROM inscripciones";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al generar ID inscripción: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 1;
    }
    
    private int generarIdInscripcion(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(MAX(id_inscripcion), 0) + 1 FROM inscripciones";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 1;
    }
}