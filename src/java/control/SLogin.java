package control;

import dao.DaoUsuario;
import java.io.IOException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelos.Usuario;
import util.EmailUtil;
import util.Seguridad;

@WebServlet(name = "SLogin", urlPatterns = {"/SLogin"})
public class SLogin extends HttpServlet {

    private DaoUsuario dao = new DaoUsuario();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String accion = request.getParameter("accion");
        if (accion == null) accion = "";

        boolean esAccionPublica = "Registrar".equals(accion) || "VerificarCodigo".equals(accion)
                || "ReenviarCodigo".equals(accion) || "Login".equals(accion) || "Logout".equals(accion);

        if (!esAccionPublica) {
            HttpSession sesionActual = request.getSession(false);
            Usuario enSesion = (sesionActual != null) ? (Usuario) sesionActual.getAttribute("usuario") : null;
            if (enSesion == null || !enSesion.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/login_usuario.jsp?sinPermiso=1");
                return;
            }
        }

        try {
            switch (accion) {
                case "Registrar" -> registrar(request, response);
                case "VerificarCodigo" -> verificarCodigo(request, response);
                case "ReenviarCodigo" -> reenviarCodigo(request, response);
                case "RegistrarStaff" -> registrarStaff(request);
                case "CambiarRol" -> cambiarRol(request);
                case "CambiarEstado" -> dao.cambiarEstado(Integer.parseInt(request.getParameter("tfId")));
                case "ValidarCuenta" -> {
                    boolean ok = dao.validarCuenta(Integer.parseInt(request.getParameter("tfId")));
                    if (ok) request.setAttribute("mensaje", "Cuenta validada correctamente.");
                    else request.setAttribute("error", "No se pudo validar la cuenta.");
                }
                case "Login" -> { login(request, response); return; }
                case "Logout" -> { request.getSession().invalidate(); response.sendRedirect("login_usuario.jsp"); return; }
                default -> { }
            }

            request.setAttribute("lista", dao.listar());
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) {
                request.setAttribute("error", dao.getUltimoError());
            }
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/Usuarios.jsp");
            rd.forward(request, response);

        } catch (Exception ex) {
            request.setAttribute("error", ex.toString());
            try { request.setAttribute("lista", dao.listar()); } catch (Exception ignored) { }
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/Usuarios.jsp");
            rd.forward(request, response);
        }
    }

    private void registrar(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String correo = request.getParameter("tfCorreo");
        if (dao.correoExiste(correo)) {
            request.setAttribute("error", "Ese correo ya esta registrado");
            getServletContext().getRequestDispatcher("/reg_usuario.jsp").forward(request, response);
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getParameter("tfNombre"));
        usuario.setApPaterno(request.getParameter("tfPaterno"));
        usuario.setApMaterno(request.getParameter("tfMaterno"));
        usuario.setCorreo(correo);
        usuario.setPassword(request.getParameter("tfPassword"));
        try {
            usuario.setNL(Integer.parseInt(request.getParameter("tfNL")));
        } catch (NumberFormatException nfe) {
            request.setAttribute("error", "El numero de lista debe ser un numero valido.");
            getServletContext().getRequestDispatcher("/reg_usuario.jsp").forward(request, response);
            return;
        }

        String codigo = Seguridad.generarCodigo();
        boolean ok = dao.registrarAlumno(usuario, codigo);
        if (!ok) {
            request.setAttribute("error", dao.getUltimoError());
            getServletContext().getRequestDispatcher("/reg_usuario.jsp").forward(request, response);
            return;
        }
        try {
            EmailUtil.enviarCodigoVerificacion(correo, usuario.getNombre(), codigo);
        } catch (Exception ex) {
            request.setAttribute("error", "Tu cuenta se creo, pero no se pudo enviar el correo. Intenta reenviar el codigo.");
        }
        response.sendRedirect("VerificarCuenta.jsp?correo=" + java.net.URLEncoder.encode(correo, "UTF-8"));
    }

    private void verificarCodigo(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String correo = request.getParameter("tfCorreo");
        String codigo = request.getParameter("tfCodigo");
        if (dao.verificarCodigo(correo, codigo)) {
            response.sendRedirect("login_usuario.jsp?verificado=1");
        } else {
            request.setAttribute("error", "Codigo incorrecto o ya usado");
            request.setAttribute("correo", correo);
            getServletContext().getRequestDispatcher("/VerificarCuenta.jsp").forward(request, response);
        }
    }

    private void reenviarCodigo(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String correo = request.getParameter("tfCorreo");
        String codigo = Seguridad.generarCodigo();
        if (dao.actualizarCodigo(correo, codigo)) {
            try {
                EmailUtil.enviarCodigoVerificacion(correo, "", codigo);
                request.setAttribute("mensaje", "Te enviamos un nuevo codigo a tu correo");
            } catch (Exception ex) {
                request.setAttribute("error", "No se pudo enviar el correo: " + ex.getMessage());
            }
        } else {
            request.setAttribute("error", "Ese correo no existe o ya esta verificado");
        }
        request.setAttribute("correo", correo);
        getServletContext().getRequestDispatcher("/VerificarCuenta.jsp").forward(request, response);
    }

    private void registrarStaff(HttpServletRequest request) {
        String correo = request.getParameter("tfCorreo");
        if (dao.correoExiste(correo)) {
            request.setAttribute("error", "Ese correo ya esta registrado");
            return;
        }
        String rol = request.getParameter("tfRol");
        if (!"admin".equals(rol) && !"maestro".equals(rol)) rol = "maestro";

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getParameter("tfNombre"));
        usuario.setApPaterno(request.getParameter("tfPaterno"));
        usuario.setApMaterno(request.getParameter("tfMaterno"));
        usuario.setCorreo(correo);
        usuario.setPassword(request.getParameter("tfPassword"));

        boolean ok = dao.registrarStaff(usuario, rol);
        if (!ok) request.setAttribute("error", dao.getUltimoError());
        else request.setAttribute("mensaje", "Cuenta de " + rol + " creada correctamente.");
    }

    private void cambiarRol(HttpServletRequest request) {
        int id = Integer.parseInt(request.getParameter("tfId"));
        String nuevoRol = request.getParameter("tfRol");
        if (id == 1) {
            request.setAttribute("error", "No se puede cambiar el rol de la cuenta admin principal.");
            return;
        }
        boolean ok = dao.cambiarRol(id, nuevoRol);
        if (!ok) request.setAttribute("error", dao.getUltimoError());
        else request.setAttribute("mensaje", "Rol actualizado a " + nuevoRol + ".");
    }

    private void login(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String correo = request.getParameter("tfCorreo");
        String password = request.getParameter("tfPassword");
        Usuario u = dao.autenticar(correo, password);

        if (u != null && u.isVerificado()) {
            HttpSession session = request.getSession();
            session.setAttribute("usuario", u);
            response.sendRedirect(request.getContextPath() + "/SPanel");
        } else if (u != null) {
            request.setAttribute("error", "Tu cuenta todavia no esta verificada. Revisa el codigo que te enviamos por correo.");
            request.setAttribute("correo", correo);
            getServletContext().getRequestDispatcher("/VerificarCuenta.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Correo, contraseña o cuenta inactiva");
            getServletContext().getRequestDispatcher("/login_usuario.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException { processRequest(request, response); }
}
