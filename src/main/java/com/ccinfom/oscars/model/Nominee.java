package com.ccinfom.oscars.model;

/**
 * Model class representing a row in the {@code nominee} table.
 *
 * <pre>
 * nominee_id      INT  PK AUTO_INCREMENT
 * last_name       VARCHAR(45)
 * first_name      VARCHAR(45)
 * gender          ENUM('Male','Female','Non-Binary')
 * role            VARCHAR(45)
 * movie_id        INT  FK -> movie
 * nomination_id   INT  FK -> nomination
 * </pre>
 */
public class Nominee {

    private int    nomineeId;
    private String lastName;
    private String firstName;
    private String gender;
    private String role;
    private int    movieId;
    private int    nominationId;

    /* ---- joined display helpers (not persisted) ---- */
    private String movieTitle;
    private String categoryName;
    private int    ceremonyYear;
    private String result;

    /* ---------- constructors ---------- */

    public Nominee() { }

    /** Full-column constructor (matches INSERT order). */
    public Nominee(int nomineeId, String lastName, String firstName,
                   String gender, String role, int movieId, int nominationId) {
        this.nomineeId    = nomineeId;
        this.lastName     = lastName;
        this.firstName    = firstName;
        this.gender       = gender;
        this.role         = role;
        this.movieId      = movieId;
        this.nominationId = nominationId;
    }

    /* ---------- convenience ---------- */

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /* ---------- getters / setters ---------- */

    public int getNomineeId()            { return nomineeId; }
    public void setNomineeId(int id)     { this.nomineeId = id; }

    public String getLastName()                   { return lastName; }
    public void setLastName(String lastName)       { this.lastName = lastName; }

    public String getFirstName()                   { return firstName; }
    public void setFirstName(String firstName)     { this.firstName = firstName; }

    public String getGender()                      { return gender; }
    public void setGender(String gender)            { this.gender = gender; }

    public String getRole()                        { return role; }
    public void setRole(String role)                { this.role = role; }

    public int getMovieId()                        { return movieId; }
    public void setMovieId(int movieId)             { this.movieId = movieId; }

    public int getNominationId()                   { return nominationId; }
    public void setNominationId(int nominationId)   { this.nominationId = nominationId; }

    /* joined display helpers */

    public String getMovieTitle()                     { return movieTitle; }
    public void setMovieTitle(String movieTitle)       { this.movieTitle = movieTitle; }

    public String getCategoryName()                    { return categoryName; }
    public void setCategoryName(String categoryName)   { this.categoryName = categoryName; }

    public int getCeremonyYear()                       { return ceremonyYear; }
    public void setCeremonyYear(int ceremonyYear)       { this.ceremonyYear = ceremonyYear; }

    public String getResult()                          { return result; }
    public void setResult(String result)                { this.result = result; }

    @Override
    public String toString() {
        return "Nominee{id=" + nomineeId
             + ", name='" + getFullName() + '\''
             + ", role='" + role + '\''
             + '}';
    }
}
