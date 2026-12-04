package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = System.getenv().getOrDefault(
            "BANCOS_DB_URL", "jdbc:mysql://localhost:3306/sistema_bancario_poo901?serverTimezone=America/El_Salvador");
    private static final String USUARIO = System.getenv().getOrDefault("BANCOS_DB_USER", "root");
    private static final String CLAVE = System.getenv().getOrDefault("BANCOS_DB_PASSWORD", "");

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        try {
            // Registra Connector/J con el cargador de clases de esta aplicación web.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador JDBC de MySQL.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}
