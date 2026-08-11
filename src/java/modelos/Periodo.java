package modelos;

import java.sql.Date;

/**
 * Representa un cuatrimestre: un grado (9 o 10) + un grupo (A, B, ...)
 * + un año, con sus fechas de inicio/fin. Ejemplo: "9no A - Mayo a
 * Julio 2026".
 */
public class Periodo 
{

    private int idPeriodo;
    private int grado;
    private String grupo;
    private int anio;
    private String nombre;
    private Date fechaInicio;
    private Date fechaFin;
    private boolean activo;

    public Periodo() 
    {
    }

    public int getIdPeriodo() 
    {
        return idPeriodo;
    }

    public void setIdPeriodo(int idPeriodo) 
    {
        this.idPeriodo = idPeriodo;
    }

    public int getGrado() 
    {
        return grado;
    }

    public void setGrado(int grado) 
    {
        this.grado = grado;
    }

    public String getGrupo() 
    {
        return grupo;
    }

    public void setGrupo(String grupo) 
    {
        this.grupo = grupo;
    }

    public int getAnio() 
    {
        return anio;
    }

    public void setAnio(int anio) 
    {
        this.anio = anio;
    }

    public String getNombre() 
    {
        return nombre;
    }

    public void setNombre(String nombre) 
    {
        this.nombre = nombre;
    }

    public Date getFechaInicio() 
    {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) 
    {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() 
    {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) 
    {
        this.fechaFin = fechaFin;
    }

    public boolean isActivo() 
    {
        return activo;
    }

    public void setActivo(boolean activo) 
    {
        this.activo = activo;
    }

    /**
     * Texto corto para mostrar en selects, ej. "9no A".
     */
    public String getGradoGrupoTexto() 
    {
        return grado + "vo " + grupo;
    }

}
