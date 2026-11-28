package com.ccinfom.oscars.model;

public class CategoryWinnerRow {
    private int ceremonyYear;
    private String categoryName;
    private String categoryGroup;
    private String movieTitle;
    private String nominees;   // winning nominee(s), may be empty if none recorded

    public CategoryWinnerRow(int ceremonyYear, String categoryName, String categoryGroup,
                             String movieTitle, String nominees) {
        this.ceremonyYear = ceremonyYear;
        this.categoryName = categoryName;
        this.categoryGroup = categoryGroup;
        this.movieTitle = movieTitle;
        this.nominees = nominees;
    }

    public int getCeremonyYear() { return ceremonyYear; }
    public String getCategoryName() { return categoryName; }
    public String getCategoryGroup() { return categoryGroup; }
    public String getMovieTitle() { return movieTitle; }
    public String getNominees() { return nominees; }
}
