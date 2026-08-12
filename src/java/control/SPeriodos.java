package control;

import dao.DaoPeriodo;
import dao.DaoCatalogos;
import dao.DaoAlumno;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import modelos.Periodo;

@WebServlet(name = "SPeriodos", urlPatterns = {"/SPeriodos"})
public class SPeriodos extends HttpServlet {

    private DaoPeriodo dao = new DaoPeriodo();
    private DaoCatalogos daoCat = new DaoCatalogos();
    private DaoAlumno daoAlumno = new DaoAlumno();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String accion = request.getParameter("accion");
        if (accion == null) accion = "";
        Periodo edit = null;
        Integer verInscripcionesDe = null;

        try {
            switch (accion) {
                case "Editar" -> edit = dao.buscar(Integer.parseInt(request.getParameter("tfId")));
                case "Agregar" -> {
                    if (!dao.agregar(leerFormulario(request))) request.setAttribute("error", dao.getUltimoError());
                }
                case "Modificar" -> {
                    int id = Integer.parseInt(request.getParameter("tfId"));
                    if (!dao.modificar(id, leerFormulario(request))) request.setAttribute("error", dao.getUltimoError());
                }
                case "Eliminar" -> {
                    if (!dao.eliminar(Integer.parseInt(request.getParameter("tfId"))))
                        request.setAttribute("error", dao.getUltimoError());
                }
                case "VerInscripciones" -> verInscripcionesDe = Integer.parseInt(request.getParameter("tfIdPeriodo"));
                case "Inscribir" -> {
                    int nl = Integer.parseInt(request.getParameter("tfNL"));
                    int idPeriodo = Integer.parseInt(request.getParameter("tfIdPeriodo"));
                    if (!dao.inscribir(nl, idPeriodo)) request.setAttribute("error", dao.getUltimoError());
                    verInscripcionesDe = idPeriodo;
                }
                case "Desinscribir" -> {
                    dao.desinscribir(Integer.parseInt(request.getParameter("tfId")));
                    verInscripcionesDe = Integer.parseInt(request.getParameter("tfIdPeriodo"));
                }
                default -> { }
            }

            if (verInscripcionesDe != null) {
                request.setAttribute("inscripciones", dao.listarInscripcionesDePeriodo(verInscripcionesDe));
                request.setAttribute("idPeriodoInscripciones", verInscripcionesDe);
                request.setAttribute("listaAlumnos", daoAlumno.listar());
            }

            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaCiclos", daoCat.listarCiclos());
            request.setAttribute("listaCarreras", daoCat.listarCarreras());
            request.setAttribute("listaCuatrimestres", daoCat.listarCuatrimestres());
            request.setAttribute("listaGrupos", daoCat.listarGrupos());
            request.setAttribute("edit", edit);
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) {
                request.setAttribute("error", dao.getUltimoError());
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/periodo.jsp");
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaCiclos", daoCat.listarCiclos());
            request.setAttribute("listaCarreras", daoCat.listarCarreras());
            request.setAttribute("listaCuatrimestres", daoCat.listarCuatrimestres());
            request.setAttribute("listaGrupos", daoCat.listarGrupos());
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/periodo.jsp");
            rd.forward(request, response);
        }
    }

    private Periodo leerFormulario(HttpServletRequest request) {
        Periodo p = new Periodo();
        p.setIdCicloEscolar(Integer.parseInt(request.getParameter("tfIdCiclo")));
        p.setIdCarrera(Integer.parseInt(request.getParameter("tfIdCarrera")));
        p.setIdCuatrimestre(Integer.parseInt(request.getParameter("tfIdCuatrimestre")));
        p.setIdGrupo(Integer.parseInt(request.getParameter("tfIdGrupo")));
        p.setFechaInicio(Date.valueOf(request.getParameter("tfFechaInicio")));
        p.setFechaFin(Date.valueOf(request.getParameter("tfFechaFin")));
        p.setActivo(request.getParameter("tfActivo") != null);
        return p;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }
}
