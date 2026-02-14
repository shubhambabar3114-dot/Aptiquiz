package com.bob.quiz1.Models;

public class HistoryModel {
    private int totalQuestions;
    private int correct;
    private int wrong;
    private String status; // "Completed" or "Violation: ..."
    private String date;
    private String categoryName;
    private String subCategoryName;

    public HistoryModel(int totalQuestions, int correct, int wrong, String status, String date, String categoryName, String subCategoryName) {
        this.totalQuestions = totalQuestions;
        this.correct = correct;
        this.wrong = wrong;
        this.status = status;
        this.date = date;
        this.categoryName = categoryName;
        this.subCategoryName = subCategoryName;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrect() {
        return correct;
    }

    public int getWrong() {
        return wrong;
    }

    public String getStatus() {
        return status;
    }

    public String getDate() {
        return date;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getSubCategoryName() {
        return subCategoryName;
    }
}
