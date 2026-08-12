<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.*"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Periodos e inscripciones";
    List<Periodo> lista = (List<Periodo>) request.getAttribute("lista");
    if (lista == null) lista = java.util.Collections.emptyList();
    List<CicloEscolar> ciclos = (List<CicloEscolar>) request.getAttribute("listaCiclos");
    if (ciclos == null) ciclos = java.util.Collections.emptyList();
    List<Carrera> carreras = (List<Carrera>) request.getAttribute("listaCarreras");
    if (carreras == null) carreras = java.util.Collections.emptyList();
    List<Cuatrimestre> cuatris = (List<Cuatrimestre>) request.getAttribute("listaCuatrimestres");
    if (cuatris == null) cuatris = java.util.Collections.emptyList();
    List<Grupo> grupos = (List<Grupo>) request.getAttribute("listaGrupos");
    if (grupos == null) grupos = java.util.Collections.emptyList();
    Periodo edit = (Periodo) request.getAttribute("edit");
    List<Inscripcion> inscripciones = (List<Inscripcion>) request.getAttribute("inscripciones");
    if (inscripciones == null) inscripciones = java.util.Collections.emptyList();
    List<Alumno> alumnosDisponibles = (List<Alumno>) request.getAttribute("listaAlumnos");
    if (alumnosDisponibles == null) alumnosDisponibles = java.util.Collections.emptyList();
    Integer idPeriodoIns = (Integer) request.getAttribute("idPeriodoInscripciones");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Periodos - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Periodos</div>
    <p class="page-subtitle">Cada periodo combina ciclo escolar, carrera, cuatrimestre y grupo.</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3><%= edit != null ? "Editar periodo" : "Nuevo periodo" %></h3></div>
        <div class="card-body">
            <form action="SPeriodos" method="post" class="form-grid">
                <input type="hidden" name="accion" value="<%= edit != null ? "Modificar" : "Agregar" %>">
                <% if (edit != null) { %><input type="hidden" name="tfId" value="<%= edit.getIdPeriodo() %>"><% } %>
                <div class="campo">
                    <label>Ciclo escolar</label>
                    <select name="tfIdCiclo" required>
                        <% for (CicloEscolar c : ciclos) { %>
                        <option value="<%= c.getIdCicloEscolar() %>" <%= (edit!=null && edit.getIdCicloEscolar()==c.getIdCicloEscolar())?"selected":"" %>><%= c.getNombre() %></option>
                        <% } %>
                    </select>
                </div>
                <div class="campo">
                    <label>Carrera</label>
                    <select name="tfIdCarrera" required>
                        <% for (Carrera c : carreras) { %>
                        <option value="<%= c.getIdCarrera() %>" <%= (edit!=null && edit.getIdCarrera()==c.getIdCarrera())?"selected":"" %>><%= c.getNombre() %></option>
                        <% } %>
                    </select>
                </div>
                <div class="campo">
                    <label>Cuatrimestre</label>
                    <select name="tfIdCuatrimestre" required>
                        <% for (Cuatrimestre c : cuatris) { %>
                        <option value="<%= c.getIdCuatrimestre() %>" <%= (edit!=null && edit.getIdCuatrimestre()==c.getIdCuatrimestre())?"selected":"" %>><%= c.getNumero() %>°</option>
                        <% } %>
                    </select>
                </div>
                <div class="campo">
                    <label>Grupo</label>
                    <select name="tfIdGrupo" required>
                        <% for (Grupo g : grupos) { %>
                        <option value="<%= g.getIdGrupo() %>" <%= (edit!=null && edit.getIdGrupo()==g.getIdGrupo())?"selected":"" %>><%= g.getLetra() %></option>
                        <% } %>
                    </select>
                </div>
                <div class="campo"><label>Fecha inicio</label><input type="date" name="tfFechaInicio" value="<%= edit != null ? edit.getFechaInicio() : "" %>" required></div>
                <div class="campo"><label>Fecha fin</label><input type="date" name="tfFechaFin" value="<%= edit != null ? edit.getFechaFin() : "" %>" required></div>
                <div class="campo campo-check"><input type="checkbox" id="ckActivoPeriodo" name="tfActivo" <%= (edit!=null && edit.isActivo())?"checked":"" %>><label for="ckActivoPeriodo">Activo</label></div>
                <button type="submit" class="btn btn-primary"><%= edit != null ? "Guardar" : "Agregar" %></button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Lista de periodos</h3>
            <span class="contador"><%= lista != null ? lista.size() : 0 %> periodos</span>
        </div>
        <div class="card-body tabla-wrap">
            <table id="tablaPeriodos">
                <thead><tr><th>ID</th><th>Periodo</th><th>Fechas</th><th>Activo</th><th>Acciones</th></tr></thead>
                <tbody>
                    <% if (lista != null) for (Periodo p : lista) { %>
                    <tr>
                        <td data-label="ID"><%= p.getIdPeriodo() %></td>
                        <td data-label="Periodo"><%= p.getEtiqueta() %></td>
                        <td data-label="Fechas"><%= p.getFechaInicio() %> a <%= p.getFechaFin() %></td>
                        <td data-label="Activo"><span class="badge <%= p.isActivo() ? "badge-verde" : "badge-gris" %>"><%= p.isActivo() ? "Si" : "No" %></span></td>
                        <td data-label="Acciones">
                            <div class="celda-acciones">
                                <a href="SPeriodos?accion=Editar&tfId=<%= p.getIdPeriodo() %>" class="btn btn-warning btn-sm">Editar</a>
                                <a href="SPeriodos?accion=VerInscripciones&tfIdPeriodo=<%= p.getIdPeriodo() %>" class="btn btn-neutral btn-sm">Inscripciones</a>
                                <form action="SPeriodos" method="post" onsubmit="return confirm('¿Eliminar este periodo?');">
                                    <input type="hidden" name="accion" value="Eliminar">
                                    <input type="hidden" name="tfId" value="<%= p.getIdPeriodo() %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
            <% if (lista == null || lista.isEmpty()) { %><div class="vacio">No hay periodos registrados todavia.</div><% } %>
        </div>
    </div>

    <% if (idPeriodoIns != null) { %>
    <div class="card">
        <div class="card-header"><h3>Inscripciones del periodo #<%= idPeriodoIns %></h3></div>
        <div class="card-body">
            <form action="SPeriodos" method="post" class="form-grid">
                <input type="hidden" name="accion" value="Inscribir">
                <input type="hidden" name="tfIdPeriodo" value="<%= idPeriodoIns %>">
                <div class="campo" style="flex:1 1 260px;">
                    <label>Alumno</label>
                    <select name="tfNL" required>
                        <% for (Alumno a : alumnosDisponibles) { %>
                        <option value="<%= a.getNL() %>"><%= a.getNL() %> - <%= a.getNombreCompleto() %></option>
                        <% } %>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary">Inscribir</button>
            </form>
            <div class="tabla-wrap" style="margin-top:16px;">
                <table>
                    <thead><tr><th>NL</th><th>Alumno</th><th>Fecha</th><th></th></tr></thead>
                    <tbody>
                        <% for (Inscripcion i : inscripciones) { %>
                        <tr>
                            <td data-label="NL"><%= i.getNL() %></td>
                            <td data-label="Alumno"><%= i.getNombreAlumno() %></td>
                            <td data-label="Fecha"><%= i.getFechaInscripcion() %></td>
                            <td data-label="Acciones">
                                <form action="SPeriodos" method="post">
                                    <input type="hidden" name="accion" value="Desinscribir">
                                    <input type="hidden" name="tfId" value="<%= i.getIdInscripcion() %>">
                                    <input type="hidden" name="tfIdPeriodo" value="<%= idPeriodoIns %>">
                                    <button type="submit" class="btn btn-danger btn-sm">Quitar</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (inscripciones == null || inscripciones.isEmpty()) { %><div class="vacio">Sin alumnos inscritos en este periodo.</div><% } %>
            </div>
        </div>
    </div>
    <% } %>
</div>
<script src="paginacion.js"></script>
<script>activarPaginacion('tablaPeriodos', 10);</script>
</body>
</html>
