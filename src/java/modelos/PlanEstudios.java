package modelos;

public class PlanEstudios {
    private int idPlan;
    private int idCarrera;
    private int idCuatrimestre;
    private int idMateria;

    // Solo lectura, llenados por JOIN
    private String nombreCarrera;
    private int numeroCuatrimestre;
    private String nombreMateria;
    private String claveMateria;

    public int getIdPlan() { return idPlan; }
    public void setIdPlan(int idPlan) { this.idPlan = idPlan; }
    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }
    public int getIdCuatrimestre() { return idCuatrimestre; }
    public void setIdCuatrimestre(int idCuatrimestre) { this.idCuatrimestre = idCuatrimestre; }
    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }
    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }
    public int getNumeroCuatrimestre() { return numeroCuatrimestre; }
    public void setNumeroCuatrimestre(int numeroCuatrimestre) { this.numeroCuatrimestre = numeroCuatrimestre; }
    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }
    public String getClaveMateria() { return claveMateria; }
    public void setClaveMateria(String claveMateria) { this.claveMateria = claveMateria; }
}
