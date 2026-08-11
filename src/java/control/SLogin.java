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
import modelos.Usuarios;
import util.EmailUtil;
import util.Seguridad;

@WebServlet(name = "SLogin", urlPatterns = {"/SLogin"})
public class SLogin extends HttpServlet 
{

    private DaoUsuario dao = new DaoUsuario();

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException 
    {

        response.setContentType("text/html;charset=UTF-8");

        Usuario edit = null;
        Usuarios lista;

        try 
        {

            String accion = request.getParameter("accion");

            if (accion == null) 
            {
                accion = "";
            }

            boolean esAccionPublica = "Registrar".equals(accion) || "VerificarCodigo".equals(accion)
                    || "ReenviarCodigo".equals(accion) || "Login".equals(accion) || "Logout".equals(accion);

            if (!esAccionPublica) 
            {

                HttpSession sesionActual = request.getSession(false);
                Usuario enSesion = (sesionActual != null) ? (Usuario) sesionActual.getAttribute("usuario") : null;

                if (enSesion == null || !enSesion.isAdmin()) 
                {

                    response.sendRedirect(request.getContextPath() + "/login_usuario.jsp?sinPermiso=1");
                    return;

                }

            }

            if ("Registrar".equals(accion)) 
            {

                String correo = request.getParameter("tfCorreo");

                if (dao.correoExiste(correo)) 
                {

                    request.setAttribute("error", "Ese correo ya esta registrado");

                    RequestDispatcher rd = getServletContext().getRequestDispatcher("/reg_usuario.jsp");
                    rd.forward(request, response);
                    return;

                } else 
                {

                    String nlTexto = request.getParameter("tfNL");

                    Usuario usuario = new Usuario();
                    usuario.setNombre(request.getParameter("tfNombre"));
                    usuario.setApPaterno(request.getParameter("tfPaterno"));
                    usuario.setApMaterno(request.getParameter("tfMaterno"));
                    usuario.setCorreo(correo);
                    usuario.setPassword(request.getParameter("tfPassword"));

                    try 
                    {
                        usuario.setNL(Integer.parseInt(nlTexto));
                    } catch (NumberFormatException nfe) 
                    {
                        request.setAttribute("error", "El numero de lista debe ser un numero valido.");
                        RequestDispatcher rd = getServletContext().getRequestDispatcher("/reg_usuario.jsp");
                        rd.forward(request, response);
                        return;
                    }

                    String codigo = Seguridad.generarCodigo();

                    boolean ok = dao.registrar(usuario, codigo);

                    if (!ok) 
                    {

                        String msg = dao.getUltimoError();
                        if (msg != null && msg.contains("foreign key")) 
                        {
                            msg = "Ese numero de lista no corresponde a ningun alumno registrado. Verifica con tu profesor.";
                        }
                        request.setAttribute("error", msg);

                        RequestDispatcher rd = getServletContext().getRequestDispatcher("/reg_usuario.jsp");
                        rd.forward(request, response);
                        return;

                    }

                    try 
                    {
                        EmailUtil.enviarCodigoVerificacion(correo, usuario.getNombre(), codigo);
                    } catch (Exception ex) 
                    {
                        // La cuenta SI quedo creada, solo fallo el envio del correo.
                        request.setAttribute("error", "Tu cuenta se creo, pero no se pudo enviar el correo (" + ex.getMessage() + "). Intenta reenviar el codigo.");
                    }

                    response.sendRedirect("VerificarCuenta.jsp?correo=" + java.net.URLEncoder.encode(correo, "UTF-8"));
                    return;

                }

            } else if ("VerificarCodigo".equals(accion)) 
            {

                String correo = request.getParameter("tfCorreo");
                String codigo = request.getParameter("tfCodigo");

                boolean ok = dao.verificarCodigo(correo, codigo);

                if (ok)
                {

                    response.sendRedirect("login_usuario.jsp?verificado=1");
                    return;

                } else 
                {

                    request.setAttribute("error", "Codigo incorrecto o ya usado");
                    request.setAttribute("correo", correo);

                    RequestDispatcher rd = getServletContext().getRequestDispatcher("/VerificarCuenta.jsp");
                    rd.forward(request, response);
                    return;

                }

            } else if ("ReenviarCodigo".equals(accion)) 
            {

                String correo = request.getParameter("tfCorreo");
                String codigo = Seguridad.generarCodigo();

                boolean ok = dao.actualizarCodigo(correo, codigo);

                if (ok) 
                {

                    try 
                    {
                        EmailUtil.enviarCodigoVerificacion(correo, "", codigo);
                        request.setAttribute("mensaje", "Te enviamos un nuevo codigo a tu correo");
                    } catch (Exception ex) {
                        request.setAttribute("error", "No se pudo enviar el correo: " + ex.getMessage());
                    }

                } else {

                    request.setAttribute("error", "Ese correo no existe o ya esta verificado");

                }

                request.setAttribute("correo", correo);

                RequestDispatcher rd = getServletContext().getRequestDispatcher("/VerificarCuenta.jsp");
                rd.forward(request, response);
                return;

            } else if ("Editar".equals(accion))
            {

                edit = dao.buscar(Integer.parseInt(request.getParameter("tfId")));
                request.setAttribute("edit", edit);

            } else if ("Modificar".equals(accion)) 
            {

                int id = Integer.parseInt(request.getParameter("tfId"));

                Usuario usuario = new Usuario();
                usuario.setNombre(request.getParameter("tfNombre"));
                usuario.setApPaterno(request.getParameter("tfPaterno"));
                usuario.setApMaterno(request.getParameter("tfMaterno"));
                usuario.setCorreo(request.getParameter("tfCorreo"));

                boolean ok = dao.modificar(id, usuario);
                if (!ok) 
                {
                    request.setAttribute("error", dao.getUltimoError());
                }

                edit = null;

            } else if ("RegistrarStaff".equals(accion)) 
            {

                String correo = request.getParameter("tfCorreo");

                if (dao.correoExiste(correo)) 
                {

                    request.setAttribute("error", "Ese correo ya esta registrado");

                } else 
                {

                    String rol = request.getParameter("tfRol");
                    if (!"admin".equals(rol) && !"maestro".equals(rol)) 
                    {
                        rol = "maestro";
                    }

                    Usuario usuario = new Usuario();
                    usuario.setNombre(request.getParameter("tfNombre"));
                    usuario.setApPaterno(request.getParameter("tfPaterno"));
                    usuario.setApMaterno(request.getParameter("tfMaterno"));
                    usuario.setCorreo(correo);
                    usuario.setPassword(request.getParameter("tfPassword"));

                    boolean ok = dao.registrarStaff(usuario, rol);

                    if (!ok) 
                    {
                        request.setAttribute("error", dao.getUltimoError());
                    } else 
                    {
                        request.setAttribute("mensaje", "Cuenta de " + rol + " creada correctamente.");
                    }

                }

            } else if ("CambiarRol".equals(accion)) 
            {

                int id = Integer.parseInt(request.getParameter("tfId"));
                String nuevoRol = request.getParameter("tfRol");

                if (id == 1) 
                {
                    request.setAttribute("error", "No se puede cambiar el rol de la cuenta admin principal.");
                } else 
                {
                    boolean ok = dao.cambiarRol(id, nuevoRol);
                    if (!ok) 
                    {
                        request.setAttribute("error", dao.getUltimoError());
                    } else 
                    {
                        request.setAttribute("mensaje", "Rol actualizado a " + nuevoRol + ".");
                    }
                }

            } else if ("CambiarEstado".equals(accion)) 
            {

                dao.cambiarEstado(Integer.parseInt(request.getParameter("tfId")));

            } else if ("Login".equals(accion)) 
            {

                String correo = request.getParameter("tfCorreo");
                String password = request.getParameter("tfPassword");

                Usuario u = dao.autenticar(correo, password);

                if (u != null && u.isVerificado()) 
                {

                    HttpSession session = request.getSession();
                    session.setAttribute("usuario", u);

                    response.sendRedirect(request.getContextPath() + "/SPanel");
                    return;

                } else if (u != null && !u.isVerificado()) 
                
                {

                    request.setAttribute("error", "Tu cuenta todavia no esta verificada. Revisa el codigo que te enviamos por correo.");
                    request.setAttribute("correo", correo);

                    RequestDispatcher rd = getServletContext().getRequestDispatcher("/VerificarCuenta.jsp");
                    rd.forward(request, response);
                    return;

                } else 
                {

                    request.setAttribute("error", "Correo, contraseña o cuenta inactiva");
                    RequestDispatcher rd = getServletContext().getRequestDispatcher("/login_usuario.jsp");
                    rd.forward(request, response);
                    return;

                }

            } else if ("Logout".equals(accion)) 
            {

                request.getSession().invalidate();
                response.sendRedirect("login_usuario.jsp");
                return;

            }

            lista = dao.listar();
            if (request.getAttribute("error") == null && dao.getUltimoError() != null) 
            {
                request.setAttribute("error", dao.getUltimoError());
            }

            request.setAttribute("lista", lista);
            request.setAttribute("edit", edit);

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/Usuarios.jsp");
            rd.forward(request, response);

        } catch (Exception ex) 
        {

            request.setAttribute("error", ex.toString());
            request.setAttribute("edit", null);

            try 
            {
                request.setAttribute("lista", dao.listar());
            } catch (Exception ignored) 
            {
            }

            RequestDispatcher rd = getServletContext().getRequestDispatcher("/Usuarios.jsp");
            rd.forward(request, response);

        }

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
        return "SLogin";
    }
}
