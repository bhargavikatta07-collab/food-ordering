package com.foodapp.servlet;

import com.foodapp.dao.ReviewDAO;
import com.foodapp.model.User;
import com.foodapp.util.Http;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/**
 * GET  /reviews?itemId=   : reviews of a dish (public)
 * POST /review            : itemId, rating (1-5), comment  (login enforced by AuthFilter)
 */
@WebServlet(urlPatterns = {"/reviews", "/review"})
public class ReviewServlet extends HttpServlet {
    private final ReviewDAO dao = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int itemId = Http.intParam(req.getParameter("itemId"), -1);
        if (itemId < 1) { Http.error(res, 400, "Invalid dish."); return; }
        try { Http.ok(res, dao.list(itemId)); }
        catch (Exception e) { e.printStackTrace(); Http.error(res, 500, "Could not load reviews."); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User u = (User) req.getSession().getAttribute("user");
        int itemId = Http.intParam(req.getParameter("itemId"), -1);
        int rating = Http.intParam(req.getParameter("rating"), 0);
        String comment = req.getParameter("comment") == null ? "" : req.getParameter("comment").trim();
        if (itemId < 1) { Http.error(res, 400, "Invalid dish."); return; }
        if (rating < 1 || rating > 5) { Http.error(res, 400, "Choose a rating from 1 to 5."); return; }
        if (comment.length() > 500) { Http.error(res, 400, "The review is too long (500 characters at most)."); return; }
        try {
            if (!dao.hasOrdered(u.id, itemId)) {
                Http.error(res, 403, "You can review a dish after you have ordered it.");
                return;
            }
            dao.save(u.id, itemId, rating, comment);
            Http.ok(res, Map.of("message", "Thank you for your review."));
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(res, 500, "Could not save your review.");
        }
    }
}