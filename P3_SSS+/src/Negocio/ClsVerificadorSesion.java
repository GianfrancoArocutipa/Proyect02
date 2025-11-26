package Negocio;

import Datos.ClsConexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ClsVerificadorSesion {
    
    public boolean verificarSesionActiva(int idUsuario, String tokenSesion) {
        String sql = "SELECT u.logeado, d.activo " +
                     "FROM usuarios u " +
                     "INNER JOIN dispositivos_usuario d ON u.id_usuario = d.id_usuario " +
                     "WHERE u.id_usuario = ? AND d.token_sesion = ?";
        
        try (Connection conexion = ClsConexion.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            
            ps.setInt(1, idUsuario);
            ps.setString(2, tokenSesion);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean usuarioLogeado = rs.getBoolean("logeado");
                    boolean dispositivoActivo = rs.getBoolean("activo");
                    
                    // El formulario se mantiene abierto solo si AMBOS son true
                    return usuarioLogeado && dispositivoActivo;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al verificar sesión: " + e.getMessage());
        }
        return false;
    }
    
    public void forzarCierreSesion(int idUsuario, String tokenSesion) {
        // Usamos tu ClsServicioLogin existente para mantener consistencia
        ClsServicioLogin servicioLogin = new ClsServicioLogin();
        servicioLogin.cerrarSesion(idUsuario, tokenSesion);
    }
}