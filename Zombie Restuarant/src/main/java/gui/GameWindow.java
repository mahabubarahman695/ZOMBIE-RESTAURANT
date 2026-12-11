package gui;

import logic.EmptyTrayException;
import logic.Game;
import logic.InvalidRecipeException;
import logic.Leaderboard;
import logic.UserManager;
import model.Ingredient;
import model.MenuItem;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.util.function.BooleanSupplier;

/** Main window for Graveyard Grill. Each shift lasts 60 seconds and has no customer limit. */
public class GameWindow extends JFrame {
    private static final int SESSION_SECONDS = 60;

    // Warm restaurant palette: charcoal, dark wood, cream and tomato red.
    private static final Color BG = new Color(27, 24, 23);
    private static final Color PANEL = new Color(48, 39, 35);
    private static final Color PANEL_LIGHT = new Color(67, 52, 44);
    private static final Color TEXT = new Color(248, 232, 202);
    private static final Color MUTED = new Color(193, 170, 145);
    private static final Color GOOD = new Color(139, 207, 126);
    private static final Color BAD = new Color(235, 111, 91);
    private static final Color GOLD = new Color(246, 190, 91);
    private static final Color TOMATO = new Color(177, 67, 49);
    private static final Color INGREDIENT_COLOR = new Color(82, 105, 73);
    private static final Color COOK_COLOR = new Color(178, 105, 48);
    private static final Color SERVE_COLOR = new Color(62, 133, 79);
    private static final Color CLEAR_COLOR = new Color(111, 65, 61);

    private static final String LOGIN_CARD = "login";
    private static final String START_CARD = "start";
    private static final String GAME_CARD = "game";

    private final Game game = new Game();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private boolean playing = false;
    private boolean loggedIn = false;

    private final UserManager users = new UserManager();
    private final Leaderboard leaderboard = new Leaderboard();
    private String currentUser;
    private LoginScreen loginScreen;
    private StartScreen startScreen;

    private final JLabel moneyLabel = new JLabel();
    private final JLabel servedLabel = new JLabel();
    private final JLabel happyLabel = new JLabel();
    private final JLabel angryLabel = new JLabel();
    private final JProgressBar timerBar = new JProgressBar(0, SESSION_SECONDS);
    private final CustomerRequestPanel customerRequestPanel = new CustomerRequestPanel();
    private final JLabel orderInfoLabel = new JLabel();
    private final IconListPanel boardList = new IconListPanel(PANEL, TEXT, 30);
    private final IconListPanel trayList = new IconListPanel(PANEL, TEXT, 36);
    private final JLabel feedbackLabel = new JLabel("Ready for the dinner rush!", SwingConstants.CENTER);
    private final Timer sessionTimer;
    private int secondsRemaining = SESSION_SECONDS;

    public GameWindow() {
        super("Graveyard Grill | Zombie Restaurant");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setPreferredSize(new Dimension(1120, 790));
        getContentPane().setBackground(BG);

        ImageIcon windowIcon = IconLoader.load("zombie", 64);
        if (windowIcon != null) {
            setIconImage(windowIcon.getImage());
        }

        cardPanel.setFocusable(true);
        cardPanel.setBackground(BG);

        loginScreen = new LoginScreen(users, this::onLogin);
        startScreen = new StartScreen();
        startScreen.getPlayButton().addActionListener(e -> showGame());
        startScreen.getLeaderboardButton().addActionListener(e ->
                LeaderboardDialog.show(this, leaderboard, currentUser));
        startScreen.getLogoutButton().addActionListener(e -> logOut());

        cardPanel.add(loginScreen, LOGIN_CARD);
        cardPanel.add(startScreen, START_CARD);
        cardPanel.add(buildGamePanel(), GAME_CARD);
        add(cardPanel);

        sessionTimer = new Timer(1000, e -> tickSession());
        sessionTimer.setInitialDelay(1000);
        addKeyboardShortcuts();
        cards.show(cardPanel, LOGIN_CARD);

        pack();
        setMinimumSize(new Dimension(1000, 730));
        setLocationRelativeTo(null);
        setVisible(true);
        loginScreen.reset();
    }

