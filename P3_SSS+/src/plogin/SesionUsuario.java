package plogin;

public class SesionUsuario {
    private static String usuario;
    private static String rol;
    private static int idUsuario;
    private static String tokenSesion;
    private static int tokenVersion;
    
    public static void iniciarSesion(String usuario, String rol, int idUsuario, 
                                   String tokenSesion, int tokenVersion) {
        SesionUsuario.usuario = usuario;
        SesionUsuario.rol = rol;
        SesionUsuario.idUsuario = idUsuario;
        SesionUsuario.tokenSesion = tokenSesion;
        SesionUsuario.tokenVersion = tokenVersion;
    }
    
    public static void cerrarSesion() {
        usuario = null;
        rol = null;
        idUsuario = 0;
        tokenSesion = null;
        tokenVersion = 0;
    }
    
    public static boolean sesionActiva() {
        return usuario != null && tokenSesion != null;
    }
    
    // MÉTODO NUEVO: Verificar si es administrador
    public static boolean esAdministrador() {
        return "Administrador".equals(rol);
    }
    
    // MÉTODO NUEVO: Verificar si es asistente
    public static boolean esAsistente() {
        return "Asistente".equals(rol);
    }
    
    // MÉTODO NUEVO: Verificar si es participante
    public static boolean esParticipante() {
        return "Participante".equals(rol);
    }
    
    // Getters
    public static String getUsuario() { return usuario; }
    public static String getRol() { return rol; }
    public static int getIdUsuario() { return idUsuario; }
    public static String getTokenSesion() { return tokenSesion; }
    public static int getTokenVersion() { return tokenVersion; }
    
    // MÉTODO NUEVO: Alias para compatibilidad - devuelve el token de sesión como token de dispositivo
    public static String getTokenDispositivo() {
        return tokenSesion;
    }
}