package web;

import dao.ClienteDAO;
import dao.CuentaDAO;
import dao.TransaccionDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import modelo.Cliente;
import modelo.Cuenta;
import modelo.Transaccion;
import modelo.Usuario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@WebServlet("/app/cliente")
public class ClienteServlet extends HttpServlet {
    private static final Logger LOG = LogManager.getLogger(ClienteServlet.class);
    private final ClienteDAO clientes = new ClienteDAO();
    private final CuentaDAO cuentas = new CuentaDAO();
    private final TransaccionDAO transacciones = new TransaccionDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession(false).getAttribute("usuario");
        try {
            Cliente cliente = clientes.buscarPorDui(usuario.getDuiCliente());
            if (cliente == null) { res.sendError(404); return; }
            List<Cuenta> propias = cuentas.buscarPorCliente(usuario.getDuiCliente());
            String numero = req.getParameter("cuenta");
            if (numero == null && !propias.isEmpty()) numero = propias.get(0).getNumeroCuenta();
            List<Transaccion> historial = List.of();
            boolean esPropia = false;
            if (numero != null) {
                for (Cuenta propia : propias) {
                    if (propia.getNumeroCuenta().equals(numero)) { esPropia = true; break; }
                }
            }
            if (esPropia) {
                historial = transacciones.listarHistorialPorCuenta(numero);
            }
            req.setAttribute("cliente", cliente);
            req.setAttribute("cuentas", propias);
            req.setAttribute("historial", historial);
            req.setAttribute("cuentaSeleccionada", numero);
            req.getRequestDispatcher("/WEB-INF/vistas/cliente.jsp").forward(req, res);
        } catch (SQLException ex) {
            LOG.error("No se pudo cargar el portal del cliente", ex);
            throw new ServletException("No se pudo consultar la información del cliente.", ex);
        }
    }
}
