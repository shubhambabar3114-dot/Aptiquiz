package com.bob.quiz1.Models;

public class CategoryModel {

    private String categoryName, categoryImage, key, status;
    private byte[] categoryImageBlob;

    public CategoryModel() {

    }

    public CategoryModel(String categoryName, String categoryImage, String key, String status) {
        this.categoryName = categoryName;
        this.categoryImage = categoryImage;
        this.key = key;
        this.status = status;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryImage() {
        return categoryImage;
    }

    public void setCategoryImage(String categoryImage) {
        this.categoryImage = categoryImage;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public byte[] getCategoryImageBlob() {
        return categoryImageBlob;
    }

    public void setCategoryImageBlob(byte[] categoryImageBlob) {
        this.categoryImageBlob = categoryImageBlob;
    }
}
