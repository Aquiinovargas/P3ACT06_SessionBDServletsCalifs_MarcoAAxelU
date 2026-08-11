package modelos;

import java.util.ArrayList;

public class Calificaciones 
{

    private ArrayList<Calificacion> item;

    public Calificaciones() 
    {
        item = new ArrayList<>();
    }

    public void add(Calificacion c) 
    {
        item.add(c);
    }

    public int getSize() 
    {
        return item.size();
    }

    public Calificacion buscar(int idCalificacion) 
    {
        for (Calificacion c : item)
        {
            if (c.getIdCalificacion() == idCalificacion) 
            {
                return c;
            }
        }
        return null;
    }

    public ArrayList<Calificacion> getList() 
    {
        return item;
    }

    public String mostrar() 
    {

        String r = "<table border='0' id='tablaCalificaciones'>"
                + "<caption>Listado de Calificaciones</caption>"
                + "<thead>"
                + "<tr>"
                + "<th>NL</th>"
                + "<th>Alumno</th>"
                + "<th>Materia</th>"
                + "<th>Periodo</th>"
                + "<th>P1</th>"
                + "<th>P2</th>"
                + "<th>P3</th>"
                + "<th>Promedio</th>"
                + "<th>Opciones</th>"
                + "</tr>"
                + "</thead>"
                + "<tbody>";

        for (Calificacion c : getList()) 
        {

            r += "<tr>"
                    + "<td>" + c.getNL() + "</td>"
                    + "<td>" + c.getNombreAlumno() + "</td>"
                    + "<td>" + c.getNombreMateria() + "</td>"
                    + "<td>" + c.getNombrePeriodo() + "</td>"
                    + "<td>" + c.getP1() + "</td>"
                    + "<td>" + c.getP2() + "</td>"
                    + "<td>" + c.getP3() + "</td>"
                    + "<td>" + String.format("%.2f", c.getPromedio()) + "</td>"

                    + "<td>"
                    + "<div class='acciones'>"
                    + "<form method='post' action='SCalifs' class='accion-editar'>"
                    + "<input type='hidden' name='accion' value='Editar'>"
                    + "<input type='hidden' name='tfId' value='" + c.getIdCalificacion() + "'>"
                    + "<button type='submit'>Editar</button>"
                    + "</form>"
                    + "<form method='post' action='SCalifs' class='accion-eliminar' onsubmit=\"return confirm('¿Eliminar esta calificación?');\">"
                    + "<input type='hidden' name='accion' value='Eliminar'>"
                    + "<input type='hidden' name='tfId' value='" + c.getIdCalificacion() + "'>"
                    + "<button type='submit'>Eliminar</button>"
                    + "</form>"
                    + "</div>"
                    + "</td>"

                    + "</tr>";

        }

        r += "</tbody></table>";

        return r;

    }

}
