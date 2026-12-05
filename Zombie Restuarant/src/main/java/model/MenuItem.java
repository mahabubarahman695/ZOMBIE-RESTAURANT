package model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public abstract class MenuItem {
    private final String name;
    private final int price;
    private ArrayList<Ingredient> ingredients = new ArrayList<>();

    public MenuItem(String name, int price, Ingredient... list) {
        this.name = name;
        this.price = price;
        for (Ingredient i : list) {
            ingredients.add(i);
        }
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public Map<Ingredient, Integer> getRecipe() {
        Map<Ingredient, Integer> recipe = new EnumMap<>(Ingredient.class);
        for (Ingredient i : ingredients) {
            if (recipe.containsKey(i)) {
                recipe.put(i, recipe.get(i) + 1);
            } else {
                recipe.put(i, 1);
            }
        }
        return recipe;
    }

    public boolean canBeMadeFrom(List<Ingredient> board) {
        if (board.size() != ingredients.size()) {
            return false;
        }
        ArrayList<Ingredient> copy = new ArrayList<>(ingredients);
        for (Ingredient b : board) {
            if (!copy.remove(b)) {
                return false;
            }
        }
        return true;
    }

    public String getRecipeText() {
        String text = name + ": ";
        for (int i = 0; i < ingredients.size(); i++) {
            text = text + ingredients.get(i);
            if (i < ingredients.size() - 1) {
                text = text + " + ";
            }
        }
        return text;
    }

    public abstract String prepare();

    @Override
    public String toString() {
        return name + " ($" + price + ")";
    }
}
