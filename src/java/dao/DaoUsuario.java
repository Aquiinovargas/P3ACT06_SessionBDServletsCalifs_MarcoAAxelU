package dao;

import conexion.ConexionMySQL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelos.Usuario;
import modelos.Usuarios;
import util.Seguridad;

public class DaoUsuario
{

    private String ultimoError;

    public String getUltimoError() 
    {
        return ultimoError;
    }

    public Usuarios listar() 
    {

        Usuarios lista = new Usuarios();

        String sql = "SELECT idUsuario, nombre, apPaterno, apMaterno, correo, password, estado, verificado, rol, NL FROM usuario ORDER BY idUsuario";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) 
        {

            while (rs.next()) 
            {

                Usuario u = new Usuario();

                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNombre(rs.getString("nombre"));
                u.setApPaterno(rs.getString("apPaterno"));
                u.setApMaterno(rs.getString("apMaterno"));
                u.setCorreo(rs.getString("correo"));
                u.setPassword(rs.getString("password"));
                u.setEstado(rs.getString("estado"));
                u.setVerificado(rs.getBoolean("verificado"));
                u.setRol(rs.getString("rol"));

                int nlValor = rs.getInt("NL");
                u.setNL(rs.wasNull() ? null : nlValor);

                lista.add(u);

            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    /**
     * Solo los usuarios con rol='maestro' (para llenar el select de
     * "Maestro" al dar de alta o editar una materia).
     */
    public Usuarios listarMaestros() 
    {

        Usuarios lista = new Usuarios();

        String sql = "SELECT idUsuario, nombre, apPaterno, apMaterno, correo, estado, verificado, rol, NL "
                + "FROM usuario WHERE rol='maestro' ORDER BY nombre";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) 
        {

            while (rs.next()) 
            {

                Usuario u = new Usuario();

                u.setIdUsuario(rs.getInt("idUsuario"));
                u.setNombre(rs.getString("nombre"));
                u.setApPaterno(rs.getString("apPaterno"));
                u.setApMaterno(rs.getString("apMaterno"));
                u.setCorreo(rs.getString("correo"));
                u.setEstado(rs.getString("estado"));
                u.setVerificado(rs.getBoolean("verificado"));
                u.setRol(rs.getString("rol"));

                lista.add(u);

            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al LISTAR MAESTROS: " + e.getMessage();
            e.printStackTrace();

        }

        return lista;

    }

    /**
     * Da de alta una cuenta de staff (admin o maestro) SIN numero de
     * lista, ya activa y verificada de una vez (a diferencia del
     * registro publico de alumnos, que exige verificar el correo).
     * Solo lo puede usar un admin desde el panel de Usuarios.
     */
    public boolean registrarStaff(Usuario u, String rol) 
    {

        String sql = "INSERT INTO usuario(nombre,apPaterno,apMaterno,correo,password,estado,verificado,rol) "
                + "VALUES(?,?,?,?,?,'activo',1,?)";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApPaterno());
            ps.setString(3, u.getApMaterno());
            ps.setString(4, u.getCorreo());
            ps.setString(5, Seguridad.hashPassword(u.getPassword()));
            ps.setString(6, rol);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al REGISTRAR STAFF: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    /**
     * Cambia el rol de un usuario ('admin', 'maestro' o 'estudiante').
     * No se puede usar sobre la cuenta admin original (idUsuario=1)
     * para evitar quedarse sin ningun administrador.
     */
    public boolean cambiarRol(int idUsuario, String nuevoRol) 
    {

        if (!"admin".equals(nuevoRol) && !"maestro".equals(nuevoRol) && !"estudiante".equals(nuevoRol)) 
        {
            ultimoError = "Rol invalido: " + nuevoRol;
            return false;
        }

        String sql = "UPDATE usuario SET rol=? WHERE idUsuario=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, nuevoRol);
            ps.setInt(2, idUsuario);

            int filas = ps.executeUpdate();

            return filas > 0;

        } catch (SQLException e) 
        {

            ultimoError = "Error al CAMBIAR ROL: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean correoExiste(String correo) 
    {

        String sql = "SELECT idUsuario FROM usuario WHERE correo = ?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) 
            {
                return rs.next();
            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al validar correo: " + e.getMessage();
            e.printStackTrace();
            return false;

        }

    }

    public boolean registrar(Usuario u, String codigoVerificacion) 
    {

        String sql = "INSERT INTO usuario(nombre,apPaterno,apMaterno,correo,password,estado,verificado,codigoVerificacion,NL) "
                + "VALUES(?,?,?,?,?,'inactivo',0,?,?)";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApPaterno());
            ps.setString(3, u.getApMaterno());
            ps.setString(4, u.getCorreo());
            ps.setString(5, Seguridad.hashPassword(u.getPassword()));
            ps.setString(6, codigoVerificacion);

            if (u.getNL() != null) 
            {
                ps.setInt(7, u.getNL());
            } else {
                ps.setNull(7, java.sql.Types.INTEGER);
            }

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al REGISTRAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean actualizarCodigo(String correo, String codigoVerificacion) 
    {

        String sql = "UPDATE usuario SET codigoVerificacion=? WHERE correo=? AND verificado=0";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, codigoVerificacion);
            ps.setString(2, correo);

            int filas = ps.executeUpdate();

            return filas > 0;

        } catch (SQLException e) 
        {

            ultimoError = "Error al ACTUALIZAR CODIGO: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean verificarCodigo(String correo, String codigo) 
    {

        String sql = "UPDATE usuario SET verificado=1, codigoVerificacion=NULL "
                + "WHERE correo=? AND codigoVerificacion=? AND verificado=0";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, correo);
            ps.setString(2, codigo);

            int filas = ps.executeUpdate();

            return filas > 0;

        } catch (SQLException e) 
        {

            ultimoError = "Error al VERIFICAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean modificar(int idUsuario, Usuario u) 
    {

        String sql = "UPDATE usuario SET nombre=?, apPaterno=?, apMaterno=?, correo=? WHERE idUsuario=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getApPaterno());
            ps.setString(3, u.getApMaterno());
            ps.setString(4, u.getCorreo());
            ps.setInt(5, idUsuario);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al MODIFICAR: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public boolean cambiarEstado(int idUsuario) 
    {

   
        String sql = "UPDATE usuario SET estado = "
                + "IF(rol='admin', 'activo', IF(estado='activo','inactivo','activo')) "
                + "WHERE idUsuario=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idUsuario);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) 
        {

            ultimoError = "Error al CAMBIAR ESTADO: " + e.getMessage();
            e.printStackTrace();

            return false;

        }

    }

    public Usuario buscar(int idUsuario) 
    {

        String sql = "SELECT * FROM usuario WHERE idUsuario=?";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) 
        {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) 
            {

                if (rs.next()) 
                {

                    Usuario u = new Usuario();

                    u.setIdUsuario(rs.getInt("idUsuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setApPaterno(rs.getString("apPaterno"));
                    u.setApMaterno(rs.getString("apMaterno"));
                    u.setCorreo(rs.getString("correo"));
                    u.setPassword(rs.getString("password"));
                    u.setEstado(rs.getString("estado"));
                    u.setRol(rs.getString("rol"));

                    return u;

                }

            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al BUSCAR: " + e.getMessage();
            e.printStackTrace();

        }

        return null;

    }

    
    public Usuario autenticar(String correo, String password) 
    {

        String sql = "SELECT * FROM usuario WHERE correo=? AND password=? AND estado='activo'";

        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql))
        {

            ps.setString(1, correo);
            ps.setString(2, Seguridad.hashPassword(password));

            try (ResultSet rs = ps.executeQuery()) 
            {

                if (rs.next()) 
                {

                    Usuario u = new Usuario();

                    u.setIdUsuario(rs.getInt("idUsuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setApPaterno(rs.getString("apPaterno"));
                    u.setApMaterno(rs.getString("apMaterno"));
                    u.setCorreo(rs.getString("correo"));
                    u.setEstado(rs.getString("estado"));
                    u.setVerificado(rs.getBoolean("verificado"));
                    u.setRol(rs.getString("rol"));

                    int nlValor = rs.getInt("NL");
                    u.setNL(rs.wasNull() ? null : nlValor);

                    return u;

                }

            }

        } catch (SQLException e) 
        {

            ultimoError = "Error al AUTENTICAR: " + e.getMessage();
            e.printStackTrace();

        }

        return null;

    }

}