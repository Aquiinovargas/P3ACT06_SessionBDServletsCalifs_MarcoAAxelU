<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.*"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Ciclos, carreras y grupos";
    List<CicloEscolar> ciclos = (List<CicloEscolar>) request.getAttribute("listaCiclos");
    if (ciclos == null) ciclos = java.util.Collections.emptyList();
    List<Carrera> carreras = (List<Carrera>) request.getAttribute("listaCarreras");
    if (carreras == null) carreras = java.util.Collections.emptyList();
    List<Grupo> grupos = (List<Grupo>) request.getAttribute("listaGrupos");
    if (grupos == null) grupos = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Catalogos - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Ciclos escolares, carreras y grupos</div>
    <p class="page-subtitle">Catalogos base usados por periodos, planes de estudio y clases.</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3>Ciclos escolares</h3></div>
        <div class="card-body">
            <form action="SCatalogos" method="post" class="form-grid">
                <input type="hidden" name="tabla" value="ciclo">
                <input type="hidden" name="accion" value="AgregarCiclo">
                <div class="campo"><label>Nombre</label><input type="text" name="tfNombre" placeholder="2025-2026" required></div>
                <div class="campo"><label>Fecha inicio</label><input type="date" name="tfFechaInicio" required></div>
                <div class="campo"><label>Fecha fin</label><input type="date" name="tfFechaFin" required></div>
                <div class="campo campo-check"><input type="checkbox" id="ckActivoCiclo" name="tfActivo"><label for="ckActivoCiclo">Activo</label></div>
                <button type="submit" class="btn btn-primary">Agregar</button>
            </form>
            <div class="tabla-wrap" style="margin-top:16px;">
                <table>
                    <thead><tr><th>ID</th><th>Nombre</th><th>Inicio</th><th>Fin</th><th>Activo</th><th></th></tr></thead>
                    <tbody>
                        <% for (CicloEscolar c : ciclos) { %>
                        <tr>
                            <td data-label="ID"><%= c.getIdCicloEscolar() %></td>
                            <td data-label="Nombre"><%= c.getNombre() %></td>
                            <td data-label="Inicio"><%= c.getFechaInicio() %></td>
                            <td data-label="Fin"><%= c.getFechaFin() %></td>
                            <td data-label="Activo"><span class="badge <%= c.isActivo() ? "badge-verde" : "badge-gris" %>"><%= c.isActivo() ? "Si" : "No" %></span></td>
                            <td data-label="Acciones">
                                <form action="SCatalogos" method="post">
                                    <input type="hidden" name="accion" value="EliminarCiclo">
                                    <input type="hidden" name="tfId" value="<%= c.getIdCicloEscolar() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (ciclos == null || ciclos.isEmpty()) { %><div class="vacio">Sin ciclos escolares registrados.</div><% } %>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-header"><h3>Carreras</h3></div>
        <div class="card-body">
            <form action="SCatalogos" method="post" class="form-grid">
                <input type="hidden" name="accion" value="AgregarCarrera">
                <div class="campo"><label>Nombre</label><input type="text" name="tfNombre" placeholder="Nombre" required></div>
                <div class="campo"><label>Clave</label><input type="text" name="tfClave" placeholder="ISW" required></div>
                <div class="campo"><label>Cuatrimestres</label><input type="number" name="tfCuatrimestresTotal" value="9" required></div>
                <button type="submit" class="btn btn-primary">Agregar</button>
            </form>
            <div class="tabla-wrap" style="margin-top:16px;">
                <table>
                    <thead><tr><th>ID</th><th>Nombre</th><th>Clave</th><th>Cuatrimestres</th><th></th></tr></thead>
                    <tbody>
                        <% for (Carrera c : carreras) { %>
                        <tr>
                            <td data-label="ID"><%= c.getIdCarrera() %></td>
                            <td data-label="Nombre"><%= c.getNombre() %></td>
                            <td data-label="Clave"><%= c.getClave() %></td>
                            <td data-label="Cuatrimestres"><%= c.getCuatrimestresTotal() %></td>
                            <td data-label="Acciones">
                                <form action="SCatalogos" method="post">
                                    <input type="hidden" name="accion" value="EliminarCarrera">
                                    <input type="hidden" name="tfId" value="<%= c.getIdCarrera() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (carreras == null || carreras.isEmpty()) { %><div class="vacio">Sin carreras registradas.</div><% } %>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-header"><h3>Grupos</h3></div>
        <div class="card-body">
            <form action="SCatalogos" method="post" class="form-grid">
                <input type="hidden" name="accion" value="AgregarGrupo">
                <div class="campo" style="flex:0 0 100px;"><label>Letra</label><input type="text" name="tfLetra" maxlength="1" placeholder="A" required></div>
                <button type="submit" class="btn btn-primary">Agregar</button>
            </form>
            <div class="tabla-wrap" style="margin-top:16px;">
                <table>
                    <thead><tr><th>ID</th><th>Letra</th><th></th></tr></thead>
                    <tbody>
                        <% for (Grupo g : grupos) { %>
                        <tr>
                            <td data-label="ID"><%= g.getIdGrupo() %></td>
                            <td data-label="Letra"><%= g.getLetra() %></td>
                            <td data-label="Acciones">
                                <form action="SCatalogos" method="post">
                                    <input type="hidden" name="accion" value="EliminarGrupo">
                                    <input type="hidden" name="tfId" value="<%= g.getIdGrupo() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (grupos == null || grupos.isEmpty()) { %><div class="vacio">Sin grupos registrados.</div><% } %>
            </div>
            <p class="page-subtitle" style="margin-top:14px; margin-bottom:0;">El cuatrimestre (1 al 9/10) ya viene precargado desde el script SQL, no necesita alta manual.</p>
        </div>
    </div>
</div>
</body>
</html>
