package control;

import dao.DaoMateria;
import dao.DaoUsuario;
import java.io.IOException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelos.Materia;
import modelos.Materias;

@WebServlet(name = "SMaterias", urlPatterns = {"/SMaterias"})
public class SMaterias extends HttpServlet 
{

    private DaoMateria dao = new DaoMateria();
    private DaoUsuario daoUsuario = new DaoUsuario();

    private Integer parseIdMaestro(String texto) 
    {
        if (texto == null || texto.trim().isEmpty()) 
        {
            return null;
        }
        return Integer.parseInt(texto);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {

        response.setContentType("text/html;charset=UTF-8");

        Materia edit = null;
        Materias lista;

        try 
        {

            String accion = request.getParameter("accion");

            if (accion == null) 
            {
                accion = "";
            }

            if ("Agregar".equals(accion)) 
            {

                Materia m = new Materia();
                m.setNombre(request.getParameter("tfNombre"));
                m.setClave(request.getParameter("tfClave"));
                m.setGrado(Integer.parseInt(request.getParameter("tfGrado")));
                m.setIdUsuarioMaestro(parseIdMaestro(request.getParameter("tfIdMaestro")));

                boolean ok = dao.agregar(m);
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

                Materia m = new Materia();
                m.setIdMateria(Integer.parseInt(request.getParameter("tfIdOld")));
                m.setNombre(request.getParameter("tfNombre"));
                m.setClave(request.getParameter("tfClave"));
                m.setGrado(Integer.parseInt(request.getParameter("tfGrado")));
                m.setIdUsuarioMaestro(parseIdMaestro(request.getParameter("tfIdMaestro")));

                boolean ok = dao.modificar(m);
                if (!ok) 
                {
                    request.setAttribute("error", dao.getUltimoError());
                }

                edit = null;

            } else if ("Eliminar".equals(accion)) 
            {

                dao.eliminar(Integer.parseInt(request.getParameter("tfId")));

            }

            lista = dao.listar();
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) 
            {
                request.setAttribute("error", dao.getUltimoError());
            }

            request.setAttribute("lista", lista);
            request.setAttribute("edit", edit);
            request.setAttribute("listaMaestros", daoUsuario.listarMaestros());

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/materia.jsp");
            rd.forward(request, response);

        } catch (Exception ex) 
        {

            request.setAttribute("error", ex.toString());
            request.setAttribute("edit", null);

            try 
            {
                request.setAttribute("lista", dao.listar());
                request.setAttribute("listaMaestros", daoUsuario.listarMaestros());
            } catch (Exception ignored) 
            {
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/materia.jsp");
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
        return "SMaterias";
    }
}
