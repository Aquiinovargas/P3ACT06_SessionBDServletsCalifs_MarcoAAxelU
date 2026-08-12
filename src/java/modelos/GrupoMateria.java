package modelos;

public class GrupoMateria {
    private int idGrupoMateria;
    private int idMateria;
    private int idPeriodo;
    private Integer idUsuarioMaestro;

    // Solo lectura, llenados por JOIN
    private String nombreMateria;
    private String claveMateria;
    private String etiquetaPeriodo;
    private String nombreMaestro;

    public int getIdGrupoMateria() { return idGrupoMateria; }
    public void setIdGrupoMateria(int idGrupoMateria) { this.idGrupoMateria = idGrupoMateria; }
    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }
    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }
    public Integer getIdUsuarioMaestro() { return idUsuarioMaestro; }
    public void setIdUsuarioMaestro(Integer idUsuarioMaestro) { this.idUsuarioMaestro = idUsuarioMaestro; }
    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }
    public String getClaveMateria() { return claveMateria; }
    public void setClaveMateria(String claveMateria) { this.claveMateria = claveMateria; }
    public String getEtiquetaPeriodo() { return etiquetaPeriodo; }
    public void setEtiquetaPeriodo(String etiquetaPeriodo) { this.etiquetaPeriodo = etiquetaPeriodo; }
    public String getNombreMaestro() { return nombreMaestro; }
    public void setNombreMaestro(String nombreMaestro) { this.nombreMaestro = nombreMaestro; }
}
