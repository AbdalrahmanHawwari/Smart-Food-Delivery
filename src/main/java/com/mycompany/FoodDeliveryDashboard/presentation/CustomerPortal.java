package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Customer-facing window with two pages: Restaurants (brands and their branches)
 * and Menu (city, restaurant, branch, meals and cart).
 *
 * Administrators can open it too, in preview mode, to see what customers see.
 */
public class CustomerPortal extends JFrame {

    private static final String PAGE_RESTAURANTS = "restaurants";
    private static final String PAGE_MENU = "menu";

    private final JFrame parentFrame;
    private final AuthenticatedUser user;
    private final RestaurantsService restaurantsService;
    private final MealService mealService;
    private final boolean previewMode;

    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JButton restaurantsTab = tabButton("Restaurants");
    private final JButton menuTab = tabButton("Menu");

    private final CustomerRestaurantsPage restaurantsPage;
    private final CustomerMenuPage menuPage;

    public CustomerPortal(JFrame parent, AuthenticatedUser user,
                          RestaurantsService restaurantsService, MealService mealService) {

        if (restaurantsService == null || mealService == null) {
            throw new IllegalArgumentException("Restaurants and meal services are required.");
        }

        this.parentFrame = parent;
        this.user = user;
        this.restaurantsService = restaurantsService;
        this.mealService = mealService;
        this.previewMode = !isCustomer(user);

        setTitle("Food Delivery - Order Online");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        restaurantsPage = new CustomerRestaurantsPage(this);
        menuPage = new CustomerMenuPage(this);

        body.add(restaurantsPage, PAGE_RESTAURANTS);
        body.add(menuPage, PAGE_MENU);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CustomerUi.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        getContentPane().setPreferredSize(new Dimension(1000, 680));
        pack();
        setLocationRelativeTo(parent);

        restaurantsTab.addActionListener(event -> showRestaurants());
        menuTab.addActionListener(event -> showMenu());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                if (parentFrame != null) {
                    parentFrame.setVisible(true);
                }
            }
        });

        showRestaurants();
    }

    private JPanel buildHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CustomerUi.HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        header.setPreferredSize(new Dimension(1000, 66));

        JLabel brand = new JLabel("Food Delivery");
        brand.setForeground(new Color(255, 204, 153));
        brand.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.add(brand, BorderLayout.WEST);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        tabs.setOpaque(false);
        tabs.add(restaurantsTab);
        tabs.add(menuTab);
        header.add(tabs, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        right.setOpaque(false);

        if (previewMode) {
            JLabel preview = new JLabel("Customer preview");
            preview.setForeground(CustomerUi.GOLD);
            preview.setFont(new Font("Segoe UI", Font.BOLD, 14));
            right.add(preview);
        }

        JButton back = CustomerUi.goldButton("Back");
        back.addActionListener(event -> goBack());
        right.add(back);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private static JButton tabButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        button.setForeground(new Color(255, 240, 217));
        button.setBackground(CustomerUi.ACCENT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 26, 8, 26));
        return button;
    }

    private void selectTab(JButton selected) {
        restaurantsTab.setBackground(CustomerUi.ACCENT);
        menuTab.setBackground(CustomerUi.ACCENT);
        selected.setBackground(CustomerUi.ACCENT_DARK);
    }

    /** Shows the restaurants page (brands, then their branches). */
    public void showRestaurants() {
        restaurantsPage.refresh();
        cards.show(body, PAGE_RESTAURANTS);
        selectTab(restaurantsTab);
    }

    /** Shows the menu page at its current step (cities when nothing was chosen yet). */
    public void showMenu() {
        menuPage.refresh();
        cards.show(body, PAGE_MENU);
        selectTab(menuTab);
    }

    /** Opens the menu of a specific branch (used by the "View Menu" button). */
    public void openMenuForBranch(RestaurantsDTO branch) {
        menuPage.openBranch(branch);
        cards.show(body, PAGE_MENU);
        selectTab(menuTab);
    }

    /** Active restaurants, loaded fresh from the service layer. */
    List<RestaurantsDTO> activeRestaurants() {
        List<RestaurantsDTO> result = new ArrayList<RestaurantsDTO>();
        try {
            for (RestaurantsDTO restaurant : restaurantsService.getAllRestaurants()) {
                if ("active".equalsIgnoreCase(restaurant.getRestaurantStatus())) {
                    result.add(restaurant);
                }
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load restaurants.\n" + ex.getMessage(),
                    "Restaurants Loading Error", JOptionPane.ERROR_MESSAGE);
        }
        return result;
    }

    static boolean isOpen(RestaurantsDTO restaurant) {
        return "active".equalsIgnoreCase(restaurant.getRestaurantStatus())
                && "open".equalsIgnoreCase(restaurant.getRestaurantMode());
    }

    AuthenticatedUser getUser() {
        return user;
    }

    MealService getMealService() {
        return mealService;
    }

    boolean isPreviewMode() {
        return previewMode;
    }

    private static boolean isCustomer(AuthenticatedUser user) {
        return user != null && (user.isCustomer()
                || "CUSTOMER".equalsIgnoreCase(user.getAccountType())
                || "CUSTOMER".equalsIgnoreCase(user.getRole()));
    }

    private void goBack() {
        if (parentFrame != null) {
            parentFrame.setVisible(true);
        }
        dispose();
    }
}
