package com.foodapp.servlet;

import com.foodapp.dao.OrderDAO;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * GET  /admin/orders        : all orders
 * POST /admin/order/status  : id, status   (delivery management)
 * (administrator role is enforced by AuthFilter)
 */
@WebServlet(urlPatterns = {"/admin/orders", "/admin/order/status"})
public class AdminServlet extends HttpServlet {
    private final OrderDAO dao = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try { Http.ok(res, dao.list(0)); }
        catch (Exception e) { e.printStackTrace(); Http.error(res, 500, "Could not load orders."); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int id = Http.intParam(req.getParameter("id"), -1);
        String status = req.getParameter("status");
        try {
            if (id < 1 || status == null || !dao.updateStatus(id, status)) {
                Http.error(res, 400, "Invalid order or status.");
                return;
            }
            Http.ok(res, Map.of("id", id, "status", status));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Could not update the status.");
        }
    }
}
