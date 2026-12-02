package com.foodapp.servlet;

import com.foodapp.dao.MenuDAO;
import com.foodapp.model.MenuItem;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * GET  /admin/menu          : all dishes, including hidden ones
 * POST /admin/menu/save     : id (empty = new), name, category, price, description, image, available
 * POST /admin/menu/toggle   : id, available
 * (administrator role is enforced by AuthFilter)
 */
@WebServlet(urlPatterns = {"/admin/menu", "/admin/menu/save", "/admin/menu/toggle"})
public class AdminMenuServlet extends HttpServlet {
    private final MenuDAO dao = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try { Http.ok(res, dao.findAll()); }
        catch (Exception e) { e.printStackTrace(); Http.error(res, 500, "Could not load the menu."); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            if (req.getServletPath().endsWith("/toggle")) {
                int id = Http.intParam(req.getParameter("id"), -1);
                boolean on = "true".equals(req.getParameter("available"));
                if (id < 1 || !dao.setAvailable(id, on)) { Http.error(res, 400, "Dish not found."); return; }
                Http.ok(res, Map.of("id", id, "available", on));
                return;
            }
            MenuItem m = new MenuItem();
            m.id = Math.max(0, Http.intParam(req.getParameter("id"), 0));
            m.name = param(req, "name");
            m.category = param(req, "category");
            m.description = param(req, "description");
            m.image = param(req, "image");
            m.available = !"false".equals(req.getParameter("available"));
            try { m.price = Double.parseDouble(param(req, "price")); } catch (NumberFormatException e) { m.price = -1; }

            if (m.name.length() < 2 || m.name.length() > 100) { Http.error(res, 400, "Dish name must have 2 to 100 characters."); return; }
            if (m.category.isEmpty() || m.category.length() > 40) { Http.error(res, 400, "Enter a category (40 characters at most)."); return; }
            if (m.price <= 0 || m.price > 100000) { Http.error(res, 400, "Enter a valid price."); return; }
            if (m.description.length() > 255) { Http.error(res, 400, "The description is too long (255 characters at most)."); return; }
            if (!m.image.isEmpty() && !m.image.matches("^images/[\\w.\\- ]{1,100}$")) {
                Http.error(res, 400, "Image must be a file inside the images folder, for example images/pizza.jpg.");
                return;
            }
            if (m.image.isEmpty()) m.image = null;
            dao.save(m);
            Http.ok(res, Map.of("message", "Dish saved."));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Could not save the dish.");
        }
    }
    private static String param(HttpServletRequest r, String k) { String v = r.getParameter(k); return v == null ? "" : v.trim(); }
}