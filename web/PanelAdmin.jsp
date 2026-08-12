<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario"%>
<% Usuario u = (Usuario) session.getAttribute("usuario"); %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Panel del administrador - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
    <div class="topbar">
        <div class="brand">
            <div class="brand-icon"><svg viewBox="0 0 24 24"><path d="M12 2 3 6v6c0 5.2 3.4 9.6 9 11 5.6-1.4 9-5.8 9-11V6l-9-4z"/></svg></div>
            <div class="brand-text"><strong>Sistema Escolar</strong><span>Panel del administrador</span></div>
        </div>
        <div class="session-info">
            <div class="session-user">
                <strong><%= u.getNombreCompleto() %> <span class="badge-rol">Admin</span></strong>
                <span><%= u.getCorreo() %></span>
            </div>
            <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesion</a>
        </div>
    </div>

    <div class="page-wrap">
        <div class="page-title">Panel de administracion</div>
        <p class="page-subtitle">Administra usuarios, alumnos, catalogos, periodos, materias, clases y calificaciones.</p>

        <div class="dashboard-grid">
            <a class="dashboard-item" href="SLogin">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M16 11c1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3 1.34 3 3 3zm-8 0c1.66 0 3-1.34 3-3S9.66 5 8 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5C15 14.17 10.33 13 8 13zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg></div>
                <strong>Usuarios (staff)</strong>
                <span>Crea cuentas de maestro/admin, valida cuentas y cambia roles o estado.</span>
            </a>
            <a class="dashboard-item" href="SAlumnos">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M12 12a5 5 0 1 0 0-10 5 5 0 0 0 0 10zm0 2c-4.4 0-8 2.7-8 6v2h16v-2c0-3.3-3.6-6-8-6z"/></svg></div>
                <strong>Alumnos</strong>
                <span>Alta, edicion y baja de alumnos por carrera.</span>
            </a>
            <a class="dashboard-item" href="SCatalogos">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M4 4h7v7H4V4zm9 0h7v7h-7V4zM4 13h7v7H4v-7zm9 0h7v7h-7v-7z"/></svg></div>
                <strong>Ciclos, carreras y grupos</strong>
                <span>Catalogos base: ciclos escolares, carreras y grupos.</span>
            </a>
            <a class="dashboard-item" href="SPeriodos">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M19 4h-1V2h-2v2H8V2H6v2H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 16H5V10h14v10z"/></svg></div>
                <strong>Periodos e inscripciones</strong>
                <span>Crea periodos por cuatrimestre e inscribe alumnos.</span>
            </a>
            <a class="dashboard-item" href="SMaterias">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20V2H6.5A2.5 2.5 0 0 0 4 4.5v15zM6.5 19H20v2H6.5A2.5 2.5 0 0 1 4 19.5V19h2.5z"/></svg></div>
                <strong>Materias y plan de estudios</strong>
                <span>Catalogo de materias y malla curricular por carrera/cuatrimestre.</span>
            </a>
            <a class="dashboard-item" href="SGrupoMateria">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M12 3 1 9l11 6 9-4.9V17h2V9L12 3zM5 13.2V17c0 2.2 3.1 4 7 4s7-1.8 7-4v-3.8l-7 3.8-7-3.8z"/></svg></div>
                <strong>Clases</strong>
                <span>Une materia + periodo + maestro responsable.</span>
            </a>
            <a class="dashboard-item" href="SCalifs">
                <div class="icono"><svg viewBox="0 0 24 24"><path d="M19 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V5a2 2 0 0 0-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z"/></svg></div>
                <strong>Calificaciones</strong>
                <span>Consulta y captura calificaciones de cualquier clase.</span>
            </a>
        </div>
    </div>
</body>
</html>
