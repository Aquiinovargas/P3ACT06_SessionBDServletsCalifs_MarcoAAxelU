package modelos;

import java.sql.Date;

public class CicloEscolar {
    private int idCicloEscolar;
    private String nombre;
    private Date fechaInicio;
    private Date fechaFin;
    private boolean activo;

    public int getIdCicloEscolar() { return idCicloEscolar; }
    public void setIdCicloEscolar(int idCicloEscolar) { this.idCicloEscolar = idCicloEscolar; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Date getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(Date fechaInicio) { this.fechaInicio = fechaInicio; }
    public Date getFechaFin() { return fechaFin; }
    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
