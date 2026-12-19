package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcMealRepository;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.net.URL;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JOptionPane;

import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

public class Restaurants extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Restaurants.class.getName());

    private final JFrame mainFrame;
    private final RestaurantsService restaurantsService;
    private final boolean canManageRestaurants;
    private final AuthenticatedUser authenticatedUser;

    private CardLayout card;
    private Restaurants_Search FSE;
    private Restaurants_Add FA;
    private Restaurants_Display FD;
    private Restaurants_Update FUP;

    private final Color normalColor = new Color(240, 90, 40);
    private final Color selectedColor = new Color(200, 62, 37);
    private final Color sidebarColor = new Color(53, 18, 15);
    private final Color buttonForeground = new Color(255, 240, 217);

    public Restaurants(
            JFrame parent,
            RestaurantsService restaurantsService,
            boolean canManageRestaurants) {
        this(parent, restaurantsService, canManageRestaurants, null);
    }

    /** Preferred constructor: passes the authenticated customer to the ordering workflow. */
    public Restaurants(
            JFrame parent,
            RestaurantsService restaurantsService,
            AuthenticatedUser authenticatedUser) {
        this(parent, restaurantsService,
                authenticatedUser != null && authenticatedUser.isAdmin(), authenticatedUser);
    }

    private Restaurants(
            JFrame parent,
            RestaurantsService restaurantsService,
            boolean canManageRestaurants,
            AuthenticatedUser authenticatedUser) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException(
                    "RestaurantsService cannot be null."
            );
        }

        this.mainFrame = parent;
        this.restaurantsService = restaurantsService;
        this.canManageRestaurants = canManageRestaurants;
        this.authenticatedUser = authenticatedUser;

        initComponents();
        configureColors();
        initializePages();

        restaurantsService.startAutomaticModeUpdates();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                restaurantsService.stopAutomaticModeUpdates();
            }
        });

        setLocationRelativeTo(parent);
    }

    private void initializePages() {

        card = new CardLayout();
        TopPanel4.setLayout(card);

        FD = new Restaurants_Display(
                this,
                restaurantsService,
                canManageRestaurants
        );
        TopPanel4.add(FD, "display");

        // Connect the selected restaurant to its Meals screen.
        FD.setNavigationHandler(
                new Restaurants_Display.RestaurantNavigationHandler() {
                    @Override
                    public void openMenu(JFrame parent, int restaurantId) {
                        // Admin can manage meals; customers can only view them.
                        openMealsWindow(
                                parent,
                                restaurantId,
                                canManageRestaurants,
                                authenticatedUser,
                                restaurantsService
                        );
                    }

                    @Override
                    public void viewRestaurantForCustomers(
                            JFrame parent,
                            int restaurantId) {
                        // This button always opens the customer read-only view,
                        // including when an administrator is previewing the menu.
                        openMealsWindow(parent, restaurantId, false,
                                authenticatedUser, restaurantsService);
                    }
                }
        );

        if (canManageRestaurants) {
            FSE = new Restaurants_Search(restaurantsService);
            FA = new Restaurants_Add(restaurantsService);
            FUP = new Restaurants_Update(restaurantsService);

            TopPanel4.add(FSE, "search");
            TopPanel4.add(FA, "add");
            TopPanel4.add(FUP, "update");
        } else {
            hideButton(jButton2);
            hideButton(jButton3);
            hideButton(jButton4);
        }

        showPage("display");
    }

    /**
     * Opens the Meals window for the selected restaurant.
     * The current Restaurants window is passed as the parent so Meals can
     * return to it when the user presses Back or closes the Meals window.
     */
    private void openMealsWindow(
            JFrame parentFrame,
            int restaurantId,
            boolean allowManagement,
            AuthenticatedUser user,
            RestaurantsService service) {

        if (restaurantId <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "The selected restaurant ID is invalid.",
                    "Meals",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            MealService mealService = new MealService(
                    new JdbcMealRepository()
            );

            Meals mealsWindow = new Meals(
                    parentFrame,
                    mealService,
                    restaurantId,
                    allowManagement,
                    user,
                    service
            );

            if (parentFrame != null) {
                parentFrame.setVisible(false);
            }

            mealsWindow.setVisible(true);

        } catch (RuntimeException ex) {
            logger.log(
                    java.util.logging.Level.SEVERE,
                    "Could not open Meals screen for restaurant " + restaurantId,
                    ex
            );

            if (parentFrame != null) {
                parentFrame.setVisible(true);
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Could not open Meals screen:\n" + ex.getMessage(),
                    "Meals Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /** Lets an administrator preview the customer restaurants and menu pages. */
    private void openCustomerView() {
        try {
            CustomerPortal portal = new CustomerPortal(
                    this, authenticatedUser, restaurantsService,
                    new MealService(new JdbcMealRepository()));
            setVisible(false);
            portal.setVisible(true);

        } catch (RuntimeException ex) {
            setVisible(true);
            JOptionPane.showMessageDialog(
                    this,
                    "Could not open the customer view:\n" + ex.getMessage(),
                    "Customer View",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void configureColors() {

        jPanel1.setBackground(sidebarColor);

        JButton[] navigationButtons = {
            jButton1, jButton2, jButton3, jButton4
        };

        for (JButton button : navigationButtons) {
            button.setBackground(normalColor);
            button.setForeground(buttonForeground);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 24));
            button.setFocusPainted(false);
        }

        jButton5.setBackground(new Color(230, 162, 60));
        jButton5.setForeground(Color.BLACK);
    }

    /**
     * Loads an optional image without allowing a missing resource to crash
     * the Restaurants window. The images may be placed directly under
     * src/main/resources or inside src/main/resources/images.
     */
    private javax.swing.ImageIcon loadIconSafely(String... resourcePaths) {
        for (String resourcePath : resourcePaths) {
            URL resource = getClass().getResource(resourcePath);
            if (resource != null) {
                return new javax.swing.ImageIcon(resource);
            }
        }

        logger.warning(
                "Restaurant image resource was not found. Tried: "
                + java.util.Arrays.toString(resourcePaths)
        );
        return new javax.swing.ImageIcon();
    }

    private void hideButton(JButton button) {
        // Same hiding approach used by the Customer module;
        // it preserves the original sidebar spacing.
        button.setEnabled(false);
        button.setText("");
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
    }

    private void showPage(String pageName) {

        if (!canManageRestaurants && !"display".equals(pageName)) {
            return;
        }

        card.show(TopPanel4, pageName);

        jButton1.setBackground(normalColor);
        jButton2.setBackground(normalColor);
        jButton3.setBackground(normalColor);
        jButton4.setBackground(normalColor);

        switch (pageName) {
            case "display":
                jButton1.setBackground(selectedColor);
                FD.refreshRestaurantData();
                break;
            case "search":
                jButton2.setBackground(selectedColor);
                break;
            case "update":
                jButton3.setBackground(selectedColor);
                break;
            case "add":
                jButton4.setBackground(selectedColor);
                break;
            default:
                break;
        }

        TopPanel4.revalidate();
        TopPanel4.repaint();
    }

    public void setNavigationHandler(
            Restaurants_Display.RestaurantNavigationHandler handler) {
        FD.setNavigationHandler(handler);
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("display");
    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("search");
    }

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("update");
    }

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("add");
    }

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        if (mainFrame != null) {
            mainFrame.setVisible(true);
        }
        dispose();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        TopPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(885, 615));
        setTitle("Restaurants");
        getContentPane().setLayout(new AbsoluteLayout());

        jPanel1.setBackground(new Color(53, 18, 15));

        jButton1.setBackground(new Color(240, 90, 40));
        jButton1.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jButton1.setForeground(new Color(255, 240, 217));
        jButton1.setText("Display");
        jButton1.setActionCommand("");
        jButton1.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton1.addActionListener(evt -> jButton1ActionPerformed(evt));

        jButton2.setBackground(new Color(240, 90, 40));
        jButton2.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jButton2.setForeground(new Color(255, 240, 217));
        jButton2.setText("Search");
        jButton2.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton2.addActionListener(evt -> jButton2ActionPerformed(evt));

        jButton3.setBackground(new Color(240, 90, 40));
        jButton3.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jButton3.setForeground(new Color(255, 240, 217));
        jButton3.setText("Update");
        jButton3.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton3.addActionListener(evt -> jButton3ActionPerformed(evt));

        jButton4.setBackground(new Color(240, 90, 40));
        jButton4.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jButton4.setForeground(new Color(255, 240, 217));
        jButton4.setText("Add");
        jButton4.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton4.addActionListener(evt -> jButton4ActionPerformed(evt));

        jLabel2.setIcon(loadIconSafely(
                "/images1211.jpg",
                "/images/images1211.jpg"
        ));
        jLabel2.setBorder(new javax.swing.border.MatteBorder(null));

        jButton5.setBackground(new Color(230, 162, 60));
        jButton5.setForeground(Color.BLACK);
        jButton5.setText("Back");
        jButton5.addActionListener(evt -> jButton5ActionPerformed(evt));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jButton3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jButton5)
                .addGap(69, 69, 69))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        if (canManageRestaurants) {
            customerViewButton = new javax.swing.JButton("Customer View");
            customerViewButton.setBackground(new Color(230, 162, 60));
            customerViewButton.setForeground(Color.BLACK);
            customerViewButton.setFocusPainted(false);
            customerViewButton.setToolTipText("Open the restaurants and menu pages as customers see them");
            customerViewButton.addActionListener(evt -> openCustomerView());
            getContentPane().add(customerViewButton, new AbsoluteConstraints(738, 8, 128, 32));
        }

        getContentPane().add(jPanel1, new AbsoluteConstraints(0, 0, -1, 620));

        TopPanel4.setOpaque(false);
        javax.swing.GroupLayout TopPanel4Layout = new javax.swing.GroupLayout(TopPanel4);
        TopPanel4.setLayout(TopPanel4Layout);
        TopPanel4Layout.setHorizontalGroup(
            TopPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGap(0, 650, Short.MAX_VALUE)
        );
        TopPanel4Layout.setVerticalGroup(
            TopPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGap(0, 620, Short.MAX_VALUE)
        );

        getContentPane().add(TopPanel4, new AbsoluteConstraints(220, 0, 650, 620));

        jLabel3.setIcon(loadIconSafely(
                "/0002222000.png",
                "/images/0002222000.png"
        ));
        getContentPane().add(jLabel3, new AbsoluteConstraints(210, 0, 670, 620));

        setPreferredSize(new Dimension(885, 615));
        pack();
    }

    private javax.swing.JButton customerViewButton;
    private javax.swing.JPanel TopPanel4;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
}
