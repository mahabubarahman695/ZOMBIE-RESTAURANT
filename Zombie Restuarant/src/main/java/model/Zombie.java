package model;

public class Zombie {
    private final String name;
    private final Order order;

    public Zombie(String name, Order order) {
        this.name = name;
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public Order getOrder() {
        return order;
    }
}
