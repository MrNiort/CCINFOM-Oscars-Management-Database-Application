package com.ccinfom.oscars.data;

import com.ccinfom.oscars.model.Nomination;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Schema: nomination(nomination_id, ceremony_year, result, movie_id, category_code)
 *  movie(movie_id, movie_title), category(category_code, category_name),
 *  nominee(nominee_id, first_name, last_name, ..., movie_id, nomination_id) */
public class NominationDAO {

    private static final String SELECT =
        "SELECT n.nomination_id, n.ceremony_year, n.result, n.movie_id, n.category_code, " +
        "m.movie_title, c.category_name, " +
        "(SELECT GROUP_CONCAT(CONCAT(nm.first_name, ' ', nm.last_name) ORDER BY nm.last_name SEPARATOR ', ') " +
        "   FROM nominee nm WHERE nm.nomination_id = n.nomination_id) AS nominees " +
        "FROM nomination n " +
        "JOIN movie m ON n.movie_id = m.movie_id " +
        "JOIN category c ON n.category_code = c.category_code ";

    public List<Nomination> findAll(Integer year, String categoryCode) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (year != null) { sql.append("AND n.ceremony_year = ? "); params.add(year); }
        if (categoryCode != null) { sql.append("AND n.category_code = ? "); params.add(categoryCode); }
        sql.append("ORDER BY n.ceremony_year DESC, c.category_name, m.movie_title");

        List<Nomination> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        }
        return out;
    }

    public Nomination findById(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE n.nomination_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Nomination n) throws SQLException {
        String sql = "INSERT INTO nomination (ceremony_year, result, movie_id, category_code) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, n);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean update(Nomination n) throws SQLException {
        String sql = "UPDATE nomination SET ceremony_year=?, result=?, movie_id=?, category_code=? WHERE nomination_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, n);
            ps.setInt(5, n.getNominationId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM nomination WHERE nomination_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Another nomination in the same category+year already has this result (used for "Won"). */
    public boolean resultExists(String categoryCode, int year, String result, int excludeId) throws SQLException {
        String sql = "SELECT 1 FROM nomination WHERE category_code=? AND ceremony_year=? " +
                     "AND result=? AND nomination_id<>?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoryCode);
            ps.setInt(2, year);
            ps.setString(3, result);
            ps.setInt(4, excludeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /** Same movie nominated in the same category and year already. */
    public boolean duplicateExists(Nomination n) throws SQLException {
        String sql = "SELECT 1 FROM nomination WHERE movie_id=? AND category_code=? " +
                     "AND ceremony_year=? AND nomination_id<>?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, n.getMovieId());
            ps.setString(2, n.getCategoryCode());
            ps.setInt(3, n.getCeremonyYear());
            ps.setInt(4, n.getNominationId());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private void bind(PreparedStatement ps, Nomination n) throws SQLException {
        ps.setInt(1, n.getCeremonyYear());
        ps.setString(2, n.getResult());
        ps.setInt(3, n.getMovieId());
        ps.setString(4, n.getCategoryCode());
    }

    private Nomination map(ResultSet rs) throws SQLException {
        Nomination n = new Nomination();
        n.setNominationId(rs.getInt("nomination_id"));
        n.setCeremonyYear(rs.getInt("ceremony_year"));
        n.setResult(rs.getString("result"));
        n.setMovieId(rs.getInt("movie_id"));
        n.setCategoryCode(rs.getString("category_code"));
        n.setMovieTitle(rs.getString("movie_title"));
        n.setCategoryName(rs.getString("category_name"));
        String nominees = rs.getString("nominees");
        n.setNominees(nominees == null ? "" : nominees);
        return n;
    }
}
