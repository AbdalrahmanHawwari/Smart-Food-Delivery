package com.mycompany.FoodDeliveryDashboard.presentation;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/**
 * Common window skeleton for the Customers/Employees/Restaurants style:
 * dark navigation sidebar with a picture and a Back button on the left and a
 * transparent card area over a background picture on the right.
 *
 * Sub-classes register pages and actions, then call {@link #finishLayout()}.
 */
abstract class ModuleFrame extends JFrame {

    private static final int WINDOW_WIDTH = 880;
    private static final int WINDOW_HEIGHT = 620;
    private static final int SIDEBAR_WIDTH = 210;
    private static final int IMAGE_SIZE = 166;

    private final JFrame parentFrame;
    private final String sideImage;
    private final String backgroundImage;
    private final int navFontSize;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<JButton> navigationButtons = new ArrayList<JButton>();
    private final Map<String, JButton> pageButtons = new LinkedHashMap<String, JButton>();

    protected ModuleFrame(JFrame parent, String title, String sideImage,
                          String backgroundImage, int navFontSize) {
        this.parentFrame = parent;
        this.sideImage = sideImage;
        this.backgroundImage = backgroundImage;
        this.navFontSize = navFontSize;

        setTitle(title);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        content.setOpaque(false);
    }

    /** Registers a page and the sidebar button that shows it. */
    protected final JButton addPage(String buttonText, String pageKey, JComponent page) {
        content.add(page, pageKey);
        JButton button = navigationButton(buttonText);
        button.addActionListener(event -> showPage(pageKey));
        pageButtons.put(pageKey, button);
        navigationButtons.add(button);
        return button;
    }

    /** Registers a sidebar button that runs an action instead of showing a page. */
    protected final JButton addAction(String buttonText, Runnable action) {
        JButton button = navigationButton(buttonText);
        button.addActionListener(event -> action.run());
        navigationButtons.add(button);
        return button;
    }

    /** Shows a page and highlights its sidebar button. */
    protected final void showPage(String pageKey) {
        cards.show(content, pageKey);
        for (Map.Entry<String, JButton> entry : pageButtons.entrySet()) {
            entry.getValue().setBackground(
                    entry.getKey().equals(pageKey) ? UiTheme.NAV_SELECTED : UiTheme.NAV);
        }
        onPageShown(pageKey);
        content.revalidate();
        content.repaint();
    }

    /** Hook called after a page becomes visible (e.g. to refresh its data). */
    protected void onPageShown(String pageKey) {
    }

    /** Returns to the parent window and closes this one. */
    protected final void goBack() {
        if (parentFrame != null) {
            parentFrame.setVisible(true);
        }
        dispose();
    }

    protected final JFrame getParentFrame() {
        return parentFrame;
    }

    /** Builds the final layout once every page and action has been registered. */
    protected final void finishLayout() {

        getContentPane().setLayout(new AbsoluteLayout());

        JPanel sidebar = new JPanel(null);
        sidebar.setBackground(UiTheme.SIDEBAR);

        int count = navigationButtons.size();
        int gap = 14;
        int top = 18;
        int reserved = IMAGE_SIZE + 10 + 39 + 18 + 10;
        int available = WINDOW_HEIGHT - top - reserved;
        int height = Math.min(80, (available - (count - 1) * gap) / Math.max(1, count));
        int y = top;

        for (JButton button : navigationButtons) {
            button.setBounds(5, y, 200, height);
            sidebar.add(button);
            y += height + gap;
        }

        JLabel picture = new JLabel(UiTheme.icon(sideImage));
        picture.setBounds((SIDEBAR_WIDTH - IMAGE_SIZE) / 2, y - gap + 12, IMAGE_SIZE, IMAGE_SIZE);
        picture.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, new Color(255, 204, 153)));
        sidebar.add(picture);

        JButton back = new JButton("Back");
        back.setBackground(UiTheme.BUTTON_COLOR);
        back.setForeground(Color.BLACK);
        back.setFocusPainted(false);
        back.setBounds(65, WINDOW_HEIGHT - 18 - 39, 80, 39);
        back.addActionListener(event -> goBack());
        sidebar.add(back);

        getContentPane().add(sidebar, new AbsoluteConstraints(0, 0, SIDEBAR_WIDTH, WINDOW_HEIGHT));
        getContentPane().add(content, new AbsoluteConstraints(220, 0, 650, WINDOW_HEIGHT));

        JLabel background = new JLabel(UiTheme.icon(backgroundImage));
        getContentPane().add(background, new AbsoluteConstraints(210, 0, 670, WINDOW_HEIGHT));

        getContentPane().setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        pack();
        setLocationRelativeTo(parentFrame);
    }

    private JButton navigationButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(UiTheme.NAV);
        button.setForeground(UiTheme.NAV_TEXT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, navFontSize));
        button.setFocusPainted(false);
        return button;
    }
}
