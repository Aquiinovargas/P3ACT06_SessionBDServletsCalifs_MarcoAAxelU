package modelos;

import java.util.ArrayList;


public class Usuarios 
{

    private ArrayList<Usuario> item;

    public Usuarios() 
    {
        item = new ArrayList<>();
    }

    public void add(Usuario u) 
    {
        item.add(u);
    }

    public Usuario get(int posicion) 
    {
        return item.get(posicion);
    }

    public int getSize() 
    {
        return item.size();
    }

    public Usuario buscar(int idUsuario)
    {
        for (Usuario u : item)
        {
            if (u.getIdUsuario() == idUsuario) 
            {
                return u;
            }
        }
        return null;
    }

    public ArrayList<Usuario> getList() 
    {
        return item;
    }

    public String mostrar() 
    {

        String r = "<table border='0' id='tablaUsuarios'>"
                + "<caption>Listado de Usuarios</caption>"
                + "<thead>"
                + "<tr>"
                + "<th>ID</th>"
                + "<th>Nombre</th>"
                + "<th>Paterno</th>"
                + "<th>Materno</th>"
                + "<th>Correo</th>"
                + "<th>Rol</th>"
                + "<th>Correo validado</th>"
                + "<th>Status (acceso)</th>"
                + "<th colspan='3'>Opciones</th>"
                + "</tr>"
                + "</thead>"
                + "<tbody>";

        for (Usuario u : getList()) 
        {

            boolean esProfesor = u.isAdmin();

            String accionEstado = "activo".equals(u.getEstado()) ? "Desactivar" : "Activar";

            String rolTexto;
            if (u.isAdmin()) { rolTexto = "Admin"; }
            else if (u.isMaestro()) { rolTexto = "Maestro"; }
            else { rolTexto = "Estudiante"; }

            String validadoTexto = u.isVerificado() ? "Sí" : "No (pendiente de correo)";

            r += "<tr>"
                    + "<td>" + u.getIdUsuario() + "</td>"
                    + "<td>" + u.getNombre() + "</td>"
                    + "<td>" + u.getApPaterno() + "</td>"
                    + "<td>" + u.getApMaterno() + "</td>"
                    + "<td>" + u.getCorreo() + "</td>"
                    + "<td>" + rolTexto + "</td>"
                    + "<td>" + validadoTexto + "</td>"
                    + "<td>" + u.getEstado() + "</td>"

                    + "<td>"
                    + "<form method='post' action='SLogin'>"
                    + "<input type='hidden' name='accion' value='Editar'>"
                    + "<input type='hidden' name='tfId' value='" + u.getIdUsuario() + "'>"
                    + "<button type='submit'>Editar</button>"
                    + "</form>"
                    + "</td>"

                    + "<td>"
                    + (u.getIdUsuario() == 1
                        ? "<span title='Esta es la cuenta admin principal, no se le puede cambiar el rol'>—</span>"
                        : ("<form method='post' action='SLogin'>"
                            + "<input type='hidden' name='accion' value='CambiarRol'>"
                            + "<input type='hidden' name='tfId' value='" + u.getIdUsuario() + "'>"
                            + "<select name='tfRol'>"
                            + "<option value='estudiante'" + ("estudiante".equalsIgnoreCase(u.getRol()) || u.isEstudiante() ? " selected" : "") + ">Estudiante</option>"
                            + "<option value='maestro'" + (u.isMaestro() ? " selected" : "") + ">Maestro</option>"
                            + "<option value='admin'" + (u.isAdmin() ? " selected" : "") + ">Admin</option>"
                            + "</select>"
                            + "<button type='submit'>Cambiar rol</button>"
                            + "</form>"))
                    + "</td>"

                    + "<td>"
                    + (esProfesor
                        ? "<span title='La cuenta del profesor no se puede desactivar desde aqui'>—</span>"
                        : ("<form method='post' action='SLogin'>"
                            + "<input type='hidden' name='accion' value='CambiarEstado'>"
                            + "<input type='hidden' name='tfId' value='" + u.getIdUsuario() + "'>"
                            + "<button type='submit'" + (u.isVerificado() ? "" : " disabled title='Este alumno todavia no valida su correo'") + ">" + accionEstado + "</button>"
                            + "</form>"))
                    + "</td>"

                    + "</tr>";

        }

        r += "</tbody></table>";

        return r;

    }

}
