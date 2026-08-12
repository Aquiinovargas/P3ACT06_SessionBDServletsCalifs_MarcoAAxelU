<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Registro de alumno - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body class="auth-page">

    <% if (request.getAttribute("error") != null) { %>
        <div class="auth-alert auth-alert-error"><%= request.getAttribute("error") %></div>
    <% } %>

    <div class="auth-card" style="max-width:520px;">
        <div class="auth-header">
            <div class="auth-icon">
                <svg viewBox="0 0 24 24"><path d="M12 12a5 5 0 1 0 0-10 5 5 0 0 0 0 10zm0 2c-4.4 0-8 2.7-8 6v2h11v-2.1c0-1.6.6-3.1 1.7-4.3A11 11 0 0 0 12 14z"/><path d="M19 14v3h3v2h-3v3h-2v-3h-3v-2h3v-3z"/></svg>
            </div>
            <h2>Registro de alumno</h2>
            <p>Tu numero de lista (NL) debe estar dado de alta previamente por el administrador</p>
        </div>
        <div class="auth-body">
            <form action="SLogin" method="post">
                <input type="hidden" name="accion" value="Registrar">

                <div class="auth-row">
                    <div class="auth-field">
                        <label for="tfNL">Numero de lista (NL)</label>
                        <div class="auth-input-wrap">
                            <input type="number" id="tfNL" name="tfNL" required>
                        </div>
                    </div>
                    <div class="auth-field">
                        <label for="tfCorreo">Correo</label>
                        <div class="auth-input-wrap">
                            <input type="email" id="tfCorreo" name="tfCorreo" required>
                        </div>
                    </div>
                </div>

                <div class="auth-field">
                    <label for="tfNombre">Nombre</label>
                    <div class="auth-input-wrap">
                        <input type="text" id="tfNombre" name="tfNombre" required>
                    </div>
                </div>

                <div class="auth-row">
                    <div class="auth-field">
                        <label for="tfPaterno">Apellido paterno</label>
                        <div class="auth-input-wrap">
                            <input type="text" id="tfPaterno" name="tfPaterno" required>
                        </div>
                    </div>
                    <div class="auth-field">
                        <label for="tfMaterno">Apellido materno</label>
                        <div class="auth-input-wrap">
                            <input type="text" id="tfMaterno" name="tfMaterno">
                        </div>
                    </div>
                </div>

                <div class="auth-field">
                    <label for="pwReg">Contraseña</label>
                    <div class="auth-input-wrap">
                        <input type="password" id="pwReg" name="tfPassword" placeholder="Minimo 8 caracteres" required>
                        <button type="button" class="toggle-password" data-target="pwReg" aria-label="Mostrar contraseña">
                            <svg class="eye-on" viewBox="0 0 24 24"><path d="M12 5c-5 0-9.3 3.1-11 7 1.7 3.9 6 7 11 7s9.3-3.1 11-7c-1.7-3.9-6-7-11-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7.2a2.7 2.7 0 1 0 0 5.4 2.7 2.7 0 0 0 0-5.4z"/></svg>
                            <svg class="eye-off" viewBox="0 0 24 24"><path d="m2.8 2.8-1.4 1.4L5 7.8C3.2 9.1 1.8 10.9 1 13c1.7 3.9 6 7 11 7 2 0 3.8-.5 5.4-1.3l3.4 3.4 1.4-1.4L2.8 2.8zM12 16.5c-.5 0-1-.1-1.5-.2l1.9-1.9c-.1 0-.3 0-.4 0a2.7 2.7 0 0 1-2.7-2.7c0-.1 0-.3 0-.4l1.9-1.9c-.9-.1-1.9.2-2.6.9a4.5 4.5 0 0 0 3.4 6.2zm9-3.5c-1.1 2.4-3.2 4.3-5.7 5.4l-1.6-1.6a6.7 6.7 0 0 0 3-3.8 6.7 6.7 0 0 0-2.6-3.6l-1.5-1.5C13.9 7.2 15.5 7 17 7.4 19 8.7 20.4 10.5 21 12.5z"/></svg>
                        </button>
                    </div>
                </div>

                <button type="submit" class="auth-submit">Crear cuenta</button>
            </form>
            <p class="auth-footer-link"><a href="login_usuario.jsp">Ya tengo cuenta</a></p>
        </div>
    </div>

    <script src="auth.js"></script>
</body>
</html>
