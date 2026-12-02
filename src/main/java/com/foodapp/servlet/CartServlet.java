package com.foodapp.servlet;

import com.foodapp.dao.CartDAO;
import com.foodapp.model.User;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * GET  /cart          : list the cart
 * POST /cart/add      : itemId
 * POST /cart/update   : itemId, qty
 * POST /cart/remove   : itemId
 * (login is enforced by AuthFilter)
 */
@WebServlet("/cart/*")
public class CartServlet extends HttpServlet {
    private final CartDAO dao = new CartDAO();

    private User user(HttpServletRequest req) { return (User) req.getSession().getAttribute("user"); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try { Http.ok(res, dao.list(user(req).id)); }
        catch (Exception e) { e.printStackTrace(); Http.error(res, 500, "Could not load the cart."); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String action = req.getPathInfo() == null ? "" : req.getPathInfo();
        int itemId = Http.intParam(req.getParameter("itemId"), -1);
        if (itemId < 1) { Http.error(res, 400, "Invalid item."); return; }
        try {
            int uid = user(req).id;
            switch (action) {
                case "/add" -> dao.add(uid, itemId);
                case "/update" -> dao.setQuantity(uid, itemId, Http.intParam(req.getParameter("qty"), 1));
                case "/remove" -> dao.remove(uid, itemId);
                default -> { Http.error(res, 404, "Unknown cart action."); return; }
            }
            Http.ok(res, dao.list(uid));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Cart update failed.");
        }
    }
}
