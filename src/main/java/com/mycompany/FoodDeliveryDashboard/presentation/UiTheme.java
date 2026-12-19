package com.mycompany.FoodDeliveryDashboard.presentation;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.LayoutManager;
import java.net.URL;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

/**
 * Shared colours, fonts and component factories so every screen of the
 * application (Customers, Employees, Restaurants, Meals, Orders) looks the same.
 */
final class UiTheme {

    private static final Logger LOGGER = Logger.getLogger(UiTheme.class.getName());

    static final Color SIDEBAR = new Color(53, 18, 15);
    static final Color NAV = new Color(240, 90, 40);
    static final Color NAV_SELECTED = new Color(200, 62, 37);
    static final Color NAV_TEXT = new Color(255, 240, 217);
    static final Color BUTTON_COLOR = new Color(230, 162, 60);
    static final Color LABEL = new Color(255, 204, 0);
    static final Color TITLE_COLOR = new Color(255, 204, 153);
    static final Color FIELD_COLOR = new Color(53, 18, 15);
    static final Color FIELD_TEXT = new Color(255, 240, 217);

    static final Border LABEL_BORDER = BorderFactory.createLineBorder(Color.BLACK, 2);

    private UiTheme() {
    }

    /** Loads a classpath image, returning an empty icon (and logging) when it is missing. */
    static ImageIcon icon(String resourcePath) {
        URL resource = UiTheme.class.getResource(resourcePath);
        if (resource == null) {
            LOGGER.warning("Image resource not found: " + resourcePath);
            return new ImageIcon();
        }
        return new ImageIcon(resource);
    }

    /** Panel that paints a classpath image stretched over its whole area. */
    static JPanel backgroundPanel(String resourcePath, LayoutManager layout) {
        final java.awt.Image image = icon(resourcePath).getImage();
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (image != null) {
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        panel.setOpaque(true);
        return panel;
    }

    /** Big heading used at the top of every content page. */
    static JLabel title(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setBackground(TITLE_COLOR);
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        label.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        label.setOpaque(true);
        return label;
    }

    /** Yellow caption placed next to an input field. */
    static JLabel formLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.BLACK);
        label.setBackground(LABEL);
        label.setBorder(LABEL_BORDER);
        label.setOpaque(true);
        return label;
    }

    /** Dark input field with light text. */
    static JTextField field() {
        JTextField field = new JTextField();
        field.setBackground(FIELD_COLOR);
        field.setForeground(FIELD_TEXT);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    /** Gold action button. */
    static JButton button(String text) {
        JButton button = new JButton(text);
        styleButton(button, 18);
        return button;
    }

    static void styleButton(JButton button, int fontSize) {
        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
    }

    /** Applies the common table look used by all list pages. */
    static void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setSelectionBackground(new Color(180, 180, 255));
        table.setSelectionForeground(Color.BLACK);
    }

    static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setResizable(false);
        }
    }

    /**
     * Lays out a centred title, a column of "label | control" rows and one row of
     * buttons using the same proportions as the Customers/Employees forms.
     */
    static void buildForm(JPanel panel, JLabel title, JComponent[][] rows, JButton[] buttons) {

        final int labelWidth = 260;
        final int controlWidth = 260;
        final int rowHeight = 40;
        final int rowGap = rows.length > 7 ? 10 : 18;

        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);

        GroupLayout.ParallelGroup horizontal =
                layout.createParallelGroup(GroupLayout.Alignment.LEADING);

        horizontal.addGroup(layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(title, GroupLayout.PREFERRED_SIZE, 235, GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE));

        for (JComponent[] row : rows) {
            horizontal.addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(row[0], GroupLayout.PREFERRED_SIZE, labelWidth, GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED,
                            GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(row[1], GroupLayout.PREFERRED_SIZE, controlWidth, GroupLayout.PREFERRED_SIZE)
                    .addContainerGap());
        }

        GroupLayout.SequentialGroup buttonRow = layout.createSequentialGroup().addContainerGap();
        for (int i = 0; i < buttons.length; i++) {
            if (i > 0) {
                buttonRow.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED,
                        GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE);
            }
            buttonRow.addComponent(buttons[i], GroupLayout.PREFERRED_SIZE, 108, GroupLayout.PREFERRED_SIZE);
        }
        horizontal.addGroup(buttonRow.addContainerGap());

        GroupLayout.SequentialGroup vertical = layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(title, GroupLayout.PREFERRED_SIZE, 44, GroupLayout.PREFERRED_SIZE)
                .addGap(26);

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                vertical.addGap(rowGap);
            }
            vertical.addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                    .addComponent(rows[i][0], GroupLayout.PREFERRED_SIZE, rowHeight, GroupLayout.PREFERRED_SIZE)
                    .addComponent(rows[i][1], GroupLayout.PREFERRED_SIZE, rowHeight, GroupLayout.PREFERRED_SIZE));
        }

        vertical.addGap(16);
        GroupLayout.ParallelGroup buttonColumn = layout.createParallelGroup(GroupLayout.Alignment.LEADING);
        for (JButton button : buttons) {
            buttonColumn.addComponent(button, GroupLayout.PREFERRED_SIZE, 42, GroupLayout.PREFERRED_SIZE);
        }
        vertical.addGroup(buttonColumn).addContainerGap(16, Short.MAX_VALUE);

        layout.setHorizontalGroup(horizontal);
        layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(vertical));
    }
}
