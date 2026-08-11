<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="modelos.Usuario"%>
<%@page import="modelos.Alumno"%>
<%@page import="modelos.Calificacion"%>
<%@page import="modelos.Calificaciones"%>
<%@page import="dao.DaoCalificacion"%>
<%@page import="dao.DaoAlumno"%>
<%@page import="java.util.ArrayList"%>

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

    if (u.isMaestro()) 
    {
        response.sendRedirect("PanelMaestro.jsp");
        return;
    }

    if (u.getNL() == null) 
    {
        response.sendRedirect("Bienvenida.jsp");
        return;
    }

    DaoAlumno daoAlumno = new DaoAlumno();
    Alumno alumno = daoAlumno.buscar(u.getNL());

    DaoCalificacion dao = new DaoCalificacion();
    Calificaciones lista = dao.listarPorAlumno(u.getNL());

    double sumaPromedios = 0;
    int materiasConDatos = 0;

    for (Calificacion c : lista.getList()) 
    {
        if (alumno != null && c.getIdPeriodo() == alumno.getIdPeriodo()) 
        {
            sumaPromedios += c.getPromedio();
            materiasConDatos++;
        }
    }

    double promedioCuatrimestral = (materiasConDatos > 0) ? (sumaPromedios / materiasConDatos) : 0;

    String iniciales = "";
    if (alumno != null && alumno.getNombre() != null && !alumno.getNombre().isEmpty()) {
        String[] partes = alumno.getNombre().trim().split("\\s+");
        for (String parte : partes) {
            if (iniciales.length() < 2 && !parte.isEmpty()) 
            {
                iniciales += Character.toUpperCase(parte.charAt(0));
            }
        }
    }
    if (iniciales.isEmpty()) 
    {
        iniciales = "AL";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Mis Calificaciones  BD CON SERVLETS</title>

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="estilos.css">

    <style>
        .boleta-wrap 
        {
            max-width: 900px;
            margin: 30px auto;
            border: 1px solid #ccc;
            border-radius: 4px;
            overflow: hidden;
            font-family: Arial, Helvetica, sans-serif;
        }
        .panel-titulo 
        {
            max-width: 900px;
            margin: 24px auto 0 auto;
            font-size: 22px;
            font-weight: 800;
            color: #1c3b6b;
            font-family: Arial, Helvetica, sans-serif;
        }
        .panel-alumno-card 
        {
            max-width: 900px;
            margin: 14px auto 0 auto;
            background: #ffffff;
            border: 1px solid #ccc;
            border-radius: 8px;
            padding: 18px 20px;
            display: flex;
            align-items: center;
            gap: 20px;
            font-family: Arial, Helvetica, sans-serif;
        }
        .avatar-alumno 
        {
            width: 72px;
            height: 72px;
            min-width: 72px;
            border-radius: 50%;
            background: linear-gradient(135deg, #1c9a56 0%, #157a44 100%);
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
        .boleta-alumno 
        {
            background: #f4f4f4;
            padding: 10px 16px;
            font-size: 14px;
            border-bottom: 1px solid #ccc;
        }
        table.boleta 
        {
            width: 100%;
            border-collapse: collapse;
            font-size: 13.5px;
        }
        table.boleta thead th 
        {
            background: #1c9a56;
            color: #fff;
            text-align: left;
            padding: 10px 12px;
            font-weight: 600;
        }
        table.boleta tbody td 
        {
            padding: 10px 12px;
            border-bottom: 1px solid #e3e3e3;
            color: #1c3b6b;
        }
        table.boleta tbody tr:nth-child(even) 
        {
            background: #fafafa;
        }
        table.boleta td.numcol, table.boleta th.numcol 
        {
            text-align: center;
        }
        .boleta-footer 
        {
            background: #1c9a56;
            color: #fff;
            padding: 12px 16px;
            font-style: italic;
            font-weight: bold;
            font-size: 15px;
        }
        .boleta-footer span.valor 
        {
            color: #d92b2b;
            font-style: normal;
        }
    </style>

</head>

<body>

<div style="text-align:right;max-width:900px;margin:20px auto 0 auto;">
    <a href="SLogin?accion=Logout" class="btn-logout">Cerrar sesión</a>
</div>

<div class="panel-titulo">Panel del Alumno</div>

<div class="panel-alumno-card">

    <div class="avatar-alumno"><%= iniciales %></div>

    <div class="datos-alumno-grid">
        <div>
            <div class="etiqueta">Nombre completo</div>
            <div class="valor-dato"><%= u.getNombreCompleto() %></div>
        </div>
        <div>
            <div class="etiqueta">Número de lista</div>
            <div class="valor-dato"><%= u.getNL() %></div>
        </div>
        <div>
            <div class="etiqueta">Grupo</div>
            <div class="valor-dato"><%= (alumno != null && alumno.getGrupo() != null) ? alumno.getGrupo() : "—" %></div>
        </div>
        <div>
            <div class="etiqueta">Correo</div>
            <div class="valor-dato"><%= u.getCorreo() %></div>
        </div>
    </div>

</div>

<div class="boleta-wrap">

    <table class="boleta">
        <thead>
            <tr>
                <th>Profesor</th>
                <th>Materias</th>
                <th>Periodo</th>
                <th class="numcol">P1</th>
                <th class="numcol">P2</th>
                <th class="numcol">P3</th>
                <th class="numcol">Cal. Cuat.</th>
            </tr>
        </thead>
        <tbody>

<%
    if (lista.getSize() == 0) 
    {
%>
            <tr>
                <td colspan="7" style="text-align:center;color:#777;padding:24px;">
                    Todavia no tienes calificaciones capturadas. Pídele a tu profesor que presione
                    "Generar registros faltantes" en Calificaciones.
                </td>
            </tr>
<%
    } else {
        for (Calificacion c : lista.getList()) 
{
%>
            <tr>
                <td><%= c.getNombreProfesor() %></td>
                <td><%= c.getNombreMateria() %></td>
                <td><%= c.getNombrePeriodo() %></td>
                <td class="numcol"><%= c.getP1() %></td>
                <td class="numcol"><%= c.getP2() %></td>
                <td class="numcol"><%= c.getP3() %></td>
                <td class="numcol"><%= String.format("%.1f", c.getPromedio()) %></td>
            </tr>
<%
        }
    }
%>

        </tbody>
    </table>

    <div class="boleta-footer">
        Promedio Cuatrimestral: <span class="valor"><%= String.format("%.2f", promedioCuatrimestral) %></span>
    </div>

</div>

</body>
</html>
