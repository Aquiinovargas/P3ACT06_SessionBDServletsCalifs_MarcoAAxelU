package modelos;

import java.util.ArrayList;

public class Periodos 
{

    private ArrayList<Periodo> item;

    public Periodos() 
    {
        item = new ArrayList<>();
    }

    public void add(Periodo p) 
    {
        item.add(p);
    }

    public int getSize() 
    {
        return item.size();
    }

    public Periodo buscar(int idPeriodo) 
    {
        for (Periodo p : item) 
        {
            if (p.getIdPeriodo() == idPeriodo) 
            {
                return p;
            }
        }
        return null;
    }

    public ArrayList<Periodo> getList() 
    {
        return item;
    }

    public String mostrar() 
    {

        String r = "<table border='0' id='tablaPeriodos'>"
                + "<caption>Listado de Periodos (Cuatrimestres)</caption>"
                + "<thead>"
                + "<tr>"
                + "<th>ID</th>"
                + "<th>Nombre</th>"
                + "<th>Grado</th>"
                + "<th>Grupo</th>"
                + "<th>Año</th>"
                + "<th>Inicio</th>"
                + "<th>Fin</th>"
                + "<th>Activo</th>"
                + "<th colspan='3'>Opciones</th>"
                + "</tr>"
                + "</thead>"
                + "<tbody>";

        for (Periodo p : getList()) 
        {

            r += "<tr>"
                    + "<td>" + p.getIdPeriodo() + "</td>"
                    + "<td>" + p.getNombre() + "</td>"
                    + "<td>" + p.getGrado() + "</td>"
                    + "<td>" + p.getGrupo() + "</td>"
                    + "<td>" + p.getAnio() + "</td>"
                    + "<td>" + p.getFechaInicio() + "</td>"
                    + "<td>" + p.getFechaFin() + "</td>"
                    + "<td>" + (p.isActivo() ? "Sí" : "No") + "</td>"

                    + "<td>"
                    + "<form method='post' action='SPeriodos'>"
                    + "<input type='hidden' name='accion' value='Editar'>"
                    + "<input type='hidden' name='tfId' value='" + p.getIdPeriodo() + "'>"
                    + "<button type='submit'>Editar</button>"
                    + "</form>"
                    + "</td>"

                    + "<td>"
                    + "<form method='post' action='SPeriodos'>"
                    + "<input type='hidden' name='accion' value='" + (p.isActivo() ? "Desactivar" : "Activar") + "'>"
                    + "<input type='hidden' name='tfId' value='" + p.getIdPeriodo() + "'>"
                    + "<button type='submit'>" + (p.isActivo() ? "Desactivar" : "Activar") + "</button>"
                    + "</form>"
                    + "</td>"

                    + "<td>"
                    + "<form method='post' action='SPeriodos' onsubmit=\"return confirm('¿Eliminar este periodo? Solo se puede si no tiene alumnos ni calificaciones ligadas.');\">"
                    + "<input type='hidden' name='accion' value='Eliminar'>"
                    + "<input type='hidden' name='tfId' value='" + p.getIdPeriodo() + "'>"
                    + "<button type='submit'>Eliminar</button>"
                    + "</form>"
                    + "</td>"

                    + "</tr>";

        }

        r += "</tbody></table>";

        return r;

    }

}
