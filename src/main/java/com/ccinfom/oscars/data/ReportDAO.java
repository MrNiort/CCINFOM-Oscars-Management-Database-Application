package com.ccinfom.oscars.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ccinfom.oscars.model.CategoryGroupRow;
import com.ccinfom.oscars.model.CategoryWinnerRow;
import com.ccinfom.oscars.model.NomineeAchievementRow;
import com.ccinfom.oscars.model.TopMovieRow;

/**
 * Data-access object for all four Section 4.0 reports (shared file).
 * Each teammate owns one method:
 *   getTopMovies             Cruz
 *   getNomineeAchievements   Rinon
 *   categoryWinners          Calingo
 *   (Category Group report)  Armedilla: add getCategoryGroupReport below
 */
public class ReportDAO {

    /* =======================================================
     *  TOP MOVIES REPORT  (Cruz)
     *  Movies ranked by wins, then nominations, for one ceremony year.
     *  Add "LIMIT 10" at the end of the SQL for a top-10 list.
     * ======================================================= */

    public List<TopMovieRow> getTopMovies(int ceremonyYear) throws SQLException {
        String sql =
              "SELECT m.movie_id, m.movie_title, m.director, "
            + "       COUNT(n.nomination_id) AS total_nominations, "
            + "       SUM(CASE WHEN n.result = 'Won' THEN 1 ELSE 0 END) AS total_wins "
            + "FROM   movie m "
            + "JOIN   nomination n ON n.movie_id = m.movie_id "
            + "WHERE  n.ceremony_year = ? "
            + "GROUP BY m.movie_id, m.movie_title, m.director "
            + "ORDER BY total_wins DESC, total_nominations DESC, m.movie_title ASC";

        List<TopMovieRow> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ceremonyYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new TopMovieRow(
                        rs.getInt("movie_id"), rs.getString("movie_title"),
                        rs.getString("director"),
                        rs.getInt("total_nominations"), rs.getInt("total_wins")));
                }
            }
        }
        return rows;
    }

    /* =======================================================
     *  NOMINEE ACHIEVEMENTS REPORT  (Rinon)
     * ======================================================= */

    public List<NomineeAchievementRow> getNomineeAchievements(int ceremonyYear)
            throws SQLException {

        String sql =
              "SELECT ne.nominee_id, "
            + "       CONCAT(ne.first_name, ' ', ne.last_name) AS nominee_name, "
            + "       ne.role, "
            + "       m.movie_title, "
            + "       COUNT(n.nomination_id) AS total_nominations, "
            + "       SUM(CASE WHEN n.result = 'Won' THEN 1 ELSE 0 END) AS total_wins "
            + "FROM   nominee ne "
            + "JOIN   nomination n ON ne.nomination_id = n.nomination_id "
            + "JOIN   movie m      ON ne.movie_id      = m.movie_id "
            + "WHERE  n.ceremony_year = ? "
            + "GROUP BY ne.nominee_id, ne.first_name, ne.last_name, "
            + "         ne.role, m.movie_title "
            + "ORDER BY total_wins DESC, "
            + "         total_nominations DESC, "
            + "         ne.last_name ASC";

        List<NomineeAchievementRow> rows = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ceremonyYear);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NomineeAchievementRow row = new NomineeAchievementRow();
                    row.setNomineeId       (rs.getInt   ("nominee_id"));
                    row.setNomineeName     (rs.getString("nominee_name"));
                    row.setRole            (rs.getString("role"));
                    row.setMovieTitle      (rs.getString("movie_title"));
                    row.setTotalNominations(rs.getInt   ("total_nominations"));
                    row.setTotalWins       (rs.getInt   ("total_wins"));
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    /* =======================================================
     *  CATEGORY WINNERS REPORT  (Calingo)
     *  One row per winning nomination. year == null means all years.
     * ======================================================= */

    public List<CategoryWinnerRow> categoryWinners(Integer year) throws SQLException {
        String sql =
            "SELECT n.ceremony_year, c.category_name, c.category_group, m.movie_title, " +
            "(SELECT GROUP_CONCAT(CONCAT(nm.first_name, ' ', nm.last_name) ORDER BY nm.last_name SEPARATOR ', ') " +
            "   FROM nominee nm WHERE nm.nomination_id = n.nomination_id) AS nominees " +
            "FROM nomination n " +
            "JOIN category c ON n.category_code = c.category_code " +
            "JOIN movie m ON n.movie_id = m.movie_id " +
            "WHERE n.result = 'Won' " + (year != null ? "AND n.ceremony_year = ? " : "") +
            "ORDER BY n.ceremony_year DESC, c.category_group, c.category_name";

        List<CategoryWinnerRow> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (year != null) ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nominees = rs.getString("nominees");
                    out.add(new CategoryWinnerRow(
                        rs.getInt("ceremony_year"), rs.getString("category_name"),
                        rs.getString("category_group"), rs.getString("movie_title"),
                        nominees == null ? "" : nominees));
                }
            }
        }
        return out;
    }

    /* =======================================================
     *  CATEGORY GROUP REPORT  (Armedilla)
     *  Total nominations and total wins per category group for one ceremony year.
     * ======================================================= */

    public List<CategoryGroupRow> getCategoryGroupReport(int ceremonyYear) throws SQLException {
        String sql =
              "SELECT c.category_group, "
            + "       COUNT(n.nomination_id) AS total_nominations, "
            + "       SUM(CASE WHEN n.result = 'Won' THEN 1 ELSE 0 END) AS total_wins "
            + "FROM   category c "
            + "JOIN   nomination n ON c.category_code = n.category_code "
            + "WHERE  n.ceremony_year = ? "
            + "GROUP BY c.category_group "
            + "ORDER BY c.category_group ASC";

        List<CategoryGroupRow> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ceremonyYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new CategoryGroupRow(
                        rs.getString("category_group"),
                        rs.getInt("total_nominations"),
                        rs.getInt("total_wins")));
                }
            }
        }
        return rows;
    }
}