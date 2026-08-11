package control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import modelos.Usuario;


@WebServlet(name = "SIndex", urlPatterns = {"/SIndex", ""})
public class SIndex extends HttpServlet 
{

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {

        HttpSession sesion = request.getSession(false);
        Usuario enSesion = (sesion != null) ? (Usuario) sesion.getAttribute("usuario") : null;

        if (enSesion == null) 
        {

            response.sendRedirect(request.getContextPath() + "/login_usuario.jsp");

        } else 
        {

            response.sendRedirect(request.getContextPath() + "/SPanel");

        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {
        doGet(request, response);
    }

    @Override
    public String getServletInfo() 
    {
        return "SIndex";
    }
}
