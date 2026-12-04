package web;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import modelo.RolUsuario;
import modelo.Usuario;

@WebServlet("/app/inicio")
public class InicioServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Usuario u = (Usuario) req.getSession(false).getAttribute("usuario");
        String ruta = switch (u.getRol()) {
            case CLIENTE -> "/app/cliente";
            case CAJERO -> "/app/reportes";
            case ADMINISTRADOR -> "/app/admin";
        };
        res.sendRedirect(req.getContextPath() + ruta);
    }
}