    private void onLogin(String username) {
        currentUser = username;
        loggedIn = true;
        game.setBestMoney(leaderboard.getBest(username));
        game.startNewGame();
        say("Welcome in, " + username + "! Your shift is almost ready.", GOLD);
        refresh();
        startScreen.setPlayerName(username);
        showStart();
    }

    private void logOut() {
        sessionTimer.stop();
        currentUser = null;
        loggedIn = false;
        playing = false;
        cards.show(cardPanel, LOGIN_CARD);
        loginScreen.reset();
    }

    private void showStart() {
        sessionTimer.stop();
        playing = false;
        cards.show(cardPanel, START_CARD);
        cardPanel.requestFocusInWindow();
    }

    /** Every press of PLAY starts a fresh 60-second shift. */
    private void showGame() {
        game.startNewGame();
        secondsRemaining = SESSION_SECONDS;
        playing = true;
        refresh();
        updateTimerDisplay();
        cards.show(cardPanel, GAME_CARD);
        cardPanel.requestFocusInWindow();
        sessionTimer.restart();
        say("The doors are open! Serve as many guests as you can!", GOOD);
    }

    // ------------------------------------------------------------------ screen layout

    private JPanel buildGamePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        panel.add(buildStatusBar(), BorderLayout.NORTH);
        panel.add(buildCenter(), BorderLayout.CENTER);
        panel.add(buildBottom(), BorderLayout.SOUTH);
        refresh();
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(18, 0));
        bar.setBackground(PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(119, 83, 59), 1),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("GRAVEYARD GRILL");
        title.setForeground(GOLD);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel subtitle = new JLabel("THE DEAD DON'T WAIT FOR TAKEOUT");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        brand.add(title);
        brand.add(subtitle);
        brand.setPreferredSize(new Dimension(235, 48));
        bar.add(brand, BorderLayout.WEST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 5, 0));
        stats.setOpaque(false);
        addStatus(stats, moneyLabel, GOLD, "CASH");
        addStatus(stats, servedLabel, TEXT, "GUESTS SERVED");
        addStatus(stats, happyLabel, GOOD, "HAPPY");
        addStatus(stats, angryLabel, BAD, "ANGRY");
        bar.add(stats, BorderLayout.CENTER);

        JPanel timerPanel = new JPanel(new BorderLayout(0, 4));
        timerPanel.setOpaque(false);
        JLabel timerHeading = new JLabel("SHIFT TIME", SwingConstants.CENTER);
        timerHeading.setForeground(TEXT);
        timerHeading.setFont(new Font("SansSerif", Font.BOLD, 11));
        timerBar.setValue(SESSION_SECONDS);
        timerBar.setString(SESSION_SECONDS + "s");
        timerBar.setStringPainted(true);
        timerBar.setForeground(GOLD);
        timerBar.setBackground(new Color(35, 29, 27));
        timerBar.setBorder(BorderFactory.createLineBorder(new Color(115, 85, 64)));
        timerBar.setFont(new Font("SansSerif", Font.BOLD, 11));
        timerPanel.add(timerHeading, BorderLayout.NORTH);
        timerPanel.add(timerBar, BorderLayout.CENTER);
        timerPanel.setPreferredSize(new Dimension(155, 45));
        bar.add(timerPanel, BorderLayout.EAST);
        return bar;
    }

    private void addStatus(JPanel bar, JLabel label, Color color, String heading) {
        JPanel stat = new JPanel(new BorderLayout(0, 2));
        stat.setOpaque(false);
        JLabel caption = new JLabel(heading, SwingConstants.CENTER);
        caption.setForeground(MUTED);
        caption.setFont(new Font("SansSerif", Font.BOLD, 9));
        label.setForeground(color);
        label.setFont(new Font("SansSerif", Font.BOLD, 19));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        stat.add(caption, BorderLayout.NORTH);
        stat.add(label, BorderLayout.CENTER);
        bar.add(stat);
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel workspace = new JPanel(new GridLayout(1, 3, 10, 10));
        workspace.setBackground(BG);
        workspace.add(buildRecipePanel());
        workspace.add(buildBoardPanel());
        workspace.add(buildTrayPanel());
        workspace.setPreferredSize(new Dimension(1000, 170));

        // The counter scene, current customer, and their order now share one tab.
        center.add(buildCustomerOrderPanel(), BorderLayout.CENTER);
        center.add(workspace, BorderLayout.SOUTH);
        return center;
    }

    private JPanel buildCustomerOrderPanel() {
        JPanel panel = cardPanel("CUSTOMER & ORDER", new BorderLayout(10, 5));
        JPanel content = new JPanel(new GridLayout(1, 2, 10, 0));
        content.setBackground(PANEL);
        content.add(new CounterScenePanel());
        content.add(buildCustomerPanel());
        panel.add(content, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(1000, 225));
        return panel;
    }

    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(PANEL);
        panel.add(customerRequestPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        orderInfoLabel.setForeground(GOLD);
        orderInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        orderInfoLabel.setBorder(BorderFactory.createEmptyBorder(5, 8, 2, 8));
        footer.add(orderInfoLabel, BorderLayout.CENTER);
        JLabel note = new JLabel("Match every dish on the tray before serving.");
        note.setForeground(MUTED);
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 8));
        footer.add(note, BorderLayout.SOUTH);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRecipePanel() {
        JPanel panel = cardPanel("MENU & RECIPE BOOK", new BorderLayout());
        panel.add(scroll(new RecipeBookPanel(game.getMenu(), PANEL, TEXT)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBoardPanel() {
        JPanel panel = cardPanel("PREP STATION", new BorderLayout());
        panel.add(scroll(boardList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTrayPanel() {
        JPanel panel = cardPanel("SERVING TRAY", new BorderLayout());
        panel.add(scroll(trayList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel cardPanel(String title, LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(119, 83, 59), 1),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(7, 8, 7, 8), title,
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 12), GOLD)));
        return panel;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout(7, 7));
        bottom.setBackground(BG);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        styleLabel(feedbackLabel, 14);
        feedbackLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 3, 8));
        bottom.add(feedbackLabel, BorderLayout.NORTH);

        JPanel ingredientRow = new JPanel(new GridLayout(2, 5, 7, 7));
        ingredientRow.setBackground(BG);
        Ingredient[] all = Ingredient.values();
        for (int i = 0; i < all.length; i++) {
            Ingredient ingredient = all[i];
            ZombieButton button = new ZombieButton(
                    ingredient.getDisplayName(),
                    IconLoader.load(ingredient.getDisplayName(), 32), INGREDIENT_COLOR);
            button.setVerticalTextPosition(SwingConstants.BOTTOM);
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.setFont(new Font("SansSerif", Font.BOLD, 11));
            button.setToolTipText(usedInText(ingredient));
            button.addActionListener(e -> addIngredient(ingredient));
            ingredientRow.add(button);
        }

        JPanel actionRow = new JPanel(new GridLayout(1, 5, 7, 0));
        actionRow.setBackground(BG);
        actionRow.add(actionButton("COOK", COOK_COLOR, e -> cook()));
        actionRow.add(actionButton("UNDO", CLEAR_COLOR, e -> undo()));
        actionRow.add(actionButton("CLEAR PREP", CLEAR_COLOR, e -> clearBoard()));
        actionRow.add(actionButton("SERVE", SERVE_COLOR, e -> serve()));
        actionRow.add(actionButton("CLEAR TRAY", CLEAR_COLOR, e -> clearTray()));

        JPanel controls = new JPanel(new BorderLayout(0, 7));
        controls.setBackground(BG);
        controls.add(ingredientRow, BorderLayout.CENTER);
        controls.add(actionRow, BorderLayout.SOUTH);
        bottom.add(controls, BorderLayout.CENTER);
        return bottom;
    }

    private ZombieButton actionButton(String text, Color color, ActionListener listener) {
        ZombieButton button = new ZombieButton(text, color);
        button.setPreferredSize(new Dimension(100, 39));
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.addActionListener(listener);
        return button;
    }

    private String usedInText(Ingredient ingredient) {
        StringBuilder text = new StringBuilder("Used in: ");
        boolean first = true;
        for (MenuItem dish : game.getMenu()) {
            if (dish.getRecipe().containsKey(ingredient)) {
                if (!first) {
                    text.append(", ");
                }
                text.append(dish.getName());
                first = false;
            }
        }
        return text.toString();
    }

    // ------------------------------------------------------------------ timed session

    private void tickSession() {
        if (!playing) {
            return;
        }
        secondsRemaining--;
        updateTimerDisplay();
        if (secondsRemaining <= 0) {
            endSession();
        } else if (secondsRemaining == 10) {
            say("10 seconds left! Finish those orders!", BAD);
        }
    }

    private void updateTimerDisplay() {
        timerBar.setValue(Math.max(0, secondsRemaining));
        timerBar.setString(secondsRemaining + "s");
        timerBar.setForeground(secondsRemaining <= 10 ? BAD : GOLD);
    }

    private void endSession() {
        if (!playing) {
            return;
        }
        sessionTimer.stop();
        playing = false;
        game.finishSession();
        refresh();
        showGameOver();
    }

    // ------------------------------------------------------------------ keyboard shortcuts

    private void addKeyboardShortcuts() {
        Ingredient[] all = Ingredient.values();
        for (int i = 0; i < all.length; i++) {
            Ingredient ingredient = all[i];
            int key = (i == 9) ? KeyEvent.VK_0 : KeyEvent.VK_1 + i;
            bindGameKey(key, () -> addIngredient(ingredient));
        }
        bindGameKey(KeyEvent.VK_C, this::cook);
        bindGameKey(KeyEvent.VK_S, this::serve);
        bindGameKey(KeyEvent.VK_Z, this::undo);
        bindGameKey(KeyEvent.VK_BACK_SPACE, this::undo);
        bindGameKey(KeyEvent.VK_X, this::clearBoard);
        bindGameKey(KeyEvent.VK_T, this::clearTray);
        bindKey(KeyEvent.VK_ENTER, () -> loggedIn, () -> {
            if (playing) {
                serve();
            } else {
                showGame();
            }
        });
    }

    private void bindGameKey(int keyCode, Runnable action) {
        bindKey(keyCode, () -> playing, action);
    }

    private void bindKey(int keyCode, BooleanSupplier active, Runnable action) {
        String name = "key-" + keyCode;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, 0), name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            @Override
            public boolean isEnabled() {
                return active.getAsBoolean();
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // ------------------------------------------------------------------ player actions

    private void addIngredient(Ingredient ingredient) {
        if (!playing) return;
        game.addIngredient(ingredient);
        say("Added " + ingredient + " to the prep station.", TEXT);
        refresh();
    }

    private void undo() {
        if (!playing) return;
        Ingredient removed = game.removeLastIngredient();
        if (removed == null) {
            say("Nothing to undo. The prep station is empty.", BAD);
        } else {
            say("Removed " + removed + " from the prep station.", TEXT);
        }
        refresh();
    }

    private void clearBoard() {
        if (!playing) return;
        game.clearBoard();
        say("Prep station cleared.", TEXT);
        refresh();
    }

    private void clearTray() {
        if (!playing) return;
        game.clearTray();
        say("Serving tray cleared.", TEXT);
        refresh();
    }

    private void cook() {
        if (!playing) return;
        try {
            MenuItem dish = game.cook();
            say(dish.prepare(), GOOD);
        } catch (InvalidRecipeException ex) {
            say(ex.getMessage(), BAD);
        }
        refresh();
    }

    private void serve() {
        if (!playing) return;
        String name = game.getCurrentZombie().getName();
        int reward = game.getCurrentZombie().getOrder().getTotalPrice() + Game.TIP;
        try {
            boolean correct = game.serve();
            if (correct) {
                say(name + " loves it! +$" + reward + " including tip. Next guest!", GOOD);
            } else {
                say(name + " got the wrong order! -$" + Game.PENALTY + ". Next guest!", BAD);
            }
        } catch (EmptyTrayException ex) {
            say(ex.getMessage(), BAD);
        }
        refresh();
    }

    private void showGameOver() {
        String saveProblem = "";
        try {
            leaderboard.addScore(currentUser, game.getMoney(), game.getHappyZombies());
        } catch (IOException ex) {
            saveProblem = "\n\n(Could not save your score: " + ex.getMessage() + ")";
        }
        int rank = leaderboard.getRank(currentUser);
        String summary = "SHIFT COMPLETE, " + currentUser + "!\n\n"
                + "Guests served: " + game.getZombiesServed() + "\n"
                + "Money earned: $" + game.getMoney() + (game.isNewRecord() ? "   NEW RECORD!" : "") + "\n"
                + "Your best shift: $" + game.getBestMoney() + "\n"
                + "Leaderboard rank: " + (rank > 0 ? "#" + rank : "-") + "\n"
                + "Happy customers: " + game.getHappyZombies() + "\n"
                + "Angry customers: " + game.getAngryZombies() + "\n\n"
                + "Your rating: " + game.getRating() + saveProblem;
        String[] options = {"Play again", "Leaderboard", "Main menu", "Quit"};
        int choice;
        do {
            choice = JOptionPane.showOptionDialog(this, summary, "Shift Complete",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    IconLoader.load("zombie", 64), options, options[0]);
            if (choice == 1) {
                LeaderboardDialog.show(this, leaderboard, currentUser);
            }
        } while (choice == 1);

        if (choice == 3) {
            System.exit(0);
        } else if (choice == 0) {
            showGame();
        } else {
            showStart();
        }
    }

    // ------------------------------------------------------------------ updating what is shown

    private void refresh() {
        moneyLabel.setText("$" + game.getMoney());
        servedLabel.setText(String.valueOf(game.getZombiesServed()));
        happyLabel.setText(String.valueOf(game.getHappyZombies()));
        angryLabel.setText(String.valueOf(game.getAngryZombies()));

        if (game.getCurrentZombie() != null) {
            customerRequestPanel.setCustomer(game.getCurrentZombie().getName(),
                    game.getCurrentZombie().getOrder().getItems());
            int dishesWanted = game.getCurrentZombie().getOrder().getItems().size();
            int reward = game.getCurrentZombie().getOrder().getTotalPrice() + Game.TIP;
            orderInfoLabel.setText("Order reward: $" + reward + " (includes $" + Game.TIP
                    + " tip)    |    Tray: " + game.getTray().size() + "/" + dishesWanted);
        }
        boardList.showIngredients(game.getBoard(), "Prep station is empty");
        trayList.showDishes(game.getTray(), "Nothing cooked yet");
    }

    private void say(String message, Color color) {
        feedbackLabel.setForeground(color);
        feedbackLabel.setText(message);
    }

    private JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(null);
        pane.getViewport().setBackground(PANEL);
        pane.getVerticalScrollBar().setUnitIncrement(14);
        return pane;
    }

    private void styleLabel(JLabel label, int size) {
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, size));
    }

    /** Draws each customer's requested dishes in a thought bubble above their head. */
    private static class CustomerRequestPanel extends JPanel {
        private final Image zombie = IconLoader.loadImage("zombie");
        private String customerName = "Waiting for a guest";
        private java.util.List<MenuItem> requestedItems = java.util.Collections.emptyList();

        CustomerRequestPanel() {
            setOpaque(true);
            setBackground(PANEL);
            setPreferredSize(new Dimension(480, 142));
            setMinimumSize(new Dimension(300, 120));
        }

        void setCustomer(String name, java.util.List<MenuItem> items) {
            customerName = name == null ? "New guest" : name;
            requestedItems = items == null
                    ? java.util.Collections.emptyList()
                    : new java.util.ArrayList<>(items);
            StringBuilder tip = new StringBuilder(customerName).append(" wants: ");
            for (int i = 0; i < requestedItems.size(); i++) {
                if (i > 0) tip.append(", ");
                tip.append(requestedItems.get(i).getName());
            }
            setToolTipText(tip.toString());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth();
            int h = getHeight();
            int avatarSize = Math.min(88, Math.max(66, h - 42));
            int avatarX = 17;
            int avatarY = Math.max(10, (h - avatarSize - 22) / 2);

            // Soft spotlight behind the customer portrait.
            g2.setColor(new Color(246, 190, 91, 24));
            g2.fillOval(avatarX - 8, avatarY - 8, avatarSize + 16, avatarSize + 16);
            if (zombie != null) {
                g2.drawImage(zombie, avatarX, avatarY, avatarSize, avatarSize, this);
            } else {
                g2.setColor(new Color(91, 145, 80));
                g2.fillOval(avatarX, avatarY, avatarSize, avatarSize);
                g2.setColor(Color.BLACK);
                g2.drawString(":-", avatarX + 28, avatarY + 49);
            }

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(TEXT);
            FontMetrics nameMetrics = g2.getFontMetrics();
            String visibleName = customerName;
            int maxNameWidth = avatarSize + 28;
            while (visibleName.length() > 4 && nameMetrics.stringWidth(visibleName) > maxNameWidth) {
                visibleName = visibleName.substring(0, visibleName.length() - 2) + "…";
            }
            g2.drawString(visibleName,
                    avatarX + (avatarSize - nameMetrics.stringWidth(visibleName)) / 2,
                    h - 5);

            // The thought bubble floats above and to the right of the customer's head.
            int bubbleX = avatarX + avatarSize + 15;
            int bubbleY = 5;
            int bubbleW = Math.max(135, w - bubbleX - 8);
            int bubbleH = Math.min(111, h - 21);

            g2.setColor(new Color(0, 0, 0, 48));
            g2.fillRoundRect(bubbleX + 3, bubbleY + 4, bubbleW, bubbleH, 25, 25);
            g2.setColor(new Color(250, 242, 220));
            g2.fillRoundRect(bubbleX, bubbleY, bubbleW, bubbleH, 25, 25);
            g2.setColor(new Color(218, 174, 103));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(bubbleX, bubbleY, bubbleW, bubbleH, 25, 25);

            // Small thought dots connect the bubble to the customer's head.
            g2.setColor(new Color(250, 242, 220));
            g2.fillOval(bubbleX - 15, bubbleY + bubbleH - 17, 15, 15);
            g2.fillOval(bubbleX - 27, bubbleY + bubbleH - 3, 9, 9);
            g2.setColor(new Color(218, 174, 103));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawOval(bubbleX - 15, bubbleY + bubbleH - 17, 15, 15);
            g2.drawOval(bubbleX - 27, bubbleY + bubbleH - 3, 9, 9);

            g2.setColor(new Color(91, 55, 38));
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            String heading = "I WANT...";
            FontMetrics headingMetrics = g2.getFontMetrics();
            g2.drawString(heading, bubbleX + (bubbleW - headingMetrics.stringWidth(heading)) / 2,
                    bubbleY + 17);

            if (requestedItems.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.ITALIC, 11));
                String empty = "Waiting for an order";
                FontMetrics emptyMetrics = g2.getFontMetrics();
                g2.drawString(empty, bubbleX + (bubbleW - emptyMetrics.stringWidth(empty)) / 2,
                        bubbleY + 64);
            } else {
                int count = requestedItems.size();
                int cellWidth = Math.max(48, (bubbleW - 14) / count);
                int startX = bubbleX + (bubbleW - cellWidth * count) / 2;
                int iconSize = count == 1 ? 46 : 36;
                int iconY = bubbleY + 24;
                for (int i = 0; i < count; i++) {
                    MenuItem item = requestedItems.get(i);
                    int cellX = startX + i * cellWidth;
                    Icon itemIcon = IconLoader.load(item.getName(), iconSize);
                    int iconX = cellX + (cellWidth - iconSize) / 2;
                    if (itemIcon != null) {
                        itemIcon.paintIcon(this, g2, iconX, iconY);
                    } else {
                        g2.setColor(new Color(91, 55, 38));
                        g2.fillOval(iconX, iconY, iconSize, iconSize);
                    }

                    String itemName = item.getName();
                    int fontSize = 10;
                    g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
                    FontMetrics itemMetrics = g2.getFontMetrics();
                    while (itemMetrics.stringWidth(itemName) > cellWidth - 4 && fontSize > 8) {
                        fontSize--;
                        g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
                        itemMetrics = g2.getFontMetrics();
                    }
                    g2.setColor(new Color(91, 55, 38));
                    g2.drawString(itemName,
                            cellX + (cellWidth - itemMetrics.stringWidth(itemName)) / 2,
                            bubbleY + bubbleH - 9);
                }
            }

            g2.dispose();
        }
    }

    /** A hand-painted restaurant backdrop with the zombie character visibly behind the counter. */
    private static class CounterScenePanel extends JPanel {
        private final Image zombie = IconLoader.loadImage("zombie");

        CounterScenePanel() {
            setOpaque(true);
            setBackground(new Color(55, 38, 35));
            setPreferredSize(new Dimension(480, 225));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth();
            int h = getHeight();

            // Warm, tiled restaurant wall.
            g2.setPaint(new GradientPaint(0, 0, new Color(87, 55, 48), 0, h, new Color(43, 31, 29)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 221, 172, 18));
            for (int x = 0; x < w; x += 42) {
                g2.drawLine(x, 0, x, h - 62);
            }
            for (int y = 65; y < h - 65; y += 34) {
                g2.drawLine(0, y, w, y);
            }

            // Hanging lamps.
            for (int x : new int[]{w / 5, w * 4 / 5}) {
                g2.setColor(new Color(32, 24, 22));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(x, 0, x, 28);
                g2.setColor(new Color(255, 195, 102, 55));
                g2.fillOval(x - 28, 20, 56, 56);
                g2.setColor(new Color(246, 190, 91));
                g2.fillRoundRect(x - 15, 25, 30, 12, 8, 8);
            }

            // Restaurant sign.
            int signW = Math.min(330, w - 120);
            int signX = (w - signW) / 2;
            g2.setColor(new Color(38, 27, 25));
            g2.fillRoundRect(signX, 12, signW, 38, 12, 12);
            g2.setColor(GOLD);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(signX, 12, signW, 38, 12, 12);
            g2.setFont(new Font("Serif", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            String sign = "GRAVEYARD GRILL";
            g2.drawString(sign, (w - fm.stringWidth(sign)) / 2, 38);

            // Zombie's shoulders and chef uniform.
            int cx = w / 2;
            int counterY = h - 58;
            g2.setColor(new Color(65, 112, 69));
            g2.fillRoundRect(cx - 82, 137, 164, 75, 58, 48);
            g2.setColor(new Color(223, 218, 190));
            Polygon coat = new Polygon(
                    new int[]{cx - 60, cx - 35, cx, cx + 35, cx + 60, cx + 72, cx - 72},
                    new int[]{160, 145, 170, 145, 160, 214, 214}, 7);
            g2.fillPolygon(coat);
            g2.setColor(new Color(145, 125, 103));
            g2.drawLine(cx, 166, cx, 211);
            g2.fillOval(cx - 4, 178, 8, 8);
            g2.fillOval(cx - 4, 194, 8, 8);

            if (zombie != null) {
                int faceSize = Math.min(126, Math.max(88, h - 96));
                g2.drawImage(zombie, cx - faceSize / 2, 48, faceSize, faceSize, this);
            }

            // Wooden service counter in front of the zombie.
            g2.setPaint(new GradientPaint(0, counterY, new Color(174, 105, 61), 0, h, new Color(91, 48, 33)));
            g2.fillRect(0, counterY, w, h - counterY);
            g2.setColor(new Color(238, 175, 104));
            g2.fillRoundRect(-8, counterY - 7, w + 16, 15, 8, 8);
            g2.setColor(new Color(65, 35, 28));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(0, counterY + 20, w, counterY + 20);
            for (int x = 22; x < w; x += 68) {
                g2.drawLine(x, counterY + 25, x, h);
            }
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(new Color(255, 224, 181));
            String slogan = "FRESH BRAINS  •  HOT FROM THE GRAVE";
            fm = g2.getFontMetrics();
            g2.drawString(slogan, (w - fm.stringWidth(slogan)) / 2, h - 10);
            g2.dispose();
        }
    }
}
