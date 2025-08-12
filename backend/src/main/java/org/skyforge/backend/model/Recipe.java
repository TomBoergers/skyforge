package org.skyforge.backend.model;

import java.util.List;

public class Recipe {
    private String recipeId;
    private String outputItemId;
    private int outputQuantity;
    private int durationMinutes;
    private List<Ingredient> ingredients;

    public Recipe(String recipeId, String outputItemId, int outputQuantity, int durationMinutes, List<Ingredient> ingredients) {
        this.recipeId = recipeId;
        this.outputItemId = outputItemId;
        this.outputQuantity = outputQuantity;
        this.durationMinutes = durationMinutes;
        this.ingredients = ingredients;
    }

    public String getRecipeId() { return recipeId; }
    public String getOutputItemId() { return outputItemId; }
    public int getOutputQuantity() { return outputQuantity; }
    public int getDurationMinutes() { return durationMinutes; }
    public List<Ingredient> getIngredients() { return ingredients; }
}
