package control;

import dao.DaoGrupoMateria;
import dao.DaoMateria;
import dao.DaoPeriodo;
import dao.DaoUsuario;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import modelos.GrupoMateria;
import modelos.Usuario;

/** CRUD de "grupo_materia": la clase real (materia + periodo + maestro). */
@WebServlet(name = "SGrupoMateria", urlPatterns = {"/SGrupoMateria"})
public class SGrupoMateria extends HttpServlet {

    private DaoGrupoMateria dao = new DaoGrupoMateria();
    private DaoMateria daoMateria = new DaoMateria();
    private DaoPeriodo daoPeriodo = new DaoPeriodo();
    private DaoUsuario daoUsuario = new DaoUsuario();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String accion = request.getParameter("accion");
        if (accion == null) accion = "";

        try {
            switch (accion) {
                case "Agregar" -> {
                    if (!dao.agregar(leerFormulario(request))) request.setAttribute("error", dao.getUltimoError());
                }
                case "Eliminar" -> {
                    if (!dao.eliminar(Integer.parseInt(request.getParameter("tfId"))))
                        request.setAttribute("error", dao.getUltimoError());
                }
                default -> { }
            }

            List<Usuario> maestros = daoUsuario.listar().stream()
                    .filter(Usuario::isMaestro).collect(Collectors.toList());

            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaMaterias", daoMateria.listar());
            request.setAttribute("listaPeriodos", daoPeriodo.listarActivos());
            request.setAttribute("listaMaestros", maestros);
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) {
                request.setAttribute("error", dao.getUltimoError());
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/grupoMateria.jsp");
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            request.setAttribute("lista", dao.listar());
            request.setAttribute("listaMaterias", daoMateria.listar());
            request.setAttribute("listaPeriodos", daoPeriodo.listarActivos());
            request.setAttribute("listaMaestros", daoUsuario.listar().stream().filter(Usuario::isMaestro).collect(Collectors.toList()));
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/grupoMateria.jsp");
            rd.forward(request, response);
        }
    }

    private GrupoMateria leerFormulario(HttpServletRequest request) {
        GrupoMateria gm = new GrupoMateria();
        gm.setIdMateria(Integer.parseInt(request.getParameter("tfIdMateria")));
        gm.setIdPeriodo(Integer.parseInt(request.getParameter("tfIdPeriodo")));
        String idMaestroTxt = request.getParameter("tfIdMaestro");
        gm.setIdUsuarioMaestro((idMaestroTxt == null || idMaestroTxt.isBlank()) ? null : Integer.parseInt(idMaestroTxt));
        return gm;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }
}
