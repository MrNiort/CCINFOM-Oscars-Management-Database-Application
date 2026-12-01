package com.ccinfom.oscars.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import com.ccinfom.oscars.logic.NominationService;   // Tomcat 9 or older: javax.servlet.*
import com.ccinfom.oscars.model.Nomination;
import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** REST-style: GET /api/nominations[?year=&categoryCode=&result=&sort=]  (sort: id, id_desc, year_asc, year_desc, grouped, category_grouped), GET /api/nominations/{id}, POST, PUT /{id}, DELETE /{id} */
@WebServlet("/api/nominations/*")
public class NominationController extends HttpServlet {
    private final NominationService service = new NominationService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer id = idFromPath(req);
            if (id == null) {
                send(resp, 200, service.list(intParam(req, "year"), strParam(req, "categoryCode"), strParam(req, "result"), strParam(req, "sort")));
            } else {
                Nomination n = service.get(id);
                if (n == null) send(resp, 404, Map.of("error", "Nomination not found."));
                else send(resp, 200, n);
            }
        } catch (Exception e) { fail(resp, e); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Nomination n = gson.fromJson(req.getReader(), Nomination.class);
            int newId = service.create(n);
            send(resp, 201, Map.of("nominationId", newId));
        } catch (Exception e) { fail(resp, e); }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer id = idFromPath(req);
            if (id == null) { send(resp, 400, Map.of("error", "Nomination id is required.")); return; }
            Nomination n = gson.fromJson(req.getReader(), Nomination.class);
            n.setNominationId(id);
            if (service.update(n)) send(resp, 200, Map.of("ok", true));
            else send(resp, 404, Map.of("error", "Nomination not found."));
        } catch (Exception e) { fail(resp, e); }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Integer id = idFromPath(req);
            if (id == null) { send(resp, 400, Map.of("error", "Nomination id is required.")); return; }
            if (service.delete(id)) send(resp, 200, Map.of("ok", true));
            else send(resp, 404, Map.of("error", "Nomination not found."));
        } catch (Exception e) { fail(resp, e); }
    }

    private Integer idFromPath(HttpServletRequest req) {
        String p = req.getPathInfo();
        if (p == null || p.equals("/")) return null;
        return Integer.parseInt(p.substring(1));
    }

    private Integer intParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return (v == null || v.isBlank()) ? null : Integer.valueOf(v.trim());
    }

    private String strParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    private void fail(HttpServletResponse resp, Exception e) throws IOException {
        if (e instanceof IllegalArgumentException) {          // validation + bad numbers
            send(resp, 400, Map.of("error", e.getMessage()));
        } else if (e instanceof SQLException) {
            e.printStackTrace();
            send(resp, 500, Map.of("error", "Database error. Check that the movie and category exist."));
        } else {
            e.printStackTrace();
            send(resp, 500, Map.of("error", "Unexpected server error."));
        }
    }

    private void send(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(body));
    }
}