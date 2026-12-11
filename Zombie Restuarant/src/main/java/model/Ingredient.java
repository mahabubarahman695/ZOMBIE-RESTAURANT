package model;

// Every ingredient the player can put on the cooking board.
 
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
}
