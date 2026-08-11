package control;

import dao.DaoPeriodo;
import java.io.IOException;
import java.sql.Date;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelos.Periodo;
import modelos.Periodos;

@WebServlet(name = "SPeriodos", urlPatterns = {"/SPeriodos"})
public class SPeriodos extends HttpServlet 
{

    private DaoPeriodo dao = new DaoPeriodo();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {

        response.setContentType("text/html;charset=UTF-8");

        Periodo edit = null;
        Periodos lista;

        try 
        {

            String accion = request.getParameter("accion");

            if (accion == null) 
            {
                accion = "";
            }

            if ("Agregar".equals(accion)) 
            {

                Periodo p = new Periodo();
                p.setGrado(Integer.parseInt(request.getParameter("tfGrado")));
                p.setGrupo(request.getParameter("tfGrupo"));
                p.setAnio(Integer.parseInt(request.getParameter("tfAnio")));
                p.setNombre(request.getParameter("tfNombre"));
                p.setFechaInicio(Date.valueOf(request.getParameter("tfFechaInicio")));
                p.setFechaFin(Date.valueOf(request.getParameter("tfFechaFin")));
                p.setActivo(request.getParameter("tfActivo") != null);

                boolean ok = dao.agregar(p);
                if (!ok) 
                {
                    request.setAttribute("error", dao.getUltimoError());
                }

            } else if ("Editar".equals(accion)) 
            {

                edit = dao.buscar(Integer.parseInt(request.getParameter("tfId")));
                request.setAttribute("edit", edit);

            } else if ("Modificar".equals(accion)) 
            {

                Periodo p = new Periodo();
                p.setIdPeriodo(Integer.parseInt(request.getParameter("tfIdOld")));
                p.setGrado(Integer.parseInt(request.getParameter("tfGrado")));
                p.setGrupo(request.getParameter("tfGrupo"));
                p.setAnio(Integer.parseInt(request.getParameter("tfAnio")));
                p.setNombre(request.getParameter("tfNombre"));
                p.setFechaInicio(Date.valueOf(request.getParameter("tfFechaInicio")));
                p.setFechaFin(Date.valueOf(request.getParameter("tfFechaFin")));

                boolean ok = dao.modificar(p);
                if (!ok) 
                {
                    request.setAttribute("error", dao.getUltimoError());
                }

                edit = null;

            } else if ("Activar".equals(accion)) 
            {

                boolean ok = dao.activar(Integer.parseInt(request.getParameter("tfId")));
                if (!ok) 
                {
                    request.setAttribute("error", dao.getUltimoError());
                } else 
                {
                    request.setAttribute("mensaje", "Periodo activado. Cualquier otro periodo del mismo grado y grupo se desactivo automaticamente.");
                }

            } else if ("Desactivar".equals(accion)) 
            {

                dao.desactivar(Integer.parseInt(request.getParameter("tfId")));

            } else if ("Eliminar".equals(accion)) 
            {

                boolean ok = dao.eliminar(Integer.parseInt(request.getParameter("tfId")));
                if (!ok) 
                {
                    request.setAttribute("error", dao.getUltimoError());
                }

            }

            lista = dao.listar();
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) 
            {
                request.setAttribute("error", dao.getUltimoError());
            }

            request.setAttribute("lista", lista);
            request.setAttribute("edit", edit);

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/periodo.jsp");
            rd.forward(request, response);

        } catch (Exception ex) 
        {

            request.setAttribute("error", ex.toString());
            request.setAttribute("edit", null);

            try 
            {
                request.setAttribute("lista", dao.listar());
            } catch (Exception ignored) 
            {
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/periodo.jsp");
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
        return "SPeriodos";
    }
}
