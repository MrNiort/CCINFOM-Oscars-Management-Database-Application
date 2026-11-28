package com.ccinfom.oscars.data;

import com.ccinfom.oscars.model.CategoryWinnerRow;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Shared by all reports. Teammates: add your report methods below. */
public class ReportDAO {

    /** Report: category winners (one row per winning nomination). year == null means all years.
     *  Change the 'Won' literal if your result ENUM uses a different value. */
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
}
