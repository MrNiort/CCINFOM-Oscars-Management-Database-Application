package com.ccinfom.oscars.model;

public class CategoryGroupRow {
    private String categoryGroup;
    private int totalNominations;
    private int totalWins;

    public CategoryGroupRow() {
    }

    public CategoryGroupRow(String categoryGroup, int totalNominations, int totalWins) {
        this.categoryGroup = categoryGroup;
        this.totalNominations = totalNominations;
        this.totalWins = totalWins;
    }

    public String getCategoryGroup() {
        return categoryGroup;
    }

    public void setCategoryGroup(String categoryGroup) {
        this.categoryGroup = categoryGroup;
    }

    public int getTotalNominations() {
        return totalNominations;
    }

    public void setTotalNominations(int totalNominations) {
        this.totalNominations = totalNominations;
    }

    public int getTotalWins() {
        return totalWins;
    }

    public void setTotalWins(int totalWins) {
        this.totalWins = totalWins;
    }
}
