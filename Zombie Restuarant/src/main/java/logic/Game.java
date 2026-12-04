package logic;

import model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    public static final int TOTAL_ZOMBIES = 10;
    public static final int TIP = 2;       
    public static final int PENALTY = 3;  

    private static final String[] NAMES = {
        "Groaning Gary", "Rotty Rita", "Moaning Mike", "Limpy Linda",
        "Chompy Chad", "Decaying Dave", "Brainy Betty", "Skully Sam",
        "Ghoulish Gina", "Bony Ben"
    };

    private final List<MenuItem> menu = new ArrayList<>();
    private final List<Ingredient> board = new ArrayList<>();   
    private final List<MenuItem> tray = new ArrayList<>();      
    private final Random random = new Random();

    private Zombie currentZombie;
    private int money;
    private int zombiesServed;
    private int happyZombies;
    private int angryZombies;

    public Game() {
        menu.add(new BrainBurger());
        menu.add(new FingerFries());
        menu.add(new EyeballSoup());
        menu.add(new BloodShake());
        menu.add(new GraveDirtCake());
        startNewGame();
    }

    public void startNewGame() {
        money = 0;
        zombiesServed = 0;
        happyZombies = 0;
        angryZombies = 0;
        spawnZombie();
    }

    private void spawnZombie() {
        String name = NAMES[random.nextInt(NAMES.length)];
        Order order = new Order();
        int itemCount = 1 + random.nextInt(3);   
        for (int i = 0; i < itemCount; i++) {
            order.addItem(menu.get(random.nextInt(menu.size())));
        }
        currentZombie = new Zombie(name, order);
        board.clear();
        tray.clear();
    }



    public void addIngredient(Ingredient ingredient) {
        board.add(ingredient);
    }

    public void clearBoard() {
        board.clear();
    }

   
    public MenuItem cook() throws InvalidRecipeException {
        if (board.isEmpty()) {
            throw new InvalidRecipeException("The board is empty! Add some ingredients first.");
        }
        for (MenuItem dish : menu) {
            if (dish.canBeMadeFrom(board)) {
                tray.add(dish);
                board.clear();
                return dish;
            }
        }
        board.clear();   
        throw new InvalidRecipeException("Yuck! That mix isn't on the menu. Ingredients thrown away.");
    }

   

    public void clearTray() {
        tray.clear();
    }

   
    public boolean serve() throws EmptyTrayException {
        if (tray.isEmpty()) {
            throw new EmptyTrayException("The tray is empty! Zombies hate waiting...");
        }

        boolean correct = currentZombie.getOrder().matches(tray);
        if (correct) {
            money += currentZombie.getOrder().getTotalPrice() + TIP;
            happyZombies++;
        } else {
            money = Math.max(0, money - PENALTY);
            angryZombies++;
        }
        zombiesServed++;

        if (isGameOver()) {
            board.clear();
            tray.clear();
        } else {
            spawnZombie();
        }
        return correct;
    }

    public boolean isGameOver() {
        return zombiesServed >= TOTAL_ZOMBIES;
    }

  

    public List<MenuItem> getMenu() {
        return new ArrayList<>(menu);
    }

    public List<Ingredient> getBoard() {
        return new ArrayList<>(board);
    }

    public List<MenuItem> getTray() {
        return new ArrayList<>(tray);
    }

    public Zombie getCurrentZombie() {
        return currentZombie;
    }

    public int getMoney() {
        return money;
    }

    public int getZombiesLeft() {
        return TOTAL_ZOMBIES - zombiesServed;
    }

    public int getHappyZombies() {
        return happyZombies;
    }

    public int getAngryZombies() {
        return angryZombies;
    }
}
