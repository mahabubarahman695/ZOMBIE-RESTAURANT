package model;

public class BloodShake extends MenuItem {
    public BloodShake() {
        super("Blood Shake", 4, Ingredient.BLOOD, Ingredient.MILK);
    }

    @Override
    public String prepare() {
        return "Blending blood and milk... Blood Shake is on the tray!";
    }
}
