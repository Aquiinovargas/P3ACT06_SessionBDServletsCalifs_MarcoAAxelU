<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Calificacion"%>
<%@page import="modelos.Calificaciones"%>
<%@page import="modelos.Alumno"%>
<%@page import="modelos.Alumnos"%>
<%@page import="modelos.Materia"%>
<%@page import="modelos.Materias"%>
<%@page import="modelos.Periodo"%>
<%@page import="modelos.Periodos"%>
<%@page import="modelos.Usuario"%>

<%
    Calificacion edit = (Calificacion) request.getAttribute("edit");

    Calificaciones lista = (Calificaciones) request.getAttribute("lista");
    if (lista == null) { lista = new Calificaciones(); }

    Alumnos alumnos = (Alumnos) request.getAttribute("listaAlumnos");
    if (alumnos == null) { alumnos = new Alumnos(); }

    Materias materias = (Materias) request.getAttribute("listaMaterias");
    if (materias == null) { materias = new Materias(); }

    Periodos periodos = (Periodos) request.getAttribute("listaPeriodos");
    if (periodos == null) { periodos = new Periodos(); }

    Integer idPeriodoFiltro = (Integer) request.getAttribute("idPeriodoFiltro");

    Usuario uSesion = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
    boolean esMaestro = (uSesion != null && uSesion.isMaestro());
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
<%
    if (!esMaestro) {
%>
    <a href="SAlumnos" class="btn-logout">Alumnos</a>
    <a href="SMaterias" class="btn-logout">Materias</a>
    <a href="SPeriodos" class="btn-logout">Periodos</a>
<%
    }
%>
    <a href="SCalifs" class="btn-logout">Calificaciones</a>
<%
    if (!esMaestro) {
%>
    <a href="SLogin" class="btn-logout">Usuarios</a>
<%
    }
%>
    <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
</div>

<div id="form_registro">
<%
    if (esMaestro) {
%>
    <p style="max-width:1200px;margin:0 auto 10px auto;font-size:13px;color:#555;">
        Solo ves tus propias materias. Solo puedes capturar calificaciones de alumnos que
        estén en un periodo <strong>activo</strong> cuyo grado coincida con el de la materia.
    </p>
<%
    }

    if (materias.getSize() == 0) {
%>
    <p style="max-width:1200px;margin:0 auto 10px auto;font-size:13px;color:#b3261e;">
        <% if (esMaestro) { %>Todavía no tienes ninguna materia asignada. Pídele al admin que te asigne una en la sección de Materias.<% } else { %>Todavía no hay materias registradas.<% } %>
    </p>
<%
    }
%>

    <h2>Capturar / actualizar calificación</h2>

    <form method="post" action="SCalifs" class="form-calificacion">

        <input type="hidden" name="accion" value="Guardar">

        <select name="tfNL" id="selAlumno" required>
            <option value="" disabled <%= (edit == null) ? "selected" : "" %>>Alumno...</option>
<%
    for (Alumno a : alumnos.getList()) {
%>
            <option value="<%= a.getNL() %>" <%= (edit != null && edit.getNL() == a.getNL()) ? "selected" : "" %>>
                <%= a.getNombreCompleto() %> - <%= a.getNombrePeriodo() %>
            </option>
<%
    }
%>
        </select>

        <select name="tfIdMateria" id="selMateria" required>
            <option value="" disabled <%= (edit == null) ? "selected" : "" %>>Materia...</option>
<%
    for (Materia m : materias.getList()) {
%>
            <option value="<%= m.getIdMateria() %>" <%= (edit != null && edit.getIdMateria() == m.getIdMateria()) ? "selected" : "" %>>
                <%= m.getNombre() %> (<%= m.getGradoTexto() %>)
            </option>
<%
    }
%>
        </select>

        <select name="tfParcial" id="selParcial" required>
            <option value="1">Parcial 1</option>
            <option value="2">Parcial 2</option>
            <option value="3">Parcial 3</option>
        </select>

        <input type="number" step="0.01" min="0" max="10" name="tfCalificacion" id="tfCalificacion" placeholder="Calificación" required>

        <input type="submit" value="Guardar calificación">

    </form>

</div>

<script>
    const calificacionesMapa = 
            {
<%
    boolean primero = true;
    for (Calificacion c : lista.getList()) 
    {
        if (!primero) 
        {
%>,
<%
        }
        primero = false;
%>
        "<%= c.getNL() %>_<%= c.getIdMateria() %>": { p1: <%= c.getP1() %>, p2: <%= c.getP2() %>, p3: <%= c.getP3() %> }
<%
    }
%>
    };

    function autocompletarParcial() 
    {
        const nl = document.getElementById('selAlumno').value;
        const idMateria = document.getElementById('selMateria').value;
        const parcial = document.getElementById('selParcial').value;
        const campo = document.getElementById('tfCalificacion');

        if (!nl || !idMateria || !parcial) 
        {
            return;
        }

        const datos = calificacionesMapa[nl + '_' + idMateria];

        if (!datos) 
        {
            campo.value = '';
            return;
        }

        if (parcial === '1') 
        {
            campo.value = datos.p1;
        } else if (parcial === '2') 
        {
            campo.value = datos.p2;
        } else {
            campo.value = datos.p3;
        }
    }

    document.getElementById('selAlumno').addEventListener('change', autocompletarParcial);
    document.getElementById('selMateria').addEventListener('change', autocompletarParcial);
    document.getElementById('selParcial').addEventListener('change', autocompletarParcial);

<%
    if (edit != null)
    {
%>
    autocompletarParcial();
<%
    }
%>
</script>

<%
    String mensaje = (String) request.getAttribute("mensaje");
    if (mensaje != null) 
    {
%>
<div style="max-width:1200px;margin:0 auto 18px auto;background:#e7f7ee;border:1px solid #b7e4c7;color:#1e7a44;padding:14px 18px;border-radius:8px;font-size:13.5px;">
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
<div style="max-width:1200px;margin:0 auto 18px auto;background:#fdecea;border:1px solid #f5c2c0;color:#b3261e;padding:14px 18px;border-radius:8px;font-size:13.5px;">
    <strong>Error:</strong> <%= error %>
</div>
<%
    }
%>

<div style="max-width:1200px;margin:0 auto 14px auto;">
    <form method="get" action="SCalifs" style="display:flex;gap:10px;align-items:center;">
        <label for="verPeriodo" style="font-size:13.5px;">Ver periodo:</label>
        <select name="verPeriodo" id="verPeriodo" onchange="this.form.submit()">
            <option value="">Todos los periodos</option>
<%
    for (Periodo p : periodos.getList()) {
        boolean seleccionado = (idPeriodoFiltro != null && idPeriodoFiltro == p.getIdPeriodo());
%>
            <option value="<%= p.getIdPeriodo() %>" <%= seleccionado ? "selected" : "" %>>
                <%= p.getNombre() %><%= p.isActivo() ? "" : " (cerrado)" %>
            </option>
<%
    }
%>
        </select>
    </form>
</div>

<h2>Lista de Calificaciones</h2>

<%= lista.mostrar() %>

<script src="paginacion.js"></script>
<script>activarPaginacion('tablaCalificaciones', 10);</script>

<script src="index.js"></script>

</body>
</html>
