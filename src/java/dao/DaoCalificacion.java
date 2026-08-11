package dao;

import conexion.ConexionMySQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelos.Calificacion;
import modelos.Calificaciones;

public class DaoCalificacion 
{

    private String ultimoError;
    private int generadas; 

    public String getUltimoError()
    {
        return ultimoError;
    }

    public int getGeneradas() 
    {
        return generadas;
    }

    /**
     * Genera las calificaciones (en 0) que falten, PERO solo para
     * combinaciones donde el grado de la materia coincide con el
     * grado del periodo ACTIVO en el que esta inscrito cada alumno.
     * Asi, si un alumno esta en un periodo de 9no, jamas se le
     * generan calificaciones de una materia de 10mo (y viceversa).
     */
    public boolean generarFaltantes() {

        String sql
                = "INSERT INTO calificacion (NL, idMateria, idPeriodo, p1, p2, p3) "
                + "SELECT a.NL, m.idMateria, a.idPeriodo, 0, 0, 0 "
                + "FROM alumno a "
                + "JOIN periodo p ON p.idPeriodo = a.idPeriodo AND p.activo = 1 "
                + "JOIN materia m ON m.grado = p.grado "
                + "WHERE NOT EXISTS (\n"
                + "    SELECT 1 FROM calificacion c \n"
                + "    WHERE c.NL = a.NL AND c.idMateria = m.idMateria AND c.idPeriodo = a.idPeriodo\n"
                + ")";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            generadas = ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al GENERAR FALTANTES: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    private static final String SELECT_BASE
            = "SELECT c.idCalificacion, c.NL, c.idMateria, c.idPeriodo, c.p1, c.p2, c.p3, \n"
            + "       CONCAT(a.nombre,' ',a.apPaterno,' ',IFNULL(a.apMaterno,'')) AS nombreAlumno, \n"
            + "       m.nombre AS nombreMateria, \n"
            + "       CONCAT(u.nombre,' ',u.apPaterno,' ',IFNULL(u.apMaterno,'')) AS nombreProfesor, \n"
            + "       p.nombre AS nombrePeriodo \n"
            + "FROM calificacion c \n"
            + "JOIN alumno a  ON a.NL = c.NL \n"
            + "JOIN materia m ON m.idMateria = c.idMateria \n"
            + "JOIN periodo p ON p.idPeriodo = c.idPeriodo \n"
            + "LEFT JOIN usuario u ON u.idUsuario = m.idUsuarioMaestro \n";

    private Calificacion mapear(ResultSet rs) throws SQLException 
    {

        Calificacion c = new Calificacion();

        c.setIdCalificacion(rs.getInt("idCalificacion"));
        c.setNL(rs.getInt("NL"));
        c.setIdMateria(rs.getInt("idMateria"));
        c.setIdPeriodo(rs.getInt("idPeriodo"));
        c.setP1(rs.getDouble("p1"));
        c.setP2(rs.getDouble("p2"));
        c.setP3(rs.getDouble("p3"));
        c.setNombreAlumno(rs.getString("nombreAlumno"));
        c.setNombreMateria(rs.getString("nombreMateria"));
        c.setNombreProfesor(rs.getString("nombreProfesor"));
        c.setNombrePeriodo(rs.getString("nombrePeriodo"));

        return c;

    }

    public Calificaciones listarPorAlumno(int nl) 
    {

        Calificaciones lista = new Calificaciones();

        String sql = SELECT_BASE + "WHERE c.NL = ? ORDER BY p.idPeriodo DESC, m.idMateria";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, nl);

            try (ResultSet rs = ps.executeQuery()) 
            {

                while (rs.next()) 
                {
                    lista.add(mapear(rs));
                }

            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR POR ALUMNO: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    /**
     * Listado completo, opcionalmente filtrado por periodo y/o por
     * el maestro dueño de la materia (para que un usuario con
     * rol='maestro' solo vea las calificaciones de SUS materias).
     * Pasa null en cualquiera de los dos para no filtrar por ese criterio.
     */
    public Calificaciones listar(Integer idPeriodo, Integer idUsuarioMaestro) 
    {

        Calificaciones lista = new Calificaciones();

        String sql = SELECT_BASE + "WHERE 1=1 ";
        if (idPeriodo != null) 
        {
            sql += "AND c.idPeriodo = ? ";
        }
        if (idUsuarioMaestro != null) 
        {
            sql += "AND m.idUsuarioMaestro = ? ";
        }
        sql += "ORDER BY c.NL, m.idMateria";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            int idx = 1;
            if (idPeriodo != null) 
            {
                ps.setInt(idx++, idPeriodo);
            }
            if (idUsuarioMaestro != null) 
            {
                ps.setInt(idx++, idUsuarioMaestro);
            }

            try (ResultSet rs = ps.executeQuery()) 
            {
                while (rs.next()) 
                {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    public Calificaciones listar() 
    {
        return listar(null, null);
    }

    public Calificacion buscar(int idCalificacion) 
    {

        String sql = SELECT_BASE + "WHERE c.idCalificacion = ?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idCalificacion);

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

    /**
     * Valida que se pueda capturar/editar una calificacion de este
     * alumno + esta materia, ANTES de tocar la base de datos:
     *   1) El alumno debe estar en un periodo ACTIVO.
     *   2) El grado de la materia debe coincidir con el grado del
     *      periodo del alumno (no se mezclan 9no con 10mo).
     *   3) Si quien captura es un maestro (no admin), la materia
     *      debe ser SUYA.
     * Regresa el idPeriodo a usar si todo esta bien, o null si algo
     * fallo (y deja el detalle en ultimoError).
     */
    private Integer validarYObtenerPeriodo(Connection con, int nl, int idMateria,
            Integer idUsuarioMaestroActual, boolean esAdmin) throws SQLException 
    {

        String sql
                = "SELECT a.idPeriodo, p.grado AS gradoPeriodo, p.activo, m.grado AS gradoMateria, m.idUsuarioMaestro \n"
                + "FROM alumno a \n"
                + "JOIN periodo p ON p.idPeriodo = a.idPeriodo \n"
                + "JOIN materia m ON m.idMateria = ? \n"
                + "WHERE a.NL = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idMateria);
            ps.setInt(2, nl);

            try (ResultSet rs = ps.executeQuery()) 
            {

                if (!rs.next()) 
                {
                    ultimoError = "No se encontro ese alumno o esa materia.";
                    return null;
                }

                int idPeriodo = rs.getInt("idPeriodo");
                boolean activo = rs.getBoolean("activo");
                int gradoPeriodo = rs.getInt("gradoPeriodo");
                int gradoMateria = rs.getInt("gradoMateria");
                int idUsuarioMaestroMateria = rs.getInt("idUsuarioMaestro");
                boolean materiaSinMaestro = rs.wasNull();

                if (!activo) 
                {
                    ultimoError = "El periodo de este alumno (" + gradoPeriodo + "vo) ya no esta activo. No se pueden capturar calificaciones en un periodo cerrado.";
                    return null;
                }

                if (gradoPeriodo != gradoMateria) 
                {
                    ultimoError = "Esa materia es de " + gradoMateria + "vo y el alumno esta en un periodo de " + gradoPeriodo + "vo. No se pueden asignar calificaciones de otro grado.";
                    return null;
                }

                if (!esAdmin) 
                {
                    if (materiaSinMaestro || idUsuarioMaestroActual == null
                            || idUsuarioMaestroMateria != idUsuarioMaestroActual) 
                    {
                        ultimoError = "Esa materia no esta asignada a ti. Solo puedes capturar calificaciones de tus propias materias.";
                        return null;
                    }
                }

                return idPeriodo;

            }

        }

    }

    public boolean guardarParcial(int nl, int idMateria, int parcial, double valor,
            Integer idUsuarioMaestroActual, boolean esAdmin) 
    {

        String columna;

        switch (parcial)
        {
            case 1:
                columna = "p1";
                break;
            case 2:
                columna = "p2";
                break;
            case 3:
                columna = "p3";
                break;
            default:
                ultimoError = "Parcial invalido: " + parcial;
                return false;
        }

        try (Connection con = ConexionMySQL.getConnection()) 
        {

            Integer idPeriodo = validarYObtenerPeriodo(con, nl, idMateria, idUsuarioMaestroActual, esAdmin);

            if (idPeriodo == null) 
            {
                return false;
            }

            String sqlUpsert
                    = "INSERT INTO calificacion (NL, idMateria, idPeriodo, p1, p2, p3) VALUES (?,?,?,0,0,0) "
                    + "ON DUPLICATE KEY UPDATE " + columna + " = VALUES(" + columna + ")";

            try (PreparedStatement psUpsert = con.prepareStatement(sqlUpsert)) 
            {
                psUpsert.setInt(1, nl);
                psUpsert.setInt(2, idMateria);
                psUpsert.setInt(3, idPeriodo);
                psUpsert.executeUpdate();
            }

            String sqlSet = "UPDATE calificacion SET " + columna + " = ? WHERE NL=? AND idMateria=? AND idPeriodo=?";

            try (PreparedStatement psSet = con.prepareStatement(sqlSet)) 
            {
                psSet.setDouble(1, valor);
                psSet.setInt(2, nl);
                psSet.setInt(3, idMateria);
                psSet.setInt(4, idPeriodo);
                psSet.executeUpdate();
            }

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al GUARDAR PARCIAL: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean modificar(int idCalificacion, double p1, double p2, double p3) 
    {

        String sql = "UPDATE calificacion SET p1=?, p2=?, p3=? WHERE idCalificacion=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setDouble(1, p1);
            ps.setDouble(2, p2);
            ps.setDouble(3, p3);
            ps.setInt(4, idCalificacion);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al MODIFICAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean eliminar(int idCalificacion) 
    {

        String sql = "DELETE FROM calificacion WHERE idCalificacion=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idCalificacion);

            int filas = ps.executeUpdate();

            if (filas == 0) 
            {
                ultimoError = "No existe esa calificacion.";
                return false;
            }

            return true;

        } catch (SQLException e)
        {

            ultimoError = "Error al ELIMINAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

}
