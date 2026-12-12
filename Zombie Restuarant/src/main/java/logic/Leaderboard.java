
 package logic;
import model.ScoreEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Remembers every finished night in data/scores.txt (one per line:  username|money|happy|date)
 * and shows each player's BEST night, highest money first.
 */
public class Leaderboard {
    public static final int SHOWN = 10;

    private static final Path DEFAULT_FILE = Paths.get("data", "scores.txt");

    private final Path file;
    private final List<ScoreEntry> allScores = new ArrayList<>();

    public Leaderboard() {
        this(DEFAULT_FILE);
    }

    public Leaderboard(Path file) {
        this.file = file;
        load();
    }

    public void addScore(String username, int money, int happyZombies) throws IOException {
        ScoreEntry entry = new ScoreEntry(username, money, happyZombies, LocalDate.now().toString());
        allScores.add(entry);
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        String line = username + "|" + money + "|" + happyZombies + "|" + entry.getDate();
        Files.write(file, Collections.singletonList(line), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** One row per player (their best night), best first. */
    public List<ScoreEntry> getRanking() {
        Map<String, ScoreEntry> best = new LinkedHashMap<>();
        for (ScoreEntry e : allScores) {
            ScoreEntry current = best.get(e.getUsername().toLowerCase());
            if (current == null || e.getMoney() > current.getMoney()) {
                best.put(e.getUsername().toLowerCase(), e);   // ties keep the earlier night
            }
        }
        List<ScoreEntry> ranking = new ArrayList<>(best.values());
        ranking.sort((a, b) -> {
            if (a.getMoney() != b.getMoney()) {
                return Integer.compare(b.getMoney(), a.getMoney());
            }
            return Integer.compare(b.getHappyZombies(), a.getHappyZombies());
        });
        return ranking;
    }

    public List<ScoreEntry> getTop() {
        List<ScoreEntry> ranking = getRanking();
        return new ArrayList<>(ranking.subList(0, Math.min(SHOWN, ranking.size())));
    }

    /** This player's best money so far (0 if they have never finished a night). */
    public int getBest(String username) {
        int best = 0;
        for (ScoreEntry e : allScores) {
            if (e.getUsername().equalsIgnoreCase(username)) {
                best = Math.max(best, e.getMoney());
            }
        }
        return best;
    }

    /** This player's place on the leaderboard (1 = first), or -1 if they are not on it. */
    public int getRank(String username) {
        List<ScoreEntry> ranking = getRanking();
        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getUsername().equalsIgnoreCase(username)) {
                return i + 1;
            }
        }
        return -1;
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] p = line.split("\\|");
                if (p.length == 4) {
                    try {
                        allScores.add(new ScoreEntry(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]), p[3]));
                    } catch (NumberFormatException ignored) {
                        // skip a damaged line
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + file + ": " + e.getMessage());
        }
    }
}
