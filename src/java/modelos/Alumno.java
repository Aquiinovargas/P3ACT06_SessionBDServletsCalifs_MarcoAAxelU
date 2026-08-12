package modelos;

public class Alumno {
    private int NL;
    private String nombre;
    private String apPaterno;
    private String apMaterno;
    private String email;
    private int idCarrera;
    private String nombreCarrera; // llenado por el DAO via JOIN

    public int getNL() { return NL; }
    public void setNL(int NL) { this.NL = NL; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApPaterno() { return apPaterno; }
    public void setApPaterno(String apPaterno) { this.apPaterno = apPaterno; }
    public String getApMaterno() { return apMaterno; }
    public void setApMaterno(String apMaterno) { this.apMaterno = apMaterno; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }
    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public String getNombreCompleto() {
        return nombre + " " + apPaterno + (apMaterno != null ? " " + apMaterno : "");
    }
}
