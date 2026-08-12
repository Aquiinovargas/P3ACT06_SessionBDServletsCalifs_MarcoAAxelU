package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.Alumno;

public class DaoAlumno {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    private static final String SELECT_BASE =
        "SELECT a.*, c.nombre AS nombreCarrera FROM alumno a JOIN carrera c ON c.idCarrera = a.idCarrera ";

    private Alumno map(ResultSet rs) throws SQLException {
        Alumno a = new Alumno();
        a.setNL(rs.getInt("NL"));
        a.setNombre(rs.getString("nombre"));
        a.setApPaterno(rs.getString("apPaterno"));
        a.setApMaterno(rs.getString("apMaterno"));
        a.setEmail(rs.getString("email"));
        a.setIdCarrera(rs.getInt("idCarrera"));
        a.setNombreCarrera(rs.getString("nombreCarrera"));
        return a;
    }

    public List<Alumno> listar() {
        List<Alumno> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY a.apPaterno, a.apMaterno");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public Alumno buscar(int nl) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE a.NL = ?")) {
            ps.setInt(1, nl);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return null;
    }

    public boolean agregar(Alumno a) {
        String sql = "INSERT INTO alumno (NL, nombre, apPaterno, apMaterno, email, idCarrera) VALUES (?,?,?,?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getNL());
            ps.setString(2, a.getNombre());
            ps.setString(3, a.getApPaterno());
            ps.setString(4, a.getApMaterno());
            ps.setString(5, a.getEmail());
            ps.setInt(6, a.getIdCarrera());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("Duplicate")
                    ? "Ya existe un alumno con ese numero de lista."
                    : e.getMessage();
            return false;
        }
    }

    public boolean modificar(int nl, Alumno a) {
        String sql = "UPDATE alumno SET nombre=?, apPaterno=?, apMaterno=?, email=?, idCarrera=? WHERE NL=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getApPaterno());
            ps.setString(3, a.getApMaterno());
            ps.setString(4, a.getEmail());
            ps.setInt(5, a.getIdCarrera());
            ps.setInt(6, nl);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminar(int nl) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM alumno WHERE NL = ?")) {
            ps.setInt(1, nl);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "No se puede eliminar: el alumno tiene inscripciones o calificaciones."
                    : e.getMessage();
            return false;
        }
    }
}
