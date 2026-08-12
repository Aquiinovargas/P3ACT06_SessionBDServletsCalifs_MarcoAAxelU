package modelos;

import java.sql.Date;

public class Periodo {
    private int idPeriodo;
    private int idCicloEscolar;
    private int idCarrera;
    private int idCuatrimestre;
    private int idGrupo;
    private Date fechaInicio;
    private Date fechaFin;
    private boolean activo;

    // Campos de solo lectura, llenados por el JOIN del DAO para mostrar en las listas.
    private String nombreCicloEscolar;
    private String nombreCarrera;
    private int numeroCuatrimestre;
    private String letraGrupo;

    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }
    public int getIdCicloEscolar() { return idCicloEscolar; }
    public void setIdCicloEscolar(int idCicloEscolar) { this.idCicloEscolar = idCicloEscolar; }
    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }
    public int getIdCuatrimestre() { return idCuatrimestre; }
    public void setIdCuatrimestre(int idCuatrimestre) { this.idCuatrimestre = idCuatrimestre; }
    public int getIdGrupo() { return idGrupo; }
    public void setIdGrupo(int idGrupo) { this.idGrupo = idGrupo; }
    public Date getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(Date fechaInicio) { this.fechaInicio = fechaInicio; }
    public Date getFechaFin() { return fechaFin; }
    public void setFechaFin(Date fechaFin) { this.fechaFin = fechaFin; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public String getNombreCicloEscolar() { return nombreCicloEscolar; }
    public void setNombreCicloEscolar(String nombreCicloEscolar) { this.nombreCicloEscolar = nombreCicloEscolar; }
    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }
    public int getNumeroCuatrimestre() { return numeroCuatrimestre; }
    public void setNumeroCuatrimestre(int numeroCuatrimestre) { this.numeroCuatrimestre = numeroCuatrimestre; }
    public String getLetraGrupo() { return letraGrupo; }
    public void setLetraGrupo(String letraGrupo) { this.letraGrupo = letraGrupo; }

    /** Ej: "9no A - ISW (2025-2026)", para mostrar en selects y tablas. */
    public String getEtiqueta() {
        return numeroCuatrimestre + "° " + letraGrupo + " - " + nombreCarrera + " (" + nombreCicloEscolar + ")";
    }
}
