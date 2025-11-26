package Datos;

import java.sql.*;

public class ClsEventoDAO3 {
    private Connection conexion;

    public ClsEventoDAO3() {
        this.conexion = ClsConexion.getConnection();
    } 

    public Integer obtenerIdPorNombre(String nombreEvento) {
        String sql = "SELECT id_evento FROM eventos WHERE nombre_evento = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombreEvento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_evento");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ID del evento: " + e.getMessage());
        }
        return null;
    }
    
    public String obtenerFechaPorId(int idEvento) {
        // CORREGIDO: usando fecha_inicio en lugar de fecha_evento
        String sql = "SELECT fecha_inicio FROM eventos WHERE id_evento = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDate("fecha_inicio").toString();
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener fecha del evento: " + e.getMessage());
        }
        return "Fecha no disponible";
    }
    
    // NUEVO MÉTODO: Obtener ID de evento finalizado por nombre
    public Integer obtenerIdEventoFinalizadoPorNombre(String nombreEvento) {
        String sql = "SELECT id_evento FROM eventos WHERE nombre_evento LIKE ? AND id_estado = 2";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, "%" + nombreEvento + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_evento");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ID del evento finalizado: " + e.getMessage());
        }
        return null;
    }

    // NUEVO MÉTODO: Obtener nombre del evento por ID
    public String obtenerNombreEvento(int idEvento) {
        String sql = "SELECT nombre_evento FROM eventos WHERE id_evento = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("nombre_evento");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener nombre del evento: " + e.getMessage());
        }
        return "Evento no encontrado";
    }
    
    // MÉTODO ADICIONAL: Verificar si un evento está finalizado
    public boolean esEventoFinalizado(int idEvento) {
        String sql = "SELECT id_estado FROM eventos WHERE id_evento = ? AND id_estado = 2";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // Retorna true si existe y está finalizado
        } catch (SQLException e) {
            System.err.println("Error al verificar estado del evento: " + e.getMessage());
        }
        return false;
    }
}