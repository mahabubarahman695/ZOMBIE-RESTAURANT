package logic;

import model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Core rules for one timed restaurant session. Customers keep arriving until the timer ends. */
public class Game {
    public static final int TIP = 2;
    public static final int PENALTY = 3;

    private static final String[] NAMES = {
            "Groaning Gary", "Rotty Rita", "Moaning Mike", "Limpy Linda",
            "Chompy Chad", "Decaying Dave", "Brainy Betty", "Skully Sam",
            "Ghoulish Gina", "Bony Ben", "Moldy Molly", "Creepy Carl",
            "Wailing Wendy", "Dusty Dan", "Fang Frankie"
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
    private int bestMoney;
    private boolean newRecord;
    private boolean sessionFinished;

    public Game() {
        menu.add(new BrainBurger());
        menu.add(new FingerFries());
        menu.add(new EyeballSoup());
        menu.add(new BloodShake());
        menu.add(new GraveDirtCake());
        startNewGame();
    }

    /** Starts a fresh round. The GUI controls the 60-second session timer. */
    public void startNewGame() {
        money = 0;
        zombiesServed = 0;
        happyZombies = 0;
        angryZombies = 0;
        newRecord = false;
        sessionFinished = false;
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
        if (!sessionFinished) {
            board.add(ingredient);
        }
    }

    public void clearBoard() {
        board.clear();
    }

    /** Takes the last ingredient off the board. Returns null when the board is empty. */
    public Ingredient removeLastIngredient() {
        if (board.isEmpty()) {
            return null;
        }
        return board.remove(board.size() - 1);
    }

    public MenuItem cook() throws InvalidRecipeException {
        if (sessionFinished) {
            throw new InvalidRecipeException("This session has ended. Start a new shift to cook again.");
        }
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

    /** Checks the tray, scores the order, and immediately welcomes the next customer. */
    public boolean serve() throws EmptyTrayException {
        if (sessionFinished) {
            throw new EmptyTrayException("The shift has ended. Start another shift to serve customers.");
        }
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
        spawnZombie();
        return correct;
    }

    /** Called when the session countdown reaches zero. */
    public void finishSession() {
        if (sessionFinished) {
            return;
        }
        sessionFinished = true;
        recordScore();
        board.clear();
        tray.clear();
    }

    public boolean isGameOver() {
        return sessionFinished;
    }

    private void recordScore() {
        newRecord = money > bestMoney;
        if (newRecord) {
            bestMoney = money;
        }
    }

    public String getRating() {
        if (happyZombies >= 12) {
            return "Legendary Graveyard Chef";
        } else if (happyZombies >= 8) {
            return "Master Zombie Chef";
        } else if (happyZombies >= 4) {
            return "Tasty Cook";
        } else if (happyZombies >= 1) {
            return "Rookie Cook";
        }
        return "Food Poisoning Expert";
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

    public int getZombiesServed() {
        return zombiesServed;
    }

    public int getBestMoney() {
        return bestMoney;
    }

    /** Called after login so the best score belongs to the logged-in player. */
    public void setBestMoney(int bestMoney) {
        this.bestMoney = bestMoney;
    }

    public boolean isNewRecord() {
        return newRecord;
    }

    public int getHappyZombies() {
        return happyZombies;
    }

    public int getAngryZombies() {
        return angryZombies;
    }
}
