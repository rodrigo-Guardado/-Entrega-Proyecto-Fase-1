package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.RolUsuario;
import modelo.Usuario;
import seguridad.PasswordUtil;

public class UsuarioDAO {
    private static final String BUSCAR = "SELECT id_usuario, nombre_usuario, password_hash, rol, dui_cliente "
            + "FROM usuarios WHERE nombre_usuario = ? AND activo = 1";

    public Usuario autenticar(String nombreUsuario, String password) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(BUSCAR)) {
            ps.setString(1, nombreUsuario == null ? "" : nombreUsuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verificar(password, rs.getString("password_hash"))) return null;
                return new Usuario(rs.getInt("id_usuario"), rs.getString("nombre_usuario"),
                        RolUsuario.valueOf(rs.getString("rol")), rs.getString("dui_cliente"));
            }
        }
    }
}
