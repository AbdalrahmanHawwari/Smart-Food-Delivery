package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/**
 * Represents the main container frame for the Restaurants module in the Food Delivery Dashboard.
 * Manages the sidebar navigation, CardLayout container for switching between display, search, update,
 * and add panels, automatic mode updates, and role-based access control.
 * 
 * @author Abdalrahman Hawwari
 */
public class Restaurants extends javax.swing.JFrame {

    /** Logger instance for tracking module lifecycle events. */
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Restaurants.class.getName());

    /** Reference to the parent frame container. */
    private final JFrame mainFrame;
    
    /** Service responsible for business logic regarding restaurants. */
    private final RestaurantsService restaurantsService;
    
    /** Flag indicating whether the current user has management privileges. */
    private final boolean canManageRestaurants;

    /** Layout manager for switching between different restaurant panels. */
    private CardLayout card;
    
    /** Search panel instance. */
    private Restaurants_Search FSE;
    
    /** Add panel instance. */
    private Restaurants_Add FA;
    
    /** Display panel instance. */
    private Restaurants_Display FD;
    
    /** Update panel instance. */
    private Restaurants_Update FUP;

    /** Standard button background color. */
    private final Color normalColor = new Color(240, 90, 40);
    
    /** Selected/active button background color. */
    private final Color selectedColor = new Color(200, 62, 37);
    
    /** Sidebar background color. */
    private final Color sidebarColor = new Color(53, 18, 15);
    
    /** Navigation button foreground color. */
    private final Color buttonForeground = new Color(255, 240, 217);

    /**
     * Constructs a new Restaurants frame.
     * Validates dependencies, initializes UI components, configures colors and pages,
     * starts automatic operational mode updates, and adds window listeners for cleanup.
     *
     * @param parent               The parent JFrame.
     * @param restaurantsService   The restaurants service instance.
     * @param canManageRestaurants Boolean flag for administrative permissions.
     * @throws IllegalArgumentException if restaurantsService is null.
     */
    public Restaurants(
            JFrame parent,
            RestaurantsService restaurantsService,
            boolean canManageRestaurants) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException(
                    "RestaurantsService cannot be null."
            );
        }

        this.mainFrame = parent;
        this.restaurantsService = restaurantsService;
        this.canManageRestaurants = canManageRestaurants;

        initComponents();
        configureColors();
        initializePages();

        // Start automatic background thread updates for restaurant opening/closing modes
        restaurantsService.startAutomaticModeUpdates();

        // Stop background updates when this window is closed
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                restaurantsService.stopAutomaticModeUpdates();
            }
        });

        setLocationRelativeTo(parent);
    }

    /**
     * Initializes the CardLayout container, instantiates child panels (Display, Search, Add, Update)
     * based on user permissions, and sets the default view to "display".
     */
    private void initializePages() {

        card = new CardLayout();
        TopPanel4.setLayout(card);

        FD = new Restaurants_Display(
                this,
                restaurantsService,
                canManageRestaurants
        );
        TopPanel4.add(FD, "display");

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
     * Configures background and foreground colors, fonts, and borders for the sidebar panel and navigation buttons.
     */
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
     * Hides a sidebar navigation button while preserving layout spacing.
     *
     * @param button The JButton to hide.
     */
    private void hideButton(JButton button) {
        // Same hiding approach used by the Customer module;
        // it preserves the original sidebar spacing.
        button.setEnabled(false);
        button.setText("");
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
    }

    /**
     * Switches the active panel in the CardLayout and updates sidebar button highlight colors.
     *
     * @param pageName The name of the target page ("display", "search", "update", "add").
     */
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

    /**
     * Sets the navigation handler for the restaurant display panel.
     *
     * @param handler The RestaurantNavigationHandler implementation.
     */
    public void setNavigationHandler(
            Restaurants_Display.RestaurantNavigationHandler handler) {
        FD.setNavigationHandler(handler);
    }

    /** Handles click event for the Display sidebar button. */
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("display");
    }

    /** Handles click event for the Search sidebar button. */
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("search");
    }

    /** Handles click event for the Update sidebar button. */
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("update");
    }

    /** Handles click event for the Add sidebar button. */
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {
        showPage("add");
    }

    /** Handles click event for the Back button, returning to the parent frame. */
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

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images1211.jpg")));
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

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/0002222000.png")));
        getContentPane().add(jLabel3, new AbsoluteConstraints(210, 0, 670, 620));

        setPreferredSize(new Dimension(885, 615));
        pack();
    }

    // Variables declaration - DO NOT MODIFY //
    private javax.swing.JPanel TopPanel4;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration //
}