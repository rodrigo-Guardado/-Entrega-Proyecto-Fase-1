package web;

import dao.ClienteDAO;
import dao.CuentaDAO;
import dao.RegistroClienteDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Cliente;
import modelo.EstadoCliente;
import modelo.TipoCuenta;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seguridad.TokenCsrf;

@WebServlet("/app/admin")
public class AdministracionServlet extends HttpServlet {
    private static final Logger LOG = LogManager.getLogger(AdministracionServlet.class);
    private final ClienteDAO clientes = new ClienteDAO();
    private final CuentaDAO cuentas = new CuentaDAO();
    private final RegistroClienteDAO registro = new RegistroClienteDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("clientes", clientes.consultarTodos());
            req.setAttribute("cuentas", cuentas.consultarTodas());
            HttpSession session = req.getSession(false);
            req.setAttribute("flash", session == null ? null : session.getAttribute("flash"));
            if (session != null) session.removeAttribute("flash");
            req.setAttribute("csrfToken", TokenCsrf.obtener(req.getSession(false)));
            req.getRequestDispatcher("/WEB-INF/vistas/administracion.jsp").forward(req, res);
        } catch (SQLException ex) {
            LOG.error("No se pudo cargar la consulta administrativa", ex);
            throw new ServletException("No se pudieron consultar clientes y cuentas.", ex);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (!TokenCsrf.valido(req)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            String dui = requerido(req, "dui").toUpperCase();
            String nombre = requerido(req, "nombre");
            String correo = requerido(req, "correo");
            String direccion = requerido(req, "direccion");
            String telefono = opcional(req, "telefono");
            String usuario = requerido(req, "usuario");
            String password = requerido(req, "password");
            String tipoCuentaRaw = requerido(req, "tipoCuenta");
            String saldoRaw = requerido(req, "saldoInicial");

            if (!dui.matches("[0-9]{8}-[0-9]")) throw new IllegalArgumentException("El DUI debe tener el formato 01234567-8.");
            if (nombre.length() > 250 || correo.length() > 175 || direccion.length() > 250)
                throw new IllegalArgumentException("Revisa la longitud del nombre, correo o dirección.");
            if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
                throw new IllegalArgumentException("Escribe un correo electrónico válido.");
            if (telefono.length() > 20) throw new IllegalArgumentException("El teléfono no puede superar 20 caracteres.");
            if (!usuario.matches("[A-Za-z0-9._-]{3,50}"))
                throw new IllegalArgumentException("El usuario debe tener de 3 a 50 caracteres: letras, números, punto, guion o guion bajo.");
            if (password.length() < 8 || password.length() > 128)
                throw new IllegalArgumentException("La contraseña debe tener entre 8 y 128 caracteres.");

            TipoCuenta tipoCuenta;
            try {
                tipoCuenta = TipoCuenta.valueOf(tipoCuentaRaw);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Selecciona un tipo de cuenta válido.");
            }

            BigDecimal saldo;
            try {
                saldo = new BigDecimal(saldoRaw).setScale(2, RoundingMode.UNNECESSARY);
            } catch (NumberFormatException | ArithmeticException ex) {
                throw new IllegalArgumentException("El saldo inicial debe ser un monto válido con hasta dos decimales.");
            }
            if (saldo.signum() < 0 || saldo.precision() > 12)
                throw new IllegalArgumentException("El saldo debe ser cero o mayor y no exceder el límite de la cuenta.");

            Cliente cliente = new Cliente(dui, nombre, correo, direccion, EstadoCliente.ACTIVO);
            if (!telefono.isBlank()) cliente.agregarTelefono(telefono);
            String numeroCuenta = registro.registrar(cliente, tipoCuenta, saldo, usuario, password);
            session.setAttribute("flash", "Cliente registrado. Cuenta: " + numeroCuenta
                    + " · Usuario web: " + usuario + ". Guarda la contraseña que ingresaste.");
            LOG.info("Cliente registrado desde administración; cuenta={} usuario={}", numeroCuenta, usuario);
        } catch (IllegalArgumentException ex) {
            session.setAttribute("flash", ex.getMessage());
        } catch (SQLException ex) {
            LOG.error("No se pudo registrar el cliente y su cuenta desde administración", ex);
            session.setAttribute("flash", "No se pudo guardar. Verifica que el DUI y el usuario no estén registrados y que la base de datos esté disponible.");
        }
        res.sendRedirect(req.getContextPath() + "/app/admin");
    }

    private static String requerido(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Completa todos los campos obligatorios.");
        return valor.trim();
    }

    private static String opcional(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
