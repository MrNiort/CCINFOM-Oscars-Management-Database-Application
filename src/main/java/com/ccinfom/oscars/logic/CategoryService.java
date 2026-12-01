package com.ccinfom.oscars.logic;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.ccinfom.oscars.data.CategoryDAO;
import com.ccinfom.oscars.model.Category;

public class CategoryService {
    private final CategoryDAO categoryDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
    }

    public List<Category> getCategories(String categoryGroup, String awardType, String status, String sort) throws SQLException {
        return categoryDAO.findAll(categoryGroup, awardType, status, sort);
    }

    public Category getCategoryByCode(String categoryCode) throws SQLException {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Category code is required.");
        }
        return categoryDAO.findByCode(categoryCode.trim().toUpperCase());
    }

    public List<Map<String, Object>> getRelatedNominations(String categoryCode) throws SQLException {
        return categoryDAO.findRelatedNominations(categoryCode.trim().toUpperCase());
    }

    public void createCategory(Category category) throws SQLException {
        validate(category);
        category.setCategoryCode(category.getCategoryCode().trim().toUpperCase());
        if (categoryDAO.findByCode(category.getCategoryCode()) != null) {
            throw new IllegalArgumentException("Category code already exists: " + category.getCategoryCode());
        }
        categoryDAO.insert(category);
    }

    public boolean updateCategory(Category category) throws SQLException {
        validate(category);
        category.setCategoryCode(category.getCategoryCode().trim().toUpperCase());
        return categoryDAO.update(category);
    }

    public boolean deleteCategory(String categoryCode) throws SQLException {
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Category code is required.");
        }
        return categoryDAO.delete(categoryCode.trim().toUpperCase());
    }

    private void validate(Category c) {
        if (c == null) {
            throw new IllegalArgumentException("Category payload is missing.");
        }
        if (c.getCategoryCode() == null || c.getCategoryCode().trim().isEmpty() || c.getCategoryCode().trim().length() > 5) {
            throw new IllegalArgumentException("Category code must be 1 to 5 characters.");
        }
        if (c.getCategoryName() == null || c.getCategoryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (c.getCategoryGroup() == null || c.getCategoryGroup().trim().isEmpty()) {
            throw new IllegalArgumentException("Category group is required.");
        }
        if (c.getAwardType() == null || c.getAwardType().trim().isEmpty()) {
            throw new IllegalArgumentException("Award type is required.");
        }
        if (c.getYearIntroduced() < 1927 || c.getYearIntroduced() > 2100) {
            throw new IllegalArgumentException("Year introduced must be between 1927 and 2100.");
        }
        if (c.getStatus() == null || (!c.getStatus().equalsIgnoreCase("Active") && !c.getStatus().equalsIgnoreCase("Discontinued"))) {
            throw new IllegalArgumentException("Status must be Active or Discontinued.");
        }
    }
}