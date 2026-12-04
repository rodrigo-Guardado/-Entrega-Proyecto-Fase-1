package seguridad;

import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class TokenCsrf {
    private static final String CLAVE = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();
    private TokenCsrf() { }

    public static String obtener(HttpSession session) {
        String token = (String) session.getAttribute(CLAVE);
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CLAVE, token);
        }
        return token;
    }

    public static boolean valido(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String expected = (String) session.getAttribute(CLAVE);
        String received = request.getParameter("csrfToken");
        return expected != null && expected.equals(received);
    }
}
