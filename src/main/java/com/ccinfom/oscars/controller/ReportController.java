package com.ccinfom.oscars.controller;

import com.ccinfom.oscars.logic.ReportService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * REST-style servlet for the Section 4.0 reports (shared file).
 *
 *   GET /api/reports/top-movies?year=2026            year required   (Cruz)
 *   GET /api/reports/nominee-achievements?year=2026  year required   (Rinon)
 *   GET /api/reports/category-winners[?year=2026]    year optional   (Calingo)
 *   GET /api/reports/category-group?year=2026        year required   (Armedilla, not wired yet)
 */
@WebServlet(urlPatterns = {
    "/api/reports/nominee-achievements",
    "/api/reports/top-movies",
    "/api/reports/category-winners",
    "/api/reports/category-group"
})
public class ReportController extends HttpServlet {

    private final ReportService service = new ReportService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String path = req.getServletPath();
            String yearParam = req.getParameter("year");
            Integer year = (yearParam == null || yearParam.isBlank())
                    ? null : Integer.valueOf(yearParam.trim());

            // Category Winners: a blank year means "all years"
            if (path.endsWith("/category-winners")) {
                out.print(gson.toJson(service.getCategoryWinners(year)));
                return;
            }

            // Every other report needs a ceremony year
            if (year == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(errorJson("Missing required 'year' parameter."));
                return;
            }

            if (path.endsWith("/top-movies")) {
                out.print(gson.toJson(service.getTopMovies(year)));

            } else if (path.endsWith("/nominee-achievements")) {
                out.print(gson.toJson(service.getNomineeAchievements(year)));

            } else if (path.endsWith("/category-group")) {
                // TODO: Armedilla, wire up service.getCategoryGroupReport(year)
                resp.setStatus(HttpServletResponse.SC_NOT_IMPLEMENTED);
                out.print(errorJson("Category Group Report not implemented yet."));

            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(errorJson("Unknown report endpoint."));
            }

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(errorJson("Year must be a valid integer."));
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(errorJson(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(errorJson(e.getMessage()));
        }
    }

    private String errorJson(String message) {
        JsonObject obj = new JsonObject();
        obj.addProperty("error", message);
        return gson.toJson(obj);
    }
}