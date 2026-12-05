package model;

public class BrainBurger extends MenuItem {
    public BrainBurger() {
        super("Brain Burger", 8, Ingredient.BUN, Ingredient.BUN, Ingredient.BRAIN);
    }

    @Override
    public String prepare() {
        return "Squishing the brain between two buns... Brain Burger is on the tray!";
    }
}
