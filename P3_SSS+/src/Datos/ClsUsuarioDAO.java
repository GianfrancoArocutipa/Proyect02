package Datos;

import java.sql.*;

public class ClsUsuarioDAO {
    
    public int obtenerIdUsuarioPorNombre(String usuario) {
        String sql = "SELECT id_usuario FROM usuarios WHERE usuario = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) return -1;
            
            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("id_usuario");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}