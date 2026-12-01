package com.ccinfom.oscars.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ccinfom.oscars.model.Category;

public class CategoryDAO {

    // The sort choice from the page is mapped to fixed SQL text (never paste the URL value into the query).
    // Proposal: category names A-Z within each category group, with the groups ordered by group name.
    // So EVERY choice keeps the groups in alphabetical order; the choice only changes the order inside each group.
    // Without a sort (other pages' dropdowns call /api/categories) the order is group, then name.
    private static final String DEFAULT_ORDER = "category_group, category_name";
    private static final Map<String, String> SORTS = Map.of(
        "code", "category_group, category_code",
        "name", "category_group, category_name",
        "grouped", DEFAULT_ORDER);   // same order as "name"; the page adds a heading row for each group

    public List<Category> findAll(String categoryGroup, String awardType, String status, String sort) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT category_code, category_name, category_group, award_type, year_introduced, status " +
            "FROM category WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (categoryGroup != null && !categoryGroup.trim().isEmpty()) {
            sql.append(" AND category_group = ?");
            params.add(categoryGroup.trim());
        }
        if (awardType != null && !awardType.trim().isEmpty()) {
            sql.append(" AND award_type = ?");
            params.add(awardType.trim());
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status.trim());
        }

        String order = (sort == null) ? DEFAULT_ORDER : SORTS.getOrDefault(sort, DEFAULT_ORDER);
        sql.append(" ORDER BY ").append(order);

        List<Category> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Category findByCode(String categoryCode) throws SQLException {
        String sql = "SELECT category_code, category_name, category_group, award_type, year_introduced, status " +
                     "FROM category WHERE category_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Map<String, Object>> findRelatedNominations(String categoryCode) throws SQLException {
        String sql = "SELECT n.nomination_id, n.ceremony_year, n.result, n.movie_id, m.movie_title " +
                     "FROM nomination n " +
                     "JOIN movie m ON n.movie_id = m.movie_id " +
                     "WHERE n.category_code = ? " +
                     "ORDER BY n.ceremony_year DESC, m.movie_title ASC";
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("nominationId", rs.getInt("nomination_id"));
                    row.put("ceremonyYear", rs.getInt("ceremony_year"));
                    row.put("result", rs.getString("result"));
                    row.put("movieId", rs.getInt("movie_id"));
                    row.put("movieTitle", rs.getString("movie_title"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public boolean insert(Category category) throws SQLException {
        String sql = "INSERT INTO category (category_code, category_name, category_group, award_type, year_introduced, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getCategoryCode());
            ps.setString(2, category.getCategoryName());
            ps.setString(3, category.getCategoryGroup());
            ps.setString(4, category.getAwardType());
            ps.setInt(5, category.getYearIntroduced());
            ps.setString(6, category.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Category category) throws SQLException {
        String sql = "UPDATE category SET category_name = ?, category_group = ?, award_type = ?, " +
                     "year_introduced = ?, status = ? WHERE category_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getCategoryGroup());
            ps.setString(3, category.getAwardType());
            ps.setInt(4, category.getYearIntroduced());
            ps.setString(5, category.getStatus());
            ps.setString(6, category.getCategoryCode());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String categoryCode) throws SQLException {
        String sql = "DELETE FROM category WHERE category_code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryCode);
            return ps.executeUpdate() > 0;
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
            rs.getString("category_code"),
            rs.getString("category_name"),
            rs.getString("category_group"),
            rs.getString("award_type"),
            rs.getInt("year_introduced"),
            rs.getString("status")
        );
    }
}