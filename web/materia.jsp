<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Materia"%>
<%@page import="modelos.Materias"%>
<%@page import="modelos.Usuario"%>
<%@page import="modelos.Usuarios"%>
<%@page import="dao.DaoMateria"%>

<%!
    DaoMateria dao = new DaoMateria();
    Materia edit = null;
%>

<%
    edit = null;

    if (request.getAttribute("edit") != null) 
    {
        edit = (Materia) request.getAttribute("edit");
    }

    Materias lista = dao.listar();

    Usuarios maestros = (Usuarios) request.getAttribute("listaMaestros");
    if (maestros == null) 
    {
        maestros = new Usuarios();
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>BD CON SERVLETS</title>

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="estilos.css">

</head>

<body>

<div class="nav-bar">
    <a href="SPanel" class="btn-logout">Mi Panel</a>
    <a href="SAlumnos" class="btn-logout">Alumnos</a>
    <a href="SMaterias" class="btn-logout">Materias</a>
    <a href="SPeriodos" class="btn-logout">Periodos</a>
    <a href="SCalifs" class="btn-logout">Calificaciones</a>
    <a href="SLogin" class="btn-logout">Usuarios</a>
    <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
</div>

<div id="form_registro">

    <h2><%= (edit != null) ? "Modificar materia" : "Registro de materia" %></h2>

    <form method="post" action="SMaterias">

        <input type="hidden" name="accion" id="accion" value="<%= (edit != null) ? "Modificar" : "Agregar" %>">

        <input type="hidden" name="tfIdOld" id="tfIdOld" value="<%= (edit != null) ? edit.getIdMateria() : "" %>">

        <input type="text" name="tfNombre" id="tfNombre" value="<%= (edit != null) ? edit.getNombre() : "" %>" placeholder="Nombre de la materia" required>

        <input type="text" name="tfClave" id="tfClave" value="<%= (edit != null) ? edit.getClave() : "" %>" placeholder="Clave (ej. DDI)">

        <label style="display:block;margin:10px 0 4px;">Grado</label>
        <select name="tfGrado" id="tfGrado" required>
            <option value="9" <%= (edit != null && edit.getGrado() == 9) ? "selected" : "" %>>9no</option>
            <option value="10" <%= (edit != null && edit.getGrado() == 10) ? "selected" : "" %>>10mo</option>
        </select>

        <label style="display:block;margin:10px 0 4px;">Maestro asignado</label>
        <select name="tfIdMaestro" id="tfIdMaestro">
            <option value="">Sin asignar</option>
<%
    for (Usuario m : maestros.getList()) {
%>
            <option value="<%= m.getIdUsuario() %>" <%= (edit != null && edit.getIdUsuarioMaestro() != null && edit.getIdUsuarioMaestro() == m.getIdUsuario()) ? "selected" : "" %>>
                <%= m.getNombreCompleto() %>
            </option>
<%
    }
%>
        </select>

        <input type="submit" id="btnAccion" value="<%= (edit != null) ? "Modificar" : "Agregar" %>">

    </form>

</div>

<h2>Lista de Materias</h2>

<%
    String error = (String) request.getAttribute("error");
    if (error != null) {
%>
<div style="max-width:1100px;margin:0 auto 18px auto;background:#fdecea;border:1px solid #f5c2c0;color:#b3261e;padding:14px 18px;border-radius:8px;font-size:13.5px;">
    <strong>Error:</strong> <%= error %>
</div>
<%
    }
%>

<%= lista.mostrar() %>

<script src="paginacion.js"></script>
<script>activarPaginacion('tablaMaterias', 10);</script>

<script src="index.js"></script>

</body>
</html>
