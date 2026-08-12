<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.*"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Materias y plan de estudios";
    List<Materia> lista = (List<Materia>) request.getAttribute("lista");
    if (lista == null) lista = java.util.Collections.emptyList();
    List<PlanEstudios> plan = (List<PlanEstudios>) request.getAttribute("listaPlan");
    if (plan == null) plan = java.util.Collections.emptyList();
    List<Carrera> carreras = (List<Carrera>) request.getAttribute("listaCarreras");
    if (carreras == null) carreras = java.util.Collections.emptyList();
    List<Cuatrimestre> cuatris = (List<Cuatrimestre>) request.getAttribute("listaCuatrimestres");
    if (cuatris == null) cuatris = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Materias - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Materias</div>
    <p class="page-subtitle">Catalogo de materias y su ubicacion dentro del plan de estudios (malla curricular).</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3>Nueva materia (catalogo)</h3></div>
        <div class="card-body">
            <form action="SMaterias" method="post" class="form-grid">
                <input type="hidden" name="accion" value="Agregar">
                <div class="campo"><label>Nombre</label><input type="text" name="tfNombre" placeholder="Nombre" required></div>
                <div class="campo"><label>Clave</label><input type="text" name="tfClave" placeholder="DWI" required></div>
                <button type="submit" class="btn btn-primary">Agregar</button>
            </form>
            <div class="tabla-wrap" style="margin-top:16px;">
                <table>
                    <thead><tr><th>ID</th><th>Nombre</th><th>Clave</th><th></th></tr></thead>
                    <tbody>
                        <% for (Materia m : lista) { %>
                        <tr>
                            <td data-label="ID"><%= m.getIdMateria() %></td>
                            <td data-label="Nombre"><%= m.getNombre() %></td>
                            <td data-label="Clave"><%= m.getClave() %></td>
                            <td data-label="Acciones">
                                <form action="SMaterias" method="post">
                                    <input type="hidden" name="accion" value="Eliminar">
                                    <input type="hidden" name="tfId" value="<%= m.getIdMateria() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (lista == null || lista.isEmpty()) { %><div class="vacio">Sin materias registradas.</div><% } %>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-header"><h3>Plan de estudios (malla curricular)</h3></div>
        <div class="card-body">
            <form action="SMaterias" method="post" class="form-grid">
                <input type="hidden" name="accion" value="AgregarAlPlan">
                <div class="campo">
                    <label>Carrera</label>
                    <select name="tfIdCarrera" required>
                        <% for (Carrera c : carreras) { %><option value="<%= c.getIdCarrera() %>"><%= c.getNombre() %></option><% } %>
                    </select>
                </div>
                <div class="campo">
                    <label>Cuatrimestre</label>
                    <select name="tfIdCuatrimestre" required>
                        <% for (Cuatrimestre c : cuatris) { %><option value="<%= c.getIdCuatrimestre() %>"><%= c.getNumero() %>°</option><% } %>
                    </select>
                </div>
                <div class="campo" style="flex:1 1 220px;">
                    <label>Materia</label>
                    <select name="tfIdMateria" required>
                        <% for (Materia m : lista) { %><option value="<%= m.getIdMateria() %>"><%= m.getNombre() %></option><% } %>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary">Agregar al plan</button>
            </form>
            <div class="tabla-wrap" style="margin-top:16px;">
                <table>
                    <thead><tr><th>Carrera</th><th>Cuatrimestre</th><th>Materia</th><th></th></tr></thead>
                    <tbody>
                        <% for (PlanEstudios p : plan) { %>
                        <tr>
                            <td data-label="Carrera"><%= p.getNombreCarrera() %></td>
                            <td data-label="Cuatrimestre"><%= p.getNumeroCuatrimestre() %>°</td>
                            <td data-label="Materia"><%= p.getNombreMateria() %> (<%= p.getClaveMateria() %>)</td>
                            <td data-label="Acciones">
                                <form action="SMaterias" method="post">
                                    <input type="hidden" name="accion" value="QuitarDelPlan">
                                    <input type="hidden" name="tfId" value="<%= p.getIdPlan() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Quitar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (plan == null || plan.isEmpty()) { %><div class="vacio">El plan de estudios esta vacio.</div><% } %>
            </div>
        </div>
    </div>
</div>
</body>
</html>
