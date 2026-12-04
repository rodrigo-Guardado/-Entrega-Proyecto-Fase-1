package dao;

import conexion.ConexionBD;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Locale;
import modelo.Cliente;
import modelo.TipoCuenta;
import seguridad.PasswordUtil;

/** Registra al cliente, su primera cuenta y su acceso web en una sola transacción. */
public class RegistroClienteDAO {
    private static final String INSERTAR_CLIENTE = "INSERT INTO clientes "
            + "(dui_cliente, nombre_completo_cliente, correo_cliente, direccion_cliente, estado_cliente) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String INSERTAR_TELEFONO = "INSERT INTO telefonos_clientes "
            + "(dui_cliente, telefono_cliente) VALUES (?, ?)";
    private static final String ULTIMO_NUMERO = "SELECT COALESCE(MAX(CAST(SUBSTRING(numero_cuenta, 5) "
            + "AS UNSIGNED)), 0) FROM cuentas WHERE numero_cuenta LIKE 'CTA-%'";
    private static final String INSERTAR_CUENTA = "INSERT INTO cuentas "
            + "(numero_cuenta, dui_cliente, tipo_cuenta, saldo, fecha_apertura, estado_cuenta) "
            + "VALUES (?, ?, ?, ?, ?, 'ACTIVA')";
    private static final String INSERTAR_USUARIO = "INSERT INTO usuarios "
            + "(nombre_usuario, password_hash, rol, dui_cliente, activo) VALUES (?, ?, 'CLIENTE', ?, 1)";

    public String registrar(Cliente cliente, TipoCuenta tipoCuenta, BigDecimal saldoInicial,
                            String nombreUsuario, String password) throws SQLException {
        String passwordHash = PasswordUtil.hash(password);
        try (Connection con = ConexionBD.getConexion()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(INSERTAR_CLIENTE)) {
                    ps.setString(1, cliente.getDuiCliente());
                    ps.setString(2, cliente.getNombreCompletoCliente());
                    ps.setString(3, cliente.getCorreoCliente());
                    ps.setString(4, cliente.getDireccionCliente());
                    ps.setString(5, cliente.getEstadoCliente().name());
                    ps.executeUpdate();
                }

                for (String telefono : cliente.getTelefonos()) {
                    try (PreparedStatement ps = con.prepareStatement(INSERTAR_TELEFONO)) {
                        ps.setString(1, cliente.getDuiCliente());
                        ps.setString(2, telefono);
                        ps.executeUpdate();
                    }
                }

                String numeroCuenta = siguienteNumeroCuenta(con);
                try (PreparedStatement ps = con.prepareStatement(INSERTAR_CUENTA)) {
                    ps.setString(1, numeroCuenta);
                    ps.setString(2, cliente.getDuiCliente());
                    ps.setString(3, tipoCuenta.name());
                    ps.setBigDecimal(4, saldoInicial);
                    ps.setObject(5, LocalDate.now());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(INSERTAR_USUARIO)) {
                    ps.setString(1, nombreUsuario);
                    ps.setString(2, passwordHash);
                    ps.setString(3, cliente.getDuiCliente());
                    ps.executeUpdate();
                }

                con.commit();
                return numeroCuenta;
            } catch (SQLException | RuntimeException ex) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    private String siguienteNumeroCuenta(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(ULTIMO_NUMERO);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            long ultimo = rs.getLong(1);
            return String.format(Locale.ROOT, "CTA-%06d", ultimo + 1);
        }
    }
}
