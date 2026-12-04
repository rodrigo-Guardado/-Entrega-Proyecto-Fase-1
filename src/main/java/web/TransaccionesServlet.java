package web;

import dao.CuentaDAO;
import dao.TransaccionDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Cuenta;
import modelo.RolUsuario;
import modelo.Transaccion;
import modelo.Usuario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seguridad.TokenCsrf;
import validaciones.TransaccionService;

@WebServlet("/app/transacciones")
public class TransaccionesServlet extends HttpServlet {
    private static final Logger LOG = LogManager.getLogger(TransaccionesServlet.class);
    private final CuentaDAO cuentas = new CuentaDAO();
    private final TransaccionDAO transacciones = new TransaccionDAO();
    private final TransaccionService servicio = new TransaccionService(cuentas, transacciones);

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Usuario usuario = (Usuario) req.getSession(false).getAttribute("usuario");
            List<Cuenta> disponibles = usuario.getRol() == RolUsuario.CLIENTE
                    ? cuentas.buscarPorCliente(usuario.getDuiCliente()) : cuentas.consultarTodas();
            Map<Long, Transaccion> movimientos = new LinkedHashMap<>();
            if (usuario.getRol() == RolUsuario.CLIENTE) {
                for (Cuenta cuenta : disponibles) {
                    for (Transaccion t : transacciones.listarHistorialPorCuenta(cuenta.getNumeroCuenta())) {
                        movimientos.put(t.getIdTransaccion(), t);
                    }
                }
            } else {
                for (Transaccion t : transacciones.listarHistorial()) movimientos.put(t.getIdTransaccion(), t);
            }
            List<Transaccion> historial = new ArrayList<>(movimientos.values());
            historial.sort(Comparator.comparing(Transaccion::getFechaHora).reversed()
                    .thenComparing(Transaccion::getIdTransaccion, Comparator.reverseOrder()));
            String id = req.getParameter("id");
            if (id != null && !id.isBlank()) {
                Transaccion consultada = null;
                try { consultada = transacciones.buscarPorId(Long.parseLong(id)); }
                catch (NumberFormatException ex) { /* El identificador inválido se informa como no encontrado. */ }
                if (consultada != null && usuario.getRol() == RolUsuario.CLIENTE
                        && !movimientos.containsKey(consultada.getIdTransaccion())) consultada = null;
                req.setAttribute("movimientoConsultado", consultada);
                req.setAttribute("noEncontrado", consultada == null);
            }
            HttpSession session = req.getSession();
            req.setAttribute("cuentas", disponibles);
            req.setAttribute("historial", historial);
            req.setAttribute("csrfToken", TokenCsrf.obtener(session));
            req.setAttribute("flash", session.getAttribute("flash"));
            session.removeAttribute("flash");
            req.getRequestDispatcher("/WEB-INF/vistas/transacciones.jsp").forward(req, res);
        } catch (SQLException ex) {
            LOG.error("No se pudo cargar la pantalla de transacciones", ex);
            throw new ServletException("No se pudieron cargar las transacciones.", ex);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (!TokenCsrf.valido(req)) { res.sendError(403); return; }
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        String tipo = req.getParameter("tipo");
        String origen = limpiar(req.getParameter("origen"));
        String destino = limpiar(req.getParameter("destino"));
        try {
            BigDecimal monto = new BigDecimal(req.getParameter("monto").trim());
            if (usuario.getRol() == RolUsuario.CLIENTE) validarPropiedad(usuario, tipo, origen, destino);
            switch (tipo == null ? "" : tipo) {
                case "DEPOSITO" -> servicio.depositar(destino, monto, texto(req.getParameter("descripcion"), "Depósito web"));
                case "RETIRO" -> servicio.retirar(origen, monto, texto(req.getParameter("descripcion"), "Retiro web"));
                case "TRANSFERENCIA" -> servicio.transferir(origen, destino, monto,
                        texto(req.getParameter("descripcion"), "Transferencia web"));
                default -> throw new IllegalArgumentException("Selecciona un tipo de operación válido.");
            }
            session.setAttribute("flash", "La operación se registró correctamente.");
        } catch (SQLException ex) {
            LOG.error("Error de base de datos durante operación web usuario={} tipo={}", usuario.getNombreUsuario(), tipo, ex);
            session.setAttribute("flash", "No se pudo completar la operación por un problema de persistencia.");
        } catch (Exception ex) {
            LOG.warn("Operación web rechazada para usuario={} tipo={}: {}", usuario.getNombreUsuario(), tipo, ex.getMessage());
            session.setAttribute("flash", "No se pudo completar la operación: " + ex.getMessage());
        }
        res.sendRedirect(req.getContextPath() + "/app/transacciones");
    }

    private void validarPropiedad(Usuario usuario, String tipo, String origen, String destino) throws SQLException {
        if ("DEPOSITO".equals(tipo)) comprobarPropiedad(usuario, destino);
        else comprobarPropiedad(usuario, origen);
    }

    private void comprobarPropiedad(Usuario usuario, String numero) throws SQLException {
        Cuenta cuenta = cuentas.buscarPorNumero(numero);
        if (cuenta == null || !usuario.getDuiCliente().equals(cuenta.getDuiCliente())) {
            throw new SecurityException("Solo puedes operar con tus propias cuentas.");
        }
    }

    private static String limpiar(String s) { return s == null || s.isBlank() ? null : s.trim().toUpperCase(); }
    private static String texto(String s, String defecto) { return s == null || s.isBlank() ? defecto : s.trim(); }
}
