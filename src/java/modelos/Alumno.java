package modelos;

public class Alumno 
{

    private int NL;
    private String nombre;
    private String apPaterno;
    private String apMaterno;
    private int idPeriodo;
    private String email;

    // Campos de solo lectura que llena el DAO con un JOIN a "periodo",
    // para no tener que ir a buscar el periodo aparte cada vez.
    private String nombrePeriodo; // ej. "9no A - Mayo a Julio 2026"
    private Integer grado;        // 9 o 10
    private String grupo;         // "A", "B", ...
    private Integer anio;
    private boolean periodoActivo;

    public Alumno() 
    {
    }

    public Alumno(int NL, String nombre, String apPaterno, String apMaterno, int idPeriodo, String email) {
        this.NL = NL;
        this.nombre = nombre;
        this.apPaterno = apPaterno;
        this.apMaterno = apMaterno;
        this.idPeriodo = idPeriodo;
        this.email = email;
    }

    public int getNL() 
    {
        return NL;
    }

    public void setNL(int NL) 
    {
        this.NL = NL;
    }

    public String getNombre() 
    {
        return nombre;
    }

    public void setNombre(String nombre) 
    {
        this.nombre = nombre;
    }

    public String getApPaterno() 
    {
        return apPaterno;
    }

    public void setApPaterno(String apPaterno) 
    {
        this.apPaterno = apPaterno;
    }

    public String getApMaterno()
    {
        return apMaterno;
    }

    public void setApMaterno(String apMaterno) 
    {
        this.apMaterno = apMaterno;
    }

    public int getIdPeriodo() 
    {
        return idPeriodo;
    }

    public void setIdPeriodo(int idPeriodo) 
    {
        this.idPeriodo = idPeriodo;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getNombrePeriodo() 
    {
        return nombrePeriodo;
    }

    public void setNombrePeriodo(String nombrePeriodo) 
    {
        this.nombrePeriodo = nombrePeriodo;
    }

    public Integer getGrado() 
    {
        return grado;
    }

    public void setGrado(Integer grado) 
    {
        this.grado = grado;
    }

    /**
     * Se mantiene el nombre "grupo" por compatibilidad con las vistas
     * viejas (alumno.jsp, MisCalificaciones.jsp), pero ahora el valor
     * viene del periodo al que esta ligado el alumno, no de un campo
     * de texto libre.
     */
    public String getGrupo() 
    {
        return grupo;
    }

    public void setGrupo(String grupo) 
    {
        this.grupo = grupo;
    }

    public Integer getAnio() 
    {
        return anio;
    }

    public void setAnio(Integer anio) 
    {
        this.anio = anio;
    }

    public boolean isPeriodoActivo() 
    {
        return periodoActivo;
    }

    public void setPeriodoActivo(boolean periodoActivo) 
    {
        this.periodoActivo = periodoActivo;
    }

    public String getNombreCompleto() 
    {
        return nombre + " " + apPaterno + " " + (apMaterno != null ? apMaterno : "");
    }

}
