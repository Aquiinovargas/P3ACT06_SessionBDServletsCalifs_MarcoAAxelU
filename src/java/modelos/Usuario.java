package modelos;

public class Usuario implements java.io.Serializable {
    private int idUsuario;
    private String nombre;
    private String apPaterno;
    private String apMaterno;
    private String correo;
    private String password;
    private String estado;
    private boolean verificado;
    private String codigoVerificacion;
    private int idRol;
    private String nombreRol; // 'admin' | 'maestro' | 'estudiante', llenado por el DAO
    private Integer NL; // solo si es alumno

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApPaterno() { return apPaterno; }
    public void setApPaterno(String apPaterno) { this.apPaterno = apPaterno; }
    public String getApMaterno() { return apMaterno; }
    public void setApMaterno(String apMaterno) { this.apMaterno = apMaterno; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean isVerificado() { return verificado; }
    public void setVerificado(boolean verificado) { this.verificado = verificado; }
    public String getCodigoVerificacion() { return codigoVerificacion; }
    public void setCodigoVerificacion(String codigoVerificacion) { this.codigoVerificacion = codigoVerificacion; }
    public int getIdRol() { return idRol; }
    public void setIdRol(int idRol) { this.idRol = idRol; }
    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }
    public Integer getNL() { return NL; }
    public void setNL(Integer NL) { this.NL = NL; }

    public String getNombreCompleto() {
        return nombre + " " + apPaterno + (apMaterno != null ? " " + apMaterno : "");
    }
    public boolean isAdmin() { return "admin".equals(nombreRol); }
    public boolean isMaestro() { return "maestro".equals(nombreRol); }
    public boolean isEstudiante() { return "estudiante".equals(nombreRol); }
}
