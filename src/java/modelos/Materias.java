package modelos;

import java.util.ArrayList;

public class Materias 
{

    private ArrayList<Materia> item;

    public Materias() 
    {
        item = new ArrayList<>();
    }

    public void add(Materia m) 
    {
        item.add(m);
    }

    public int getSize() 
    {
        return item.size();
    }

    public Materia buscar(int idMateria) 
    {
        for (Materia m : item) {
            if (m.getIdMateria() == idMateria) 
            {
                return m;
            }
        }
        return null;
    }

    public ArrayList<Materia> getList() 
    {
        return item;
    }

    public String mostrar() 
    {

        String r = "<table border='0' id='tablaMaterias'>"
                + "<caption>Listado de Materias</caption>"
                + "<thead>"
                + "<tr>"
                + "<th>ID</th>"
                + "<th>Nombre</th>"
                + "<th>Clave</th>"
                + "<th>Grado</th>"
                + "<th>Maestro</th>"
                + "<th colspan='2'>Opciones</th>"
                + "</tr>"
                + "</thead>"
                + "<tbody>";

        for (Materia m : getList()) 
        {

            r += "<tr>"
                    + "<td>" + m.getIdMateria() + "</td>"
                    + "<td>" + m.getNombre() + "</td>"
                    + "<td>" + m.getClave() + "</td>"
                    + "<td>" + m.getGradoTexto() + "</td>"
                    + "<td>" + m.getProfesor() + "</td>"

                    + "<td>"
                    + "<form method='post' action='SMaterias'>"
                    + "<input type='hidden' name='accion' value='Editar'>"
                    + "<input type='hidden' name='tfId' value='" + m.getIdMateria() + "'>"
                    + "<button type='submit'>Editar</button>"
                    + "</form>"
                    + "</td>"

                    + "<td>"
                    + "<form method='post' action='SMaterias'>"
                    + "<input type='hidden' name='accion' value='Eliminar'>"
                    + "<input type='hidden' name='tfId' value='" + m.getIdMateria() + "'>"
                    + "<button type='submit'>Eliminar</button>"
                    + "</form>"
                    + "</td>"

                    + "</tr>";

        }

        r += "</tbody></table>";

        return r;

    }

}
