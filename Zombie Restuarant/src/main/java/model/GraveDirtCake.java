package model;

public class GraveDirtCake extends MenuItem {
    public GraveDirtCake() {
        super("Grave Dirt Cake", 6, Ingredient.CHOCOLATE, Ingredient.CHOCOLATE, Ingredient.WORM);
    }

    @Override
    public String prepare() {
        return "Layering chocolate crumbs with a gummy worm on top... Grave Dirt Cake is on the tray!";
    }
}
