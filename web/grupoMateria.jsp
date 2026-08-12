<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.*"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Clases";
    List<GrupoMateria> lista = (List<GrupoMateria>) request.getAttribute("lista");
    if (lista == null) lista = java.util.Collections.emptyList();
    List<Materia> materias = (List<Materia>) request.getAttribute("listaMaterias");
    if (materias == null) materias = java.util.Collections.emptyList();
    List<Periodo> periodos = (List<Periodo>) request.getAttribute("listaPeriodos");
    if (periodos == null) periodos = java.util.Collections.emptyList();
    List<Usuario> maestros = (List<Usuario>) request.getAttribute("listaMaestros");
    if (maestros == null) maestros = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Clases - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Clases</div>
    <p class="page-subtitle">Une una materia con un periodo y asigna al maestro responsable.</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3>Nueva clase</h3></div>
        <div class="card-body">
            <form action="SGrupoMateria" method="post" class="form-grid">
                <input type="hidden" name="accion" value="Agregar">
                <div class="campo" style="flex:1 1 220px;">
                    <label>Materia</label>
                    <select name="tfIdMateria" required>
                        <% for (Materia m : materias) { %><option value="<%= m.getIdMateria() %>"><%= m.getNombre() %></option><% } %>
                    </select>
                </div>
                <div class="campo" style="flex:1 1 220px;">
                    <label>Periodo</label>
                    <select name="tfIdPeriodo" required>
                        <% for (Periodo p : periodos) { %><option value="<%= p.getIdPeriodo() %>"><%= p.getEtiqueta() %></option><% } %>
                    </select>
                </div>
                <div class="campo" style="flex:1 1 220px;">
                    <label>Maestro</label>
                    <select name="tfIdMaestro">
                        <option value="">-- sin asignar --</option>
                        <% for (Usuario m : maestros) { %><option value="<%= m.getIdUsuario() %>"><%= m.getNombreCompleto() %></option><% } %>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary">Agregar</button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Lista de clases</h3>
            <span class="contador"><%= lista != null ? lista.size() : 0 %> clases</span>
        </div>
        <div class="card-body tabla-wrap">
            <table id="tablaClases">
                <thead><tr><th>ID</th><th>Materia</th><th>Periodo</th><th>Maestro</th><th></th></tr></thead>
                <tbody>
                    <% if (lista != null) for (GrupoMateria gm : lista) { %>
                    <tr>
                        <td data-label="ID"><%= gm.getIdGrupoMateria() %></td>
                        <td data-label="Materia"><%= gm.getNombreMateria() %> (<%= gm.getClaveMateria() %>)</td>
                        <td data-label="Periodo"><%= gm.getEtiquetaPeriodo() %></td>
                        <td data-label="Maestro">
                            <% if (gm.getNombreMaestro() != null) { %>
                                <%= gm.getNombreMaestro() %>
                            <% } else { %>
                                <span class="badge badge-gris">sin asignar</span>
                            <% } %>
                        </td>
                        <td data-label="Acciones">
                            <form action="SGrupoMateria" method="post">
                                <input type="hidden" name="accion" value="Eliminar">
                                <input type="hidden" name="tfId" value="<%= gm.getIdGrupoMateria() %>">
                                <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
            <% if (lista == null || lista.isEmpty()) { %><div class="vacio">No hay clases registradas todavia.</div><% } %>
        </div>
    </div>
</div>
<script src="paginacion.js"></script>
<script>activarPaginacion('tablaClases', 10);</script>
</body>
</html>
