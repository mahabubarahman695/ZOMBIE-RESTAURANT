package gui;

import logic.EmptyTrayException;
import logic.Game;
import logic.InvalidRecipeException;
import model.Ingredient;
import model.MenuItem;  

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class GameWindow extends JFrame {
    private static final Color BG = new Color(20, 30, 20);
    private static final Color PANEL = new Color(35, 50, 35);
    private static final Color TEXT = new Color(170, 255, 170);

    private final Game game = new Game();

    private final JLabel statusLabel = new JLabel();
    private final JLabel zombieLabel = new JLabel();
    private final JTextArea recipeArea = new JTextArea();
    private final IconListPanel orderList = new IconListPanel(PANEL, TEXT, 40);
    private final IconListPanel boardList = new IconListPanel(PANEL, TEXT, 30);
    private final IconListPanel trayList = new IconListPanel(PANEL, TEXT, 40);
    private final JLabel feedbackLabel = new JLabel(" ", SwingConstants.CENTER);

    public GameWindow() {
        super("Zombie Restaurant");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(10, 10));

        add(buildStatusBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        feedbackLabel.setText("Open for business! A zombie is waiting...");
        refresh();
        setVisible(true);
    }


    private JPanel buildStatusBar() {
        JPanel bar = new JPanel();
        bar.setBackground(PANEL);
        styleLabel(statusLabel, 16);
        bar.add(statusLabel);
        return bar;
    }

  
    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 3, 10, 10));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        center.add(buildLeftColumn());
        center.add(buildBoardPanel());
        center.add(buildTrayPanel());
        return center;
    }

    private JPanel buildLeftColumn() {
        JPanel column = new JPanel(new GridLayout(2, 1, 10, 10));
        column.setBackground(BG);
        column.add(buildCustomerPanel());
        column.add(buildRecipePanel());
        return column;
    }

    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(PANEL);
        panel.setBorder(titled("Customer"));
        styleLabel(zombieLabel, 18);
        zombieLabel.setIconTextGap(10);
        panel.add(zombieLabel, BorderLayout.NORTH);
        panel.add(scroll(orderList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRecipePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.setBorder(titled("Recipe book"));
        styleArea(recipeArea, 14);

        StringBuilder text = new StringBuilder();
        for (MenuItem item : game.getMenu()) {
            if (text.length() > 0) {
                text.append("\n\n");
            }
            text.append(item.getRecipeText());
        }
        recipeArea.setText(text.toString());

        panel.add(recipeArea, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBoardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.setBorder(titled("Cooking board"));
        panel.add(scroll(boardList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTrayPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL);
        panel.setBorder(titled("Your tray (cooked dishes)"));
        panel.add(scroll(trayList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.setBackground(BG);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        styleLabel(feedbackLabel, 14);
        bottom.add(feedbackLabel, BorderLayout.NORTH);

        JPanel ingredientRow = new JPanel(new GridLayout(2, 5, 8, 8));
        ingredientRow.setBackground(BG);
        for (Ingredient ingredient : Ingredient.values()) {
            JButton button = new JButton(ingredient.getDisplayName(),
                    IconLoader.load(ingredient.getDisplayName(), 40));
            button.setVerticalTextPosition(SwingConstants.BOTTOM);
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.addActionListener(e -> {
                game.addIngredient(ingredient);
                feedbackLabel.setText("Added " + ingredient + " to the board.");
                refresh();
            });
            ingredientRow.add(button);
        }

        JPanel actionRow = new JPanel(new GridLayout(1, 4, 8, 8));
        actionRow.setBackground(BG);

        JButton cookButton = new JButton("COOK");
        cookButton.addActionListener(e -> cook());

        JButton clearBoardButton = new JButton("Clear board");
        clearBoardButton.addActionListener(e -> {
            game.clearBoard();
            feedbackLabel.setText("Board cleared.");
            refresh();
        });

        JButton serveButton = new JButton("SERVE");
        serveButton.addActionListener(e -> serve());

        JButton clearTrayButton = new JButton("Clear tray");
        clearTrayButton.addActionListener(e -> {
            game.clearTray();
            feedbackLabel.setText("Tray cleared.");
            refresh();
        });

        actionRow.add(cookButton);
        actionRow.add(clearBoardButton);
        actionRow.add(serveButton);
        actionRow.add(clearTrayButton);

        JPanel buttons = new JPanel(new BorderLayout(8, 8));
        buttons.setBackground(BG);
        buttons.add(ingredientRow, BorderLayout.CENTER);
        buttons.add(actionRow, BorderLayout.SOUTH);
        bottom.add(buttons, BorderLayout.CENTER);

        return bottom;
    }


    private void cook() {
        try {
            MenuItem dish = game.cook();
            feedbackLabel.setText(dish.prepare());
        } catch (InvalidRecipeException ex) {
            feedbackLabel.setText(ex.getMessage());
        }
        refresh();
    }

    private void serve() {
        String name = game.getCurrentZombie().getName();
        int reward = game.getCurrentZombie().getOrder().getTotalPrice() + Game.TIP;

        try {
            boolean correct = game.serve();
            if (correct) {
                feedbackLabel.setText(name + " devours it! +$" + reward + " (tip included)");
            } else {
                feedbackLabel.setText(name + " is furious, wrong order! -$" + Game.PENALTY);
            }
        } catch (EmptyTrayException ex) {
            feedbackLabel.setText(ex.getMessage());
        }

        refresh();
        if (game.isGameOver()) {
            showGameOver();
        }
    }

    private void showGameOver() {
        String summary = "The night is over!\n\n"
                + "Money earned: $" + game.getMoney() + "\n"
                + "Happy zombies: " + game.getHappyZombies() + "\n"
                + "Angry zombies: " + game.getAngryZombies() + "\n\n"
                + "Play again?";
        int choice = JOptionPane.showConfirmDialog(this, summary, "Game Over", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            game.startNewGame();
            feedbackLabel.setText("A new night begins... here come the zombies!");
            refresh();
        } else {
            System.exit(0);
        }
    }

    private void refresh() {
        statusLabel.setText("Money: $" + game.getMoney()
                + "   |   Zombies left: " + game.getZombiesLeft()
                + "   |   Happy: " + game.getHappyZombies()
                + "   |   Angry: " + game.getAngryZombies());
        zombieLabel.setText(game.getCurrentZombie().getName() + " groans:");
        zombieLabel.setIcon(IconLoader.load("zombie", 48));
        orderList.showDishes(game.getCurrentZombie().getOrder().getItems(), "(nothing)");
        boardList.showIngredients(game.getBoard(), "(empty board)");
        trayList.showDishes(game.getTray(), "(nothing yet)");
    }

    private JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(null);
        pane.getViewport().setBackground(PANEL);
        return pane;
    }

    private void styleLabel(JLabel label, int size) {
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, size));
    }

    private void styleArea(JTextArea area, int size) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(PANEL);
        area.setForeground(TEXT);
        area.setFont(new Font("SansSerif", Font.PLAIN, size));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    private TitledBorder titled(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(TEXT), title);
        border.setTitleColor(TEXT);
        return border;
    }
}
