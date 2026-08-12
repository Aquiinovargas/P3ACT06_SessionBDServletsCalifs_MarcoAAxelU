package control;

import dao.DaoAlumno;
import dao.DaoCatalogos;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import modelos.Alumno;

@WebServlet(name = "SAlumnos", urlPatterns = {"/SAlumnos"})
public class SAlumnos extends HttpServlet {

    private DaoAlumno dao = new DaoAlumno();
    private DaoCatalogos daoCat = new DaoCatalogos();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String accion = request.getParameter("accion");
        if (accion == null) accion = "";
        Alumno edit = null;

        try {
            switch (accion) {
                case "Editar" -> {
                    edit = dao.buscar(Integer.parseInt(request.getParameter("tfId")));
                }
                case "Agregar" -> {
                    Alumno a = leerFormulario(request);
                    if (!dao.agregar(a)) request.setAttribute("error", dao.getUltimoError());
                }
                case "Modificar" -> {
                    int nl = Integer.parseInt(request.getParameter("tfId"));
                    Alumno a = leerFormulario(request);
                    if (!dao.modificar(nl, a)) request.setAttribute("error", dao.getUltimoError());
                }
                case "Eliminar" -> {
                    if (!dao.eliminar(Integer.parseInt(request.getParameter("tfId"))))
                        request.setAttribute("error", dao.getUltimoError());
                }
                default -> { }
            }

            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaCarreras", daoCat.listarCarreras());
            request.setAttribute("edit", edit);
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) {
                request.setAttribute("error", dao.getUltimoError());
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/alumno.jsp");
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaCarreras", daoCat.listarCarreras());
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/alumno.jsp");
            rd.forward(request, response);
        }
    }

    private Alumno leerFormulario(HttpServletRequest request) {
        Alumno a = new Alumno();
        a.setNL(Integer.parseInt(request.getParameter("tfNL")));
        a.setNombre(request.getParameter("tfNombre"));
        a.setApPaterno(request.getParameter("tfPaterno"));
        a.setApMaterno(request.getParameter("tfMaterno"));
        a.setEmail(request.getParameter("tfEmail"));
        a.setIdCarrera(Integer.parseInt(request.getParameter("tfIdCarrera")));
        return a;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }
}
