package seguridad;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.RolUsuario;
import modelo.Usuario;

@WebFilter("/app/*")
public class FiltroAutenticacion implements Filter {
    @Override public void init(FilterConfig config) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        Usuario usuario = session == null ? null : (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String path = req.getServletPath();
        RolUsuario rol = usuario.getRol();
        boolean permitido = switch (path) {
            case "/app/admin" -> rol == RolUsuario.ADMINISTRADOR;
            case "/app/reportes" -> rol == RolUsuario.ADMINISTRADOR || rol == RolUsuario.CAJERO;
            case "/app/cliente" -> rol == RolUsuario.CLIENTE;
            default -> true;
        };
        if (!permitido) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Tu rol no tiene acceso a esta sección.");
            return;
        }
        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        req.setAttribute("csrfToken", TokenCsrf.obtener(session));
        chain.doFilter(request, response);
    }

    @Override public void destroy() { }
}
