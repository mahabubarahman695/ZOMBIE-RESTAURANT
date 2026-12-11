package gui;

import model.Ingredient;
import model.MenuItem;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class IconListPanel extends JPanel {
    private final Color textColor;
    private final int iconSize;

    public IconListPanel(Color background, Color textColor, int iconSize) {
        this.textColor = textColor;
        this.iconSize = iconSize;
        setBackground(background);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    public void showDishes(List<MenuItem> dishes, String emptyText) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (MenuItem dish : dishes) {
            counts.merge(dish.getName(), 1, Integer::sum);
        }
        showCounts(counts, emptyText);
    }

    public void showIngredients(List<Ingredient> ingredients, String emptyText) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : ingredients) {
            counts.merge(ingredient.getDisplayName(), 1, Integer::sum);
        }
        showCounts(counts, emptyText);
    }

    private void showCounts(Map<String, Integer> counts, String emptyText) {
        removeAll();
        if (counts.isEmpty()) {
            add(makeRow(emptyText, null));
        } else {
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                String name = entry.getKey();
                add(makeRow(entry.getValue() + "x " + name, IconLoader.load(name, iconSize)));
            }
        }
        revalidate();
        repaint();
    }

    private JLabel makeRow(String text, Icon icon) {
        JLabel row = new JLabel(text, icon, SwingConstants.LEFT);
        row.setForeground(textColor);
        row.setFont(new Font("SansSerif", Font.PLAIN, 18));
        row.setIconTextGap(12);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        return row;
    }
}
