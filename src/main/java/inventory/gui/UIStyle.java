package inventory.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIStyle {
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    public static final Color PANEL_BG = new Color(244, 246, 249);
    public static final Color TEXT_DARK = new Color(31, 41, 55);

    public static Border createFieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)
        );
    }

    public static void styleTable(JTable table) {
        table.setFont(FIELD_FONT);
        table.setRowHeight(28);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(new Color(30, 58, 138));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(LABEL_FONT);
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 32));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FIELD_FONT);
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(15, 23, 42));
        field.setBorder(createFieldBorder());
    }

    public static void styleButton(JButton btn, Color bg) {
        btn.setFont(BUTTON_FONT);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}