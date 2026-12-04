package web;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/salir")
public class LogoutServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!seguridad.TokenCsrf.valido(req)) { res.sendError(403); return; }
        if (req.getSession(false) != null) req.getSession(false).invalidate();
        res.sendRedirect(req.getContextPath() + "/login");
    }
}
