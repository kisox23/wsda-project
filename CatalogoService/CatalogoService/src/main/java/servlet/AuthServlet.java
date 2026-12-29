package servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {

    private static final String ADMIN_USER = util.ConfigLoader.get("admin.username");
    private static final String ADMIN_PASS = util.ConfigLoader.get("admin.password");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String user = req.getParameter("username");
        String pass = req.getParameter("password");

        boolean credentialsConfigured =
                ADMIN_USER != null && !ADMIN_USER.isBlank()
                && ADMIN_PASS != null && !ADMIN_PASS.isBlank();

        if (credentialsConfigured && ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass)) {
            // Ruota la sessione dopo l'autenticazione per ridurre il rischio di session fixation.
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("loggedIn", true);
            resp.sendRedirect(req.getContextPath() + "/admin");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.jsp?error=1");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }
}