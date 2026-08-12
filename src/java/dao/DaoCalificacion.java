package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.Calificacion;

public class DaoCalificacion {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    private static final String SELECT_BASE =
        "SELECT cal.*, CONCAT(a.nombre,' ',a.apPaterno,' ',IFNULL(a.apMaterno,'')) AS nombreAlumno, "
      + "m.nombre AS nombreMateria, "
      + "CONCAT(cu.numero,'\u00b0 ',g.letra,' - ',c.nombre,' (',ce.nombre,')') AS etiquetaPeriodo, "
      + "gm.idUsuarioMaestro "
      + "FROM calificacion cal "
      + "JOIN alumno a ON a.NL = cal.NL "
      + "JOIN grupo_materia gm ON gm.idGrupoMateria = cal.idGrupoMateria "
      + "JOIN materia m ON m.idMateria = gm.idMateria "
      + "JOIN periodo p ON p.idPeriodo = gm.idPeriodo "
      + "JOIN ciclo_escolar ce ON ce.idCicloEscolar = p.idCicloEscolar "
      + "JOIN carrera c ON c.idCarrera = p.idCarrera "
      + "JOIN cuatrimestre cu ON cu.idCuatrimestre = p.idCuatrimestre "
      + "JOIN grupo g ON g.idGrupo = p.idGrupo ";

    private Calificacion map(ResultSet rs) throws SQLException {
        Calificacion c = new Calificacion();
        c.setIdCalificacion(rs.getInt("idCalificacion"));
        c.setNL(rs.getInt("NL"));
        c.setIdGrupoMateria(rs.getInt("idGrupoMateria"));
        c.setP1(rs.getDouble("p1"));
        c.setP2(rs.getDouble("p2"));
        c.setP3(rs.getDouble("p3"));
        c.setNombreAlumno(rs.getString("nombreAlumno"));
        c.setNombreMateria(rs.getString("nombreMateria"));
        c.setEtiquetaPeriodo(rs.getString("etiquetaPeriodo"));
        return c;
    }

    /** Todas las calificaciones (vista admin). */
    public List<Calificacion> listar() {
        List<Calificacion> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY nombreAlumno, m.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    /** Solo las calificaciones de las clases que imparte ese maestro. */
    public List<Calificacion> listarPorMaestro(int idUsuarioMaestro) {
        List<Calificacion> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + "WHERE gm.idUsuarioMaestro = ? ORDER BY nombreAlumno, m.nombre")) {
            ps.setInt(1, idUsuarioMaestro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    /** Solo las calificaciones de un alumno (vista estudiante). */
    public List<Calificacion> listarPorAlumno(int nl) {
        List<Calificacion> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + "WHERE cal.NL = ? ORDER BY etiquetaPeriodo DESC, m.nombre")) {
            ps.setInt(1, nl);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public Calificacion buscar(int id) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE cal.idCalificacion = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return null;
    }

    /**
     * Genera las calificaciones faltantes: por cada (alumno inscrito en un
     * periodo) x (grupo_materia de ese mismo periodo) que todavia no exista.
     * Reemplaza al viejo boton "Generar registros faltantes".
     */
    public void generarFaltantes() {
        String sql = "INSERT INTO calificacion (NL, idGrupoMateria) "
                + "SELECT i.NL, gm.idGrupoMateria "
                + "FROM inscripcion i "
                + "JOIN grupo_materia gm ON gm.idPeriodo = i.idPeriodo "
                + "LEFT JOIN calificacion c ON c.NL = i.NL AND c.idGrupoMateria = gm.idGrupoMateria "
                + "WHERE c.idCalificacion IS NULL";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) { ultimoError = e.getMessage(); }
    }

    /**
     * Guarda un parcial (1, 2 o 3). Si el usuario es maestro (no admin), solo
     * puede tocar calificaciones de sus propias clases (gm.idUsuarioMaestro).
     */
    public boolean guardarParcial(int nl, int idGrupoMateria, int parcial, double valor,
                                   Integer idUsuarioMaestroActual, boolean esAdmin) {

        if (!esAdmin) {
            String checkSql = "SELECT 1 FROM grupo_materia WHERE idGrupoMateria = ? AND idUsuarioMaestro = ?";
            try (Connection con = ConexionMySQL.getConnection();
                 PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, idGrupoMateria);
                ps.setInt(2, idUsuarioMaestroActual == null ? -1 : idUsuarioMaestroActual);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        ultimoError = "No tienes permiso para calificar esta clase.";
                        return false;
                    }
                }
            } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
        }

        String columna = switch (parcial) {
            case 1 -> "p1";
            case 2 -> "p2";
            case 3 -> "p3";
            default -> null;
        };
        if (columna == null) { ultimoError = "Parcial invalido."; return false; }

        String sql = "UPDATE calificacion SET " + columna + " = ? WHERE NL = ? AND idGrupoMateria = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, valor);
            ps.setInt(2, nl);
            ps.setInt(3, idGrupoMateria);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }
}
