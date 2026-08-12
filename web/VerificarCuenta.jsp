<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Verificar cuenta - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body class="auth-page">

    <div class="auth-card">
        <div class="auth-header">
            <div class="auth-icon">
                <svg viewBox="0 0 24 24"><path d="M20 4H4a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2zm0 4-8 5-8-5V6l8 5 8-5z"/></svg>
            </div>
            <h2>Verifica tu cuenta</h2>
            <p>Te enviamos un codigo de 6 digitos a tu correo</p>
        </div>
        <div class="auth-body">
            <% if (request.getAttribute("error") != null) { %>
                <div class="auth-alert auth-alert-error"><%= request.getAttribute("error") %></div>
            <% } %>
            <% if (request.getAttribute("mensaje") != null) { %>
                <div class="auth-alert auth-alert-success"><%= request.getAttribute("mensaje") %></div>
            <% } %>

            <form action="SLogin" method="post">
                <input type="hidden" name="accion" value="VerificarCodigo">
                <input type="hidden" name="tfCorreo" value="<%= request.getAttribute("correo") != null ? request.getAttribute("correo") : request.getParameter("correo") %>">
                <div class="auth-field">
                    <label for="tfCodigo">Codigo de verificacion</label>
                    <div class="auth-input-wrap">
                        <input type="text" id="tfCodigo" name="tfCodigo" maxlength="6" placeholder="000000" required style="letter-spacing:4px; text-align:center; font-size:18px;">
                    </div>
                </div>
                <button type="submit" class="auth-submit">Verificar</button>
            </form>

            <form action="SLogin" method="post" style="margin-top:10px;">
                <input type="hidden" name="accion" value="ReenviarCodigo">
                <input type="hidden" name="tfCorreo" value="<%= request.getAttribute("correo") != null ? request.getAttribute("correo") : request.getParameter("correo") %>">
                <button type="submit" class="auth-submit" style="background-color:#64748b;">Reenviar codigo</button>
            </form>
        </div>
    </div>
</body>
</html>
