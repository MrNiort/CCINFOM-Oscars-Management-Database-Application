package com.ccinfom.oscars.logic;

import com.ccinfom.oscars.data.NominationDAO;
import com.ccinfom.oscars.model.Nomination;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;

public class NominationService {
    // Must match the values of nomination.result ENUM in 01_schema.sql
    public static final String WON = "Won";
    public static final String NOMINATED = "Nominated";

    private final NominationDAO dao = new NominationDAO();

    public List<Nomination> list(Integer year, String categoryCode) throws SQLException {
        return dao.findAll(year, categoryCode);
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
        return dao.update(n);
    }

    public boolean delete(int id) throws SQLException { return dao.delete(id); }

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
