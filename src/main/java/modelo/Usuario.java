package modelo;

import java.io.Serializable;

/** Bean de sesión: contiene solo datos de identidad y autorización, nunca la contraseña. */
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idUsuario;
    private String nombreUsuario;
    private RolUsuario rol;
    private String duiCliente;

    public Usuario() { }

    public Usuario(int idUsuario, String nombreUsuario, RolUsuario rol, String duiCliente) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.rol = rol;
        this.duiCliente = duiCliente;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public RolUsuario getRol() { return rol; }
    public String getRolNombre() { return rol == null ? "" : rol.name(); }
    public void setRol(RolUsuario rol) { this.rol = rol; }
    public String getDuiCliente() { return duiCliente; }
    public void setDuiCliente(String duiCliente) { this.duiCliente = duiCliente; }
}
