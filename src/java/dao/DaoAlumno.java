package dao;

import conexion.ConexionMySQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelos.Alumno;
import modelos.Alumnos;

public class DaoAlumno 
{

    private String ultimoError;

    private static final String SELECT_BASE
            = "SELECT a.NL, a.nombre, a.apPaterno, a.apMaterno, a.idPeriodo, a.email, "
            + "       p.nombre AS nombrePeriodo, p.grado AS grado, p.grupo AS grupo, p.anio AS anio, p.activo AS periodoActivo "
            + "FROM alumno a "
            + "JOIN periodo p ON p.idPeriodo = a.idPeriodo ";

    public String getUltimoError() 
    {
        return ultimoError;
    }

    private Alumno mapear(ResultSet rs) throws SQLException 
    {

        Alumno a = new Alumno();

        a.setNL(rs.getInt("NL"));
        a.setNombre(rs.getString("nombre"));
        a.setApPaterno(rs.getString("apPaterno"));
        a.setApMaterno(rs.getString("apMaterno"));
        a.setIdPeriodo(rs.getInt("idPeriodo"));
        a.setEmail(rs.getString("email"));
        a.setNombrePeriodo(rs.getString("nombrePeriodo"));
        a.setGrado(rs.getInt("grado"));
        a.setGrupo(rs.getString("grupo"));
        a.setAnio(rs.getInt("anio"));
        a.setPeriodoActivo(rs.getBoolean("periodoActivo"));

        return a;

    }

    public Alumnos listar() 
    {

        Alumnos lista = new Alumnos();

        String sql = SELECT_BASE + "ORDER BY a.NL";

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
     * Alumnos que actualmente estan inscritos en un periodo en
     * especifico (para poder ver, por ejemplo, solo el 9no A del
     * 2025 aunque ya no sea el periodo activo).
     */
    public Alumnos listarPorPeriodo(int idPeriodo) 
    {

        Alumnos lista = new Alumnos();

        String sql = SELECT_BASE + "WHERE a.idPeriodo = ? ORDER BY a.NL";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idPeriodo);

            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR POR PERIODO: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    public boolean agregar(Alumno a)
    {

        String sql = "INSERT INTO alumno(NL,nombre,apPaterno,apMaterno,idPeriodo,email) VALUES(?,?,?,?,?,?)";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, a.getNL());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getApPaterno());
            ps.setString(4, a.getApMaterno());
            ps.setInt(5, a.getIdPeriodo());
            ps.setString(6, a.getEmail());

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al AGREGAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean modificar(int nlOld, Alumno a) 
    {

        String sql = "UPDATE alumno SET NL=?, nombre=?, apPaterno=?, apMaterno=?, idPeriodo=?, email=? WHERE NL=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, a.getNL());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getApPaterno());
            ps.setString(4, a.getApMaterno());
            ps.setInt(5, a.getIdPeriodo());
            ps.setString(6, a.getEmail());
            ps.setInt(7, nlOld);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al MODIFICAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean eliminar(int nl) 
    {

        String sql = "DELETE FROM alumno WHERE NL=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, nl);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al ELIMINAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public Alumno buscar(int nl) 
    {

        String sql = SELECT_BASE + "WHERE a.NL=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {

            ps.setInt(1, nl);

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

}
