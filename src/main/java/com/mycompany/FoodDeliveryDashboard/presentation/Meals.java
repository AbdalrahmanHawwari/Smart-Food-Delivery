package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Main Meals window. A null restaurantId means all restaurants (admin only). */
public class Meals extends JFrame {

    private static final Color SIDEBAR_COLOR = new Color(53, 18, 15);
    private static final Color NAV_COLOR = new Color(240, 90, 40);
    private static final Color SELECTED_COLOR = new Color(200, 62, 37);
    private static final Color NAV_TEXT = new Color(255, 240, 217);
    private static final Color GOLD = new Color(230, 162, 60);

    private final JFrame parent;
    private final MealService mealService;
    private final Integer restaurantId;
    private final boolean canManageMeals;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final JButton displayButton = new JButton("Display");
    private final JButton updateButton = new JButton("Update");
    private final JButton addButton = new JButton("Add");
    private final JButton backButton = new JButton("Back");

    private Meals_Display displayPage;
    private Meals_Add addPage;
    private Meals_Update updatePage;

    public Meals(JFrame parent, MealService mealService,
                 Integer restaurantId, boolean canManageMeals) {
        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }
        if (!canManageMeals && (restaurantId == null || restaurantId <= 0)) {
            throw new IllegalArgumentException(
                    "A restaurant ID is required when displaying meals to a customer.");
        }

        this.parent = parent;
        this.mealService = mealService;
        this.restaurantId = restaurantId;
        this.canManageMeals = canManageMeals;

        initializeWindow();
        initializePages();
        showPage("display");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                if (Meals.this.parent != null) {
                    Meals.this.parent.setVisible(true);
                }
            }
        });
    }

    private void initializeWindow() {
        setTitle("Meals Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(880, 610);
        setResizable(false);
        setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(255, 240, 217));

        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(220, 610));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidebar.setLayout(new java.awt.GridLayout(6, 1, 0, 16));

        JLabel heading = new JLabel("MEALS", JLabel.CENTER);
        heading.setForeground(new Color(255, 204, 153));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        sidebar.add(heading);

        styleNavigationButton(displayButton, true);
        sidebar.add(displayButton);

        if (canManageMeals) {
            styleNavigationButton(updateButton, false);
            styleNavigationButton(addButton, false);
            sidebar.add(updateButton);
            sidebar.add(addButton);
        } else {
            updateButton.setVisible(false);
            addButton.setVisible(false);
            sidebar.add(new JLabel());
            sidebar.add(new JLabel());
        }

        styleBackButton();
        sidebar.add(new JLabel());
        sidebar.add(backButton);

        pages.setOpaque(true);
        pages.setBackground(new Color(255, 240, 217));
        root.add(sidebar, BorderLayout.WEST);
        root.add(pages, BorderLayout.CENTER);
        setContentPane(root);

        displayButton.addActionListener(event -> showPage("display"));
        updateButton.addActionListener(event -> showPage("update"));
        addButton.addActionListener(event -> showPage("add"));
        backButton.addActionListener(event -> returnToParent());
    }

    private void initializePages() {
        displayPage = new Meals_Display(mealService, restaurantId, canManageMeals);
        pages.add(displayPage, "display");

        if (canManageMeals) {
            addPage = new Meals_Add(mealService, restaurantId);
            updatePage = new Meals_Update(mealService, restaurantId);
            pages.add(addPage, "add");
            pages.add(updatePage, "update");
        }
    }

    private void showPage(String pageName) {
        if (!canManageMeals && !"display".equals(pageName)) {
            JOptionPane.showMessageDialog(this,
                    "You are not authorized to manage meals.",
                    "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        cardLayout.show(pages, pageName);
        displayButton.setBackground("display".equals(pageName) ? SELECTED_COLOR : NAV_COLOR);
        if (canManageMeals) {
            updateButton.setBackground("update".equals(pageName) ? SELECTED_COLOR : NAV_COLOR);
            addButton.setBackground("add".equals(pageName) ? SELECTED_COLOR : NAV_COLOR);
        }

        if ("display".equals(pageName) && displayPage != null) {
            displayPage.refreshMealData();
        }
    }

    private void returnToParent() {
        if (parent != null) {
            parent.setVisible(true);
        }
        dispose();
    }

    private void styleNavigationButton(JButton button, boolean selected) {
        button.setBackground(selected ? SELECTED_COLOR : NAV_COLOR);
        button.setForeground(NAV_TEXT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
    }

    private void styleBackButton() {
        backButton.setBackground(GOLD);
        backButton.setForeground(Color.BLACK);
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        backButton.setFocusPainted(false);
    }
}
