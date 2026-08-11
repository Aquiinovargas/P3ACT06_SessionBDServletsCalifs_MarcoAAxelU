<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario"%>

<%
    Usuario u = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

    if (u == null) 
    {
        response.sendRedirect("login_usuario.jsp");
        return;
    }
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

<div style="text-align:right;max-width:1100px;margin:0 auto 10px auto;">
    <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
</div>

<div id="form_registro">

    <h2>Hola, <%= u.getNombre() %></h2>

    <% if ("1".equals(request.getParameter("sinPermiso"))) { %>
    <div style="max-width:520px;margin:0 auto 18px auto;background:#fdecea;border:1px solid #f5c2c0;color:#b3261e;padding:14px 18px;border-radius:8px;font-size:13.5px;">
        Esa sección es solo para el administrador.
    </div>
    <% } %>

    <p style="text-align:center;padding:0 24px 24px 24px;">
        Ya iniciaste sesión correctamente. La vista de "Mis calificaciones"
        (donde vas a poder ver tus propias notas por materia) todavía está
        en construcción — se agregará próximamente aquí.
    </p>

</div>

</body>
</html>
