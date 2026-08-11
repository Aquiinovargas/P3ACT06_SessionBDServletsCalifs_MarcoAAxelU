package modelos;

public class Materia 
{

    private int idMateria;
    private String nombre;
    private String clave;
    private int grado;                 // 9 o 10
    private Integer idUsuarioMaestro;  // FK usuario (rol='maestro'), puede ser null
    private String nombreMaestro;      // solo para mostrar (join), puede ser null si no tiene maestro asignado

    public Materia() 
    {
    }

    public Materia(int idMateria, String nombre, String clave, int grado, Integer idUsuarioMaestro) {
        this.idMateria = idMateria;
        this.nombre = nombre;
        this.clave = clave;
        this.grado = grado;
        this.idUsuarioMaestro = idUsuarioMaestro;
    }

    public int getIdMateria() 
    {
        return idMateria;
    }

    public void setIdMateria(int idMateria) 
    {
        this.idMateria = idMateria;
    }

    public String getNombre()
    {
        return nombre;
    }

    public void setNombre(String nombre) 
    {
        this.nombre = nombre;
    }

    public String getClave() 
    {
        return clave;
    }

    public void setClave(String clave) 
    {
        this.clave = clave;
    }

    public int getGrado() 
    {
        return grado;
    }

    public void setGrado(int grado) 
    {
        this.grado = grado;
    }

    public Integer getIdUsuarioMaestro() 
    {
        return idUsuarioMaestro;
    }

    public void setIdUsuarioMaestro(Integer idUsuarioMaestro) 
    {
        this.idUsuarioMaestro = idUsuarioMaestro;
    }

    public String getNombreMaestro() 
    {
        return nombreMaestro;
    }

    public void setNombreMaestro(String nombreMaestro) 
    {
        this.nombreMaestro = nombreMaestro;
    }

    /**
     * Mantenido por compatibilidad con vistas viejas que mostraban
     * "profesor" como texto (ahora es el nombre del maestro ligado).
     */
    public String getProfesor() 
    {
        return (nombreMaestro != null) ? nombreMaestro : "Sin asignar";
    }

    public String getGradoTexto() 
    {
        return grado + "vo";
    }

}
