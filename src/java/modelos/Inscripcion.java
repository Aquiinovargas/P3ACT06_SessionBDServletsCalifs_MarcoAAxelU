package modelos;

import java.sql.Date;

public class Inscripcion {
    private int idInscripcion;
    private int NL;
    private int idPeriodo;
    private Date fechaInscripcion;

    // Solo lectura, llenados por JOIN
    private String nombreAlumno;
    private String etiquetaPeriodo;

    public int getIdInscripcion() { return idInscripcion; }
    public void setIdInscripcion(int idInscripcion) { this.idInscripcion = idInscripcion; }
    public int getNL() { return NL; }
    public void setNL(int NL) { this.NL = NL; }
    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }
    public Date getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(Date fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }
    public String getNombreAlumno() { return nombreAlumno; }
    public void setNombreAlumno(String nombreAlumno) { this.nombreAlumno = nombreAlumno; }
    public String getEtiquetaPeriodo() { return etiquetaPeriodo; }
    public void setEtiquetaPeriodo(String etiquetaPeriodo) { this.etiquetaPeriodo = etiquetaPeriodo; }
}
