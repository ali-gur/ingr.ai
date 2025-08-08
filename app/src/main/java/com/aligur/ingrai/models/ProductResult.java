package com.aligur.ingrai.models;

import java.util.List;

public class ProductResult {
    private String productName;
    private List<IngredientResult> ingredients;
    private long timestamp;

    public ProductResult(String productName, List<IngredientResult> ingredients, long timestamp) {
        this.productName = productName;
        this.ingredients = ingredients;
        this.timestamp = timestamp;
    }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public List<IngredientResult> getIngredients() { return ingredients; }
    public void setIngredients(List<IngredientResult> ingredients) { this.ingredients = ingredients; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // IngredientResult inner class
    public static class IngredientResult {
        private String name;
        private String explanation;
        private String warningLevel; // "✅", "⚠️", or "❌"

        public IngredientResult(String name, String explanation, String warningLevel) {
            this.name = name;
            this.explanation = explanation;
            this.warningLevel = warningLevel;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }

        public String getWarningLevel() { return warningLevel; }
        public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }
    }
} 