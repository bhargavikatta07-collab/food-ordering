package com.foodapp.servlet;

import com.foodapp.dao.OrderDAO;
import com.foodapp.model.User;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * POST /order/place : address, payment (COD | UPI | CARD), upi (when payment = UPI)
 * GET  /order/quote : subtotal, delivery fee and total of the current cart
 * GET  /orders      : my orders with status
 */
@WebServlet(urlPatterns = {"/order/place", "/order/quote", "/orders"})
public class OrderServlet extends HttpServlet {
    private final OrderDAO dao = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User u = (User) req.getSession().getAttribute("user");
        String address = req.getParameter("address") == null ? "" : req.getParameter("address").trim();
        String payment = req.getParameter("payment") == null ? "COD" : req.getParameter("payment").trim().toUpperCase();
        String upi = req.getParameter("upi") == null ? "" : req.getParameter("upi").trim();
        if (address.length() < 8) { Http.error(res, 400, "Please enter a complete delivery address."); return; }
        if (address.length() > 255) { Http.error(res, 400, "The address is too long."); return; }
        if (!OrderDAO.PAYMENT_METHODS.contains(payment)) { Http.error(res, 400, "Choose a payment method."); return; }
        if ("UPI".equals(payment) && !upi.matches("^[\\w.\\-]{2,}@[A-Za-z]{2,}$")) {
            Http.error(res, 400, "Enter a valid UPI ID, for example name@upi.");
            return;
        }
        try {
            int id = dao.place(u.id, address, payment);
            if (id < 0) { Http.error(res, 400, "Your cart is empty."); return; }
            Http.json(res, 201, Map.of("orderId", id, "status", "Placed"));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Could not place the order.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            if ("/order/quote".equals(req.getServletPath())) {
                double subtotal = dao.cartSubtotal(u.id);
                double fee = OrderDAO.deliveryFee(subtotal);
                Map<String, Object> q = new LinkedHashMap<>();
                q.put("subtotal", subtotal);
                q.put("deliveryFee", fee);
                q.put("total", Math.round((subtotal + fee) * 100) / 100.0);
                q.put("deliveryCharge", OrderDAO.deliveryCharge());
                q.put("freeAbove", OrderDAO.freeDeliveryAbove());
                Http.ok(res, q);
                return;
            }
            Http.ok(res, dao.list(u.id));
        } catch (Exception e) { e.printStackTrace(); Http.error(res, 500, "Could not load your data."); }
    }
}