package gui;

import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Rounded game button with a clear hover and pressed state. */
public class ZombieButton extends JButton {
    private final Color baseColor;

    public ZombieButton(String text, Icon icon, Color baseColor) {
        super(text, icon);
        this.baseColor = baseColor;
        setForeground(new Color(255, 245, 224));
        setFont(new Font("SansSerif", Font.BOLD, 14));
        setFocusPainted(false);
        setFocusable(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(8);
    }

    public ZombieButton(String text, Color baseColor) {
        this(text, null, baseColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = baseColor;
        if (!isEnabled()) {
            fill = new Color(80, 72, 68);
        } else if (getModel().isPressed()) {
            fill = baseColor.darker().darker();
        } else if (getModel().isRollover()) {
            fill = baseColor.brighter();
        }

        g2.setColor(new Color(0, 0, 0, 55));
        g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 3, 16, 16);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 4, 16, 16);
        g2.setColor(new Color(255, 224, 181, 150));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 4, 16, 16);
        g2.dispose();
        super.paintComponent(g);
    }
}
