<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario"%>
<%@page import="modelos.Materias"%>
<%@page import="dao.DaoMateria"%>
<%@page import="dao.DaoCalificacion"%>

<%
    Usuario u = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

    if (u == null) 
    {
        response.sendRedirect("login_usuario.jsp");
        return;
    }

    if (u.isAdmin()) 
    {
        response.sendRedirect("PanelProfesor.jsp");
        return;
    }

    if (!u.isMaestro()) 
    {
        response.sendRedirect("MisCalificaciones.jsp");
        return;
    }

    Materias misMaterias = new DaoMateria().listarPorMaestro(u.getIdUsuario());
    int totalCalificaciones = new DaoCalificacion().listar(null, u.getIdUsuario()).getSize();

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
        iniciales = "MA";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Panel del Maestro - BD CON SERVLETS</title>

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
            background: linear-gradient(135deg, #2c6ee6 0%, #55a0f0 100%);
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
            color: #2c6ee6;
        }
        .stat-card .stat-etiqueta 
        {
            font-size: 12.5px;
            color: #777;
            text-transform: uppercase;
            letter-spacing: 0.4px;
            margin-top: 4px;
        }
        .lista-materias 
        {
            max-width: 950px;
            margin: 22px auto 0 auto;
            background: #ffffff;
            border-radius: 8px;
            padding: 18px 20px;
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
        }
        .lista-materias li 
        {
            padding: 8px 0;
            border-bottom: 1px solid #eee;
            font-size: 13.5px;
        }
        .lista-materias li:last-child 
        {
            border-bottom: none;
        }
    </style>

</head>

<body>

<div class="nav-bar">
    <a href="SPanel" class="btn-logout">Mi Panel</a>
    <a href="SCalifs" class="btn-logout">Calificaciones</a>
    <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
</div>

<div class="panel-titulo">Panel del Maestro</div>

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
            <div class="valor-dato">Maestro</div>
        </div>
        <div>
            <div class="etiqueta">Estado de la cuenta</div>
            <div class="valor-dato"><%= u.getEstado() %></div>
        </div>
    </div>

</div>

<div class="stats-grid">

    <div class="stat-card">
        <div class="stat-numero"><%= misMaterias.getSize() %></div>
        <div class="stat-etiqueta">Materias asignadas</div>
    </div>

    <div class="stat-card">
        <div class="stat-numero"><%= totalCalificaciones %></div>
        <div class="stat-etiqueta">Calificaciones capturadas</div>
    </div>

</div>

<div class="lista-materias">
    <h3 style="margin-top:0;color:#1c3b6b;">Mis materias</h3>
<%
    if (misMaterias.getSize() == 0) {
%>
    <p style="font-size:13px;color:#b3261e;">Todavía no tienes materias asignadas. Pídele al admin que te asigne una desde la sección de Materias.</p>
<%
    } else {
%>
    <ul style="list-style:none;padding:0;margin:0;">
<%
        for (modelos.Materia m : misMaterias.getList()) {
%>
        <li><strong><%= m.getNombre() %></strong> — <%= m.getGradoTexto() %> (<%= m.getClave() %>)</li>
<%
        }
%>
    </ul>
    <div style="margin-top:14px;">
        <a href="SCalifs" class="btn-logout" style="text-decoration:none;">Ir a capturar calificaciones →</a>
    </div>
<%
    }
%>
</div>

</body>
</html>
