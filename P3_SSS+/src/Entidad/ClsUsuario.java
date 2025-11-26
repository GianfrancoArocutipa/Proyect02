package Entidad;

public class ClsUsuario {
    private int idUsuario;
    private String usuario;
    private String clave;
    private String rol;
    private String correo;
    private int tokenVersion;
    
    // Constructor completo
    public ClsUsuario(int idUsuario, String usuario, String clave, String rol, 
                     String correo, int tokenVersion) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.clave = clave;
        this.rol = rol;
        this.correo = correo;
        this.tokenVersion = tokenVersion;
    }
    
    // Constructor simplificado
    public ClsUsuario(int idUsuario, String usuario, String rol) {
        this(idUsuario, usuario, "", rol, "", 1);
    }
    
    // Getters
    public int getIdUsuario() { return idUsuario; }
    public String getUsuario() { return usuario; }
    public String getClave() { return clave; }
    public String getRol() { return rol; }
    public String getCorreo() { return correo; }
    public int getTokenVersion() { return tokenVersion; }
    
    @Override
    public String toString() {
        return "Usuario{id=" + idUsuario + ", usuario=" + usuario + ", rol=" + rol + '}';
    }
}