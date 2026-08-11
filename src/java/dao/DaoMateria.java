package dao;

import conexion.ConexionMySQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import modelos.Materia;
import modelos.Materias;

public class DaoMateria 
{

    private String ultimoError;

    private static final String SELECT_BASE
            = "SELECT m.idMateria, m.nombre, m.clave, m.grado, m.idUsuarioMaestro, "
            + "       CONCAT(u.nombre,' ',u.apPaterno,' ',IFNULL(u.apMaterno,'')) AS nombreMaestro "
            + "FROM materia m "
            + "LEFT JOIN usuario u ON u.idUsuario = m.idUsuarioMaestro ";

    public String getUltimoError() 
    {
        return ultimoError;
    }

    private Materia mapear(ResultSet rs) throws SQLException 
    {

        Materia m = new Materia();

        m.setIdMateria(rs.getInt("idMateria"));
        m.setNombre(rs.getString("nombre"));
        m.setClave(rs.getString("clave"));
        m.setGrado(rs.getInt("grado"));

        int idMaestro = rs.getInt("idUsuarioMaestro");
        m.setIdUsuarioMaestro(rs.wasNull() ? null : idMaestro);
        m.setNombreMaestro(rs.getString("nombreMaestro"));

        return m;

    }

    public Materias listar() 
    {

        Materias lista = new Materias();

        String sql = SELECT_BASE + "ORDER BY m.idMateria";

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
     * Solo las materias que le pertenecen a un maestro en especifico
     * (para que un usuario con rol='maestro' solo vea/capture las
     * suyas, no las de todos).
     */
    public Materias listarPorMaestro(int idUsuarioMaestro) 
    {

        Materias lista = new Materias();

        String sql = SELECT_BASE + "WHERE m.idUsuarioMaestro = ? ORDER BY m.idMateria";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idUsuarioMaestro);

            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR POR MAESTRO: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    public boolean agregar(Materia m) 
    {

        String sql = "INSERT INTO materia(nombre,clave,grado,idUsuarioMaestro) VALUES(?,?,?,?)";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, m.getNombre());
            ps.setString(2, m.getClave());
            ps.setInt(3, m.getGrado());

            if (m.getIdUsuarioMaestro() != null) 
            {
                ps.setInt(4, m.getIdUsuarioMaestro());
            } else 
            {
                ps.setNull(4, java.sql.Types.INTEGER);
            }

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al AGREGAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean modificar(Materia m)
    {

        String sql = "UPDATE materia SET nombre=?, clave=?, grado=?, idUsuarioMaestro=? WHERE idMateria=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, m.getNombre());
            ps.setString(2, m.getClave());
            ps.setInt(3, m.getGrado());

            if (m.getIdUsuarioMaestro() != null) 
            {
                ps.setInt(4, m.getIdUsuarioMaestro());
            } else 
            {
                ps.setNull(4, java.sql.Types.INTEGER);
            }

            ps.setInt(5, m.getIdMateria());

            ps.executeUpdate();

            return true;

        } catch (SQLException e)
        {

            ultimoError = "Error al MODIFICAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean eliminar(int idMateria) 
    {

        String sql = "DELETE FROM materia WHERE idMateria=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idMateria);

            ps.executeUpdate();

            return true;

        } catch (SQLException e)
        {

            ultimoError = "Error al ELIMINAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public Materia buscar(int idMateria) 
    {

        String sql = SELECT_BASE + "WHERE m.idMateria=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {

            ps.setInt(1, idMateria);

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
