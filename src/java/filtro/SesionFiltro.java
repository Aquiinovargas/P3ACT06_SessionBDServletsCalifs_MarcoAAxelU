package filtro;

import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Usuario;

 
@WebFilter(filterName = "SesionFiltro", urlPatterns = 
        {
    "/SAlumnos", "/SMaterias", "/SPeriodos", "/SCalifs", "/SLogin",
    "/alumno.jsp", "/materia.jsp", "/periodo.jsp", "/califs.jsp", "/Usuarios.jsp",
    "/PanelProfesor.jsp", "/PanelMaestro.jsp", "/MisCalificaciones.jsp"
})
public class SesionFiltro implements Filter
{

    // Paginas/servlets que solo puede usar el rol admin.
    private static final java.util.Set<String> SOLO_ADMIN = java.util.Set.of(
            "/SAlumnos", "/alumno.jsp",
            "/SMaterias", "/materia.jsp",
            "/SPeriodos", "/periodo.jsp",
            "/SLogin", "/Usuarios.jsp",
            "/PanelProfesor.jsp"
    );

    // Paginas/servlets que puede usar tanto el admin como el maestro.
    private static final java.util.Set<String> ADMIN_Y_MAESTRO = java.util.Set.of(
            "/SCalifs", "/califs.jsp",
            "/PanelMaestro.jsp"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException 
    {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String rutaActual = req.getServletPath();

        String accion = req.getParameter("accion");

        boolean esAccionPublica = "Login".equals(accion) || "Registrar".equals(accion)
                || "VerificarCodigo".equals(accion) || "ReenviarCodigo".equals(accion)
                || "Logout".equals(accion);

        HttpSession session = req.getSession(false);
        Usuario enSesion = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        boolean esPaginaDeCualquierUsuario = "/MisCalificaciones.jsp".equals(rutaActual);

        if (esAccionPublica) 
        {

            chain.doFilter(request, response);

        } else if (enSesion == null) 
        {

            resp.sendRedirect(req.getContextPath() + "/login_usuario.jsp");

        } else if (esPaginaDeCualquierUsuario) 
        {

            chain.doFilter(request, response);

        } else if (enSesion.isAdmin()) 
        {

            // El admin puede entrar a todo lo que esta en este filtro.
            chain.doFilter(request, response);

        } else if (enSesion.isMaestro() && ADMIN_Y_MAESTRO.contains(rutaActual)) 
        {

            chain.doFilter(request, response);

        } else if (enSesion.isMaestro()) 
        {

            resp.sendRedirect(req.getContextPath() + "/PanelMaestro.jsp?sinPermiso=1");

        } else 
        {

            resp.sendRedirect(req.getContextPath() + "/Bienvenida.jsp?sinPermiso=1");

        }

    }

    @Override
    public void destroy() 
    {
    }

}
