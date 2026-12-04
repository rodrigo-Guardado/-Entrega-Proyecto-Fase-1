package web;

import dao.ReporteDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import modelo.TipoTransaccion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@WebServlet("/app/reportes")
public class ReportesServlet extends HttpServlet {
    private static final Logger LOG = LogManager.getLogger(ReportesServlet.class);
    private final ReporteDAO reportes = new ReporteDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String reporte = req.getParameter("tipo");
        if (reporte == null) reporte = "activos";
        try {
            req.setAttribute("tipoReporte", reporte);
            switch (reporte) {
                case "activos" -> req.setAttribute("cuentas", reportes.cuentasActivas());
                case "bloqueadas" -> req.setAttribute("cuentas", reportes.cuentasBloqueadas());
                case "clientes" -> req.setAttribute("clientes", reportes.clientesRegistrados());
                case "historial" -> req.setAttribute("movimientos", reportes.historial());
                case "cuenta" -> {
                    String numero = req.getParameter("numeroCuenta");
                    req.setAttribute("numeroCuenta", numero);
                    req.setAttribute("movimientos", numero == null || numero.isBlank()
                            ? java.util.List.of() : reportes.transaccionesPorCuenta(numero));
                }
                case "totales" -> {
                    req.setAttribute("depositado", reportes.totalDepositado());
                    req.setAttribute("retirado", reportes.totalRetirado());
                    req.setAttribute("transferido", reportes.totalTransferido());
                }
                default -> { res.sendError(400, "Reporte no reconocido."); return; }
            }
            req.getRequestDispatcher("/WEB-INF/vistas/reportes.jsp").forward(req, res);
        } catch (SQLException ex) {
            LOG.error("No se pudo generar el reporte {}", reporte, ex);
            throw new ServletException("No se pudo generar el reporte.", ex);
        }
    }
}
