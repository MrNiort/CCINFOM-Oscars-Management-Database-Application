package com.ccinfom.oscars.logic;

import java.sql.SQLException;
import java.util.List;

import com.ccinfom.oscars.data.ReportDAO;
import com.ccinfom.oscars.model.CategoryGroupRow;
import com.ccinfom.oscars.model.CategoryWinnerRow;
import com.ccinfom.oscars.model.NomineeAchievementRow;
import com.ccinfom.oscars.model.TopMovieRow;

/** Business-logic layer for all Section 4.0 reports (shared file). */
public class ReportService {

    private static final int FIRST_CEREMONY_YEAR = 1929;

    private final ReportDAO dao = new ReportDAO();

    private void checkYear(int year) {
        if (year < FIRST_CEREMONY_YEAR) {
            throw new IllegalArgumentException(
                "Ceremony year must be " + FIRST_CEREMONY_YEAR + " or later (the first Academy Awards).");
        }
    }

    /* ---------- Top Movies (Cruz) ---------- */

    public List<TopMovieRow> getTopMovies(int ceremonyYear) {
        checkYear(ceremonyYear);
        try {
            return dao.getTopMovies(ceremonyYear);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to generate Top Movies Report: " + e.getMessage(), e);
        }
    }

    /* ---------- Nominee Achievements (Rinon) ---------- */

    public List<NomineeAchievementRow> getNomineeAchievements(int ceremonyYear) {
        checkYear(ceremonyYear);
        try {
            return dao.getNomineeAchievements(ceremonyYear);
        } catch (SQLException e) {
            throw new RuntimeException(
                "Failed to generate Nominee Achievements Report: " + e.getMessage(), e);
        }
    }

    /* ---------- Category Winners (Calingo); year == null means all years ---------- */

    public List<CategoryWinnerRow> getCategoryWinners(Integer year) {
        if (year != null) checkYear(year);
        try {
            return dao.categoryWinners(year);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to generate Category Winners Report: " + e.getMessage(), e);
        }
    }

    /* ---------- Category Group (Armedilla) ---------- */

    public List<CategoryGroupRow> getCategoryGroupReport(int ceremonyYear) {
        checkYear(ceremonyYear);
        try {
            return dao.getCategoryGroupReport(ceremonyYear);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to generate Category Group Report: " + e.getMessage(), e);
        }
    }
}