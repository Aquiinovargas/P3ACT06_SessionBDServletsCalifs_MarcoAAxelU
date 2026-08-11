<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Alumno"%>
<%@page import="modelos.Alumnos"%>
<%@page import="modelos.Periodo"%>
<%@page import="modelos.Periodos"%>
<%@page import="dao.DaoAlumno"%>

<%!
    DaoAlumno dao = new DaoAlumno();
    Alumno edit = null;
%>

<%
    edit = null;

    if (request.getAttribute("edit") != null) 
    {
        edit = (Alumno) request.getAttribute("edit");
    }

    Alumnos lista = dao.listar();

    Periodos periodos = (Periodos) request.getAttribute("listaPeriodos");
    if (periodos == null) 
    {
        periodos = new Periodos();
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

    <h2><%= (edit != null) ? "Modificar alumno" : "Registro de alumno" %></h2>

    <form method="post" action="SAlumnos">

        <input type="hidden" name="accion" id="accion" value="<%= (edit != null) ? "Modificar" : "Agregar" %>">

        <input type="hidden" name="tfNLold" id="tfNLold" value="<%= (edit != null) ? edit.getNL() : "" %>">

        <input type="text" name="tfNL" id="tfNL" value="<%= (edit != null) ? edit.getNL() : "" %>" placeholder="Numero de Lista" <%= (edit != null) ? "readonly" : "" %> required>

        <input type="text" name="tfNombre" id="tfNombre" value="<%= (edit != null) ? edit.getNombre() : "" %>" placeholder="Nombre" required>

        <input type="text" name="tfPaterno" id="tfPaterno" value="<%= (edit != null) ? edit.getApPaterno() : "" %>" placeholder="Apellido Paterno" required>

        <input type="text" name="tfMaterno" id="tfMaterno" value="<%= (edit != null) ? edit.getApMaterno() : "" %>" placeholder="Apellido Materno">

        <label style="display:block;margin:10px 0 4px;">Periodo (grado + grupo + año)</label>
        <select name="tfIdPeriodo" id="tfIdPeriodo" required>
            <option value="" disabled <%= (edit == null) ? "selected" : "" %>>Periodo...</option>
<%
    for (Periodo p : periodos.getList()) {
%>
            <option value="<%= p.getIdPeriodo() %>" <%= (edit != null && edit.getIdPeriodo() == p.getIdPeriodo()) ? "selected" : "" %>>
                <%= p.getNombre() %><%= p.isActivo() ? "" : " (cerrado)" %>
            </option>
<%
    }
%>
        </select>

        <input type="email" name="tfEmail" id="tfEmail" value="<%= (edit != null) ? edit.getEmail() : "" %>" placeholder="Correo del alumno">

        <input type="submit" id="btnAccion" value="<%= (edit != null) ? "Modificar" : "Agregar" %>">

    </form>

</div>

<h2>Lista de Alumnos</h2>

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
<script>activarPaginacion('tablaAlumnos', 10);</script>

<script src="index.js"></script>

</body>
</html>
