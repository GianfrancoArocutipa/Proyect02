package Negocio;

import Datos.ClsUsuarioDAO1;
import Entidad.ClsUsuario1;
import java.util.List;
import java.util.logging.Logger;

public class ClsServicioUsuario {
    private static final Logger logger = Logger.getLogger(ClsServicioUsuario.class.getName());
    private ClsUsuarioDAO1 usuarioDAO;
    
    public ClsServicioUsuario() {
        this.usuarioDAO = new ClsUsuarioDAO1();
    }
    
    public List<ClsUsuario1> buscarUsuarios(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            return usuarioDAO.buscarUsuarios("");
        }
        return usuarioDAO.buscarUsuarios(criterio.trim());
    }
    
    public boolean cambiarContraseña(int idUsuario, String nuevaContraseña, String confirmacion) {
        if (nuevaContraseña == null || nuevaContraseña.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        
        if (!nuevaContraseña.equals(confirmacion)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        
        return usuarioDAO.actualizarContraseña(idUsuario, nuevaContraseña);
    }
    
    private boolean validarEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }
    
    public List<String> obtenerRoles() {
        return usuarioDAO.obtenerRoles();
    }

    public boolean actualizarUsuario(ClsUsuario1 usuario) {
        // Validaciones
        if (usuario.getUsuario() == null || usuario.getUsuario().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío");
        }
        
        if (usuario.getCorreo() != null && !usuario.getCorreo().trim().isEmpty()) {
            if (!validarEmail(usuario.getCorreo().trim())) {
                throw new IllegalArgumentException("El formato del correo electrónico no es válido");
            }
        }
        
        return usuarioDAO.actualizarUsuario(usuario);
    }
}