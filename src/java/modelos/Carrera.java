package modelos;

public class Carrera {
    private int idCarrera;
    private String nombre;
    private String clave;
    private int cuatrimestresTotal;

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public int getCuatrimestresTotal() { return cuatrimestresTotal; }
    public void setCuatrimestresTotal(int cuatrimestresTotal) { this.cuatrimestresTotal = cuatrimestresTotal; }
}
