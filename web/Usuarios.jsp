<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelos.Usuario"%>
<%
    Usuario u = (Usuario) session.getAttribute("usuario");
    String tituloSeccion = "Usuarios (staff)";
    List<Usuario> lista = (List<Usuario>) request.getAttribute("lista");
    if (lista == null) lista = java.util.Collections.emptyList();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Usuarios - Sistema Escolar</title>
    <link rel="stylesheet" href="estilos.css">
</head>
<body>
<%@include file="inc_topbar_admin.jspf" %>
<div class="page-wrap">
    <a href="PanelAdmin.jsp" class="back-link">&larr; Volver al panel</a>
    <div class="page-title">Usuarios (staff)</div>
    <p class="page-subtitle">Crea cuentas de maestro o administrador, valida cuentas nuevas y administra roles/estado.</p>

    <% if (request.getAttribute("error") != null) { %><div class="alerta alerta-error"><%= request.getAttribute("error") %></div><% } %>
    <% if (request.getAttribute("mensaje") != null) { %><div class="alerta alerta-exito"><%= request.getAttribute("mensaje") %></div><% } %>

    <div class="card">
        <div class="card-header"><h3>Nueva cuenta de staff</h3></div>
        <div class="card-body">
            <form action="SLogin" method="post" class="form-grid">
                <input type="hidden" name="accion" value="RegistrarStaff">
                <div class="campo"><label>Nombre</label><input type="text" name="tfNombre" required></div>
                <div class="campo"><label>Ap. paterno</label><input type="text" name="tfPaterno" required></div>
                <div class="campo"><label>Ap. materno</label><input type="text" name="tfMaterno"></div>
                <div class="campo"><label>Correo</label><input type="email" name="tfCorreo" required></div>
                <div class="campo"><label>Contraseña</label><input type="password" name="tfPassword" required></div>
                <div class="campo">
                    <label>Rol</label>
                    <select name="tfRol">
                        <option value="maestro">Maestro</option>
                        <option value="admin">Admin</option>
                    </select>
                </div>
                <button type="submit" class="btn btn-primary">Crear</button>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h3>Lista de usuarios</h3>
            <span class="contador"><%= lista != null ? lista.size() : 0 %> usuarios</span>
        </div>
        <div class="card-body tabla-wrap">
            <table id="tablaUsuarios">
                <thead>
                    <tr><th>ID</th><th>Nombre</th><th>Correo</th><th>Rol</th><th>Estado</th><th>Verificado</th><th>Acciones</th></tr>
                </thead>
                <tbody>
                    <% if (lista != null) for (Usuario us : lista) { %>
                    <tr>
                        <td data-label="ID"><%= us.getIdUsuario() %></td>
                        <td data-label="Nombre"><%= us.getNombreCompleto() %></td>
                        <td data-label="Correo"><%= us.getCorreo() %></td>
                        <td data-label="Rol"><span class="badge badge-azul"><%= us.getNombreRol() %></span></td>
                        <td data-label="Estado">
                            <span class="badge <%= "activo".equalsIgnoreCase(us.getEstado()) ? "badge-verde" : "badge-roja" %>"><%= us.getEstado() %></span>
                        </td>
                        <td data-label="Verificado">
                            <span class="badge <%= us.isVerificado() ? "badge-verde" : "badge-gris" %>"><%= us.isVerificado() ? "Si" : "No" %></span>
                        </td>
                        <td data-label="Acciones">
                            <div class="celda-acciones">
                                <% if (!us.isVerificado()) { %>
                                <form action="SLogin" method="post">
                                    <input type="hidden" name="accion" value="ValidarCuenta">
                                    <input type="hidden" name="tfId" value="<%= us.getIdUsuario() %>">
                                    <button type="submit" class="btn btn-success btn-sm">Validar cuenta</button>
                                </form>
                                <% } %>
                                <form action="SLogin" method="post">
                                    <input type="hidden" name="accion" value="CambiarEstado">
                                    <input type="hidden" name="tfId" value="<%= us.getIdUsuario() %>">
                                    <button type="submit" class="btn btn-warning btn-sm">Activar/Desactivar</button>
                                </form>
                                <% if (us.getIdUsuario() != 1) { %>
                                <form action="SLogin" method="post" class="celda-acciones">
                                    <input type="hidden" name="accion" value="CambiarRol">
                                    <input type="hidden" name="tfId" value="<%= us.getIdUsuario() %>">
                                    <select name="tfRol">
                                        <option value="maestro">maestro</option>
                                        <option value="admin">admin</option>
                                        <option value="estudiante">estudiante</option>
                                    </select>
                                    <button type="submit" class="btn btn-neutral btn-sm">Cambiar rol</button>
                                </form>
                                <% } %>
                            </div>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
            <% if (lista == null || lista.isEmpty()) { %><div class="vacio">No hay usuarios registrados todavia.</div><% } %>
        </div>
    </div>
</div>
<script src="paginacion.js"></script>
<script>activarPaginacion('tablaUsuarios', 10);</script>
</body>
</html>
