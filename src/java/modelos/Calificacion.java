package modelos;

public class Calificacion {
    private int idCalificacion;
    private int NL;
    private int idGrupoMateria;
    private double p1;
    private double p2;
    private double p3;

    // Solo lectura, llenados por JOIN
    private String nombreAlumno;
    private String nombreMateria;
    private String etiquetaPeriodo;

    public int getIdCalificacion() { return idCalificacion; }
    public void setIdCalificacion(int idCalificacion) { this.idCalificacion = idCalificacion; }
    public int getNL() { return NL; }
    public void setNL(int NL) { this.NL = NL; }
    public int getIdGrupoMateria() { return idGrupoMateria; }
    public void setIdGrupoMateria(int idGrupoMateria) { this.idGrupoMateria = idGrupoMateria; }
    public double getP1() { return p1; }
    public void setP1(double p1) { this.p1 = p1; }
    public double getP2() { return p2; }
    public void setP2(double p2) { this.p2 = p2; }
    public double getP3() { return p3; }
    public void setP3(double p3) { this.p3 = p3; }
    public String getNombreAlumno() { return nombreAlumno; }
    public void setNombreAlumno(String nombreAlumno) { this.nombreAlumno = nombreAlumno; }
    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }
    public String getEtiquetaPeriodo() { return etiquetaPeriodo; }
    public void setEtiquetaPeriodo(String etiquetaPeriodo) { this.etiquetaPeriodo = etiquetaPeriodo; }

    public double getPromedio() { return (p1 + p2 + p3) / 3.0; }
}
