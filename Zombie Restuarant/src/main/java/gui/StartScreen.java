package gui;

import logic.Game;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

/** Opening screen for the restaurant game. */
public class StartScreen extends JPanel {
    private static final String HOW_TO_PLAY =
            "WELCOME TO THE GRAVEYARD GRILL!\n\n"
          + "You have 60 seconds in each shift. Serve as many zombie customers as you can before time runs out.\n\n"
          + "1. Look at the thought bubble above the customer's head to see the requested dishes.\n"
          + "2. Click ingredients to add them to the prep station.\n"
          + "3. Press COOK to make the recipe shown in the menu.\n"
          + "4. Make every dish in the order, then press SERVE.\n\n"
          + "Correct order = money + $" + Game.TIP + " tip.\n"
          + "Wrong order = $" + Game.PENALTY + " penalty. A new customer arrives after every serving.\n\n"
          + "Keyboard shortcuts:\n"
          + "1 - 0: ingredients     C: cook     S / Enter: serve\n"
          + "Z / Backspace: undo     X: clear prep     T: clear tray";

    private final Image background = IconLoader.loadImage("title");
    private final ZombieButton playButton = new ZombieButton("START SHIFT", new Color(62, 133, 79));
    private final ZombieButton leaderboardButton = new ZombieButton("LEADERBOARD", new Color(178, 105, 48));
    private final ZombieButton logoutButton = new ZombieButton("LOG OUT", new Color(91, 70, 58));
    private final JLabel playerLabel = new JLabel(" ");

    public StartScreen() {
        setLayout(new BorderLayout());
        setBackground(new Color(27, 24, 23));

        ZombieButton helpButton = new ZombieButton("HOW TO PLAY", new Color(91, 70, 58));
        helpButton.addActionListener(e -> JOptionPane.showMessageDialog(this, HOW_TO_PLAY,
                "How to play - Graveyard Grill", JOptionPane.INFORMATION_MESSAGE,
                IconLoader.load("zombie", 54)));

        ZombieButton quitButton = new ZombieButton("QUIT", new Color(111, 65, 61));
        quitButton.addActionListener(e -> System.exit(0));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(26, 22, 20, 220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.setColor(new Color(246, 190, 91, 110));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        buttonRow.setOpaque(false);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        for (ZombieButton button : new ZombieButton[]{playButton, leaderboardButton, helpButton, logoutButton, quitButton}) {
            button.setPreferredSize(new Dimension(164, 46));
            buttonRow.add(button);
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        footer.setOpaque(false);
        footer.add(buttonRow);
        add(footer, BorderLayout.SOUTH);

        playerLabel.setForeground(new Color(255, 220, 160));
        playerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        playerLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(246, 190, 91, 130)),
                BorderFactory.createEmptyBorder(7, 13, 7, 13)));
        playerLabel.setOpaque(true);
        playerLabel.setBackground(new Color(26, 22, 20, 210));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        top.setOpaque(false);
        top.add(playerLabel);
        add(top, BorderLayout.NORTH);
    }

    public void setPlayerName(String username) {
        playerLabel.setText("ON SHIFT ACCOUNT: " + username);
    }

    public JButton getLeaderboardButton() {
        return leaderboardButton;
    }

    public JButton getLogoutButton() {
        return logoutButton;
    }

    public JButton getPlayButton() {
        return playButton;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double scale = Math.max((double) getWidth() / background.getWidth(null),
                (double) getHeight() / background.getHeight(null));
        int w = (int) (background.getWidth(null) * scale);
        int h = (int) (background.getHeight(null) * scale);
        g2.drawImage(background, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        g2.dispose();
    }
}
