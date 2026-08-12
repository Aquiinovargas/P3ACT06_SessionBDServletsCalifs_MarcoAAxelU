package control;

import dao.DaoMateria;
import dao.DaoCatalogos;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import modelos.Materia;

@WebServlet(name = "SMaterias", urlPatterns = {"/SMaterias"})
public class SMaterias extends HttpServlet {

    private DaoMateria dao = new DaoMateria();
    private DaoCatalogos daoCat = new DaoCatalogos();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String accion = request.getParameter("accion");
        if (accion == null) accion = "";

        try {
            switch (accion) {
                case "Agregar" -> {
                    Materia m = new Materia();
                    m.setNombre(request.getParameter("tfNombre"));
                    m.setClave(request.getParameter("tfClave"));
                    if (!dao.agregar(m)) request.setAttribute("error", dao.getUltimoError());
                }
                case "Eliminar" -> {
                    if (!dao.eliminar(Integer.parseInt(request.getParameter("tfId"))))
                        request.setAttribute("error", dao.getUltimoError());
                }
                case "AgregarAlPlan" -> {
                    int idCarrera = Integer.parseInt(request.getParameter("tfIdCarrera"));
                    int idCuatrimestre = Integer.parseInt(request.getParameter("tfIdCuatrimestre"));
                    int idMateria = Integer.parseInt(request.getParameter("tfIdMateria"));
                    if (!dao.agregarAlPlan(idCarrera, idCuatrimestre, idMateria))
                        request.setAttribute("error", dao.getUltimoError());
                }
                case "QuitarDelPlan" -> {
                    if (!dao.quitarDelPlan(Integer.parseInt(request.getParameter("tfId"))))
                        request.setAttribute("error", dao.getUltimoError());
                }
                default -> { }
            }

            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaPlan", dao.listarPlan());
            request.setAttribute("listaCarreras", daoCat.listarCarreras());
            request.setAttribute("listaCuatrimestres", daoCat.listarCuatrimestres());
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) {
                request.setAttribute("error", dao.getUltimoError());
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/materia.jsp");
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaPlan", dao.listarPlan());
            request.setAttribute("listaCarreras", daoCat.listarCarreras());
            request.setAttribute("listaCuatrimestres", daoCat.listarCuatrimestres());
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/materia.jsp");
            rd.forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }
}
