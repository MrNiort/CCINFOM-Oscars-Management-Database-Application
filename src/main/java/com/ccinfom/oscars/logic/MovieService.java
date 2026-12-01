package com.ccinfom.oscars.logic;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import com.ccinfom.oscars.data.MovieDAO;
import com.ccinfom.oscars.model.Movie;

public class MovieService {
    private final MovieDAO dao = new MovieDAO();

    public List<Movie> list(String search, String genre, Integer year, String sort) throws SQLException {
        return dao.findAll(search, genre, year, sort);
    }

    public Movie get(int id) throws SQLException {
        return dao.findById(id);
    }

    public List<Map<String, Object>> getNominations(int movieId) throws SQLException {
        return dao.findNominations(movieId);
    }

    public int create(Movie m) throws SQLException {
        validate(m);
        return dao.insert(m);
    }

    public boolean update(Movie m) throws SQLException {
        validate(m);
        return dao.update(m);
    }

    public boolean delete(int id) throws SQLException {
        try {
            return dao.delete(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                "Cannot delete this movie: it still has nominations or nominees.");
        }
    }

    private void validate(Movie m) {
        if (m == null)
            throw new IllegalArgumentException("Request body is required.");
        if (m.getMovieTitle() == null || m.getMovieTitle().isBlank())
            throw new IllegalArgumentException("Movie title is required.");
        if (m.getDurationInMinutes() <= 0)
            throw new IllegalArgumentException("Duration must be greater than 0.");
        if (m.getReleaseDate() != null && !m.getReleaseDate().isBlank()) {
            try { LocalDate.parse(m.getReleaseDate()); }
            catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Release date must be yyyy-MM-dd.");
            }
        }
    }
}