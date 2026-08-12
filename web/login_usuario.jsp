<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesion - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body class="auth-page">

    <% if (request.getParameter("sinPermiso") != null) { %>
        <div class="auth-alert auth-alert-error">No tienes permiso para entrar ahi. Inicia sesion con una cuenta autorizada.</div>
    <% } %>
    <% if (request.getParameter("verificado") != null) { %>
        <div class="auth-alert auth-alert-success">Tu cuenta ya esta verificada. Ya puedes iniciar sesion.</div>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <div class="auth-alert auth-alert-error"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="auth-card">
        <div class="auth-header">
            <div class="auth-icon">
                <svg viewBox="0 0 24 24"><path d="M12 2 3 6v6c0 5.2 3.4 9.6 9 11 5.6-1.4 9-5.8 9-11V6l-9-4zm0 2.2 7 3.1V12c0 4.2-2.7 8-7 9.3-4.3-1.3-7-5.1-7-9.3V7.3l7-3.1z"/><path d="M11 15.6 8 12.5l1.4-1.4 1.6 1.6 4.6-4.6L17 9.5z"/></svg>
            </div>
            <h2>Sistema Escolar</h2>
            <p>Inicia sesion para continuar</p>
        </div>
        <div class="auth-body">
            <form action="SLogin" method="post">
                <input type="hidden" name="accion" value="Login">

                <div class="auth-field">
                    <label for="tfCorreo">Correo</label>
                    <div class="auth-input-wrap">
                        <input type="email" id="tfCorreo" name="tfCorreo" placeholder="tucorreo@correo.com" required>
                    </div>
                </div>

                <div class="auth-field">
                    <label for="pwLogin">Contraseña</label>
                    <div class="auth-input-wrap">
                        <input type="password" id="pwLogin" name="tfPassword" placeholder="••••••••" required>
                        <button type="button" class="toggle-password" data-target="pwLogin" aria-label="Mostrar contraseña">
                            <svg class="eye-on" viewBox="0 0 24 24"><path d="M12 5c-5 0-9.3 3.1-11 7 1.7 3.9 6 7 11 7s9.3-3.1 11-7c-1.7-3.9-6-7-11-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7.2a2.7 2.7 0 1 0 0 5.4 2.7 2.7 0 0 0 0-5.4z"/></svg>
                            <svg class="eye-off" viewBox="0 0 24 24"><path d="m2.8 2.8-1.4 1.4L5 7.8C3.2 9.1 1.8 10.9 1 13c1.7 3.9 6 7 11 7 2 0 3.8-.5 5.4-1.3l3.4 3.4 1.4-1.4L2.8 2.8zM12 16.5c-.5 0-1-.1-1.5-.2l1.9-1.9c-.1 0-.3 0-.4 0a2.7 2.7 0 0 1-2.7-2.7c0-.1 0-.3 0-.4l1.9-1.9c-.9-.1-1.9.2-2.6.9a4.5 4.5 0 0 0 3.4 6.2zm9-3.5c-1.1 2.4-3.2 4.3-5.7 5.4l-1.6-1.6a6.7 6.7 0 0 0 3-3.8 6.7 6.7 0 0 0-2.6-3.6l-1.5-1.5C13.9 7.2 15.5 7 17 7.4 19 8.7 20.4 10.5 21 12.5z"/></svg>
                        </button>
                    </div>
                </div>

                <button type="submit" class="auth-submit">Entrar</button>
            </form>
            <p class="auth-footer-link">¿Eres alumno y no tienes cuenta? <a href="reg_usuario.jsp">Registrate aqui</a></p>
        </div>
    </div>

    <script src="auth.js"></script>
</body>
</html>
