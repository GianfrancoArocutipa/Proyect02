package Datos;

import Entidad.ClsUsuario1;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClsUsuarioDAO1 {
    private static final Logger logger = Logger.getLogger(ClsUsuarioDAO1.class.getName());

    public List<ClsUsuario1> buscarUsuarios(String criterio) {
        List<ClsUsuario1> usuarios = new ArrayList<>();
        String sql = "SELECT u.id_usuario, u.usuario, r.nombre_rol, u.correo, u.id_rol " +
                    "FROM usuarios u " +
                    "INNER JOIN roles r ON u.id_rol = r.id_rol " +
                    "WHERE u.usuario LIKE ? " +
                    "ORDER BY u.usuario";

        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                logger.severe("No hay conexión a la base de datos");
                return usuarios;
            }

            String likeCriterio = "%" + criterio + "%";
            stmt.setString(1, likeCriterio);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ClsUsuario1 usuario = new ClsUsuario1();
                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setUsuario(rs.getString("usuario"));
                    usuario.setNombreRol(rs.getString("nombre_rol"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setIdRol(rs.getInt("id_rol"));
                    usuarios.add(usuario);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al buscar usuarios", e);
        }
        return usuarios;
    }

    public boolean actualizarContraseña(int idUsuario, String nuevaContraseña) {
        Connection conn = null;
        try {
            conn = ClsConexion.getConnection();
            if (conn == null) {
                logger.severe("No hay conexión a la base de datos");
                return false;
            }

            conn.setAutoCommit(false);

            // 1. Actualizar contraseña
            String sqlUpdatePassword = "UPDATE usuarios SET clave = ?, ultimo_cambio_clave = CURRENT_TIMESTAMP WHERE id_usuario = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUpdatePassword)) {
                stmt.setString(1, nuevaContraseña);
                stmt.setInt(2, idUsuario);
                stmt.executeUpdate();
            }

            // 2. Marcar usuario como no logeado
            String sqlUpdateLogged = "UPDATE usuarios SET logeado = 0 WHERE id_usuario = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUpdateLogged)) {
                stmt.setInt(1, idUsuario);
                stmt.executeUpdate();
            }

            // 3. Desactivar todos los dispositivos del usuario
            String sqlUpdateDevices = "UPDATE dispositivos_usuario SET activo = 0 WHERE id_usuario = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUpdateDevices)) {
                stmt.setInt(1, idUsuario);
                stmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error al hacer rollback", ex);
                }
            }
            logger.log(Level.SEVERE, "Error al actualizar contraseña", e);
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error al cerrar conexión", e);
                }
            }
        }
    }

    public boolean actualizarUsuario(ClsUsuario1 usuario) {
        String sql = "UPDATE usuarios SET usuario = ?, correo = ?, id_rol = ? WHERE id_usuario = ?";

        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                logger.severe("No hay conexión a la base de datos");
                return false;
            }

            stmt.setString(1, usuario.getUsuario());
            stmt.setString(2, usuario.getCorreo());
            stmt.setInt(3, usuario.getIdRol());
            stmt.setInt(4, usuario.getIdUsuario());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al actualizar usuario", e);
            return false;
        }
    }

    public List<String> obtenerRoles() {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT nombre_rol FROM roles ORDER BY nombre_rol";

        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (conn == null) {
                logger.severe("No hay conexión a la base de datos");
                return roles;
            }

            while (rs.next()) {
                roles.add(rs.getString("nombre_rol"));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener roles", e);
        }
        return roles;
    }

    public int obtenerIdRolPorNombre(String nombreRol) {
        String sql = "SELECT id_rol FROM roles WHERE nombre_rol = ?";

        try (Connection conn = ClsConexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                logger.severe("No hay conexión a la base de datos");
                return -1;
            }

            stmt.setString(1, nombreRol);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_rol");
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error al obtener ID del rol", e);
        }
        return -1;
    }
}