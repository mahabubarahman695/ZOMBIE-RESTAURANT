package model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public abstract class MenuItem {
    private final String name;
    private final int price;
    private final Map<Ingredient, Integer> recipe = new EnumMap<>(Ingredient.class);

    public MenuItem(String name, int price, Ingredient... ingredients) {
        this.name = name;
        this.price = price;
        for (Ingredient ingredient : ingredients) {
            recipe.merge(ingredient, 1, Integer::sum);
        }
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public Map<Ingredient, Integer> getRecipe() {
        return new EnumMap<>(recipe);
    }

    public boolean canBeMadeFrom(List<Ingredient> board) {
        return recipe.equals(count(board));
    }

    private static Map<Ingredient, Integer> count(List<Ingredient> list) {
        Map<Ingredient, Integer> counts = new EnumMap<>(Ingredient.class);
        for (Ingredient ingredient : list) {
            counts.merge(ingredient, 1, Integer::sum);
        }
        return counts;
    }

    public String getRecipeText() {
        StringBuilder sb = new StringBuilder(name).append(": ");
        boolean first = true;
        for (Map.Entry<Ingredient, Integer> entry : recipe.entrySet()) {
            if (!first) {
                sb.append(" + ");
            }
            sb.append(entry.getValue()).append("x ").append(entry.getKey());
            first = false;
        }
        return sb.toString();
    }

    public abstract String prepare();

    @Override
    public String toString() {
        return name + " ($" + price + ")";
    }
}
