<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body class="auth-page">

    <% if (request.getParameter("sinPermiso") != null) { %>
        <div class="auth-alert auth-alert-error">No tienes permiso para entrar ahi.</div>
    <% } %>

    <div class="auth-card">
        <div class="auth-header">
            <div class="auth-icon">
                <svg viewBox="0 0 24 24"><path d="M12 2 3 6v6c0 5.2 3.4 9.6 9 11 5.6-1.4 9-5.8 9-11V6l-9-4zm0 2.2 7 3.1V12c0 4.2-2.7 8-7 9.3-4.3-1.3-7-5.1-7-9.3V7.3l7-3.1z"/></svg>
            </div>
            <h2>Sistema Escolar</h2>
            <p>Gestion de alumnos, maestros y calificaciones</p>
        </div>
        <div class="auth-body" style="text-align:center;">
            <p style="color:#64748b; font-size:13.5px; margin-bottom:20px;">Tu cuenta aun no esta ligada a un alumno o no tiene un rol asignado. Contacta al administrador si crees que esto es un error.</p>
            <a href="login_usuario.jsp" class="auth-submit" style="display:block; text-decoration:none; box-sizing:border-box;">Iniciar sesion</a>
        </div>
    </div>
</body>
</html>
