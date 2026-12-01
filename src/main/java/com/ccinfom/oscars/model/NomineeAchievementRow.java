package com.ccinfom.oscars.model;

/**
 * Read-only row returned by the Nominee Achievements Report.
 *
 * Each row represents one nominee in a given ceremony year,
 * with their aggregated nomination count and win count.
 */
public class NomineeAchievementRow {

    private int    nomineeId;
    private String nomineeName;   // CONCAT(first_name, ' ', last_name)
    private String role;
    private String movieTitle;
    private int    totalNominations;
    private int    totalWins;

    /* ---------- constructors ---------- */

    public NomineeAchievementRow() { }

    public NomineeAchievementRow(int nomineeId, String nomineeName, String role,
                                  String movieTitle, int totalNominations, int totalWins) {
        this.nomineeId        = nomineeId;
        this.nomineeName      = nomineeName;
        this.role             = role;
        this.movieTitle       = movieTitle;
        this.totalNominations = totalNominations;
        this.totalWins        = totalWins;
    }

    /* ---------- getters / setters ---------- */

    public int getNomineeId()                        { return nomineeId; }
    public void setNomineeId(int nomineeId)           { this.nomineeId = nomineeId; }

    public String getNomineeName()                    { return nomineeName; }
    public void setNomineeName(String nomineeName)     { this.nomineeName = nomineeName; }

    public String getRole()                           { return role; }
    public void setRole(String role)                   { this.role = role; }

    public String getMovieTitle()                     { return movieTitle; }
    public void setMovieTitle(String movieTitle)       { this.movieTitle = movieTitle; }

    public int getTotalNominations()                  { return totalNominations; }
    public void setTotalNominations(int n)             { this.totalNominations = n; }

    public int getTotalWins()                         { return totalWins; }
    public void setTotalWins(int w)                    { this.totalWins = w; }

    /** True when the nominee won at least once. */
    public boolean isWinner() {
        return totalWins > 0;
    }
}
