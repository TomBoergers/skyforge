package org.skyforge.backend.model;

public class Ingredient {
    private String itemId;
    private int quantity;

    public Ingredient(String itemId, int quantity) {
        this.itemId = itemId;
        this.quantity = quantity;
    }

    public String getItemId() { return itemId; }

    public int getQuantity() { return quantity; }
}
