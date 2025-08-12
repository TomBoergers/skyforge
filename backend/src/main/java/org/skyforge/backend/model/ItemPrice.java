package org.skyforge.backend.model;

import java.math.BigDecimal;

public class ItemPrice {
    private String itemId;
    private String itemName;
    private BigDecimal buyPrice;
    private BigDecimal sellPrice;

    public ItemPrice(String itemId, String itemName, BigDecimal buyPrice, BigDecimal sellPrice) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
    }

    public String getItemId() { return itemId; }

    public String getItemName() { return itemName; }

    public BigDecimal getBuyPrice() { return buyPrice; }

    public BigDecimal getSellPrice() { return sellPrice; }
}
