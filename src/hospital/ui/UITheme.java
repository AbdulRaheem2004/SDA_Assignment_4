package hospital.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.Border;

/**
 * Shared hospital color palette, typography, and component styling helpers.
 */
public final class UITheme {
    public static final Color BG_LIGHT = new Color(244, 248, 251);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color PRIMARY = new Color(12, 108, 134);
    public static final Color PRIMARY_DARK = new Color(8, 76, 97);
    public static final Color ACCENT_TEAL = new Color(0, 137, 123);
    public static final Color ACCENT_RED = new Color(185, 56, 56);
    public static final Color BORDER_GRAY = new Color(210, 222, 230);
    public static final Color TEXT_DARK = new Color(33, 37, 41);
    public static final Color TEXT_MUTED = new Color(90, 104, 114);
    public static final Color TABLE_HEADER_BG = new Color(228, 240, 246);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    private UITheme() {}

    public static Border createCardBorder(String title) {
        Border outer = BorderFactory.createLineBorder(BORDER_GRAY, 1);
        Border inner = BorderFactory.createEmptyBorder(10, 12, 10, 12);
        if (title == null || title.length() == 0) {
            return BorderFactory.createCompoundBorder(outer, inner);
        }
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(outer, title, 0, 0, FONT_HEADING, PRIMARY_DARK),
                inner);
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setBackground(new Color(232, 240, 244));
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(ACCENT_RED);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(26);
        table.setGridColor(BORDER_GRAY);
        table.setSelectionBackground(new Color(204, 232, 242));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(TABLE_HEADER_BG);
        table.getTableHeader().setForeground(PRIMARY_DARK);
    }

    public static JPanel createHeaderBanner(String title, String subtitle) {
        JPanel banner = new JPanel(new java.awt.GridLayout(2, 1, 2, 2));
        banner.setBackground(PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(FONT_BODY);
        subLabel.setForeground(new Color(220, 242, 248));

        banner.add(titleLabel);
        banner.add(subLabel);
        return banner;
    }
}
