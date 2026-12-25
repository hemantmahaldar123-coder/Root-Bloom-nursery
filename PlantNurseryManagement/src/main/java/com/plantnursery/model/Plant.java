package com.plantnursery.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Plant {
    private int plantId;
    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private int stockQuantity;
    private String imagePath;
    private String wateringRequirements;
    private String sunlightRequirements;
    private String soilRequirements;
    private String careInstructions;
    private boolean active = true;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Aggregated review metrics from reviews table
    private double averageRating;
    private int reviewCount;

    public int getPlantId() { return plantId; }
    public void setPlantId(int plantId) { this.plantId = plantId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getWateringRequirements() { return wateringRequirements; }
    public void setWateringRequirements(String wateringRequirements) { this.wateringRequirements = wateringRequirements; }

    public String getSunlightRequirements() { return sunlightRequirements; }
    public void setSunlightRequirements(String sunlightRequirements) { this.sunlightRequirements = sunlightRequirements; }

    public String getSoilRequirements() { return soilRequirements; }
    public void setSoilRequirements(String soilRequirements) { this.soilRequirements = soilRequirements; }

    public String getCareInstructions() { return careInstructions; }
    public void setCareInstructions(String careInstructions) { this.careInstructions = careInstructions; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
}
