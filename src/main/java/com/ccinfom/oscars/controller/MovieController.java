package com.ccinfom.oscars.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import com.ccinfom.oscars.logic.MovieService;
import com.ccinfom.oscars.model.Movie;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/movies")
public class MovieController extends HttpServlet {
    private final MovieService service = new MovieService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String id = req.getParameter("id");
            if (id != null) {
                int movieId = Integer.parseInt(id);
                if ("true".equals(req.getParameter("related"))) {
                    send(resp, 200, service.getNominations(movieId));   // <- the new line
                } else {
                    Movie m = service.get(movieId);
                    if (m == null)
                        send(resp, 404, Map.of("error", "Movie not found."));
                    else
                        send(resp, 200, m);
                }
            } else {
                send(resp, 200, service.list(req.getParameter("search"), req.getParameter("genre"), req.getParameter("sort")));
            }
        } catch (Exception e) {
            fail(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            req.setCharacterEncoding("UTF-8");
            Movie m = gson.fromJson(req.getReader(), Movie.class);
            int id = service.create(m);
            send(resp, 201, Map.of("movieId", id));
        } catch (Exception e) { 
            fail(resp, e); 
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            req.setCharacterEncoding("UTF-8");
            Movie m = gson.fromJson(req.getReader(), Movie.class);
            if (service.update(m)) send(resp, 200, Map.of("message", "Updated."));
            else send(resp, 404, Map.of("error", "Movie not found."));
        } catch (Exception e) { 
            fail(resp, e); 
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            if (service.delete(id)) send(resp, 200, Map.of("message", "Deleted."));
            else send(resp, 404, Map.of("error", "Movie not found."));
        } catch (Exception e) { 
            fail(resp, e); 
        }
    }

    private void send(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(gson.toJson(body));
    }

    private void fail(HttpServletResponse resp, Exception e) throws IOException {
        if (e instanceof JsonParseException) {
            send(resp, 400, Map.of("error", "Invalid request data."));
        } else if (e instanceof IllegalArgumentException) {
            send(resp, 400, Map.of("error", e.getMessage()));
        } else if (e instanceof SQLException) {
            e.printStackTrace();
            send(resp, 500, Map.of("error", "Database error."));
        } else {
            e.printStackTrace();
            send(resp, 500, Map.of("error", "Server error."));
        }
    }
}
