<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario, modelos.Alumno, modelos.Calificacion, dao.DaoCalificacion, dao.DaoAlumno, java.util.List"%>
<%
    Usuario u = (session != null) ? (Usuario) session.getAttribute("usuario") : null;
    if (u == null) { response.sendRedirect("login_usuario.jsp"); return; }
    if (u.isAdmin()) { response.sendRedirect("PanelAdmin.jsp"); return; }
    if (u.isMaestro()) { response.sendRedirect("PanelMaestro.jsp"); return; }
    if (u.getNL() == null) { response.sendRedirect("Bienvenida.jsp"); return; }

    DaoAlumno daoAlumno = new DaoAlumno();
    Alumno alumno = daoAlumno.buscar(u.getNL());

    DaoCalificacion dao = new DaoCalificacion();
    dao.generarFaltantes();
    List<Calificacion> lista = dao.listarPorAlumno(u.getNL());

    double sumaPromedios = 0;
    int conteo = 0;
    if (lista != null) {
        for (Calificacion c : lista) {
            if (c.getPromedio() > 0) { sumaPromedios += c.getPromedio(); conteo++; }
        }
    }
    double promedioGeneral = conteo > 0 ? sumaPromedios / conteo : 0;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mis calificaciones - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
    <div class="topbar">
        <div class="brand">
            <div class="brand-icon"><svg viewBox="0 0 24 24"><path d="M12 2 3 6v6c0 5.2 3.4 9.6 9 11 5.6-1.4 9-5.8 9-11V6l-9-4z"/></svg></div>
            <div class="brand-text"><strong>Sistema Escolar</strong><span>Mis calificaciones</span></div>
        </div>
        <div class="session-info">
            <div class="session-user">
                <strong><%= alumno != null ? alumno.getNombreCompleto() : u.getNombreCompleto() %> <span class="badge-rol">Alumno</span></strong>
                <span>NL <%= u.getNL() %></span>
            </div>
            <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesion</a>
        </div>
    </div>

    <div class="page-wrap">
        <div class="card">
            <div class="card-header">
                <h3>Historial de calificaciones</h3>
                <span class="contador">Promedio general: <%= conteo > 0 ? String.format("%.2f", promedioGeneral) : "N/A" %></span>
            </div>
            <div class="card-body tabla-wrap">
                <table id="tablaMisCalifs">
                    <thead>
                        <tr><th>Periodo</th><th>Materia</th><th>P1</th><th>P2</th><th>P3</th><th>Promedio</th></tr>
                    </thead>
                    <tbody>
                        <% for (Calificacion c : lista) { %>
                        <tr>
                            <td data-label="Periodo"><%= c.getEtiquetaPeriodo() %></td>
                            <td data-label="Materia"><%= c.getNombreMateria() %></td>
                            <td data-label="P1"><%= c.getP1() %></td>
                            <td data-label="P2"><%= c.getP2() %></td>
                            <td data-label="P3"><%= c.getP3() %></td>
                            <td data-label="Promedio" class="promedio"><%= String.format("%.2f", c.getPromedio()) %></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% if (lista == null || lista.isEmpty()) { %><div class="vacio">Aun no tienes calificaciones registradas.</div><% } %>
            </div>
        </div>
    </div>

    <script src="paginacion.js"></script>
    <script>activarPaginacion('tablaMisCalifs', 10);</script>
</body>
</html>
