package org.skyforge.backend.service;

import org.skyforge.backend.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ForgeCalculatorService {

    private static String norm(String s) {
        if (s == null) return "";
        return s.replaceAll("[\\u200B\\u200C\\u200D\\u00A0]", "")
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    public ProfitResult calculate(Recipe recipe, Map<String, ItemPrice> prices) {
        System.out.println("Ingredients: " + recipe.getIngredients().stream().map(Ingredient::getItemId).toList());
        System.out.println("Price keys: " + prices.keySet());

        Map<String, ItemPrice> pmap = prices.entrySet().stream()
                .collect(Collectors.toMap(e -> norm(e.getKey()), Map.Entry::getValue, (a,b)->a, HashMap::new));

        BigDecimal cost = BigDecimal.ZERO;

        for (Ingredient ingredient : recipe.getIngredients()) {
            ItemPrice p = pmap.get(norm(ingredient.getItemId()));

            if (p == null) throw new IllegalArgumentException("Missing price for " + ingredient.getItemId());
            cost = cost.add(p.getBuyPrice().multiply(BigDecimal.valueOf(ingredient.getQuantity())));
        }

        ItemPrice out = prices.get(norm(recipe.getOutputItemId()));
        if (out == null) throw new IllegalArgumentException("Missing price for output" + recipe.getOutputItemId());

        BigDecimal revenue = out.getSellPrice().multiply(BigDecimal.valueOf(recipe.getOutputQuantity()));
        BigDecimal profit = revenue.subtract(cost);

        BigDecimal hours = BigDecimal.valueOf(recipe.getDurationMinutes())
                .divide(BigDecimal.valueOf(60), 6, RoundingMode.HALF_UP);

        BigDecimal profitPerHour = hours.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : profit.divide(hours, 2, RoundingMode.HALF_UP);

        double roi = cost.signum() == 0
                ? 0.0
                : profit.multiply(BigDecimal.valueOf(100))
                .divide(cost, 2, RoundingMode.HALF_UP)
                .doubleValue();


        return new ProfitResult(recipe.getRecipeId(), cost.setScale(2, RoundingMode.HALF_UP),
                revenue.setScale(2, RoundingMode.HALF_UP), profit.setScale(2, RoundingMode.HALF_UP),
                profitPerHour, roi);
    }

    public ProfitResult sample() {
        Recipe recipe = new Recipe(
                "REFINED_MITHRIL_SAMPLE",
                "REFINED_MITHRIL",
                1,
                360,
                List.of(
                        new Ingredient("MITHRIL", 160),
                        new Ingredient("TITANIUM", 32)
                )
        );

        Map<String, ItemPrice> prices = Map.of(
                norm("MITHRIL"),         new ItemPrice("MITHRIL", "Mithril", bd(1200), bd(1200)),
                norm("TITANIUM"),        new ItemPrice("TITANIUM", "Titanium", bd(5000), bd(5000)),
                norm("REFINED_MITHRIL"), new ItemPrice("REFINED_MITHRIL", "Refined Mithril", bd(0), bd(400000))
        );

        return calculate(recipe, prices);
    }

    private static BigDecimal bd(long v) { return BigDecimal.valueOf(v); }
}
