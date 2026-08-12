package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.*;

/**
 * DAO unico para los 5 catalogos simples: rol, ciclo_escolar, carrera,
 * cuatrimestre, grupo. Todos son listas cortas de lectura casi-fija,
 * asi que no vale la pena un DAO por cada uno.
 */
public class DaoCatalogos {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    // ---------- ROL ----------
    public List<Rol> listarRoles() {
        List<Rol> lista = new ArrayList<>();
        String sql = "SELECT idRol, nombre FROM rol ORDER BY idRol";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rol r = new Rol();
                r.setIdRol(rs.getInt("idRol"));
                r.setNombre(rs.getString("nombre"));
                lista.add(r);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    // ---------- CICLO ESCOLAR ----------
    public List<CicloEscolar> listarCiclos() {
        List<CicloEscolar> lista = new ArrayList<>();
        String sql = "SELECT * FROM ciclo_escolar ORDER BY idCicloEscolar DESC";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapCiclo(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public boolean agregarCiclo(CicloEscolar c) {
        String sql = "INSERT INTO ciclo_escolar (nombre, fechaInicio, fechaFin, activo) VALUES (?,?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setDate(2, c.getFechaInicio());
            ps.setDate(3, c.getFechaFin());
            ps.setBoolean(4, c.isActivo());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminarCiclo(int id) {
        return eliminarPorId("ciclo_escolar", "idCicloEscolar", id);
    }

    private CicloEscolar mapCiclo(ResultSet rs) throws SQLException {
        CicloEscolar c = new CicloEscolar();
        c.setIdCicloEscolar(rs.getInt("idCicloEscolar"));
        c.setNombre(rs.getString("nombre"));
        c.setFechaInicio(rs.getDate("fechaInicio"));
        c.setFechaFin(rs.getDate("fechaFin"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }

    // ---------- CARRERA ----------
    public List<Carrera> listarCarreras() {
        List<Carrera> lista = new ArrayList<>();
        String sql = "SELECT * FROM carrera ORDER BY nombre";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Carrera c = new Carrera();
                c.setIdCarrera(rs.getInt("idCarrera"));
                c.setNombre(rs.getString("nombre"));
                c.setClave(rs.getString("clave"));
                c.setCuatrimestresTotal(rs.getInt("cuatrimestresTotal"));
                lista.add(c);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public boolean agregarCarrera(Carrera c) {
        String sql = "INSERT INTO carrera (nombre, clave, cuatrimestresTotal) VALUES (?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getClave());
            ps.setInt(3, c.getCuatrimestresTotal());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminarCarrera(int id) {
        return eliminarPorId("carrera", "idCarrera", id);
    }

    // ---------- CUATRIMESTRE ----------
    public List<Cuatrimestre> listarCuatrimestres() {
        List<Cuatrimestre> lista = new ArrayList<>();
        String sql = "SELECT * FROM cuatrimestre ORDER BY numero";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cuatrimestre c = new Cuatrimestre();
                c.setIdCuatrimestre(rs.getInt("idCuatrimestre"));
                c.setNumero(rs.getInt("numero"));
                lista.add(c);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    // ---------- GRUPO ----------
    public List<Grupo> listarGrupos() {
        List<Grupo> lista = new ArrayList<>();
        String sql = "SELECT * FROM grupo ORDER BY letra";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Grupo g = new Grupo();
                g.setIdGrupo(rs.getInt("idGrupo"));
                g.setLetra(rs.getString("letra"));
                lista.add(g);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public boolean agregarGrupo(String letra) {
        String sql = "INSERT INTO grupo (letra) VALUES (?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, letra);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean eliminarGrupo(int id) {
        return eliminarPorId("grupo", "idGrupo", id);
    }

    // ---------- helper generico de borrado ----------
    private boolean eliminarPorId(String tabla, String columnaId, int id) {
        String sql = "DELETE FROM " + tabla + " WHERE " + columnaId + " = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "No se puede eliminar: hay registros que dependen de este."
                    : e.getMessage();
            return false;
        }
    }
}
