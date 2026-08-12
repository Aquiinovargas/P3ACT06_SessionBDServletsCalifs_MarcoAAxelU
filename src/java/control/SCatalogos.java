package control;

import dao.DaoCatalogos;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import modelos.CicloEscolar;
import modelos.Carrera;

/**
 * Un solo servlet para los catalogos simples: ciclo_escolar, carrera y
 * grupo (cuatrimestre y rol no tienen alta desde la UI, ya vienen fijos
 * del script SQL). El parametro "tabla" dice cual catalogo se esta
 * editando.
 */
@WebServlet(name = "SCatalogos", urlPatterns = {"/SCatalogos"})
public class SCatalogos extends HttpServlet {

    private DaoCatalogos dao = new DaoCatalogos();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String accion = request.getParameter("accion");
        String tabla = request.getParameter("tabla");
        if (accion == null) accion = "";
        if (tabla == null) tabla = "";

        try {
            if ("AgregarCiclo".equals(accion)) {
                CicloEscolar c = new CicloEscolar();
                c.setNombre(request.getParameter("tfNombre"));
                c.setFechaInicio(Date.valueOf(request.getParameter("tfFechaInicio")));
                c.setFechaFin(Date.valueOf(request.getParameter("tfFechaFin")));
                c.setActivo(request.getParameter("tfActivo") != null);
                if (!dao.agregarCiclo(c)) request.setAttribute("error", dao.getUltimoError());

            } else if ("EliminarCiclo".equals(accion)) {
                dao.eliminarCiclo(Integer.parseInt(request.getParameter("tfId")));

            } else if ("AgregarCarrera".equals(accion)) {
                Carrera c = new Carrera();
                c.setNombre(request.getParameter("tfNombre"));
                c.setClave(request.getParameter("tfClave"));
                c.setCuatrimestresTotal(Integer.parseInt(request.getParameter("tfCuatrimestresTotal")));
                if (!dao.agregarCarrera(c)) request.setAttribute("error", dao.getUltimoError());

            } else if ("EliminarCarrera".equals(accion)) {
                if (!dao.eliminarCarrera(Integer.parseInt(request.getParameter("tfId"))))
                    request.setAttribute("error", dao.getUltimoError());

            } else if ("AgregarGrupo".equals(accion)) {
                if (!dao.agregarGrupo(request.getParameter("tfLetra")))
                    request.setAttribute("error", dao.getUltimoError());

            } else if ("EliminarGrupo".equals(accion)) {
                if (!dao.eliminarGrupo(Integer.parseInt(request.getParameter("tfId"))))
                    request.setAttribute("error", dao.getUltimoError());
            }

            request.setAttribute("listaCiclos", dao.listarCiclos());
            request.setAttribute("listaCarreras", dao.listarCarreras());
            request.setAttribute("listaCuatrimestres", dao.listarCuatrimestres());
            request.setAttribute("listaGrupos", dao.listarGrupos());

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/catalogos.jsp");
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            request.setAttribute("listaCiclos", dao.listarCiclos());
            request.setAttribute("listaCarreras", dao.listarCarreras());
            request.setAttribute("listaCuatrimestres", dao.listarCuatrimestres());
            request.setAttribute("listaGrupos", dao.listarGrupos());
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/catalogos.jsp");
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
