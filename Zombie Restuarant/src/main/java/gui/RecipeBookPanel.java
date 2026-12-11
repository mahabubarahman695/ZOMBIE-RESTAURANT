package gui;

import model.Ingredient;
import model.MenuItem;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Map;

/**
 * Shows the recipe book as pictures: the dish with its price, then one small
 * icon for every ingredient it needs (a burger needs bun, bun, brain).
 */
public class RecipeBookPanel extends JPanel {
    private final Color background;
    private final Color textColor;

    public RecipeBookPanel(List<MenuItem> menu, Color background, Color textColor) {
        this.background = background;
        this.textColor = textColor;
        setBackground(background);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        for (MenuItem dish : menu) {
            add(makeRow(dish));
        }
    }

    private JPanel makeRow(MenuItem dish) {
        JLabel name = new JLabel(dish.getName() + " ($" + dish.getPrice() + ")",
                IconLoader.load(dish.getName(), 22), SwingConstants.LEFT);
        name.setForeground(textColor);
        name.setFont(new Font("SansSerif", Font.BOLD, 11));
        name.setIconTextGap(6);
        name.setPreferredSize(new Dimension(154, 27));

        JPanel ingredients = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 1));
        ingredients.setBackground(background);
        for (Map.Entry<Ingredient, Integer> entry : dish.getRecipe().entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {          // one icon per unit
                ingredients.add(new JLabel(IconLoader.load(entry.getKey().getDisplayName(), 18)));
            }
        }

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(background);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 27));
        row.add(name, BorderLayout.WEST);
        row.add(ingredients, BorderLayout.CENTER);
        return row;
    }
}
