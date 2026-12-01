package com.ccinfom.oscars.logic;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Year;
import java.util.List;

import com.ccinfom.oscars.data.NominationDAO;
import com.ccinfom.oscars.model.Nomination;

public class NominationService {
    // Must match the values of nomination.result ENUM in 01_schema.sql
    public static final String WON = "Won";
    public static final String NOMINATED = "Nominated";

    private final NominationDAO dao = new NominationDAO();

    public List<Nomination> list(Integer year, String categoryCode, String result, String sort) throws SQLException {
        if (result != null && !WON.equals(result) && !NOMINATED.equals(result))
            throw new IllegalArgumentException("Result must be " + WON + " or " + NOMINATED + ".");
        return dao.findAll(year, categoryCode, result, sort);
    }

    public Nomination get(int id) throws SQLException { return dao.findById(id); }

    public int create(Nomination n) throws SQLException {
        n.setNominationId(0);
        validate(n);
        return dao.insert(n);
    }

    public boolean update(Nomination n) throws SQLException {
        if (n.getNominationId() <= 0) throw new IllegalArgumentException("Nomination id is required.");
        validate(n);
        boolean updated = dao.update(n);
        if (updated) dao.syncNomineeMovie(n.getNominationId(), n.getMovieId());   // nominees follow the nomination's movie
        return updated;
    }

    public boolean delete(int id) throws SQLException {
        try {
            return dao.delete(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                "Cannot delete this nomination: it still has nominees. Delete the nominees first.");
        }
    }

    private void validate(Nomination n) throws SQLException {
        if (n.getMovieId() <= 0) throw new IllegalArgumentException("Movie is required.");
        if (n.getCategoryCode() == null || n.getCategoryCode().isBlank())
            throw new IllegalArgumentException("Category is required.");
        n.setCategoryCode(n.getCategoryCode().trim());
        int maxYear = Year.now().getValue() + 1;
        if (n.getCeremonyYear() < 1929 || n.getCeremonyYear() > maxYear)
            throw new IllegalArgumentException("Ceremony year must be between 1929 and " + maxYear + ".");
        if (!WON.equals(n.getResult()) && !NOMINATED.equals(n.getResult()))
            throw new IllegalArgumentException("Result must be " + WON + " or " + NOMINATED + ".");
        if (dao.duplicateExists(n))
            throw new IllegalArgumentException("This movie is already nominated in that category and year.");
        if (WON.equals(n.getResult()) &&
            dao.resultExists(n.getCategoryCode(), n.getCeremonyYear(), WON, n.getNominationId()))
            throw new IllegalArgumentException("This category already has a winner for that year.");
    }
}