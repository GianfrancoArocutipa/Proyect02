package Datos;

import Entidad.ClsUsuario;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class ClsLoginDAO {

    public boolean registrar(String usuario, String clave, int idRol, String correo) throws Exception {
        boolean registrado = false;
        String sql = "INSERT INTO usuarios (usuario, clave, id_rol, correo, fecha_registro) VALUES (?, ?, ?, ?, NOW())";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, usuario);
            ps.setString(2, clave);
            ps.setInt(3, idRol);
            ps.setString(4, correo);

            int filas = ps.executeUpdate();
            registrado = filas > 0;
            
            // Obtener el ID generado
            if (registrado) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long nuevoId = generatedKeys.getLong(1);
                        System.out.println("Nuevo usuario registrado con ID: " + nuevoId);
                    }
                }
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry") || e.getErrorCode() == 1062) {
                throw new Exception("El usuario '" + usuario + "' ya existe en el sistema");
            }
            throw new Exception("Error al registrar usuario: " + e.getMessage());
        }
        return registrado;
    }

    public ClsUsuario login(String usuario, String clave) throws Exception {
        ClsUsuario user = null;
        String sql = "SELECT u.id_usuario, u.usuario, u.clave, r.nombre_rol, u.correo, " +
                     "u.token_version " +  // ← Quitado two_factor_enabled
                     "FROM usuarios u " +
                     "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                     "WHERE u.usuario = ? AND u.clave = ?";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, clave);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user = new ClsUsuario(
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("clave"),
                        rs.getString("nombre_rol"),
                        rs.getString("correo"),
                        rs.getInt("token_version")
                    );
                }
            }

        } catch (SQLException e) {
            throw new Exception("Error al realizar login: " + e.getMessage());
        }
        return user;
    }

    // Método para obtener el máximo ID actual
    public int obtenerUltimoId() throws Exception {
        String sql = "SELECT MAX(id_usuario) as max_id FROM usuarios";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("max_id");
            }
            return 0; // Si no hay registros
        } catch (SQLException e) {
            throw new Exception("Error al obtener último ID: " + e.getMessage());
        }
    }

    // Método para obtener el próximo ID disponible
    public int obtenerProximoId() throws Exception {
        String sql = "SELECT AUTO_INCREMENT " +
                    "FROM information_schema.TABLES " +
                    "WHERE TABLE_SCHEMA = DATABASE() " +
                    "AND TABLE_NAME = 'usuarios'";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("AUTO_INCREMENT");
            }
            return obtenerUltimoId() + 1; // Fallback
        } catch (SQLException e) {
            throw new Exception("Error al obtener próximo ID: " + e.getMessage());
        }
    }

    // Método para verificar y corregir la secuencia de IDs si es necesario
    public void verificarSecuenciaIds() throws Exception {
        int ultimoId = obtenerUltimoId();
        int proximoId = obtenerProximoId();
        
        System.out.println("Último ID usado: " + ultimoId);
        System.out.println("Próximo ID esperado: " + proximoId);
        
        if (proximoId <= ultimoId) {
            System.out.println("Advertencia: Posible inconsistencia en la secuencia de IDs");
        }
    }

    public List<String[]> obtenerUsuarios() throws Exception {
        List<String[]> usuarios = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.usuario, r.nombre_rol, u.correo, u.fecha_registro " +
                     "FROM usuarios u INNER JOIN roles r ON u.id_rol = r.id_rol " +
                     "ORDER BY u.id_usuario ASC";

        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String[] usuario = {
                    String.valueOf(rs.getInt("id_usuario")),
                    rs.getString("usuario"),
                    rs.getString("nombre_rol"),
                    rs.getString("correo") != null ? rs.getString("correo") : "No especificado",
                    rs.getTimestamp("fecha_registro").toString()
                };
                usuarios.add(usuario);
            }
        } catch (SQLException e) {
            throw new Exception("Error al obtener usuarios: " + e.getMessage());
        }
        return usuarios;
    }
    
    public void diagnosticarProblemaIds() throws SQLException {
        String sql = "SHOW TABLE STATUS LIKE 'usuarios'";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Auto_increment: " + rs.getLong("Auto_increment"));
                System.out.println("Create_time: " + rs.getTimestamp("Create_time"));
                System.out.println("Update_time: " + rs.getTimestamp("Update_time"));
            }
        }
        
        // Ver IDs existentes
        String sqlIds = "SELECT id_usuario FROM usuarios ORDER BY id_usuario";
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlIds);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("IDs existentes:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_usuario"));
            }
        }
    }

    public List<String[]> buscarUsuarios(String criterio) throws Exception {
        List<String[]> usuarios = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.usuario, r.nombre_rol, u.correo, u.fecha_registro " +
                     "FROM usuarios u INNER JOIN roles r ON u.id_rol = r.id_rol " +
                     "WHERE u.usuario LIKE ? OR u.id_usuario LIKE ? OR u.correo LIKE ? " +
                     "ORDER BY u.id_usuario ASC";

        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String parametroBusqueda = "%" + criterio + "%";
            ps.setString(1, parametroBusqueda);
            ps.setString(2, parametroBusqueda);
            ps.setString(3, parametroBusqueda);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String[] usuario = {
                        String.valueOf(rs.getInt("id_usuario")),
                        rs.getString("usuario"),
                        rs.getString("nombre_rol"),
                        rs.getString("correo") != null ? rs.getString("correo") : "No especificado",
                        rs.getTimestamp("fecha_registro").toString()
                    };
                    usuarios.add(usuario);
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error al buscar usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    // Método adicional para actualizar usuario
    public boolean actualizarUsuario(int idUsuario, String usuario, String clave, int idRol, String correo) throws Exception {
        String sql = "UPDATE usuarios SET usuario = ?, clave = ?, id_rol = ?, correo = ? WHERE id_usuario = ?";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, clave);
            ps.setInt(3, idRol);
            ps.setString(4, correo);
            ps.setInt(5, idUsuario);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new Exception("Error al actualizar usuario: " + e.getMessage());
        }
    }

    // Método para eliminar usuario
    public boolean eliminarUsuario(int idUsuario) throws Exception {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new Exception("Error al eliminar usuario: " + e.getMessage());
        }
    }

    // Método para obtener usuario por ID
    public ClsUsuario obtenerUsuarioPorId(int idUsuario) throws Exception {
        String sql = "SELECT u.id_usuario, u.usuario, u.clave, r.nombre_rol, u.correo, " +
                     "u.token_version " +  // ← Quitado two_factor_enabled
                     "FROM usuarios u " +
                     "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                     "WHERE u.id_usuario = ?";
        
        try (Connection cn = ClsConexion.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ClsUsuario(
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("clave"),
                        rs.getString("nombre_rol"),
                        rs.getString("correo"),
                        rs.getInt("token_version")
                    );
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error al obtener usuario: " + e.getMessage());
        }
        return null;
    }
}