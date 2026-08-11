<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario"%>
<%@page import="dao.DaoAlumno"%>
<%@page import="dao.DaoMateria"%>
<%@page import="dao.DaoCalificacion"%>

<%
    Usuario u = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

    if (u == null) 
    {
        response.sendRedirect("login_usuario.jsp");
        return;
    }

    if (u.isMaestro()) 
    {
        response.sendRedirect("PanelMaestro.jsp");
        return;
    }

    if (!u.isAdmin()) 
    {
        response.sendRedirect("MisCalificaciones.jsp");
        return;
    }

    int totalAlumnos = new DaoAlumno().listar().getSize();
    int totalMaterias = new DaoMateria().listar().getSize();
    int totalCalificaciones = new DaoCalificacion().listar().getSize();

    String iniciales = "";
    if (u.getNombre() != null && !u.getNombre().isEmpty()) 
    {
        String[] partes = u.getNombre().trim().split("\\s+");
        for (String parte : partes)
        {
            if (iniciales.length() < 2 && !parte.isEmpty()) 
            {
                iniciales += Character.toUpperCase(parte.charAt(0));
            }
        }
    }
    if (iniciales.isEmpty()) 
    {
        iniciales = "PR";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Panel del Profesor - BD CON SERVLETS</title>

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="estilos.css">

    <style>
        .panel-titulo 
        {
            max-width: 950px;
            margin: 0 auto 14px auto;
            font-size: 22px;
            font-weight: 800;
            color: #1c3b6b;
        }
        .panel-alumno-card 
        {
            max-width: 950px;
            margin: 0 auto 22px auto;
            background: #ffffff;
            border-radius: 8px;
            padding: 18px 20px;
            display: flex;
            align-items: center;
            gap: 20px;
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
        }
        .avatar-alumno 
        {
            width: 72px;
            height: 72px;
            min-width: 72px;
            border-radius: 50%;
            background: linear-gradient(135deg, #e63950 0%, #f0556b 100%);
            color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 26px;
            font-weight: 700;
            letter-spacing: 1px;
        }
        .datos-alumno-grid 
        {
            display: grid;
            grid-template-columns: repeat(2, minmax(160px, 1fr));
            gap: 6px 24px;
            font-size: 13.5px;
            color: #333;
        }
        .datos-alumno-grid .etiqueta 
        {
            color: #888;
            font-size: 11px;
            text-transform: uppercase;
            letter-spacing: 0.4px;
        }
        .datos-alumno-grid .valor-dato 
        {
            font-weight: 700;
            color: #1c3b6b;
        }
        .stats-grid 
        {
            max-width: 950px;
            margin: 0 auto;
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
            gap: 16px;
        }
        .stat-card 
        {
            background: #ffffff;
            border-radius: 8px;
            padding: 18px 20px;
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
            text-align: center;
        }
        .stat-card .stat-numero 
        {
            font-size: 32px;
            font-weight: 800;
            color: #e63950;
        }
        .stat-card .stat-etiqueta 
        {
            font-size: 12.5px;
            color: #777;
            text-transform: uppercase;
            letter-spacing: 0.4px;
            margin-top: 4px;
        }
    </style>

</head>

<body>

<div class="nav-bar">
    <a href="SAlumnos" class="btn-logout">Alumnos</a>
    <a href="SMaterias" class="btn-logout">Materias</a>
    <a href="SPeriodos" class="btn-logout">Periodos</a>
    <a href="SCalifs" class="btn-logout">Calificaciones</a>
    <a href="SLogin" class="btn-logout">Usuarios</a>
    <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
</div>

<div class="panel-titulo">Panel del Profesor</div>

<div class="panel-alumno-card">

    <div class="avatar-alumno"><%= iniciales %></div>

    <div class="datos-alumno-grid">
        <div>
            <div class="etiqueta">Nombre completo</div>
            <div class="valor-dato"><%= u.getNombreCompleto() %></div>
        </div>
        <div>
            <div class="etiqueta">Correo</div>
            <div class="valor-dato"><%= u.getCorreo() %></div>
        </div>
        <div>
            <div class="etiqueta">Rol</div>
            <div class="valor-dato">Profesor (admin)</div>
        </div>
        <div>
            <div class="etiqueta">Estado de la cuenta</div>
            <div class="valor-dato"><%= u.getEstado() %></div>
        </div>
    </div>

</div>

<div class="stats-grid">

    <div class="stat-card">
        <div class="stat-numero"><%= totalAlumnos %></div>
        <div class="stat-etiqueta">Alumnos registrados</div>
    </div>

    <div class="stat-card">
        <div class="stat-numero"><%= totalMaterias %></div>
        <div class="stat-etiqueta">Materias</div>
    </div>

    <div class="stat-card">
        <div class="stat-numero"><%= totalCalificaciones %></div>
        <div class="stat-etiqueta">Calificaciones capturadas</div>
    </div>

</div>

</body>
</html>
