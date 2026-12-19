package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.UserProfileService;
import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;
import com.mycompany.FoodDeliveryDashboard.application.session.UserSession;
import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcEmployeeRepository;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcMealRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcRestaurantsRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcUserProfileRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcCustomerRepository;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Home_Page extends javax.swing.JFrame {

    private static final Logger logger =
            Logger.getLogger(Home_Page.class.getName());

    private final JFrame mainFrame;
    private final AuthenticatedUser authenticatedUser;
    private final UserProfileService userProfileService;

    private final int userId;
    private final String role;
    private final String accountType;

    public Home_Page(
            JFrame parent,
            AuthenticatedUser authenticatedUser,
            UserProfileService userProfileService) {

        if (authenticatedUser == null) {
            throw new IllegalArgumentException(
                    "Authenticated user cannot be null."
            );
        }

        if (userProfileService == null) {
            throw new IllegalArgumentException(
                    "UserProfileService cannot be null."
            );
        }

        initComponents();

        this.mainFrame = parent;
        this.authenticatedUser = authenticatedUser;
        this.userProfileService = userProfileService;

        this.userId = authenticatedUser.getUserId();
        this.role = authenticatedUser.getRole();
        this.accountType = authenticatedUser.getAccountType();

        setLocationRelativeTo(null);

        configureDashboard();
        loadUserName();
    }

    /**
     * Configures dashboard sections according to user permissions.
     */
    private void configureDashboard() {

        boolean isAdmin = authenticatedUser.isAdmin();

        // Customers section: administrators only.
        jButton1.setVisible(isAdmin);
        jLabel3.setVisible(isAdmin);

        // Employees section: administrators only.
        jButton3.setVisible(isAdmin);
        jLabel6.setVisible(isAdmin);

        // Restaurants section: visible to all permitted account types.
        jButton4.setVisible(true);
        jLabel5.setVisible(true);

        // Orders section: visible to all permitted account types.
        jButton5.setVisible(true);
        jLabel4.setVisible(true);
    }

    /**
     * Loads the user's display name.
     */
    private void loadUserName() {

        try {
            String userName = userProfileService.getDisplayName(
                    userId,
                    accountType
            );

            jLabel7.setText("Welcome, " + userName);

        } catch (RuntimeException e) {

            logger.log(
                    Level.SEVERE,
                    "Could not load user profile.",
                    e
            );

            jLabel7.setText("Welcome to our Company, User");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jButton7 = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();

        jLabel1.setText("jLabel1");

        setDefaultCloseOperation(
                javax.swing.WindowConstants.EXIT_ON_CLOSE
        );

        setTitle("Home Page");

        getContentPane().setLayout(
                new org.netbeans.lib.awtextra.AbsoluteLayout()
        );

        // Customers button
        jButton1.setBackground(new java.awt.Color(219, 20, 20));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
        jButton1.setText("Customers");
        jButton1.addActionListener(
                evt -> jButton1ActionPerformed(evt)
        );
        getContentPane().add(
                jButton1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        330, 520, 100, -1
                )
        );

        // Employees button
        jButton3.setBackground(new java.awt.Color(219, 20, 20));
        jButton3.setForeground(new java.awt.Color(0, 0, 0));
        jButton3.setText("Employees");
        jButton3.addActionListener(
                evt -> jButton3ActionPerformed(evt)
        );
        getContentPane().add(
                jButton3,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        80, 520, -1, -1
                )
        );

        // Restaurants button
        jButton4.setBackground(new java.awt.Color(219, 20, 20));
        jButton4.setForeground(new java.awt.Color(0, 0, 0));
        jButton4.setText("Restaurants");
        jButton4.setIconTextGap(0);
        jButton4.setMaximumSize(new java.awt.Dimension(99, 23));
        jButton4.setMinimumSize(new java.awt.Dimension(99, 23));
        jButton4.setPreferredSize(new java.awt.Dimension(99, 23));
        jButton4.addActionListener(
                evt -> jButton4ActionPerformed(evt)
        );
        getContentPane().add(
                jButton4,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        80, 260, 100, -1
                )
        );

        // Orders button
        jButton5.setBackground(new java.awt.Color(219, 20, 20));
        jButton5.setForeground(new java.awt.Color(0, 0, 0));
        jButton5.setText("Orders");
        jButton5.addActionListener(
                evt -> jButton5ActionPerformed(evt)
        );
        getContentPane().add(
                jButton5,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        330, 260, 100, -1
                )
        );

        // Customers image
        jLabel3.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/c.png")
                )
        );
        getContentPane().add(
                jLabel3,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        310, 340, 160, 172
                )
        );

        // Orders image
        jLabel4.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/o.png")
                )
        );
        getContentPane().add(
                jLabel4,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        310, 90, 158, 164
                )
        );

        // Restaurants image
        jLabel5.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/0.0.0.png")
                )
        );
        getContentPane().add(
                jLabel5,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        30, 80, 190, 171
                )
        );

        // Employees image
        jLabel6.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/3.3.png")
                )
        );
        getContentPane().add(
                jLabel6,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        50, 340, 155, 175
                )
        );

        // Welcome label
        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 16));
        jLabel7.setForeground(new java.awt.Color(153, 0, 51));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Welcome");
        getContentPane().add(
                jLabel7,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        0, 0, 310, 30
                )
        );

        // Logo
        jLabel10.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/2.2.png")
                )
        );
        getContentPane().add(
                jLabel10,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        260, 10, 300, 70
                )
        );

        // Logout button
        jButton7.setBackground(new java.awt.Color(255, 102, 0));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jButton7.setForeground(new java.awt.Color(0, 0, 0));
        jButton7.setText("Log out");
        jButton7.addActionListener(
                evt -> jButton7ActionPerformed(evt)
        );
        getContentPane().add(
                jButton7,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        760, 545, 100, 30
                )
        );

        // Background image
        jLabel9.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/1.1.jpg")
                )
        );
        getContentPane().add(
                jLabel9,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        -140, 0, 1160, 610
                )
        );

        // Keep the background behind all dashboard components.
        getContentPane().setComponentZOrder(
                jLabel9,
                getContentPane().getComponentCount() - 1
        );

        pack();
        setSize(880, 610);
        setResizable(false);
        setLocationRelativeTo(null);
    }
    // </editor-fold>

    /**
     * Opens Orders screen.
     */
    private void jButton5ActionPerformed(
            java.awt.event.ActionEvent evt) {

        try {
            Orders orders = new Orders(this, authenticatedUser);
            orders.setVisible(true);
            this.setVisible(false);
        } catch (RuntimeException e) {
            logger.log(Level.SEVERE, "Could not open Orders screen.", e);
            JOptionPane.showMessageDialog(
                    this,
                    "Could not open Orders screen:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Opens Restaurants screen.
     */
    private void jButton4ActionPerformed(
            java.awt.event.ActionEvent evt) {

        try {
            RestaurantsService restaurantsService =
                    new RestaurantsService(
                            new JdbcRestaurantsRepository()
                    );

            // Customers get their own picture-based restaurants and menu pages.
            if (authenticatedUser.isCustomer()) {
                CustomerPortal portal = new CustomerPortal(
                        this,
                        authenticatedUser,
                        restaurantsService,
                        new MealService(new JdbcMealRepository())
                );
                portal.setVisible(true);
                this.setVisible(false);
                return;
            }

            // Only administrators can manage restaurants.
            // Customers and other non-admin users get the display-only view.
            Restaurants restaurants = new Restaurants(
                    this,
                    restaurantsService,
                    authenticatedUser
            );

            restaurants.setVisible(true);
            this.setVisible(false);

        } catch (RuntimeException e) {

            logger.log(
                    Level.SEVERE,
                    "Could not open Restaurants screen.",
                    e
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Could not open Restaurants screen:\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Opens Customers screen.
     */
    private void jButton1ActionPerformed(
            java.awt.event.ActionEvent evt) {

        if (!authenticatedUser.isAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "You are not authorized to manage customers.",
                    "Access denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            CustomerService customerService =
                    new CustomerService(
                            new JdbcCustomerRepository()
                    );

            Customers customers = new Customers(
                    this,
                    customerService,
                    true
            );

            customers.setVisible(true);
            this.setVisible(false);

        } catch (RuntimeException e) {

            logger.log(
                    Level.SEVERE,
                    "Could not open Customers screen.",
                    e
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Could not open Customers screen:\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Opens Employees screen.
     */
    private void jButton3ActionPerformed(
            java.awt.event.ActionEvent evt) {

        if (!authenticatedUser.isAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "You are not authorized to manage employees.",
                    "Access denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            EmployeeService employeeService =
                    new EmployeeService(
                            new JdbcEmployeeRepository()
                    );

            Employees employees = new Employees(
                    this,
                    employeeService,
                    true
            );

            employees.setVisible(true);
            this.setVisible(false);

        } catch (RuntimeException e) {

            logger.log(
                    Level.SEVERE,
                    "Could not open Employees screen.",
                    e
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Could not open Employees screen:\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Logs out and returns to login screen.
     */
    private void jButton7ActionPerformed(
            java.awt.event.ActionEvent evt) {

        UserSession.clear();

        if (mainFrame != null) {
            mainFrame.setVisible(true);
        } else {
            new Start().setVisible(true);
        }

        this.dispose();
    }

    /**
     * Main method for direct testing of Home_Page.
     */
    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> {

            try {
                int userId = 1;
                String role = "ADMIN";
                String accountType = "EMPLOYEE";

                AuthenticatedUser authenticatedUser =
                        new AuthenticatedUser(
                                userId,
                                role,
                                accountType
                        );

                UserProfileService userProfileService =
                        new UserProfileService(
                                new JdbcUserProfileRepository()
                        );

                Home_Page homePage = new Home_Page(
                        null,
                        authenticatedUser,
                        userProfileService
                );

                homePage.setLocationRelativeTo(null);
                homePage.setVisible(true);

            } catch (Exception e) {

                e.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        "Could not open Home Page:\n"
                                + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    // Variables declaration
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton7;

    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel10;
    // End of variables declaration
}
