package model;

public class EyeballSoup extends MenuItem {
    public EyeballSoup() {
        super("Eyeball Soup", 7, Ingredient.EYEBALL, Ingredient.EYEBALL, Ingredient.BROTH);
    }

    @Override
    public String prepare() {
        return "Dropping eyeballs into the bubbling broth... Eyeball Soup is on the tray!";
    }
}
