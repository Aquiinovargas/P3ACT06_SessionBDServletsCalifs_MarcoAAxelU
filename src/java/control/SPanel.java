package control;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import modelos.Usuario;


 
@WebServlet(name = "SPanel", urlPatterns = {"/SPanel"})
public class SPanel extends HttpServlet 
{

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {

        HttpSession sesion = request.getSession(false);
        Usuario u = (sesion != null) ? (Usuario) sesion.getAttribute("usuario") : null;

        if (u == null) 
        {
            response.sendRedirect(request.getContextPath() + "/login_usuario.jsp");
            return;
        }

        String destino;
        if (u.isAdmin()) 
        {
            destino = "/PanelProfesor.jsp";
        } else if (u.isMaestro()) 
        {
            destino = "/PanelMaestro.jsp";
        } else 
        {
            destino = "/MisCalificaciones.jsp";
        }

        RequestDispatcher rd = getServletContext().getRequestDispatcher(destino);
        rd.forward(request, response);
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
        return "SPanel";
    }
}
