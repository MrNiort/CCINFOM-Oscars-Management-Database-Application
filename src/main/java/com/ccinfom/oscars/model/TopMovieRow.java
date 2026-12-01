package com.ccinfom.oscars.model;

/** One row of the Top Movies report: a movie's nominations and wins in one ceremony year. */
public class TopMovieRow {
    private int movieId;
    private String movieTitle;
    private String director;
    private int totalNominations;
    private int totalWins;

    public TopMovieRow(int movieId, String movieTitle, String director,
                       int totalNominations, int totalWins) {
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.director = director;
        this.totalNominations = totalNominations;
        this.totalWins = totalWins;
    }

    public int getMovieId() { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public String getDirector() { return director; }
    public int getTotalNominations() { return totalNominations; }
    public int getTotalWins() { return totalWins; }
}