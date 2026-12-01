package com.ccinfom.oscars.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ccinfom.oscars.logic.CategoryService;
import com.ccinfom.oscars.model.Category;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/categories")
public class CategoryController extends HttpServlet {
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String code = req.getParameter("code");

        try {
            if (code != null && !code.trim().isEmpty()) {
                Category category = categoryService.getCategoryByCode(code);
                if (category == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\":\"Category not found\"}");
                    return;
                }
                List<Map<String, Object>> nominations = categoryService.getRelatedNominations(code);
                resp.getWriter().write(toDetailJson(category, nominations));
            } else {
                String group = req.getParameter("categoryGroup");
                String awardType = req.getParameter("awardType");
                String status = req.getParameter("status");
                String sort = req.getParameter("sort");   // code, name or grouped; see CategoryDAO
                List<Category> categories = categoryService.getCategories(group, awardType, status, sort);
                resp.getWriter().write(toListJson(categories));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Category category = parseCategory(req);
            categoryService.createCategory(category);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write("{\"message\":\"Category created successfully\",\"categoryCode\":\"" + escape(category.getCategoryCode()) + "\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            resp.getWriter().write("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            Category category = parseCategory(req);
            boolean updated = categoryService.updateCategory(category);
            if (!updated) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Category not found\"}");
                return;
            }
            resp.getWriter().write("{\"message\":\"Category updated successfully\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String code = req.getParameter("code");
        try {
            boolean deleted = categoryService.deleteCategory(code);
            if (!deleted) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Category not found\"}");
                return;
            }
            resp.getWriter().write("{\"message\":\"Category deleted successfully\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"" + escape(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            resp.getWriter().write("{\"error\":\"Cannot delete category with existing nominations.\"}");
        }
    }

    private Category parseCategory(HttpServletRequest req) throws IOException {
        Map<String, String> data = readFlatJson(req);
        Category c = new Category();
        c.setCategoryCode(data.getOrDefault("categoryCode", req.getParameter("categoryCode")));
        c.setCategoryName(data.getOrDefault("categoryName", req.getParameter("categoryName")));
        c.setCategoryGroup(data.getOrDefault("categoryGroup", req.getParameter("categoryGroup")));
        c.setAwardType(data.getOrDefault("awardType", req.getParameter("awardType")));
        String yearStr = data.getOrDefault("yearIntroduced", req.getParameter("yearIntroduced"));
        c.setYearIntroduced(yearStr != null && !yearStr.isEmpty() ? Integer.parseInt(yearStr) : 0);
        c.setStatus(data.getOrDefault("status", req.getParameter("status")));
        return c;
    }

    private Map<String, String> readFlatJson(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        Map<String, String> map = new HashMap<>();
        Pattern p = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"])*)\"|(-?\\d+))");
        Matcher m = p.matcher(sb.toString());
        while (m.find()) {
            String key = m.group(1);
            String val = m.group(2) != null ? m.group(2).replace("\\\"", "\"").replace("\\\\", "\\") : m.group(3);
            map.put(key, val);
        }
        return map;
    }

    private String toJson(Category c) {
        return "{"
            + "\"categoryCode\":\"" + escape(c.getCategoryCode()) + "\","
            + "\"categoryName\":\"" + escape(c.getCategoryName()) + "\","
            + "\"categoryGroup\":\"" + escape(c.getCategoryGroup()) + "\","
            + "\"awardType\":\"" + escape(c.getAwardType()) + "\","
            + "\"yearIntroduced\":" + c.getYearIntroduced() + ","
            + "\"status\":\"" + escape(c.getStatus()) + "\""
            + "}";
    }

    private String toListJson(List<Category> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    private String toDetailJson(Category c, List<Map<String, Object>> nominations) {
        StringBuilder nomSb = new StringBuilder("[");
        for (int i = 0; i < nominations.size(); i++) {
            if (i > 0) nomSb.append(",");
            Map<String, Object> n = nominations.get(i);
            nomSb.append("{")
                 .append("\"nominationId\":").append(n.get("nominationId")).append(",")
                 .append("\"ceremonyYear\":").append(n.get("ceremonyYear")).append(",")
                 .append("\"result\":\"").append(escape(String.valueOf(n.get("result")))).append("\",")
                 .append("\"movieId\":").append(n.get("movieId")).append(",")
                 .append("\"movieTitle\":\"").append(escape(String.valueOf(n.get("movieTitle")))).append("\"")
                 .append("}");
        }
        nomSb.append("]");
        return "{\"category\":" + toJson(c) + ",\"nominations\":" + nomSb + "}";
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}