package gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

/**
 * Shared visual theme (colors, fonts, spacing, and Swing styling helpers) for all screens.
 */
public final class AppTheme {

    //----Color Palette----
    //sidebar
    public static final Color SIDEBAR_BG = new Color(24, 34, 52); //deep navy
    public static final Color SIDEBAR_ACTIVE = new Color(39, 56, 84); //active menu item
    public static final Color SIDEBAR_TEXT = new Color(209, 217, 230); //muted light text
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;

    //Main Content Area
    public static final Color BG_MAIN = new Color(244, 246, 250); // soft cool gray
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BORDER_LIGHT = new Color(220, 226, 235);

    //Brand & Status Accents
    public static final Color PRIMARY = new Color(37, 99, 235); // blue
    public static final Color SUCCESS = new Color(22, 163, 74); // green
    public static final Color WARNING = new Color(217, 119, 6); // amber
    public static final Color DANGER = new Color(220, 38, 38); // red

    //text
    public static final Color TEXT_PRIMARY = new Color(30, 41, 59);//dark slate
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);//muted gray

    //----Fonts----
    private static final String FONT_FAMILY = "Segoe UI";

    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);

    //----Spacing----
    public static final int PADDING_CARD = 18;
    public static final int PADDING_SMALL = 8;
    public static final int SIDEBAR_WIDTH = 225;

    //private constructor because this is a gui utility class and should not be instantiated
    private AppTheme() {}

    
    //----Styling Helper methods----
    public static void stylePrimaryButton(JButton btn) {
        styleSolidButton(btn, PRIMARY, Color.WHITE);
    }

    public static void styleSuccessButton(JButton btn) {
        styleSolidButton(btn, SUCCESS, Color.WHITE);
    }

    public static void styleDangerButton(JButton btn) {
        styleSolidButton(btn, DANGER, Color.WHITE);
    }

    public static void styleSecondaryButton(JButton btn) {
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        Border line = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        Border pad = BorderFactory.createEmptyBorder(8, 16, 8, 16);
        btn.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    private static void styleSolidButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(220, 34));
        Border line = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        Border pad = BorderFactory.createEmptyBorder(4, 10, 4, 10);
        field.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    public static void styleCard(JPanel panel) {
        panel.setBackground(BG_CARD);
        Border line = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        Border pad = BorderFactory.createEmptyBorder(PADDING_CARD, PADDING_CARD, PADDING_CARD, PADDING_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    public static void styleTitleLabel(JLabel label) {
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
    }

    public static void styleHeadingLabel(JLabel label) {
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_PRIMARY);
    }

    public static void styleMutedLabel(JLabel label) {
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_LIGHT);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BUTTON);
        header.setBackground(BG_MAIN);
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));
        header.setReorderingAllowed(false);
    }
}
