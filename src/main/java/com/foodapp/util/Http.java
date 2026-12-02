package com.foodapp.util;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/** Small helpers for JSON responses. */
public class Http {
    private static final Gson GSON = new Gson();

    public static void json(HttpServletResponse res, int status, Object body) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().print(GSON.toJson(body));
    }
    public static void ok(HttpServletResponse res, Object body) throws IOException { json(res, 200, body); }
    public static void error(HttpServletResponse res, int status, String msg) throws IOException {
        json(res, status, Map.of("error", msg));
    }
    public static int intParam(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }
}
