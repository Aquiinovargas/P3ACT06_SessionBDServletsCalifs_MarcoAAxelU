package modelos;

public class Calificacion 
{

    private int idCalificacion;
    private int NL;
    private String nombreAlumno;   // solo para mostrar (join)
    private int idMateria;
    private String nombreMateria;  // solo para mostrar (join)
    private String nombreProfesor; // solo para mostrar (join)
    private int idPeriodo;
    private String nombrePeriodo;  // solo para mostrar (join)
    private double p1;
    private double p2;
    private double p3;

    public Calificacion() 
    {
    }

    public int getIdCalificacion() 
    {
        return idCalificacion;
    }

    public void setIdCalificacion(int idCalificacion) 
    {
        this.idCalificacion = idCalificacion;
    }

    public int getNL() 
    {
        return NL;
    }

    public void setNL(int NL) 
    {
        this.NL = NL;
    }

    public String getNombreAlumno() 
    {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) 
    {
        this.nombreAlumno = nombreAlumno;
    }

    public int getIdMateria() 
    {
        return idMateria;
    }

    public void setIdMateria(int idMateria)
    {
        this.idMateria = idMateria;
    }

    public String getNombreMateria()
    {
        return nombreMateria;
    }

    public void setNombreMateria(String nombreMateria) 
    {
        this.nombreMateria = nombreMateria;
    }

    public String getNombreProfesor() 
    {
        return nombreProfesor;
    }

    public void setNombreProfesor(String nombreProfesor) 
    {
        this.nombreProfesor = nombreProfesor;
    }

    public int getIdPeriodo() 
    {
        return idPeriodo;
    }

    public void setIdPeriodo(int idPeriodo) 
    {
        this.idPeriodo = idPeriodo;
    }

    public String getNombrePeriodo() 
    {
        return nombrePeriodo;
    }

    public void setNombrePeriodo(String nombrePeriodo) 
    {
        this.nombrePeriodo = nombrePeriodo;
    }

    public double getP1() 
    {
        return p1;
    }

    public void setP1(double p1) 
    {
        this.p1 = p1;
    }

    public double getP2() 
    {
        return p2;
    }

    public void setP2(double p2)
    {
        this.p2 = p2;
    }

    public double getP3() 
    {
        return p3;
    }

    public void setP3(double p3) 
    {
        this.p3 = p3;
    }

    public double getPromedio() 
    {
        return (p1 + p2 + p3) / 3.0;
    }

}
