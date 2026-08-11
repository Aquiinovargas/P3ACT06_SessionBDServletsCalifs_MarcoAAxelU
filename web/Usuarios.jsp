<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario"%>
<%@page import="modelos.Usuarios"%>
<%@page import="dao.DaoUsuario"%>

<%!
    DaoUsuario dao = new DaoUsuario();
    Usuario edit = null;
%>

<%
    edit = null;

    
    if (request.getAttribute("edit") != null) 
    {
        edit = (Usuario) request.getAttribute("edit");
    }

    Usuarios lista = dao.listar();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Usuarios - BD CON SERVLETS</title>

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="estilos.css">

</head>

<body>

<div id="form_registro">

    <div class="nav-bar">
        <a href="SPanel" class="btn-logout">Mi Panel</a>
    <a href="SAlumnos" class="btn-logout">Alumnos</a>
        <a href="SMaterias" class="btn-logout">Materias</a>
        <a href="SPeriodos" class="btn-logout">Periodos</a>
        <a href="SCalifs" class="btn-logout">Calificaciones</a>
        <a href="SLogin" class="btn-logout">Usuarios</a>
        <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
    </div>

    <h2><%= (edit != null) ? "Modificar usuario" : "Registro de usuario" %></h2>

    <form method="post" action="SLogin">

        <input type="hidden" name="accion" id="accion" value="<%= (edit != null) ? "Modificar" : "Registrar" %>">

        <input type="hidden" name="tfId" id="tfId" value="<%= (edit != null) ? edit.getIdUsuario() : "" %>">

        <input type="text" name="tfNombre" id="tfNombre" value="<%= (edit != null) ? edit.getNombre() : "" %>" placeholder="Nombre" required>

        <input type="text" name="tfPaterno" id="tfPaterno" value="<%= (edit != null) ? edit.getApPaterno() : "" %>" placeholder="Apellido Paterno" required>

        <input type="text" name="tfMaterno" id="tfMaterno" value="<%= (edit != null) ? edit.getApMaterno() : "" %>" placeholder="Apellido Materno" required>

        <input type="email" name="tfCorreo" id="tfCorreo" value="<%= (edit != null) ? edit.getCorreo() : "" %>" placeholder="Correo (usuario)" required>

        <% if (edit == null) { %>
        <span class="pwd-wrap">
            <input type="password" name="tfPassword" id="tfPassword" placeholder="Contraseña" required>
            <button type="button" class="toggle-password" data-target="tfPassword" aria-label="Mostrar contraseña">
                <svg class="eye-on" viewBox="0 0 24 24"><path d="M12 5c-7 0-10 7-10 7s3 7 10 7 10-7 10-7-3-7-10-7zm0 12a5 5 0 110-10 5 5 0 010 10zm0-2a3 3 0 100-6 3 3 0 000 6z"/></svg>
                <svg class="eye-off" viewBox="0 0 24 24"><path d="M2.1 3.51L3.51 2.1l18.39 18.39-1.41 1.41-3.02-3.02A11.6 11.6 0 0112 19c-7 0-10-7-10-7a17.5 17.5 0 015.06-6.36L2.1 3.51zM12 7a5 5 0 014.9 6.02l-1.55-1.55a3 3 0 00-3.82-3.82L9.98 6.1A5 5 0 0112 7zm0 10a11.6 11.6 0 004.36-.84l-1.66-1.66A5 5 0 018.5 9.66L6.6 7.76A17.4 17.4 0 002 12s3 7 10 7z"/></svg>
            </button>
        </span>
        <% } %>

        <input type="submit" id="btnAccion" value="<%= (edit != null) ? "Modificar" : "Registrar" %>">

    </form>

<% if (edit == null) { %>
    <h2>Crear cuenta de maestro o admin</h2>
    <p style="max-width:1100px;margin:0 auto 10px auto;font-size:12.5px;color:#777;">
        A diferencia del registro de alumnos, esta cuenta no pide número de lista y queda
        activa de inmediato (no necesita verificar correo).
    </p>

    <form method="post" action="SLogin">

        <input type="hidden" name="accion" value="RegistrarStaff">

        <input type="text" name="tfNombre" placeholder="Nombre" required>
        <input type="text" name="tfPaterno" placeholder="Apellido Paterno" required>
        <input type="text" name="tfMaterno" placeholder="Apellido Materno" required>
        <input type="email" name="tfCorreo" placeholder="Correo (usuario)" required>
        <input type="password" name="tfPassword" placeholder="Contraseña" required>

        <label style="display:block;margin:10px 0 4px;">Rol</label>
        <select name="tfRol">
            <option value="maestro">Maestro</option>
            <option value="admin">Admin</option>
        </select>

        <input type="submit" value="Crear cuenta">

    </form>
<% } %>

</div>

<%
    String mensaje = (String) request.getAttribute("mensaje");
    if (mensaje != null) 
    {
%>
<div style="max-width:1100px;margin:0 auto 18px auto;background:#e7f7ee;border:1px solid #b7e4c7;color:#1e7a44;padding:14px 18px;border-radius:8px;font-size:13.5px;">
    <%= mensaje %>
</div>
<%
    }
%>

<h2>Lista de Usuarios</h2>

<%
    String error = (String) request.getAttribute("error");
    if (error != null) 
    {
%>
<div style="max-width:1100px;margin:0 auto 18px auto;background:#fdecea;border:1px solid #f5c2c0;color:#b3261e;padding:14px 18px;border-radius:8px;font-size:13.5px;">
    <strong>Error:</strong> <%= error %>
</div>
<%
    
    }
%>

<%= lista.mostrar() %>

<script src="paginacion.js"></script>
<script>activarPaginacion('tablaUsuarios', 10);</script>

<script src="auth.js"></script>

<script src="index.js"></script>

</body>
</html>
