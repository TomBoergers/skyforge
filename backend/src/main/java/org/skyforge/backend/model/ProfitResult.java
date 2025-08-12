package org.skyforge.backend.model;

import java.math.BigDecimal;

public class ProfitResult {
    private String recipeId;
    private BigDecimal cost;
    private BigDecimal revenue;
    private BigDecimal profit;
    private BigDecimal profitPerHour;
    private double roiPercent;

    public ProfitResult(String recipeId, BigDecimal cost, BigDecimal revenue, BigDecimal profit,  BigDecimal profitPerHour, double roiPercent) {
        this.recipeId = recipeId;
        this.cost = cost;
        this.revenue = revenue;
        this.profit = profit;
        this.profitPerHour = profitPerHour;
        this.roiPercent = roiPercent;
    }

    public String getRecipeId() { return recipeId; }

    public BigDecimal getCost() { return cost; }

    public BigDecimal getRevenue() { return revenue; }

    public BigDecimal getProfit() { return profit; }

    public BigDecimal getProfitPerHour() { return profitPerHour; }

    public double getRoiPercent() { return roiPercent; }
}
