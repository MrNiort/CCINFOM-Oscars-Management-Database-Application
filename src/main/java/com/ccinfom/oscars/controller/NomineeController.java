package com.ccinfom.oscars.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

import com.ccinfom.oscars.logic.NomineeService;
import com.ccinfom.oscars.model.Nominee;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * REST-style servlet for nominee CRUD operations.
 *
 * Endpoints:
 *   GET  /api/nominees              — all nominees sorted alphabetically
 *   GET  /api/nominees?role=Actor   — nominees filtered by role
 *   GET  /api/nominees?sort=name    — sort: id (default), name, name_desc, last   (combines with role)
 *   GET  /api/nominees?id=5        — single nominee by ID
 *   GET  /api/nominees/roles        — distinct role list (for dropdowns)
 *   POST /api/nominees              — create a new nominee
 *   PUT  /api/nominees              — update an existing nominee
 *   DELETE /api/nominees?id=5       — delete by ID
 */
@WebServlet(urlPatterns = {"/api/nominees", "/api/nominees/roles"})
public class NomineeController extends HttpServlet {

    private final NomineeService service = new NomineeService();
    private final Gson gson = new Gson();

    /* ===================== GET ===================== */

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String path = req.getServletPath() + (req.getPathInfo() != null ? req.getPathInfo() : "");

            // GET /api/nominees/roles — distinct roles for dropdown
            if (path.endsWith("/roles")) {
                List<String> roles = service.getDistinctRoles();
                out.print(gson.toJson(roles));
                return;
            }

            // GET /api/nominees?id=5 — single nominee
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = Integer.parseInt(idParam);
                Nominee nominee = service.getNomineeById(id);
                if (nominee == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(errorJson("Nominee not found with ID: " + id));
                } else {
                    out.print(gson.toJson(nominee));
                }
                return;
            }

            // GET /api/nominees[?role=Actor][&sort=name] — optional role filter and sort choice
            List<Nominee> list = service.getNominees(req.getParameter("role"), req.getParameter("sort"));
            out.print(gson.toJson(list));

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(errorJson(e.getMessage()));
        }
    }

    /* ===================== POST (Create) ===================== */

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String body = req.getReader().lines().collect(Collectors.joining());
            Nominee nominee = gson.fromJson(body, Nominee.class);

            int newId = service.addNominee(nominee);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            JsonObject result = new JsonObject();
            result.addProperty("message", "Nominee created successfully.");
            result.addProperty("nomineeId", newId);
            out.print(gson.toJson(result));

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(errorJson(e.getMessage()));
        }
    }

    /* ===================== PUT (Update) ===================== */

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String body = req.getReader().lines().collect(Collectors.joining());
            Nominee nominee = gson.fromJson(body, Nominee.class);

            boolean updated = service.updateNominee(nominee);

            if (updated) {
                JsonObject result = new JsonObject();
                result.addProperty("message", "Nominee updated successfully.");
                out.print(gson.toJson(result));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(errorJson("Nominee not found."));
            }

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(errorJson(e.getMessage()));
        }
    }

    /* ===================== DELETE ===================== */

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String idParam = req.getParameter("id");
            if (idParam == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(errorJson("Missing 'id' parameter."));
                return;
            }

            int id = Integer.parseInt(idParam);
            boolean deleted = service.deleteNominee(id);

            if (deleted) {
                JsonObject result = new JsonObject();
                result.addProperty("message", "Nominee deleted successfully.");
                out.print(gson.toJson(result));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(errorJson("Nominee not found with ID: " + id));
            }

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(errorJson("Invalid ID format."));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(errorJson(e.getMessage()));
        }
    }

    /* ===================== Helpers ===================== */

    private String errorJson(String message) {
        JsonObject obj = new JsonObject();
        obj.addProperty("error", message);
        return gson.toJson(obj);
    }
}