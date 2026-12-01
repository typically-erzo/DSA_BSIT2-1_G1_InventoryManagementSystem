package inventory.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;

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

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(FIELD_FONT);
        box.setBackground(Color.WHITE);
        box.setForeground(new Color(15, 23, 42));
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

    // ---------- Shared component builders (used by all panels) ----------

    public static JLabel addLabel(JPanel panel, String text, int x, int y, int width, int height) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, width, height);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_DARK);
        panel.add(label);
        return label;
    }

    public static JTextField addTextField(JPanel panel, int x, int y, int width, int height) {
        JTextField field = new JTextField();
        field.setBounds(x, y, width, height);
        styleTextField(field);
        panel.add(field);
        return field;
    }

    // A label followed by a text field on the same row
    public static JTextField addLabeledField(JPanel panel, String text, int lblX, int y, int fieldX, int fieldW) {
        addLabel(panel, text, lblX, y, 100, 28);
        return addTextField(panel, fieldX, y, fieldW, 28);
    }

    public static JButton createButton(JPanel panel, String text, int x, int y, int w, int h,
                                       Color bg, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, w, h);
        styleButton(btn, bg);
        btn.addActionListener(listener);
        panel.add(btn);
        return btn;
    }
}