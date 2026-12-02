package com.foodapp.servlet;

import com.foodapp.dao.UserDAO;
import com.foodapp.model.User;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

/** POST /login: checks the password hash and starts a session. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim().toLowerCase();
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        try {
            User u = new UserDAO().findByEmail(email);
            if (u == null || !BCrypt.checkpw(password, u.passwordHash)) {
                Http.error(res, 401, "Invalid email or password.");
                return;
            }
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();          // avoid session fixation
            HttpSession s = req.getSession(true);
            s.setMaxInactiveInterval(30 * 60);
            s.setAttribute("user", u);
            Http.ok(res, Map.of("name", u.name, "role", u.role));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Server error. Please try again.");
        }
    }
}
