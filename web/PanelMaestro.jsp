<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.Calificacion, modelos.GrupoMateria, modelos.Usuario"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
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
    <title>Panel del maestro - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
    <div class="topbar">
        <div class="brand">
            <div class="brand-icon"><svg viewBox="0 0 24 24"><path d="M12 2 3 6v6c0 5.2 3.4 9.6 9 11 5.6-1.4 9-5.8 9-11V6l-9-4z"/></svg></div>
            <div class="brand-text"><strong>Sistema Escolar</strong><span>Panel del maestro</span></div>
        </div>
        <div class="session-info">
            <div class="session-user">
                <strong><%= u.getNombreCompleto() %> <span class="badge-rol">Maestro</span></strong>
                <span><%= u.getCorreo() %></span>
            </div>
            <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesion</a>
        </div>
    </div>

    <div class="page-wrap">
        <% if (request.getParameter("sinPermiso") != null) { %><div class="alerta alerta-error">No tienes permiso para entrar ahi.</div><% } %>
        <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>
        <% if (request.getAttribute("mensaje") != null) { %><div class="alerta alerta-exito"><%= request.getAttribute("mensaje") %></div><% } %>

        <div class="card">
            <div class="card-header"><h3>Capturar un parcial (solo tus clases)</h3></div>
            <div class="card-body">
                <form action="SCalifs" method="post" class="form-grid">
                    <input type="hidden" name="accion" value="Guardar">
                    <div class="campo">
                        <label>NL del alumno</label>
                        <input type="number" name="tfNL" placeholder="Ej. 12" required>
                    </div>
                    <div class="campo" style="flex:1 1 260px;">
                        <label>Clase</label>
                        <select name="tfIdGrupoMateria" required>
                            <% if (clases != null) for (GrupoMateria gm : clases) { %>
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
                    <div class="campo">
                        <label>Calificacion</label>
                        <input type="number" step="0.1" min="0" max="10" name="tfCalificacion" placeholder="0 - 10" required>
                    </div>
                    <button type="submit" class="btn btn-primary">Guardar</button>
                </form>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h3>Calificaciones de tus clases</h3>
                <span class="contador"><%= lista != null ? lista.size() : 0 %> registros</span>
            </div>
            <div class="card-body tabla-wrap">
                <table id="tablaCalifs">
                    <thead>
                        <tr><th>Alumno</th><th>Materia</th><th>Periodo</th><th>P1</th><th>P2</th><th>P3</th><th>Promedio</th></tr>
                    </thead>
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
                <% if (lista == null || lista.isEmpty()) { %><div class="vacio">Aun no tienes calificaciones capturadas.</div><% } %>
            </div>
        </div>
    </div>

    <script src="paginacion.js"></script>
    <script>activarPaginacion('tablaCalifs', 10);</script>
</body>
</html>
