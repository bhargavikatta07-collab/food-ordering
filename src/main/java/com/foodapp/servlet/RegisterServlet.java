package com.foodapp.servlet;

import com.foodapp.dao.UserDAO;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

/** POST /register: creates a customer account with a hashed password. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String name = trim(req.getParameter("name"));
        String email = trim(req.getParameter("email")).toLowerCase();
        String phone = trim(req.getParameter("phone"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        if (name.length() < 2) { Http.error(res, 400, "Please enter your name."); return; }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { Http.error(res, 400, "Enter a valid email address."); return; }
        if (!phone.isEmpty() && !phone.matches("\\d{10,15}")) { Http.error(res, 400, "Phone must have 10 to 15 digits."); return; }
        if (password.length() < 6) { Http.error(res, 400, "Password must have at least 6 characters."); return; }

        try {
            boolean created = new UserDAO().create(name, email, phone, BCrypt.hashpw(password, BCrypt.gensalt()), "CUSTOMER");
            if (!created) { Http.error(res, 409, "This email is already registered."); return; }
            Http.json(res, 201, Map.of("message", "Account created. Please log in."));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Server error. Please try again.");
        }
    }
    private static String trim(String s) { return s == null ? "" : s.trim(); }
}
