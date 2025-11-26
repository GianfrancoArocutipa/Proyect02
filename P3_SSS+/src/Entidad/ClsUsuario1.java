package Entidad;

public class ClsUsuario1 {
    private int idUsuario;
    private String usuario;
    private String clave;
    private int idRol;
    private String nombreRol;
    private String correo;

    // Constructores
    public ClsUsuario1() {}

    public ClsUsuario1(int idUsuario, String usuario, String nombreRol, String correo) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.nombreRol = nombreRol;
        this.correo = correo;
    }

    // Getters y Setters
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }

    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
}