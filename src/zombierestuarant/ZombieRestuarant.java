
package zombierestuarant;



import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class ZombieRestuarant extends JFrame {

    static long clock = 0;

    public ZombieRestuarant() {
        setTitle("ZOMBIE RESTAURANT — OOP Horror Diner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ZombieRestuarant().setVisible(true));
    }

    static Color rgba(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    static void glow(Graphics2D g2, double cx, double cy, double r, Color c, int alpha) {
        if (r <= 0) return;
        Paint old = g2.getPaint();
        g2.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r,
                new float[]{0f, 1f}, new Color[]{rgba(c, alpha), rgba(c, 0)}));
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g2.setPaint(old);
    }

    static void shadowText(Graphics2D g2, String s, int x, int y, Color c) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.drawString(s, x + 1, y + 2);
        g2.setColor(c);
        g2.drawString(s, x, y);
    }

    static void centerText(Graphics2D g2, String s, int cx, int y, Font f, Color c) {
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();
        shadowText(g2, s, cx - fm.stringWidth(s) / 2, y, c);
    }

    static void drawIcon(Graphics2D g2, String name, double cx, double cy, double s) {
        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();
        g2.translate(cx, cy);
        g2.scale(s, s);
        switch (name) {
            case "Rot Rib": {
                glow(g2, 0, 0, 40, new Color(255, 40, 50), 70);
                g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(232, 226, 205));
                g2.drawLine(-26, 8, 26, -8);
                g2.fillOval(-32, 2, 12, 12);
                g2.fillOval(20, -14, 12, 12);
                g2.rotate(-0.3);
                g2.setColor(new Color(160, 32, 42));
                g2.fillOval(-20, -13, 40, 26);
                g2.setColor(new Color(105, 14, 24));
                g2.fillOval(-13, -3, 28, 12);
                g2.setColor(new Color(225, 95, 95, 180));
                g2.fillOval(-12, -10, 12, 5);
                g2.rotate(0.3);
                break;
            }
            case "Ectoplasm": {
                glow(g2, 0, 0, 44, new Color(60, 240, 255), 110);
                g2.setColor(new Color(110, 240, 250, 215));
                g2.fillOval(-17, -22, 34, 34);
                g2.fillRect(-17, -6, 34, 14);
                g2.fillOval(-17, 2, 12, 14);
                g2.fillOval(-6, 4, 12, 14);
                g2.fillOval(5, 2, 12, 14);
                g2.setColor(new Color(10, 30, 40));
                g2.fillOval(-10, -10, 7, 10);
                g2.fillOval(3, -10, 7, 10);
                g2.fillOval(-3, 3, 6, 7);
                break;
            }
            case "Shroom": {
                glow(g2, 0, 0, 40, new Color(170, 60, 220), 80);
                g2.setColor(new Color(225, 215, 190));
                g2.fillRoundRect(-7, 0, 14, 22, 6, 6);
                g2.setColor(new Color(140, 35, 175));
                g2.fill(new Arc2D.Double(-26, -28, 52, 48, 0, 180, Arc2D.CHORD));
                g2.setColor(new Color(90, 15, 115));
                g2.fillRect(-26, -6, 52, 4);
                g2.setColor(new Color(235, 225, 240));
                g2.fillOval(-16, -16, 10, 8);
                g2.fillOval(2, -22, 12, 9);
                g2.fillOval(10, -10, 8, 6);
                break;
            }
            case "Vamp Fang": {
                glow(g2, 0, 0, 40, new Color(255, 30, 80), 80);
                g2.setColor(new Color(130, 15, 30));
                g2.fillRoundRect(-17, -24, 34, 10, 6, 6);
                g2.setColor(new Color(245, 245, 238));
                g2.fillPolygon(new int[]{-14, -2, -8}, new int[]{-16, -16, 20}, 3);
                g2.fillPolygon(new int[]{2, 14, 8}, new int[]{-16, -16, 20}, 3);
                g2.setColor(new Color(205, 15, 30));
                g2.fillOval(-11, 22, 6, 9);
                g2.fillOval(5, 22, 6, 9);
                break;
            }
            default: {
                glow(g2, 0, 0, 30, Color.WHITE, 60);
                g2.setColor(Color.LIGHT_GRAY);
                g2.fillOval(-12, -12, 24, 24);
            }
        }
        g2.setStroke(oldStroke);
        g2.setTransform(old);
    }
}

interface Interactable {
    void interact(Chef player);
    String getPromptText();
}

abstract class GameEntity {
    protected double x, y;
    protected int width, height;
    protected boolean highlighted = false;

