package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.Maestro;

public class DaoMaestro {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    private static final String SELECT_BASE =
        "SELECT m.*, u.correo, CONCAT(u.nombre,' ',u.apPaterno,' ',IFNULL(u.apMaterno,'')) AS nombreCompleto "
      + "FROM maestro m JOIN usuario u ON u.idUsuario = m.idUsuario ";

    private Maestro map(ResultSet rs) throws SQLException {
        Maestro m = new Maestro();
        m.setIdUsuario(rs.getInt("idUsuario"));
        m.setEspecialidad(rs.getString("especialidad"));
        m.setCedula(rs.getString("cedula"));
        m.setCorreo(rs.getString("correo"));
        m.setNombreCompleto(rs.getString("nombreCompleto"));
        return m;
    }

    public List<Maestro> listar() {
        List<Maestro> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY nombreCompleto");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public boolean modificar(int idUsuario, String especialidad, String cedula) {
        String sql = "UPDATE maestro SET especialidad=?, cedula=? WHERE idUsuario=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, especialidad);
            ps.setString(2, cedula);
            ps.setInt(3, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }
}
