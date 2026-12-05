package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public enum Ingredient {
    BUN("Bun"),
    BRAIN("Brain"),
    FINGER("Finger"),
    SALT("Salt"),
    EYEBALL("Eyeball"),
    BROTH("Broth"),
    BLOOD("Blood"),
    MILK("Milk"),
    CHOCOLATE("Chocolate"),
    WORM("Gummy Worm");

    private final String displayName;

    Ingredient(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

   
    public static String describe(List<Ingredient> list) {
        if (list.isEmpty()) {
            return "(empty board)";
        }
        Map<Ingredient, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : list) {
            counts.merge(ingredient, 1, Integer::sum);
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Ingredient, Integer> entry : counts.entrySet()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(entry.getValue()).append("x ").append(entry.getKey());
        }
        return sb.toString();
    }
}
