package com.ccinfom.oscars.model;

public class Nomination {
    private int nominationId;
    private int ceremonyYear;
    private String result;        // ENUM in DB, e.g. "Won" / "Nominated"
    private int movieId;
    private String categoryCode;  // VARCHAR(5) FK
    // display fields (filled by JOINs, not edited)
    private String movieTitle;
    private String categoryName;
    private String nominees;      // "First Last, First Last" from nominee table

    public Nomination() {}

    public int getNominationId() { return nominationId; }
    public void setNominationId(int v) { nominationId = v; }
    public int getCeremonyYear() { return ceremonyYear; }
    public void setCeremonyYear(int v) { ceremonyYear = v; }
    public String getResult() { return result; }
    public void setResult(String v) { result = v; }
    public int getMovieId() { return movieId; }
    public void setMovieId(int v) { movieId = v; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String v) { categoryCode = v; }
    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String v) { movieTitle = v; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String v) { categoryName = v; }
    public String getNominees() { return nominees; }
    public void setNominees(String v) { nominees = v; }
}
