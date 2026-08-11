<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Periodo"%>
<%@page import="modelos.Periodos"%>
<%@page import="dao.DaoPeriodo"%>

<%!
    DaoPeriodo dao = new DaoPeriodo();
    Periodo edit = null;
%>

<%
    edit = null;

    if (request.getAttribute("edit") != null) 
    {
        edit = (Periodo) request.getAttribute("edit");
    }

    Periodos lista = dao.listar();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Periodos - BD CON SERVLETS</title>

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

    <h2><%= (edit != null) ? "Modificar periodo" : "Nuevo periodo (cuatrimestre)" %></h2>

    <form method="post" action="SPeriodos">

        <input type="hidden" name="accion" id="accion" value="<%= (edit != null) ? "Modificar" : "Agregar" %>">

        <input type="hidden" name="tfIdOld" id="tfIdOld" value="<%= (edit != null) ? edit.getIdPeriodo() : "" %>">

        <input type="text" name="tfNombre" id="tfNombre" value="<%= (edit != null) ? edit.getNombre() : "" %>" placeholder="Nombre (ej. 9no A - Mayo a Julio 2026)" required>

        <label style="display:block;margin:10px 0 4px;">Grado</label>
        <select name="tfGrado" id="tfGrado" required>
            <option value="9" <%= (edit != null && edit.getGrado() == 9) ? "selected" : "" %>>9no</option>
            <option value="10" <%= (edit != null && edit.getGrado() == 10) ? "selected" : "" %>>10mo</option>
        </select>

        <input type="text" name="tfGrupo" id="tfGrupo" value="<%= (edit != null) ? edit.getGrupo() : "" %>" placeholder="Grupo (ej. A)" maxlength="1" required>

        <input type="number" name="tfAnio" id="tfAnio" value="<%= (edit != null) ? edit.getAnio() : "" %>" placeholder="Año (ej. 2026)" required>

        <label style="display:block;margin:10px 0 4px;">Fecha de inicio</label>
        <input type="date" name="tfFechaInicio" id="tfFechaInicio" value="<%= (edit != null) ? edit.getFechaInicio() : "" %>" required>

        <label style="display:block;margin:10px 0 4px;">Fecha de fin</label>
        <input type="date" name="tfFechaFin" id="tfFechaFin" value="<%= (edit != null) ? edit.getFechaFin() : "" %>" required>

<%
    if (edit == null) {
%>
        <label style="display:block;margin:10px 0 4px;">
            <input type="checkbox" name="tfActivo" id="tfActivo" value="1"> Marcar como activo desde ya
        </label>
<%
    }
%>

        <input type="submit" id="btnAccion" value="<%= (edit != null) ? "Modificar" : "Agregar" %>">

    </form>

    <p style="max-width:1100px;margin:6px auto 0 auto;font-size:12.5px;color:#777;">
        Solo puede haber un periodo activo por grado+grupo a la vez: al activar uno, cualquier
        otro periodo del mismo grado y grupo se desactiva automaticamente. Las materias de un
        grado solo se pueden calificar mientras el alumno este en un periodo activo de ese mismo grado.
    </p>

</div>

<h2>Lista de Periodos</h2>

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
<script>activarPaginacion('tablaPeriodos', 10);</script>

<script src="index.js"></script>

</body>
</html>
