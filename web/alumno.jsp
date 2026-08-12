<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.Alumno, modelos.Carrera, modelos.Usuario"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Alumnos";
    List<Alumno> lista = (List<Alumno>) request.getAttribute("lista");
    if (lista == null) lista = java.util.Collections.emptyList();
    List<Carrera> carreras = (List<Carrera>) request.getAttribute("listaCarreras");
    if (carreras == null) carreras = java.util.Collections.emptyList();
    Alumno edit = (Alumno) request.getAttribute("edit");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Alumnos - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Alumnos</div>
    <p class="page-subtitle">Alta, edicion y baja de alumnos por carrera.</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3><%= edit != null ? "Editar alumno" : "Nuevo alumno" %></h3></div>
        <div class="card-body">
            <form action="SAlumnos" method="post" class="form-grid">
                <input type="hidden" name="accion" value="<%= edit != null ? "Modificar" : "Agregar" %>">
                <% if (edit != null) { %><input type="hidden" name="tfId" value="<%= edit.getNL() %>"><% } %>
                <div class="campo">
                    <label>NL</label>
                    <input type="number" name="tfNL" value="<%= edit != null ? edit.getNL() : "" %>" <%= edit != null ? "readonly" : "required" %>>
                </div>
                <div class="campo"><label>Nombre</label><input type="text" name="tfNombre" value="<%= edit != null ? edit.getNombre() : "" %>" required></div>
                <div class="campo"><label>Ap. paterno</label><input type="text" name="tfPaterno" value="<%= edit != null ? edit.getApPaterno() : "" %>" required></div>
                <div class="campo"><label>Ap. materno</label><input type="text" name="tfMaterno" value="<%= edit != null && edit.getApMaterno() != null ? edit.getApMaterno() : "" %>"></div>
                <div class="campo"><label>Email</label><input type="email" name="tfEmail" value="<%= edit != null && edit.getEmail() != null ? edit.getEmail() : "" %>"></div>
                <div class="campo">
                    <label>Carrera</label>
                    <select name="tfIdCarrera" required>
                        <% for (Carrera c : carreras) { %>
                        <option value="<%= c.getIdCarrera() %>" <%= (edit != null && edit.getIdCarrera() == c.getIdCarrera()) ? "selected" : "" %>><%= c.getNombre() %></option>
                        <% } %>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary"><%= edit != null ? "Guardar" : "Agregar" %></button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Lista de alumnos</h3>
            <span class="contador"><%= lista != null ? lista.size() : 0 %> alumnos</span>
        </div>
        <div class="card-body tabla-wrap">
            <table id="tablaAlumnos">
                <thead><tr><th>NL</th><th>Nombre</th><th>Carrera</th><th>Email</th><th>Acciones</th></tr></thead>
                <tbody>
                    <% if (lista != null) for (Alumno a : lista) { %>
                    <tr>
                        <td data-label="NL"><%= a.getNL() %></td>
                        <td data-label="Nombre"><%= a.getNombreCompleto() %></td>
                        <td data-label="Carrera"><%= a.getNombreCarrera() %></td>
                        <td data-label="Email"><%= a.getEmail() %></td>
                        <td data-label="Acciones">
                            <div class="celda-acciones">
                                <a href="SAlumnos?accion=Editar&tfId=<%= a.getNL() %>" class="btn btn-warning btn-sm">Editar</a>
                                <form action="SAlumnos" method="post" onsubmit="return confirm('¿Eliminar este alumno?');">
                                    <input type="hidden" name="accion" value="Eliminar">
                                    <input type="hidden" name="tfId" value="<%= a.getNL() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
            <% if (lista == null || lista.isEmpty()) { %><div class="vacio">No hay alumnos registrados todavia.</div><% } %>
        </div>
    </div>
</div>
<script src="paginacion.js"></script>
<script>activarPaginacion('tablaAlumnos', 10);</script>
</body>
</html>
