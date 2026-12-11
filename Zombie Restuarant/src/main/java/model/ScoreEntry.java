package model;

/** One finished night: who played, how much money they made and how many zombies were happy. */
public class ScoreEntry {
    private final String username;
    private final int money;
    private final int happyZombies;
    private final String date;

    public ScoreEntry(String username, int money, int happyZombies, String date) {
        this.username = username;
        this.money = money;
        this.happyZombies = happyZombies;
        this.date = date;
    }

    public String getUsername() {
        return username;
    }

    public int getMoney() {
        return money;
    }

    public int getHappyZombies() {
        return happyZombies;
    }

    public String getDate() {
        return date;
    }
}
