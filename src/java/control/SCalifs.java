package control;

import dao.DaoCalificacion;
import dao.DaoGrupoMateria;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import modelos.Calificacion;
import modelos.Usuario;

@WebServlet(name = "SCalifs", urlPatterns = {"/SCalifs"})
public class SCalifs extends HttpServlet {

    private DaoCalificacion dao = new DaoCalificacion();
    private DaoGrupoMateria daoGrupoMateria = new DaoGrupoMateria();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession sesion = request.getSession(false);
        Usuario u = (sesion != null) ? (Usuario) sesion.getAttribute("usuario") : null;
        boolean esAdmin = (u != null && u.isAdmin());
        Integer idUsuarioMaestroActual = (u != null && u.isMaestro()) ? u.getIdUsuario() : null;

        String accion = request.getParameter("accion");
        if (accion == null) accion = "";

        try {
            dao.generarFaltantes();

            if ("Guardar".equals(accion)) {
                int nl = Integer.parseInt(request.getParameter("tfNL"));
                int idGrupoMateria = Integer.parseInt(request.getParameter("tfIdGrupoMateria"));
                int parcial = Integer.parseInt(request.getParameter("tfParcial"));
                double calificacion = Double.parseDouble(request.getParameter("tfCalificacion"));

                boolean ok = dao.guardarParcial(nl, idGrupoMateria, parcial, calificacion, idUsuarioMaestroActual, esAdmin);
                if (ok) request.setAttribute("mensaje", "Parcial " + parcial + " guardado correctamente.");
                else request.setAttribute("error", dao.getUltimoError());
            }

            List<Calificacion> lista;
            if (esAdmin) lista = dao.listar();
            else if (idUsuarioMaestroActual != null) lista = dao.listarPorMaestro(idUsuarioMaestroActual);
            else lista = List.of();

            request.setAttribute("lista", lista);
            request.setAttribute("listaGrupoMateria",
                    esAdmin ? daoGrupoMateria.listar() : daoGrupoMateria.listarPorMaestro(idUsuarioMaestroActual));

            if (request.getAttribute("error") == null && dao.getUltimoError() != null) {
                request.setAttribute("error", dao.getUltimoError());
            }

            String destino = esAdmin ? "/califs.jsp" : "/PanelMaestro.jsp";
            RequestDispatcher rd = getServletContext().getRequestDispatcher(destino);
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            request.setAttribute("lista", esAdmin ? dao.listar() : (idUsuarioMaestroActual != null ? dao.listarPorMaestro(idUsuarioMaestroActual) : List.of()));
            request.setAttribute("listaGrupoMateria", esAdmin ? daoGrupoMateria.listar() : (idUsuarioMaestroActual != null ? daoGrupoMateria.listarPorMaestro(idUsuarioMaestroActual) : List.of()));
            RequestDispatcher rd = getServletContext().getRequestDispatcher(esAdmin ? "/califs.jsp" : "/PanelMaestro.jsp");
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
