package com.ccinfom.oscars.logic;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.ccinfom.oscars.data.NomineeDAO;
import com.ccinfom.oscars.model.Nominee;

/**
 * Business-logic layer for nominee operations.
 *
 * Validates inputs before passing to the DAO and
 * translates SQLExceptions into RuntimeExceptions
 * so the controller layer stays clean.
 */
public class NomineeService {

    private final NomineeDAO dao = new NomineeDAO();

    /* ---------- CREATE ---------- */

    public int addNominee(Nominee nominee) {
        validateNominee(nominee);
        try {
            return dao.insert(nominee);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add nominee: " + e.getMessage(), e);
        }
    }

    /* ---------- READ ---------- */

    public Nominee getNomineeById(int id) {
        try {
            return dao.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch nominee: " + e.getMessage(), e);
        }
    }

    /** Section 3.0 — optional role filter and sort choice (id, name, name_desc, last). */
    public List<Nominee> getNominees(String role, String sort) {
        try {
            return dao.findAll(role, sort);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch nominees: " + e.getMessage(), e);
        }
    }

    /** Section 3.0 — sort complete name alphabetically. */
    public List<Nominee> getAllNomineesSorted() {
        try {
            return dao.findAllSorted();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch nominees: " + e.getMessage(), e);
        }
    }

    /** Section 3.0 — view nominee records by role. */
    public List<Nominee> getNomineesByRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role filter cannot be empty.");
        }
        try {
            return dao.findByRole(role.trim());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch nominees by role: " + e.getMessage(), e);
        }
    }

    /** Distinct roles for filter dropdowns. */
    public List<String> getDistinctRoles() {
        try {
            return dao.findDistinctRoles();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch roles: " + e.getMessage(), e);
        }
    }

    /* ---------- UPDATE ---------- */

    public boolean updateNominee(Nominee nominee) {
        validateNominee(nominee);
        try {
            return dao.update(nominee);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update nominee: " + e.getMessage(), e);
        }
    }

    /* ---------- DELETE ---------- */

    public boolean deleteNominee(int id) {
        try {
            return dao.delete(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete nominee: " + e.getMessage(), e);
        }
    }

    /* ---------- VALIDATION ---------- */

    private void validateNominee(Nominee n) {
        if (n.getLastName() == null || n.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required.");
        }
        if (n.getFirstName() == null || n.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required.");
        }
        if (n.getGender() == null || n.getGender().isBlank()) {
            throw new IllegalArgumentException("Gender is required.");
        }
        if (n.getRole() == null || n.getRole().isBlank()) {
            throw new IllegalArgumentException("Role is required.");
        }
        if (n.getNominationId() <= 0) {
            throw new IllegalArgumentException("A valid nomination must be selected.");
        }
        applyNominationRules(n);
    }

    /**
     * Design rules enforced here, not in the page:
     *   - a nominee's movie is always the movie of its nomination (movie_id is taken from it)
     *   - Film categories (e.g. Best Picture) have no nominee rows
     */
    private void applyNominationRules(Nominee n) {
        Map<String, Object> info;
        try {
            info = dao.findNominationInfo(n.getNominationId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to check the nomination: " + e.getMessage(), e);
        }
        if (info == null) {
            throw new IllegalArgumentException("That nomination does not exist.");
        }
        if ("Film".equals(info.get("awardType"))) {
            throw new IllegalArgumentException(
                "This nomination is in a Film category, which has no nominees.");
        }
        n.setMovieId((Integer) info.get("movieId"));
    }
}