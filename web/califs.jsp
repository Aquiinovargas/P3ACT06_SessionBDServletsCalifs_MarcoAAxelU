<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.Calificacion, modelos.GrupoMateria, modelos.Usuario"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Calificaciones";
    List<Calificacion> lista = (List<Calificacion>) request.getAttribute("lista");
    if (lista == null) lista = java.util.Collections.emptyList();
    List<GrupoMateria> clases = (List<GrupoMateria>) request.getAttribute("listaGrupoMateria");
    if (clases == null) clases = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Calificaciones - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Calificaciones (todas)</div>
    <p class="page-subtitle">Como administrador puedes capturar y consultar calificaciones de cualquier clase.</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>
    <% if (request.getAttribute("mensaje") != null) { %><div class="alerta alerta-exito"><%= request.getAttribute("mensaje") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3>Capturar un parcial</h3></div>
        <div class="card-body">
            <form action="SCalifs" method="post" class="form-grid">
                <input type="hidden" name="accion" value="Guardar">
                <div class="campo"><label>NL alumno</label><input type="number" name="tfNL" placeholder="Ej. 12" required></div>
                <div class="campo" style="flex:1 1 260px;">
                    <label>Clase</label>
                    <select name="tfIdGrupoMateria" required>
                        <% for (GrupoMateria gm : clases) { %>
                        <option value="<%= gm.getIdGrupoMateria() %>"><%= gm.getNombreMateria() %> - <%= gm.getEtiquetaPeriodo() %></option>
                        <% } %>
                    </select>
                </div>
                <div class="campo">
                    <label>Parcial</label>
                    <select name="tfParcial" required>
                        <option value="1">Parcial 1</option>
                        <option value="2">Parcial 2</option>
                        <option value="3">Parcial 3</option>
                    </select>
                </div>
                <div class="campo"><label>Calificacion</label><input type="number" step="0.1" min="0" max="10" name="tfCalificacion" placeholder="0 - 10" required></div>
                <button type="submit" class="btn btn-primary">Guardar</button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Todas las calificaciones</h3>
            <span class="contador"><%= lista != null ? lista.size() : 0 %> registros</span>
        </div>
        <div class="card-body tabla-wrap">
            <table id="tablaCalifsAdmin">
                <thead><tr><th>Alumno</th><th>Materia</th><th>Periodo</th><th>P1</th><th>P2</th><th>P3</th><th>Promedio</th></tr></thead>
                <tbody>
                    <% if (lista != null) for (Calificacion c : lista) { %>
                    <tr>
                        <td data-label="Alumno"><%= c.getNombreAlumno() %></td>
                        <td data-label="Materia"><%= c.getNombreMateria() %></td>
                        <td data-label="Periodo"><%= c.getEtiquetaPeriodo() %></td>
                        <td data-label="P1"><%= c.getP1() %></td>
                        <td data-label="P2"><%= c.getP2() %></td>
                        <td data-label="P3"><%= c.getP3() %></td>
                        <td data-label="Promedio" class="promedio"><%= String.format("%.2f", c.getPromedio()) %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
            <% if (lista == null || lista.isEmpty()) { %><div class="vacio">No hay calificaciones capturadas todavia.</div><% } %>
        </div>
    </div>
</div>
<script src="paginacion.js"></script>
<script>activarPaginacion('tablaCalifsAdmin', 15);</script>
</body>
</html>
