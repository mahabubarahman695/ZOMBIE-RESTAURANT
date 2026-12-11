package gui;

import logic.LoginException;
import logic.UserManager;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

/** Restaurant-themed sign-in and registration screen. */
public class LoginScreen extends JPanel {
    private static final Color TEXT = new Color(248, 232, 202);
    private static final Color GOLD = new Color(246, 190, 91);
    private static final Color BAD = new Color(235, 111, 91);

    private final UserManager users;
    private final Consumer<String> onLoggedIn;
    private final JTextField nameField = new JTextField(14);
    private final JPasswordField passwordField = new JPasswordField(14);
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

    public LoginScreen(UserManager users, Consumer<String> onLoggedIn) {
        this.users = users;
        this.onLoggedIn = onLoggedIn;
        setBackground(new Color(27, 24, 23));
        setLayout(new GridBagLayout());

        JPanel form = new JPanel(new GridLayout(0, 1, 9, 9));
        form.setBackground(new Color(48, 39, 35));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(119, 83, 59), 2),
                BorderFactory.createEmptyBorder(24, 34, 24, 34)));

        JLabel title = new JLabel("GRAVEYARD GRILL", IconLoader.load("zombie", 62), SwingConstants.CENTER);
        title.setForeground(GOLD);
        title.setFont(new Font("Serif", Font.BOLD, 25));
        title.setIconTextGap(12);
        form.add(title);

        JLabel tagline = new JLabel("GOOD FOOD. QUESTIONABLE CUSTOMERS.", SwingConstants.CENTER);
        tagline.setForeground(new Color(193, 170, 145));
        tagline.setFont(new Font("SansSerif", Font.BOLD, 10));
        form.add(tagline);

        form.add(label("Username"));
        styleField(nameField);
        form.add(nameField);
        form.add(label("Password"));
        styleField(passwordField);
        form.add(passwordField);

        messageLabel.setForeground(BAD);
        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        form.add(messageLabel);

        ZombieButton loginButton = new ZombieButton("START SHIFT / LOG IN", new Color(62, 133, 79));
        ZombieButton registerButton = new ZombieButton("CREATE ACCOUNT", new Color(178, 105, 48));
        ZombieButton quitButton = new ZombieButton("QUIT", new Color(111, 65, 61));
        for (ZombieButton button : new ZombieButton[]{loginButton, registerButton, quitButton}) {
            button.setPreferredSize(new Dimension(100, 40));
            form.add(button);
        }
        loginButton.addActionListener(e -> logIn());
        registerButton.addActionListener(e -> register());
        quitButton.addActionListener(e -> System.exit(0));
        nameField.addActionListener(e -> logIn());
        passwordField.addActionListener(e -> logIn());

        add(form, new GridBagConstraints());
    }

    public void reset() {
        nameField.setText("");
        passwordField.setText("");
        messageLabel.setText(" ");
        nameField.requestFocusInWindow();
    }

    private void logIn() {
        try {
            finish(users.login(nameField.getText(), new String(passwordField.getPassword())));
        } catch (LoginException ex) {
            showError(ex.getMessage());
        }
    }

    private void register() {
        try {
            finish(users.register(nameField.getText(), new String(passwordField.getPassword())));
        } catch (LoginException ex) {
            showError(ex.getMessage());
        }
    }

    private void finish(String username) {
        reset();
        onLoggedIn.accept(username);
    }

    private void showError(String message) {
        messageLabel.setText(message);
        passwordField.setText("");
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        return label;
    }

    private void styleField(javax.swing.JTextField field) {
        field.setBackground(new Color(34, 29, 27));
        field.setForeground(TEXT);
        field.setCaretColor(GOLD);
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(119, 83, 59)),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }
}