    public GameEntity(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public void setHighlighted(boolean h) { this.highlighted = h; }

    public double distanceTo(GameEntity other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    public abstract void update();
    public abstract void draw(Graphics2D g2);
}

class Chef extends GameEntity {
    private double speed = 5.0;
    private boolean moving = false;
    private List<String> heldIngredients = new ArrayList<>();
    private Dish heldDish = null;

    public Chef(double x, double y) {
        super(x, y, 40, 40);
    }

    public void move(double dx, double dy) {
        moving = (dx != 0 || dy != 0);
        if (moving) {
            double len = Math.hypot(dx, dy);
            x += (dx / len) * speed;
            y += (dy / len) * speed;
            x = Math.max(60, Math.min(1040, x));
            y = Math.max(400, Math.min(650, y));
        }
    }

    public List<String> getHeldIngredients() { return heldIngredients; }
    public Dish getHeldDish() { return heldDish; }
    public void setHeldDish(Dish dish) { this.heldDish = dish; }

    public void clearHands() {
        heldIngredients.clear();
        heldDish = null;
    }

    @Override
    public void update() {}

    @Override
    public void draw(Graphics2D g2) {
        int cx = (int) x, cy = (int) y;
        double bob = moving ? Math.sin(ZombieRestuarant.clock * 0.4) * 2.5 : Math.sin(ZombieRestuarant.clock * 0.08);
        int by = cy + (int) bob;

        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillOval(cx - 24, cy + 18, 48, 12);
        g2.setColor(new Color(30, 30, 40));
        g2.fillRoundRect(cx - 12, by + 14, 9, 14, 4, 4);
        g2.fillRoundRect(cx + 3, by + 14, 9, 14, 4, 4);

        g2.setColor(new Color(90, 55, 35));
        g2.fillRoundRect(cx + 19, by + 2, 6, 16, 3, 3);
        g2.setColor(new Color(195, 200, 208));
        g2.fillPolygon(new int[]{cx + 14, cx + 30, cx + 30, cx + 14},
                new int[]{by - 18, by - 22, by + 2, by + 2}, 4);
        g2.setColor(new Color(170, 15, 28));
        g2.fillOval(cx + 16, by - 8, 9, 8);

        g2.setColor(new Color(240, 240, 240));
        g2.fillRoundRect(cx - 18, by - 10, 36, 30, 10, 10);
        g2.setColor(new Color(150, 15, 30));
        g2.fillRect(cx - 12, by - 2, 24, 20);
        g2.setColor(new Color(85, 0, 10));
        g2.fillOval(cx - 8, by + 2, 7, 6);
        g2.fillOval(cx + 2, by + 9, 6, 5);

        g2.setColor(new Color(245, 205, 175));
        g2.fillOval(cx - 14, by - 30, 28, 26);
        g2.setColor(new Color(20, 12, 12));
        g2.fillOval(cx - 8, by - 20, 4, 5);
        g2.fillOval(cx + 4, by - 20, 4, 5);
        g2.setColor(new Color(160, 20, 30));
        g2.drawArc(cx - 6, by - 14, 12, 7, 200, 140);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(cx - 13, by - 46, 26, 18, 8, 8);
        g2.fillOval(cx - 17, by - 54, 16, 16);
        g2.fillOval(cx - 6, by - 58, 18, 18);
        g2.fillOval(cx + 3, by - 52, 14, 14);

        double hy = by - 84 + Math.sin(ZombieRestuarant.clock * 0.1) * 3;
        if (heldDish != null) {
            ZombieRestuarant.glow(g2, cx, hy, 48, new Color(118, 255, 3), 80);
            g2.setColor(new Color(215, 215, 225));
            g2.fillOval(cx - 26, (int) hy + 2, 52, 14);
            g2.setColor(new Color(120, 120, 135));
            g2.drawOval(cx - 26, (int) hy + 2, 52, 14);
            g2.setColor(new Color(118, 255, 3, 150));
            g2.fillOval(cx - 17, (int) hy - 3, 34, 11);
            ZombieRestuarant.centerText(g2, heldDish.getName(), cx, (int) hy - 10, new Font("Georgia", Font.BOLD, 12), new Color(150, 255, 60));
        } else if (!heldIngredients.isEmpty()) {
            int n = heldIngredients.size();
            for (int i = 0; i < n; i++) {
                ZombieRestuarant.drawIcon(g2, heldIngredients.get(i), cx + (i - (n - 1) / 2.0) * 36, hy, 0.65);
            }
        }
    }
}