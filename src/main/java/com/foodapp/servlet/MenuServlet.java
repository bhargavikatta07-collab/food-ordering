package com.foodapp.servlet;

import com.foodapp.dao.MenuDAO;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** GET /menu?category=..&q=..: dishes loaded from the database. */
@WebServlet("/menu")
public class MenuServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Http.ok(res, new MenuDAO().find(req.getParameter("category"), req.getParameter("q")));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Could not load the menu.");
        }
    }
}