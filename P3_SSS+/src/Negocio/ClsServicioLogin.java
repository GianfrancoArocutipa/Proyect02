package Negocio;

import Entidad.ClsUsuario;
import Datos.ClsConexion;
import java.sql.*;
import java.util.UUID;
import javax.swing.JOptionPane;

public class ClsServicioLogin {
    
    public String generarCaptcha() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder captcha = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            captcha.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return captcha.toString();
    }
    
    public boolean validarCaptcha(String captchaIngresado) {
        return captchaIngresado != null && captchaIngresado.length() == 6;
    }
    
    public ClsUsuario login(String usuario, String contrasena) {
        String sql = "SELECT u.id_usuario, u.usuario, u.clave, u.id_rol, r.nombre_rol, " +
                    "u.correo, u.token_version, u.logeado " +  // ← Quitado two_factor_enabled
                    "FROM usuarios u " +
                    "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                    "WHERE u.usuario = ? AND u.clave = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (conn == null) {
                JOptionPane.showMessageDialog(null, "Error: No hay conexión a la base de datos");
                return null;
            }
            
            pstmt.setString(1, usuario);
            pstmt.setString(2, contrasena);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                // Verificar si el usuario ya está logeado desde otro dispositivo
                if (rs.getBoolean("logeado")) {
                    JOptionPane.showMessageDialog(null, 
                        "⚠️ Este usuario ya tiene una sesión activa en otro dispositivo.\n" +
                        "Por seguridad, solo se permite una sesión simultánea por usuario.",
                        "Sesión Activa", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                
                // Actualizar estado de logeado
                actualizarEstadoLogeado(rs.getInt("id_usuario"), true);
                
                return new ClsUsuario(
                    rs.getInt("id_usuario"),
                    rs.getString("usuario"),
                    rs.getString("clave"),
                    rs.getString("nombre_rol"),
                    rs.getString("correo"),
                    rs.getInt("token_version")
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error en login: " + e.getMessage());
        }
        return null;
    }
    
    // Actualizar estado de logeado
    private void actualizarEstadoLogeado(int idUsuario, boolean logeado) {
        String sql = "UPDATE usuarios SET logeado = ? WHERE id_usuario = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBoolean(1, logeado);
            pstmt.setInt(2, idUsuario);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Verificar si el usuario ya tiene un dispositivo registrado
    public boolean tieneDispositivoRegistrado(int idUsuario) {
        String sql = "SELECT COUNT(*) FROM dispositivos_usuario WHERE id_usuario = ? AND activo = 1";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idUsuario);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Obtener el próximo ID para dispositivos (manualmente)
    private int obtenerProximoIdDispositivo() {
        String sql = "SELECT COALESCE(MAX(id_dispositivo), 0) + 1 FROM dispositivos_usuario";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1;
    }
    
    // Registrar el primer dispositivo automáticamente
    public boolean registrarPrimerDispositivo(int idUsuario, String dispositivoInfo, String tokenSesion) {
        int proximoId = obtenerProximoIdDispositivo();
        
        String sql = "INSERT INTO dispositivos_usuario (id_dispositivo, id_usuario, nombre_dispositivo, " +
                    "id_tipo_dispositivo, sistema_operativo, navegador, ip_adress, " +
                    "token_sesion, fecha_creacion, fecha_ultimo_acceso, activo) " +
                    "VALUES (?, ?, ?, 1, ?, ?, ?, ?, NOW(), NOW(), 1)";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, proximoId);
            pstmt.setInt(2, idUsuario);
            pstmt.setString(3, dispositivoInfo);
            pstmt.setString(4, System.getProperty("os.name"));
            pstmt.setString(5, "Java App");
            pstmt.setString(6, "127.0.0.1");
            pstmt.setString(7, tokenSesion);
            
            int resultado = pstmt.executeUpdate();
            return resultado > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error registrando dispositivo: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // Verificar dispositivo único (para logins posteriores)
    public boolean verificarDispositivo(int idUsuario, String tokenSesion) {
        String sql = "SELECT COUNT(*) FROM dispositivos_usuario " +
                    "WHERE id_usuario = ? AND token_sesion = ? AND activo = 1";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idUsuario);
            pstmt.setString(2, tokenSesion);
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Cerrar sesión - ACTUALIZADO: Desactiva dispositivo también
    public void cerrarSesion(int idUsuario, String tokenSesion) {
        String sqlUsuario = "UPDATE usuarios SET logeado = 0 WHERE id_usuario = ?";
        String sqlDispositivo = "UPDATE dispositivos_usuario SET activo = 0 WHERE id_usuario = ? AND token_sesion = ?";
        
        try (Connection conn = ClsConexion.getConnection()) {
            if (conn == null) return;
            
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmt1 = conn.prepareStatement(sqlUsuario);
                 PreparedStatement pstmt2 = conn.prepareStatement(sqlDispositivo)) {
                
                // 1. Actualizar estado de usuario
                pstmt1.setInt(1, idUsuario);
                pstmt1.executeUpdate();
                
                // 2. Desactivar dispositivo actual
                pstmt2.setInt(1, idUsuario);
                pstmt2.setString(2, tokenSesion);
                pstmt2.executeUpdate();
                
                conn.commit();
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar sesión en BD: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Método sobrecargado para compatibilidad
    public void cerrarSesion(int idUsuario) {
        cerrarSesion(idUsuario, "");
    }
    
    // Verificar si el dispositivo existe pero está inactivo
    public boolean esDispositivoInactivo(int idUsuario, String tokenSesion) {
        String sql = "SELECT COUNT(*) FROM dispositivos_usuario " +
                    "WHERE id_usuario = ? AND token_sesion = ? AND activo = 0";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idUsuario);
            pstmt.setString(2, tokenSesion);
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Reactivar dispositivo inactivo
    public boolean reactivarDispositivo(int idUsuario, String tokenSesion) {
        String sql = "UPDATE dispositivos_usuario SET activo = 1, fecha_ultimo_acceso = NOW() " +
                    "WHERE id_usuario = ? AND token_sesion = ?";
        
        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idUsuario);
            pstmt.setString(2, tokenSesion);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Invalidar todos los dispositivos al cambiar contraseña
    public boolean invalidarDispositivos(int idUsuario) {
        String sqlUpdateDispositivos = "UPDATE dispositivos_usuario SET activo = 0 WHERE id_usuario = ?";
        String sqlUpdateTokenVersion = "UPDATE usuarios SET token_version = token_version + 1 WHERE id_usuario = ?";
        
        try (Connection conn = ClsConexion.getConnection()) {
            if (conn == null) return false;
            
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmt1 = conn.prepareStatement(sqlUpdateDispositivos);
                 PreparedStatement pstmt2 = conn.prepareStatement(sqlUpdateTokenVersion)) {
                
                pstmt1.setInt(1, idUsuario);
                pstmt2.setInt(1, idUsuario);
                
                pstmt1.executeUpdate();
                pstmt2.executeUpdate();
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error invalidando dispositivos: " + e.getMessage());
        }
        return false;
    }

    // ===================================================================
    // MÉTODOS NUEVOS PARA EL FORMULARIO DE REGISTRO
    // NO SE MODIFICAN LOS MÉTODOS EXISTENTES
    // ===================================================================

    // Método para registrar un nuevo usuario CON CORREO
    public boolean registrar(String usuario, String clave, int idRol, String correo) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = ClsConexion.getConnection();
            
            // Verificar si el usuario ya existe
            String verificarSql = "SELECT id_usuario FROM usuarios WHERE usuario = ?";
            pstmt = conn.prepareStatement(verificarSql);
            pstmt.setString(1, usuario);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("El usuario ya existe: " + usuario);
                return false;
            }
            rs.close();
            pstmt.close();
            
            // Obtener el próximo ID disponible
            int proximoId = obtenerProximoIdUsuario(conn);
            
            // Insertar nuevo usuario con correo
            String insertSql = "INSERT INTO usuarios (id_usuario, usuario, clave, id_rol, correo, fecha_registro, token_version) VALUES (?, ?, ?, ?, ?, NOW(), 1)";
            pstmt = conn.prepareStatement(insertSql);
            pstmt.setInt(1, proximoId);
            pstmt.setString(2, usuario);
            pstmt.setString(3, clave);
            pstmt.setInt(4, idRol);
            
            // Manejar correo (puede ser null o vacío)
            if (correo != null && !correo.trim().isEmpty()) {
                pstmt.setString(5, correo.trim());
            } else {
                pstmt.setNull(5, java.sql.Types.VARCHAR);
            }
            
            int filasAfectadas = pstmt.executeUpdate();
            
            return filasAfectadas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al registrar usuario: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursosRegistro(conn, pstmt, null);
        }
    }

    // Método sobrecargado para compatibilidad (sin correo)
    public boolean registrar(String usuario, String clave, int idRol) {
        return registrar(usuario, clave, idRol, null);
    }

    // Método para obtener todos los usuarios
    public java.util.List<String[]> obtenerUsuarios() {
        java.util.List<String[]> usuarios = new java.util.ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.getConnection();
            String sql = "SELECT u.id_usuario, u.usuario, r.nombre_rol, u.fecha_registro " +
                        "FROM usuarios u " +
                        "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                        "ORDER BY u.id_usuario";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String[] usuario = new String[4];
                usuario[0] = String.valueOf(rs.getInt("id_usuario"));
                usuario[1] = rs.getString("usuario");
                usuario[2] = rs.getString("nombre_rol");
                usuario[3] = rs.getTimestamp("fecha_registro").toString();
                usuarios.add(usuario);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios: " + e.getMessage());
        } finally {
            cerrarRecursosRegistro(conn, pstmt, rs);
        }
        
        return usuarios;
    }

    // Método para buscar usuarios por criterio
    public java.util.List<String[]> buscarUsuarios(String criterio) {
        java.util.List<String[]> usuarios = new java.util.ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.getConnection();
            String sql = "SELECT u.id_usuario, u.usuario, r.nombre_rol, u.fecha_registro " +
                        "FROM usuarios u " +
                        "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                        "WHERE u.usuario LIKE ? OR r.nombre_rol LIKE ? OR u.id_usuario = ? " +
                        "ORDER BY u.id_usuario";
            
            pstmt = conn.prepareStatement(sql);
            String likePattern = "%" + criterio + "%";
            pstmt.setString(1, likePattern);
            pstmt.setString(2, likePattern);
            
            // Intentar convertir el criterio a número para búsqueda por ID
            try {
                int idCriterio = Integer.parseInt(criterio);
                pstmt.setInt(3, idCriterio);
            } catch (NumberFormatException e) {
                pstmt.setInt(3, -1); // Valor que no coincidirá con ningún ID
            }
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String[] usuario = new String[4];
                usuario[0] = String.valueOf(rs.getInt("id_usuario"));
                usuario[1] = rs.getString("usuario");
                usuario[2] = rs.getString("nombre_rol");
                usuario[3] = rs.getTimestamp("fecha_registro").toString();
                usuarios.add(usuario);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar usuarios: " + e.getMessage());
        } finally {
            cerrarRecursosRegistro(conn, pstmt, rs);
        }
        
        return usuarios;
    }

    // Método para obtener el próximo ID disponible
    public int obtenerProximoId() {
        Connection conn = null;
        
        try {
            conn = ClsConexion.getConnection();
            return obtenerProximoIdUsuario(conn);
        } catch (SQLException e) {
            System.err.println("Error al obtener próximo ID: " + e.getMessage());
            return -1;
        } finally {
            cerrarRecursosRegistro(conn, null, null);
        }
    }

    // Método para verificar la secuencia de IDs
    public void verificarSecuenciaIds() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = ClsConexion.getConnection();
            
            // Verificar si hay saltos en la secuencia de IDs
            String sql = "SELECT u1.id_usuario + 1 as id_faltante " +
                        "FROM usuarios u1 " +
                        "WHERE NOT EXISTS (SELECT 1 FROM usuarios u2 WHERE u2.id_usuario = u1.id_usuario + 1) " +
                        "AND u1.id_usuario < (SELECT MAX(id_usuario) FROM usuarios) " +
                        "ORDER BY u1.id_usuario";
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            java.util.List<Integer> idsFaltantes = new java.util.ArrayList<>();
            while (rs.next()) {
                idsFaltantes.add(rs.getInt("id_faltante"));
            }
            
            if (!idsFaltantes.isEmpty()) {
                System.out.println("IDs faltantes en la secuencia: " + idsFaltantes);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al verificar secuencia de IDs: " + e.getMessage());
        } finally {
            cerrarRecursosRegistro(conn, pstmt, rs);
        }
    }

    // ===================================================================
    // MÉTODOS PRIVADOS AUXILIARES PARA REGISTRO
    // ===================================================================

    // Método interno para obtener el próximo ID de usuario desde la base de datos
    private int obtenerProximoIdUsuario(Connection conn) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            // Obtener el máximo ID actual
            String maxIdSql = "SELECT COALESCE(MAX(id_usuario), 0) + 1 as proximo_id FROM usuarios";
            pstmt = conn.prepareStatement(maxIdSql);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("proximo_id");
            }
            
            return 1; // Valor por defecto si no hay usuarios
            
        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        }
    }

    // Método auxiliar para cerrar recursos (específico para registro)
    private void cerrarRecursosRegistro(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar recursos: " + e.getMessage());
        }
    }
}