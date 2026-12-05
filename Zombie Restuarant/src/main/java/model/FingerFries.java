package model;

public class FingerFries extends MenuItem {
    public FingerFries() {
        super("Finger Fries", 5,
                Ingredient.FINGER, Ingredient.FINGER, Ingredient.FINGER, Ingredient.SALT);
    }

    @Override
    public String prepare() {
        return "Deep frying salted fingers... Finger Fries are on the tray!";
    }
}
