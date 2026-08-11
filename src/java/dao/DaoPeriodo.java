package dao;

import conexion.ConexionMySQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import modelos.Periodo;
import modelos.Periodos;

public class DaoPeriodo 
{

    private String ultimoError;

    public String getUltimoError() 
    {
        return ultimoError;
    }

    private Periodo mapear(ResultSet rs) throws SQLException 
    {

        Periodo p = new Periodo();

        p.setIdPeriodo(rs.getInt("idPeriodo"));
        p.setGrado(rs.getInt("grado"));
        p.setGrupo(rs.getString("grupo"));
        p.setAnio(rs.getInt("anio"));
        p.setNombre(rs.getString("nombre"));
        p.setFechaInicio(rs.getDate("fechaInicio"));
        p.setFechaFin(rs.getDate("fechaFin"));
        p.setActivo(rs.getBoolean("activo"));

        return p;

    }

    public Periodos listar() 
    {

        Periodos lista = new Periodos();

        String sql = "SELECT * FROM periodo ORDER BY anio DESC, grado, grupo";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) 
        {

            while (rs.next()) 
            {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    /**
     * Solo los periodos marcados como activos (los cuatrimestres que
     * estan corriendo ahora mismo). Se usan para capturar alumnos
     * nuevos y para generar/capturar calificaciones.
     */
    public Periodos listarActivos() 
    {

        Periodos lista = new Periodos();

        String sql = "SELECT * FROM periodo WHERE activo = 1 ORDER BY grado, grupo";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) 
        {

            while (rs.next()) 
            {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR ACTIVOS: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    public Periodo buscar(int idPeriodo) 
    {

        String sql = "SELECT * FROM periodo WHERE idPeriodo=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) 
            {

                if (rs.next()) 
                {
                    return mapear(rs);
                }

            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al BUSCAR: " + e.getMessage();
            e.printStackTrace();

        }

        return null;

    }

    public boolean agregar(Periodo p) 
    {

        String sql = "INSERT INTO periodo(grado, grupo, anio, nombre, fechaInicio, fechaFin, activo) "
                + "VALUES(?,?,?,?,?,?,?)";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) 
        {

            ps.setInt(1, p.getGrado());
            ps.setString(2, p.getGrupo());
            ps.setInt(3, p.getAnio());
            ps.setString(4, p.getNombre());
            ps.setDate(5, p.getFechaInicio());
            ps.setDate(6, p.getFechaFin());
            ps.setBoolean(7, p.isActivo());

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al AGREGAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean modificar(Periodo p) 
    {

        String sql = "UPDATE periodo SET grado=?, grupo=?, anio=?, nombre=?, fechaInicio=?, fechaFin=? WHERE idPeriodo=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, p.getGrado());
            ps.setString(2, p.getGrupo());
            ps.setInt(3, p.getAnio());
            ps.setString(4, p.getNombre());
            ps.setDate(5, p.getFechaInicio());
            ps.setDate(6, p.getFechaFin());
            ps.setInt(7, p.getIdPeriodo());

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al MODIFICAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    /**
     * Activa este periodo y desactiva cualquier otro periodo que
     * tenga el MISMO grado+grupo (para que no queden dos periodos
     * activos a la vez del mismo grupo, ej. dos "9no A" activos).
     */
    public boolean activar(int idPeriodo) 
    {

        String sqlLeer = "SELECT grado, grupo FROM periodo WHERE idPeriodo=?";
        String sqlDesactivarHermanos = "UPDATE periodo SET activo = 0 WHERE grado=? AND grupo=? AND idPeriodo<>?";
        String sqlActivarEste = "UPDATE periodo SET activo = 1 WHERE idPeriodo=?";

        try (Connection con = ConexionMySQL.getConnection()) 
        {

            int grado;
            String grupo;

            try (PreparedStatement psLeer = con.prepareStatement(sqlLeer)) 
            {

                psLeer.setInt(1, idPeriodo);

                try (ResultSet rs = psLeer.executeQuery()) 
                {

                    if (!rs.next()) 
                    {
                        ultimoError = "Ese periodo no existe.";
                        return false;
                    }

                    grado = rs.getInt("grado");
                    grupo = rs.getString("grupo");

                }

            }

            try (PreparedStatement ps1 = con.prepareStatement(sqlDesactivarHermanos)) 
            {
                ps1.setInt(1, grado);
                ps1.setString(2, grupo);
                ps1.setInt(3, idPeriodo);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = con.prepareStatement(sqlActivarEste)) 
            {
                ps2.setInt(1, idPeriodo);
                ps2.executeUpdate();
            }

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al ACTIVAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean desactivar(int idPeriodo) 
    {

        String sql = "UPDATE periodo SET activo = 0 WHERE idPeriodo=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idPeriodo);
            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al DESACTIVAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean eliminar(int idPeriodo) 
    {

        String sql = "DELETE FROM periodo WHERE idPeriodo=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idPeriodo);
            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "No se pudo eliminar: seguramente ya tiene alumnos o calificaciones ligadas a este periodo. ("
                    + e.getMessage() + ")";
            e.printStackTrace();

            return false;

        }

    }

}
