package gui;

import logic.Leaderboard;
import model.ScoreEntry;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

/** A pop-up table of the top players. The logged-in player's row is shown in gold. */
public class LeaderboardDialog {
    private static final Color PANEL = new Color(48, 39, 35);
    private static final Color TEXT = new Color(248, 232, 202);
    private static final Color GOLD = new Color(246, 190, 91);

    private LeaderboardDialog() {
    }

    public static void show(Component parent, Leaderboard leaderboard, String currentUser) {
        List<ScoreEntry> top = leaderboard.getTop();

        String[] columns = {"#", "Player", "Money", "Happy", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < top.size(); i++) {
            ScoreEntry e = top.get(i);
            model.addRow(new Object[]{i + 1, e.getUsername(), "$" + e.getMoney(), e.getHappyZombies(), e.getDate()});
        }

        JTable table = new JTable(model);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(27, 24, 23));
        table.getTableHeader().setForeground(TEXT);
        table.getColumnModel().getColumn(0).setMaxWidth(40);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                boolean me = top.get(row).getUsername().equalsIgnoreCase(currentUser);
                setBackground(PANEL);
                setForeground(me ? GOLD : TEXT);
                setFont(getFont().deriveFont(me ? Font.BOLD : Font.PLAIN));
                setHorizontalAlignment(col == 1 || col == 4 ? SwingConstants.LEFT : SwingConstants.CENTER);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(PANEL);
        scroll.setPreferredSize(new Dimension(460, 300));

        Object content = top.isEmpty()
                ? new JLabel("No scores yet. Finish a night to be the first!")
                : scroll;
        JOptionPane.showMessageDialog(parent, content, "Leaderboard - Top " + Leaderboard.SHOWN,
                JOptionPane.PLAIN_MESSAGE);
    }
}
