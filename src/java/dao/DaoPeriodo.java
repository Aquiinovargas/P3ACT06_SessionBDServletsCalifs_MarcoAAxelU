package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.Periodo;

public class DaoPeriodo {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    private static final String SELECT_BASE =
        "SELECT p.*, ce.nombre AS nombreCicloEscolar, c.nombre AS nombreCarrera, "
      + "cu.numero AS numeroCuatrimestre, g.letra AS letraGrupo "
      + "FROM periodo p "
      + "JOIN ciclo_escolar ce ON ce.idCicloEscolar = p.idCicloEscolar "
      + "JOIN carrera c ON c.idCarrera = p.idCarrera "
      + "JOIN cuatrimestre cu ON cu.idCuatrimestre = p.idCuatrimestre "
      + "JOIN grupo g ON g.idGrupo = p.idGrupo ";

    private Periodo map(ResultSet rs) throws SQLException {
        Periodo p = new Periodo();
        p.setIdPeriodo(rs.getInt("idPeriodo"));
        p.setIdCicloEscolar(rs.getInt("idCicloEscolar"));
        p.setIdCarrera(rs.getInt("idCarrera"));
        p.setIdCuatrimestre(rs.getInt("idCuatrimestre"));
        p.setIdGrupo(rs.getInt("idGrupo"));
        p.setFechaInicio(rs.getDate("fechaInicio"));
        p.setFechaFin(rs.getDate("fechaFin"));
        p.setActivo(rs.getBoolean("activo"));
        p.setNombreCicloEscolar(rs.getString("nombreCicloEscolar"));
        p.setNombreCarrera(rs.getString("nombreCarrera"));
        p.setNumeroCuatrimestre(rs.getInt("numeroCuatrimestre"));
        p.setLetraGrupo(rs.getString("letraGrupo"));
        return p;
    }

    public List<Periodo> listar() {
        List<Periodo> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY p.activo DESC, p.idPeriodo DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public List<Periodo> listarActivos() {
        List<Periodo> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE p.activo = 1 ORDER BY p.idPeriodo DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public Periodo buscar(int id) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE p.idPeriodo = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return null;
    }

    public boolean agregar(Periodo p) {
        String sql = "INSERT INTO periodo (idCicloEscolar, idCarrera, idCuatrimestre, idGrupo, fechaInicio, fechaFin, activo) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdCicloEscolar());
            ps.setInt(2, p.getIdCarrera());
            ps.setInt(3, p.getIdCuatrimestre());
            ps.setInt(4, p.getIdGrupo());
            ps.setDate(5, p.getFechaInicio());
            ps.setDate(6, p.getFechaFin());
            ps.setBoolean(7, p.isActivo());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("Duplicate")
                    ? "Ya existe un periodo con esa combinacion de ciclo, carrera, cuatrimestre y grupo."
                    : e.getMessage();
            return false;
        }
    }

    public boolean modificar(int id, Periodo p) {
        String sql = "UPDATE periodo SET idCicloEscolar=?, idCarrera=?, idCuatrimestre=?, idGrupo=?, "
                + "fechaInicio=?, fechaFin=?, activo=? WHERE idPeriodo=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getIdCicloEscolar());
            ps.setInt(2, p.getIdCarrera());
            ps.setInt(3, p.getIdCuatrimestre());
            ps.setInt(4, p.getIdGrupo());
            ps.setDate(5, p.getFechaInicio());
            ps.setDate(6, p.getFechaFin());
            ps.setBoolean(7, p.isActivo());
            ps.setInt(8, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminar(int id) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM periodo WHERE idPeriodo = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "No se puede eliminar: hay inscripciones o clases ligadas a este periodo."
                    : e.getMessage();
            return false;
        }
    }

    // ---------- INSCRIPCION ----------

    public boolean inscribir(int nl, int idPeriodo) {
        String sql = "INSERT INTO inscripcion (NL, idPeriodo) VALUES (?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nl);
            ps.setInt(2, idPeriodo);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("Duplicate")
                    ? "Ese alumno ya esta inscrito en este periodo."
                    : e.getMessage();
            return false;
        }
    }

    public boolean desinscribir(int idInscripcion) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM inscripcion WHERE idInscripcion = ?")) {
            ps.setInt(1, idInscripcion);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public List<modelos.Inscripcion> listarInscripcionesDePeriodo(int idPeriodo) {
        List<modelos.Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT i.*, CONCAT(a.nombre,' ',a.apPaterno,' ',IFNULL(a.apMaterno,'')) AS nombreAlumno "
                + "FROM inscripcion i JOIN alumno a ON a.NL = i.NL WHERE i.idPeriodo = ? ORDER BY a.apPaterno";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPeriodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelos.Inscripcion ins = new modelos.Inscripcion();
                    ins.setIdInscripcion(rs.getInt("idInscripcion"));
                    ins.setNL(rs.getInt("NL"));
                    ins.setIdPeriodo(rs.getInt("idPeriodo"));
                    ins.setFechaInscripcion(rs.getDate("fechaInscripcion"));
                    ins.setNombreAlumno(rs.getString("nombreAlumno"));
                    lista.add(ins);
                }
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }
}
