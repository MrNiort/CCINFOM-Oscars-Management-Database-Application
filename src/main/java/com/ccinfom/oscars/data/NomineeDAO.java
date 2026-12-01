package com.ccinfom.oscars.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ccinfom.oscars.model.Nominee;

/**
 * Data-access object for the {@code nominee} table.
 *
 * Covers full CRUD plus the two record-management views
 * required by Section 3.0:
 *   - View nominee records by role
 *   - Sort complete name alphabetically
 */
public class NomineeDAO {

    // The sort choice from the page is mapped to fixed SQL text (never paste the URL value into the query).
    private static final Map<String, String> SORTS = Map.of(
        "id", "ne.nominee_id",
        "name", "ne.first_name, ne.last_name",                  // complete name A-Z, as it is displayed
        "name_desc", "ne.first_name DESC, ne.last_name DESC",
        "last", "ne.last_name, ne.first_name");                 // last name first

    /* =======================================================
     *  CREATE
     * ======================================================= */

    public int insert(Nominee n) throws SQLException {
        String sql = "INSERT INTO nominee "
                   + "(last_name, first_name, gender, role, movie_id, nomination_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, n.getLastName());
            ps.setString(2, n.getFirstName());
            ps.setString(3, n.getGender());
            ps.setString(4, n.getRole());
            ps.setInt   (5, n.getMovieId());
            ps.setInt   (6, n.getNominationId());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    n.setNomineeId(keys.getInt(1));
                }
            }
        }
        return n.getNomineeId();
    }

    /* =======================================================
     *  READ — single record
     * ======================================================= */

    public Nominee findById(int nomineeId) throws SQLException {
        String sql = "SELECT ne.nominee_id, ne.last_name, ne.first_name, "
                   + "       ne.gender, ne.role, ne.movie_id, ne.nomination_id, "
                   + "       m.movie_title, c.category_name, "
                   + "       n.ceremony_year, n.result "
                   + "FROM   nominee ne "
                   + "JOIN   movie m       ON ne.movie_id      = m.movie_id "
                   + "JOIN   nomination n  ON ne.nomination_id  = n.nomination_id "
                   + "JOIN   category c    ON n.category_code   = c.category_code "
                   + "WHERE  ne.nominee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nomineeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowFull(rs);
                }
            }
        }
        return null;
    }

    /* =======================================================
     *  READ — all nominees (sorted alphabetically by name)
     *  Section 3.0: "Sort complete name alphabetically"
     * ======================================================= */

    public List<Nominee> findAllSorted() throws SQLException {
        String sql = "SELECT ne.nominee_id, ne.last_name, ne.first_name, "
                   + "       ne.gender, ne.role, ne.movie_id, ne.nomination_id, "
                   + "       m.movie_title, c.category_name, "
                   + "       n.ceremony_year, n.result "
                   + "FROM   nominee ne "
                   + "JOIN   movie m       ON ne.movie_id      = m.movie_id "
                   + "JOIN   nomination n  ON ne.nomination_id  = n.nomination_id "
                   + "JOIN   category c    ON n.category_code   = c.category_code "
                   + "ORDER BY ne.last_name ASC, ne.first_name ASC";

        return executeList(sql);
    }

    /* =======================================================
     *  READ — list with an optional role filter and a sort choice
     *  Section 3.0: "Viewing nominee records by role" and "Sort complete name alphabetically"
     * ======================================================= */

    public List<Nominee> findAll(String role, String sort) throws SQLException {
        StringBuilder sql = new StringBuilder(
              "SELECT ne.nominee_id, ne.last_name, ne.first_name, "
            + "       ne.gender, ne.role, ne.movie_id, ne.nomination_id, "
            + "       m.movie_title, c.category_name, "
            + "       n.ceremony_year, n.result "
            + "FROM   nominee ne "
            + "JOIN   movie m       ON ne.movie_id      = m.movie_id "
            + "JOIN   nomination n  ON ne.nomination_id  = n.nomination_id "
            + "JOIN   category c    ON n.category_code   = c.category_code ");
        boolean hasRole = role != null && !role.isBlank();
        if (hasRole) {
            sql.append("WHERE ne.role = ? ");
        }
        String order = (sort == null) ? "ne.nominee_id" : SORTS.getOrDefault(sort, "ne.nominee_id");
        sql.append("ORDER BY ").append(order);

        List<Nominee> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (hasRole) {
                ps.setString(1, role.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowFull(rs));
                }
            }
        }
        return list;
    }

    /* =======================================================
     *  READ — nominees filtered by role
     *  Section 3.0: "Viewing nominee records by role"
     * ======================================================= */

    public List<Nominee> findByRole(String role) throws SQLException {
        String sql = "SELECT ne.nominee_id, ne.last_name, ne.first_name, "
                   + "       ne.gender, ne.role, ne.movie_id, ne.nomination_id, "
                   + "       m.movie_title, c.category_name, "
                   + "       n.ceremony_year, n.result "
                   + "FROM   nominee ne "
                   + "JOIN   movie m       ON ne.movie_id      = m.movie_id "
                   + "JOIN   nomination n  ON ne.nomination_id  = n.nomination_id "
                   + "JOIN   category c    ON n.category_code   = c.category_code "
                   + "WHERE  ne.role = ? "
                   + "ORDER BY ne.last_name ASC, ne.first_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, role);

            List<Nominee> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowFull(rs));
                }
            }
            return list;
        }
    }

    /* =======================================================
     *  READ — distinct roles (for the filter dropdown)
     * ======================================================= */

    public List<String> findDistinctRoles() throws SQLException {
        String sql = "SELECT DISTINCT role FROM nominee ORDER BY role ASC";

        List<String> roles = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                roles.add(rs.getString("role"));
            }
        }
        return roles;
    }

    /* =======================================================
     *  UPDATE
     * ======================================================= */

    public boolean update(Nominee n) throws SQLException {
        String sql = "UPDATE nominee "
                   + "SET last_name = ?, first_name = ?, gender = ?, "
                   + "    role = ?, movie_id = ?, nomination_id = ? "
                   + "WHERE nominee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, n.getLastName());
            ps.setString(2, n.getFirstName());
            ps.setString(3, n.getGender());
            ps.setString(4, n.getRole());
            ps.setInt   (5, n.getMovieId());
            ps.setInt   (6, n.getNominationId());
            ps.setInt   (7, n.getNomineeId());

            return ps.executeUpdate() > 0;
        }
    }

    /* =======================================================
     *  DELETE
     * ======================================================= */

    public boolean delete(int nomineeId) throws SQLException {
        String sql = "DELETE FROM nominee WHERE nominee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nomineeId);
            return ps.executeUpdate() > 0;
        }
    }

    /* =======================================================
     *  DESIGN RULES: movie and award type of a nomination
     *  Returns null when the nomination does not exist.
     * ======================================================= */

    public Map<String, Object> findNominationInfo(int nominationId) throws SQLException {
        String sql = "SELECT n.movie_id, c.award_type "
                   + "FROM   nomination n "
                   + "JOIN   category c ON n.category_code = c.category_code "
                   + "WHERE  n.nomination_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nominationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> info = new HashMap<>();
                info.put("movieId", rs.getInt("movie_id"));
                info.put("awardType", rs.getString("award_type"));
                return info;
            }
        }
    }

    /* =======================================================
     *  HELPERS
     * ======================================================= */

    /** Runs a parameterless SELECT and returns the result list. */
    private List<Nominee> executeList(String sql) throws SQLException {
        List<Nominee> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowFull(rs));
            }
        }
        return list;
    }

    /** Maps a ResultSet row that includes joined columns. */
    private Nominee mapRowFull(ResultSet rs) throws SQLException {
        Nominee ne = new Nominee();
        ne.setNomineeId   (rs.getInt   ("nominee_id"));
        ne.setLastName    (rs.getString("last_name"));
        ne.setFirstName   (rs.getString("first_name"));
        ne.setGender      (rs.getString("gender"));
        ne.setRole        (rs.getString("role"));
        ne.setMovieId     (rs.getInt   ("movie_id"));
        ne.setNominationId(rs.getInt   ("nomination_id"));
        ne.setMovieTitle  (rs.getString("movie_title"));
        ne.setCategoryName(rs.getString("category_name"));
        ne.setCeremonyYear(rs.getInt   ("ceremony_year"));
        ne.setResult      (rs.getString("result"));
        return ne;
    }
}