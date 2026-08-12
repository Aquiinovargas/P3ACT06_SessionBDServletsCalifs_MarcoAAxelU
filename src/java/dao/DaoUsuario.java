package dao;

import conexion.ConexionMySQL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelos.Usuario;
import util.Seguridad;

public class DaoUsuario {

    private String ultimoError;
    public String getUltimoError() { return ultimoError; }

    private static final String SELECT_BASE =
        "SELECT u.*, r.nombre AS nombreRol FROM usuario u JOIN rol r ON r.idRol = u.idRol ";

    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("idUsuario"));
        u.setNombre(rs.getString("nombre"));
        u.setApPaterno(rs.getString("apPaterno"));
        u.setApMaterno(rs.getString("apMaterno"));
        u.setCorreo(rs.getString("correo"));
        u.setPassword(rs.getString("password"));
        u.setEstado(rs.getString("estado"));
        u.setVerificado(rs.getBoolean("verificado"));
        u.setCodigoVerificacion(rs.getString("codigoVerificacion"));
        u.setIdRol(rs.getInt("idRol"));
        u.setNombreRol(rs.getString("nombreRol"));
        int nl = rs.getInt("NL");
        u.setNL(rs.wasNull() ? null : nl);
        return u;
    }

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY u.idUsuario");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return lista;
    }

    public Usuario buscar(int id) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE u.idUsuario = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return null;
    }

    public boolean correoExiste(String correo) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM usuario WHERE correo = ?")) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    /** Registro publico de un alumno: rol='estudiante', requiere que el NL ya exista en alumno. */
    public boolean registrarAlumno(Usuario u, String codigo) {
        String sql = "INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, codigoVerificacion, idRol, NL) "
                + "VALUES (?,?,?,?,?, 'activo', 0, ?, (SELECT idRol FROM rol WHERE nombre='estudiante'), ?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApPaterno());
            ps.setString(3, u.getApMaterno());
            ps.setString(4, u.getCorreo());
            ps.setString(5, Seguridad.hashPassword(u.getPassword()));
            ps.setString(6, codigo);
            ps.setInt(7, u.getNL());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            ultimoError = e.getMessage().contains("foreign key")
                    ? "Ese numero de lista no corresponde a ningun alumno registrado."
                    : e.getMessage();
            return false;
        }
    }

    /** Alta de staff (admin crea cuentas de admin/maestro) - ya viene verificada. */
    public boolean registrarStaff(Usuario u, String rol) {
        String sql = "INSERT INTO usuario (nombre, apPaterno, apMaterno, correo, password, estado, verificado, idRol) "
                + "VALUES (?,?,?,?,?, 'activo', 1, (SELECT idRol FROM rol WHERE nombre=?))";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApPaterno());
            ps.setString(3, u.getApMaterno());
            ps.setString(4, u.getCorreo());
            ps.setString(5, Seguridad.hashPassword(u.getPassword()));
            ps.setString(6, rol);
            ps.executeUpdate();

            if ("maestro".equals(rol)) {
                try (PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO maestro (idUsuario, especialidad, cedula) "
                      + "SELECT idUsuario, '', '' FROM usuario WHERE correo = ?")) {
                    ps2.setString(1, u.getCorreo());
                    ps2.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public Usuario autenticar(String correo, String password) {
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + "WHERE u.correo = ? AND u.password = ? AND u.estado = 'activo'")) {
            ps.setString(1, correo);
            ps.setString(2, Seguridad.hashPassword(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { ultimoError = e.getMessage(); }
        return null;
    }

    public boolean verificarCodigo(String correo, String codigo) {
        String sql = "UPDATE usuario SET verificado = 1, codigoVerificacion = NULL "
                + "WHERE correo = ? AND codigoVerificacion = ? AND verificado = 0";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean actualizarCodigo(String correo, String codigo) {
        String sql = "UPDATE usuario SET codigoVerificacion = ? WHERE correo = ? AND verificado = 0";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, correo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean cambiarRol(int idUsuario, String nuevoRol) {
        String sql = "UPDATE usuario SET idRol = (SELECT idRol FROM rol WHERE nombre = ?) WHERE idUsuario = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoRol);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    /** El admin valida manualmente una cuenta pendiente (sin pasar por el codigo de correo). */
    public boolean validarCuenta(int idUsuario) {
        String sql = "UPDATE usuario SET verificado = 1, codigoVerificacion = NULL WHERE idUsuario = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean cambiarEstado(int idUsuario) {
        String sql = "UPDATE usuario SET estado = IF(estado='activo','inactivo','activo') WHERE idUsuario = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }

    public boolean modificar(int id, Usuario u) {
        String sql = "UPDATE usuario SET nombre=?, apPaterno=?, apMaterno=?, correo=? WHERE idUsuario=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApPaterno());
            ps.setString(3, u.getApMaterno());
            ps.setString(4, u.getCorreo());
            ps.setInt(5, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { ultimoError = e.getMessage(); return false; }
    }
}
