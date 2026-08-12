package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.GrupoMateria;

public class DaoGrupoMateria {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    private static final String SELECT_BASE =
        "SELECT gm.*, m.nombre AS nombreMateria, m.clave AS claveMateria, "
      + "CONCAT(cu.numero,'\u00b0 ',g.letra,' - ',c.nombre,' (',ce.nombre,')') AS etiquetaPeriodo, "
      + "CONCAT(u.nombre,' ',u.apPaterno,' ',IFNULL(u.apMaterno,'')) AS nombreMaestro "
      + "FROM grupo_materia gm "
      + "JOIN materia m ON m.idMateria = gm.idMateria "
      + "JOIN periodo p ON p.idPeriodo = gm.idPeriodo "
      + "JOIN ciclo_escolar ce ON ce.idCicloEscolar = p.idCicloEscolar "
      + "JOIN carrera c ON c.idCarrera = p.idCarrera "
      + "JOIN cuatrimestre cu ON cu.idCuatrimestre = p.idCuatrimestre "
      + "JOIN grupo g ON g.idGrupo = p.idGrupo "
      + "LEFT JOIN usuario u ON u.idUsuario = gm.idUsuarioMaestro ";

    private GrupoMateria map(ResultSet rs) throws SQLException {
        GrupoMateria gm = new GrupoMateria();
        gm.setIdGrupoMateria(rs.getInt("idGrupoMateria"));
        gm.setIdMateria(rs.getInt("idMateria"));
        gm.setIdPeriodo(rs.getInt("idPeriodo"));
        int idMaestro = rs.getInt("idUsuarioMaestro");
        gm.setIdUsuarioMaestro(rs.wasNull() ? null : idMaestro);
        gm.setNombreMateria(rs.getString("nombreMateria"));
        gm.setClaveMateria(rs.getString("claveMateria"));
        gm.setEtiquetaPeriodo(rs.getString("etiquetaPeriodo"));
        gm.setNombreMaestro(rs.getString("nombreMaestro"));
        return gm;
    }

    public List<GrupoMateria> listar() {
        List<GrupoMateria> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY p.activo DESC, gm.idGrupoMateria DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    /** Solo las clases que imparte un maestro especifico (para su panel). */
    public List<GrupoMateria> listarPorMaestro(int idUsuarioMaestro) {
        List<GrupoMateria> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + "WHERE gm.idUsuarioMaestro = ? ORDER BY p.activo DESC")) {
            ps.setInt(1, idUsuarioMaestro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public boolean agregar(GrupoMateria gm) {
        String sql = "INSERT INTO grupo_materia (idMateria, idPeriodo, idUsuarioMaestro) VALUES (?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, gm.getIdMateria());
            ps.setInt(2, gm.getIdPeriodo());
            if (gm.getIdUsuarioMaestro() != null) ps.setInt(3, gm.getIdUsuarioMaestro());
            else ps.setNull(3, Types.INTEGER);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("Duplicate")
                    ? "Esa materia ya esta ofrecida en ese periodo."
                    : e.getMessage();
            return false;
        }
    }

    public boolean modificar(int id, GrupoMateria gm) {
        String sql = "UPDATE grupo_materia SET idMateria=?, idPeriodo=?, idUsuarioMaestro=? WHERE idGrupoMateria=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, gm.getIdMateria());
            ps.setInt(2, gm.getIdPeriodo());
            if (gm.getIdUsuarioMaestro() != null) ps.setInt(3, gm.getIdUsuarioMaestro());
            else ps.setNull(3, Types.INTEGER);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminar(int id) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM grupo_materia WHERE idGrupoMateria = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "No se puede eliminar: ya hay calificaciones capturadas en esta clase."
                    : e.getMessage();
            return false;
        }
    }
}
