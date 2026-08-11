package control;

import dao.DaoAlumno;
import dao.DaoCalificacion;
import dao.DaoMateria;
import dao.DaoPeriodo;
import java.io.IOException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Calificacion;
import modelos.Calificaciones;
import modelos.Materias;
import modelos.Usuario;

@WebServlet(name = "SCalifs", urlPatterns = {"/SCalifs"})
public class SCalifs extends HttpServlet 
{

    private DaoCalificacion dao = new DaoCalificacion();
    private DaoAlumno daoAlumno = new DaoAlumno();
    private DaoMateria daoMateria = new DaoMateria();
    private DaoPeriodo daoPeriodo = new DaoPeriodo();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {

        response.setContentType("text/html;charset=UTF-8");

        Calificacion edit = null;
        Calificaciones lista;

        HttpSession sesion = request.getSession(false);
        Usuario u = (sesion != null) ? (Usuario) sesion.getAttribute("usuario") : null;

        boolean esAdmin = (u != null && u.isAdmin());
        Integer idUsuarioMaestroActual = (u != null && u.isMaestro()) ? u.getIdUsuario() : null;

        try 
        {

            String accion = request.getParameter("accion");

            if (accion == null) 
            {
                accion = "";
            }

            dao.generarFaltantes();

            if ("Editar".equals(accion)) 
            {

                edit = dao.buscar(Integer.parseInt(request.getParameter("tfId")));
                request.setAttribute("edit", edit);

            } else if ("Guardar".equals(accion)) 
            {

                int nl = Integer.parseInt(request.getParameter("tfNL"));
                int idMateria = Integer.parseInt(request.getParameter("tfIdMateria"));
                int parcial = Integer.parseInt(request.getParameter("tfParcial"));
                double calificacion = Double.parseDouble(request.getParameter("tfCalificacion"));

                boolean ok = dao.guardarParcial(nl, idMateria, parcial, calificacion, idUsuarioMaestroActual, esAdmin);

                if (ok) 
                {
                    request.setAttribute("mensaje", "Parcial " + parcial + " guardado correctamente.");
                } else {
                    request.setAttribute("error", dao.getUltimoError());
                }

                edit = null;

            } else if ("Eliminar".equals(accion)) 
            {

                int idCalificacion = Integer.parseInt(request.getParameter("tfId"));

                boolean ok = dao.eliminar(idCalificacion);

                if (ok) 
                {
                    request.setAttribute("mensaje", "Calificación eliminada correctamente.");
                } else 
                {
                    request.setAttribute("error", dao.getUltimoError());
                }

                edit = null;

            }

            // Un maestro solo ve/captura las calificaciones de SUS materias.
            // El admin puede ademas filtrar por un periodo especifico (para
            // revisar, por ejemplo, el 9no A del cuatrimestre pasado).
            Integer idPeriodoFiltro = null;
            String verPeriodo = request.getParameter("verPeriodo");
            if (verPeriodo != null && !verPeriodo.isEmpty()) 
            {
                idPeriodoFiltro = Integer.parseInt(verPeriodo);
            }

            lista = dao.listar(idPeriodoFiltro, idUsuarioMaestroActual);

            if (request.getAttribute("error") == null && dao.getUltimoError() != null) 
            {
                request.setAttribute("error", dao.getUltimoError());
            }

            // Las materias que puede elegir en el formulario: si es
            // maestro, solo las suyas; si es admin, todas.
            Materias materiasDisponibles = (idUsuarioMaestroActual != null)
                    ? daoMateria.listarPorMaestro(idUsuarioMaestroActual)
                    : daoMateria.listar();

            request.setAttribute("lista", lista);
            request.setAttribute("edit", edit);
            request.setAttribute("listaAlumnos", daoAlumno.listar());
            request.setAttribute("listaMaterias", materiasDisponibles);
            request.setAttribute("listaPeriodos", daoPeriodo.listar());
            request.setAttribute("idPeriodoFiltro", idPeriodoFiltro);

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/califs.jsp");
            rd.forward(request, response);

        } catch (Exception ex) 
        {

            request.setAttribute("error", ex.toString());
            request.setAttribute("edit", null);

            try 
            {
                request.setAttribute("lista", dao.listar(null, idUsuarioMaestroActual));
                request.setAttribute("listaAlumnos", daoAlumno.listar());
                request.setAttribute("listaMaterias",
                        (idUsuarioMaestroActual != null) ? daoMateria.listarPorMaestro(idUsuarioMaestroActual) : daoMateria.listar());
                request.setAttribute("listaPeriodos", daoPeriodo.listar());
            } catch (Exception ignored) 
            {
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/califs.jsp");
            rd.forward(request, response);

        }

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo()
    {
        return "SCalifs";
    }
}
