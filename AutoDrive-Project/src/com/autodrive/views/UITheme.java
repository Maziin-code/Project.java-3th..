package com.autodrive.views;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

final class UITheme {
    static final Color NAVY = new Color(18, 27, 46);
    static final Color NAVY_LIGHT = new Color(29, 42, 67);
    static final Color BLUE = new Color(51, 105, 255);
    static final Color BLUE_SOFT = new Color(235, 241, 255);
    static final Color TEXT = new Color(34, 43, 62);
    static final Color MUTED = new Color(128, 139, 158);
    static final Color BACKGROUND = new Color(246, 248, 252);
    static final Color BORDER = new Color(228, 233, 241);
    static final Color WHITE = Color.WHITE;
    static final Font REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font MEDIUM = new Font("Segoe UI", Font.BOLD, 14);
    static final Font TITLE = new Font("Segoe UI", Font.BOLD, 25);

    private UITheme() { }

    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(MEDIUM);
        button.setForeground(primary ? WHITE : TEXT);
        button.setBackground(primary ? BLUE : WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER),
                new EmptyBorder(10, 16, 10, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(REGULAR);
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(9, 11, 9, 11)));
        return field;
    }

    static void styleTable(JTable table) {
        table.setFont(REGULAR);
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setSelectionBackground(BLUE_SOFT);
        table.setSelectionForeground(TEXT);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(MEDIUM);
        header.setForeground(MUTED);
        header.setBackground(WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
    }

    static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(18, 18, 18, 18)));
        return panel;
    }

    static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(REGULAR);
        label.setForeground(TEXT);
        return label;
    }

    static JPanel pageHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(8, 4));
        header.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(TITLE);
        heading.setForeground(TEXT);
        JLabel description = new JLabel(subtitle);
        description.setFont(REGULAR);
        description.setForeground(MUTED);
        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.add(heading);
        copy.add(Box.createVerticalStrut(5));
        copy.add(description);
        header.add(copy, BorderLayout.WEST);
        header.setBorder(new EmptyBorder(0, 0, 18, 0));
        return header;
    }
}
