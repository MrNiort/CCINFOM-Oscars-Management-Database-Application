package com.ccinfom.oscars.data;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ccinfom.oscars.model.Movie;

public class MovieDAO {

    // The sort choice from the page is mapped to fixed SQL text (ORDER BY cannot use a ? parameter,
    // and the URL value must never be pasted into the query).
    private static final Map<String, String> SORTS = Map.of(
        "id", "movie_id",
        "id_desc", "movie_id DESC",
        "title", "movie_title",                       // proposal: sort movie title alphabetically
        "title_desc", "movie_title DESC",
        "release_desc", "release_date DESC",
        "director", "director, movie_title");         // proposal: group by director, titles A-Z inside each group

    private Movie map(ResultSet rs) throws SQLException {
        Movie m = new Movie();
        m.setMovieId(rs.getInt("movie_id"));
        m.setMovieTitle(rs.getString("movie_title"));
        m.setDirector(rs.getString("director"));
        m.setGenre(rs.getString("genre"));
        m.setDurationInMinutes(rs.getInt("duration_in_minutes"));
        m.setAgeRating(rs.getString("age_rating"));
        m.setReleaseDate(rs.getString("release_date"));
        return m;
    }

    /** Proposal 3.0: view by genre and release date (year); sort by title or group by director. */
    public List<Movie> findAll(String search, String genre, Integer year, String sort) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM movie WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND movie_title LIKE ?");
            params.add("%" + search.trim() + "%");
        }
        if (genre != null && !genre.isBlank()) {
            sql.append(" AND genre = ?");
            params.add(genre.trim());
        }
        if (year != null) {
            sql.append(" AND YEAR(release_date) = ?");
            params.add(year);
        }
        String order = (sort == null) ? "movie_id" : SORTS.getOrDefault(sort, "movie_id");
        sql.append(" ORDER BY ").append(order);

        List<Movie> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Movie findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM movie WHERE movie_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Nominations of one movie (with the nominees of each), for the movie's View page. */
    public List<Map<String, Object>> findNominations(int movieId) throws SQLException {
        String sql = "SELECT n.nomination_id, n.ceremony_year, n.result, c.category_name, "
            + "ne.nominee_id, ne.first_name, ne.last_name, ne.role "
            + "FROM nomination n "
            + "JOIN category c ON c.category_code = n.category_code "
            + "LEFT JOIN nominee ne ON ne.nomination_id = n.nomination_id "
            + "WHERE n.movie_id = ? "
            + "ORDER BY n.ceremony_year DESC, c.category_name, ne.last_name";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("nominationId", rs.getInt("nomination_id"));
                    r.put("ceremonyYear", rs.getInt("ceremony_year"));
                    r.put("result", rs.getString("result"));
                    r.put("categoryName", rs.getString("category_name"));
                    int nomineeId = rs.getInt("nominee_id");
                    if (!rs.wasNull()) r.put("nomineeId", nomineeId);
                    r.put("firstName", rs.getString("first_name"));
                    r.put("lastName", rs.getString("last_name"));
                    r.put("role", rs.getString("role"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public int insert(Movie m) throws SQLException {
        String sql = "INSERT INTO movie (movie_title, director, genre, duration_in_minutes, age_rating, release_date) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, m);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public boolean update(Movie m) throws SQLException {
        String sql = "UPDATE movie SET movie_title=?, director=?, genre=?, duration_in_minutes=?, age_rating=?, release_date=? WHERE movie_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, m);
            ps.setInt(7, m.getMovieId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM movie WHERE movie_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void bind(PreparedStatement ps, Movie m) throws SQLException {
        ps.setString(1, m.getMovieTitle());
        ps.setString(2, m.getDirector());
        ps.setString(3, m.getGenre());
        ps.setInt(4, m.getDurationInMinutes());
        ps.setString(5, m.getAgeRating());
        if (m.getReleaseDate() == null || m.getReleaseDate().isBlank()) ps.setNull(6, Types.DATE);
        else ps.setDate(6, Date.valueOf(m.getReleaseDate()));
    }
}