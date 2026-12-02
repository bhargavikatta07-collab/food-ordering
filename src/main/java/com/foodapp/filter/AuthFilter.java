package com.foodapp.filter;

import com.foodapp.model.User;
import com.foodapp.util.Http;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Protects customer endpoints (login needed) and admin endpoints (ADMIN role needed). */
@WebFilter(urlPatterns = {"/cart", "/cart/*", "/order/*", "/orders", "/review", "/admin/*"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("user");
        if (u == null) { Http.error(res, 401, "Please log in first."); return; }
        if (req.getServletPath().startsWith("/admin") && !u.isAdmin()) {
            Http.error(res, 403, "Administrator access only.");
            return;
        }
        chain.doFilter(rq, rs);
    }
}