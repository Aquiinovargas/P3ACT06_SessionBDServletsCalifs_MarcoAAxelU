package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.Materia;
import modelos.PlanEstudios;

public class DaoMateria {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    // ---------- MATERIA (catalogo) ----------

    public List<Materia> listar() {
        List<Materia> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM materia ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("idMateria"));
                m.setNombre(rs.getString("nombre"));
                m.setClave(rs.getString("clave"));
                lista.add(m);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public boolean agregar(Materia m) {
        String sql = "INSERT INTO materia (nombre, clave) VALUES (?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getClave());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("Duplicate") ? "Ya existe una materia con esa clave." : e.getMessage();
            return false;
        }
    }

    public boolean modificar(int id, Materia m) {
        String sql = "UPDATE materia SET nombre=?, clave=? WHERE idMateria=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getClave());
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminar(int id) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM materia WHERE idMateria = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "No se puede eliminar: la materia esta en un plan de estudios o tiene clases."
                    : e.getMessage();
            return false;
        }
    }

    // ---------- PLAN_ESTUDIOS (malla curricular) ----------

    private static final String SELECT_PLAN =
        "SELECT pe.*, c.nombre AS nombreCarrera, cu.numero AS numeroCuatrimestre, "
      + "m.nombre AS nombreMateria, m.clave AS claveMateria "
      + "FROM plan_estudios pe "
      + "JOIN carrera c ON c.idCarrera = pe.idCarrera "
      + "JOIN cuatrimestre cu ON cu.idCuatrimestre = pe.idCuatrimestre "
      + "JOIN materia m ON m.idMateria = pe.idMateria ";

    public List<PlanEstudios> listarPlan() {
        List<PlanEstudios> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_PLAN + "ORDER BY c.nombre, cu.numero");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapPlan(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    private PlanEstudios mapPlan(ResultSet rs) throws SQLException {
        PlanEstudios p = new PlanEstudios();
        p.setIdPlan(rs.getInt("idPlan"));
        p.setIdCarrera(rs.getInt("idCarrera"));
        p.setIdCuatrimestre(rs.getInt("idCuatrimestre"));
        p.setIdMateria(rs.getInt("idMateria"));
        p.setNombreCarrera(rs.getString("nombreCarrera"));
        p.setNumeroCuatrimestre(rs.getInt("numeroCuatrimestre"));
        p.setNombreMateria(rs.getString("nombreMateria"));
        p.setClaveMateria(rs.getString("claveMateria"));
        return p;
    }

    public boolean agregarAlPlan(int idCarrera, int idCuatrimestre, int idMateria) {
        String sql = "INSERT INTO plan_estudios (idCarrera, idCuatrimestre, idMateria) VALUES (?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCarrera);
            ps.setInt(2, idCuatrimestre);
            ps.setInt(3, idMateria);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("Duplicate")
                    ? "Esa materia ya esta en el plan de esa carrera y cuatrimestre."
                    : e.getMessage();
            return false;
        }
    }

    public boolean quitarDelPlan(int idPlan) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM plan_estudios WHERE idPlan = ?")) {
            ps.setInt(1, idPlan);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "No se puede quitar: ya hay clases (grupo_materia) creadas a partir de este plan."
                    : e.getMessage();
            return false;
        }
    }
}
