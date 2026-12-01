package com.ccinfom.oscars.model;

public class Category {
    private String categoryCode;
    private String categoryName;
    private String categoryGroup;
    private String awardType;
    private int yearIntroduced;
    private String status;

    public Category() {
    }

    public Category(String categoryCode, String categoryName, String categoryGroup,
                    String awardType, int yearIntroduced, String status) {
        this.categoryCode = categoryCode;
        this.categoryName = categoryName;
        this.categoryGroup = categoryGroup;
        this.awardType = awardType;
        this.yearIntroduced = yearIntroduced;
        this.status = status;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryGroup() {
        return categoryGroup;
    }

    public void setCategoryGroup(String categoryGroup) {
        this.categoryGroup = categoryGroup;
    }

    public String getAwardType() {
        return awardType;
    }

    public void setAwardType(String awardType) {
        this.awardType = awardType;
    }

    public int getYearIntroduced() {
        return yearIntroduced;
    }

    public void setYearIntroduced(int yearIntroduced) {
        this.yearIntroduced = yearIntroduced;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
