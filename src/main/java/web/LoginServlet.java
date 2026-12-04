package web;

import dao.UsuarioDAO;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import modelo.Usuario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seguridad.TokenCsrf;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final Logger LOG = LogManager.getLogger(LoginServlet.class);
    private final UsuarioDAO usuarios = new UsuarioDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getSession(false) != null && req.getSession(false).getAttribute("usuario") != null) {
            res.sendRedirect(req.getContextPath() + "/app/inicio"); return;
        }
        TokenCsrf.obtener(req.getSession(true));
        req.setAttribute("csrfToken", TokenCsrf.obtener(req.getSession(false)));
        req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, res);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!TokenCsrf.valido(req)) { res.sendError(403); return; }
        String nombre = req.getParameter("usuario");
        String clave = req.getParameter("clave");
        try {
            Usuario usuario = usuarios.autenticar(nombre, clave);
            if (usuario == null) {
                LOG.warn("Inicio de sesión rechazado para usuario={}", nombre);
                req.setAttribute("error", "Usuario o contraseña incorrectos.");
                req.setAttribute("csrfToken", TokenCsrf.obtener(req.getSession(true)));
                req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, res);
                return;
            }
            HttpSession anterior = req.getSession(false);
            if (anterior != null) anterior.invalidate();
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(20 * 60);
            session.setAttribute("usuario", usuario);
            TokenCsrf.obtener(session);
            LOG.info("Sesión iniciada: usuario={}, rol={}", usuario.getNombreUsuario(), usuario.getRol());
            res.sendRedirect(req.getContextPath() + "/app/inicio");
        } catch (SQLException ex) {
            LOG.error("No se pudo iniciar sesión por un error de base de datos", ex);
            req.setAttribute("error", "No se pudo conectar con el sistema. Revisa la base de datos.");
            req.setAttribute("csrfToken", TokenCsrf.obtener(req.getSession(true)));
            req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, res);
        }
    }
}
