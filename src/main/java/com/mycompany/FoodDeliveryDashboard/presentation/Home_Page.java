
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.UserProfileService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcUserProfileRepository;

import javax.swing.JFrame;

/**
 * Main dashboard of the Smart Food Delivery Management System.
 *
 * Displays the available navigation options according to the
 * authenticated user's role.
 */
public class Home_Page extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Home_Page.class.getName());

    private final JFrame mainFrame;
    private final int userId;
    private final String role;

    private final UserProfileService userProfileService =
            new UserProfileService(new JdbcUserProfileRepository());

    /**
     * Creates the home page for the authenticated user.
     *
     * @param parent the login frame
     * @param userId the authenticated user's ID
     * @param role the authenticated user's role
     */
    public Home_Page(JFrame parent, int userId, String role) {

        initComponents();

        this.mainFrame = parent;
        this.userId = userId;
        this.role = role;

        setLocationRelativeTo(null);

        configureDashboard();
        loadUserName();
    }

    /**
     * Configures dashboard components according to the user's role.
     */
    private void configureDashboard() {

        if ("CUSTOMER".equalsIgnoreCase(role)) {

            jButton1.setVisible(false);
            jLabel6.setVisible(false);

            jButton3.setVisible(false);
            jLabel3.setVisible(false);

            jButton4.setVisible(false);
            jLabel5.setVisible(false);

            jButton5.setLocation(400, 380);
            jButton4.setLocation(110, 380);

            jLabel4.setLocation(380, 210);
            jLabel5.setLocation(60, 210);
        }
    }

    /**
     * Loads the authenticated user's full name through the service layer.
     */
    private void loadUserName() {

        try {

            String userName =
                    userProfileService.getDisplayName(userId, role);

            jLabel7.setText("Welcome to our Company, " + userName);

        } catch (RuntimeException e) {

            logger.log(
                    java.util.logging.Level.SEVERE,
                    "Could not load user profile.",
                    e
            );

            jLabel7.setText("Welcome to our Company, User");
        }
    }

    /**
     * Initializes the Swing components.
     * Generated GUI layout is preserved.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jDesktopPane1 = new javax.swing.JDesktopPane();
        jPanel1 = new javax.swing.JPanel();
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

        javax.swing.GroupLayout jDesktopPane1Layout =
                new javax.swing.GroupLayout(jDesktopPane1);

        jDesktopPane1.setLayout(jDesktopPane1Layout);

        jDesktopPane1Layout.setHorizontalGroup(
                jDesktopPane1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 100, Short.MAX_VALUE)
        );

        jDesktopPane1Layout.setVerticalGroup(
                jDesktopPane1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 100, Short.MAX_VALUE)
        );

        jLabel1.setText("jLabel1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Home Page");

        getContentPane().setLayout(
                new org.netbeans.lib.awtextra.AbsoluteLayout()
        );

        jButton1.setBackground(new java.awt.Color(219, 20, 20));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
        jButton1.setText("Customers");

        jButton1.addActionListener(evt -> jButton1ActionPerformed(evt));

        getContentPane().add(
                jButton1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        330, 520, 100, -1
                )
        );

        jButton3.setBackground(new java.awt.Color(219, 20, 20));
        jButton3.setForeground(new java.awt.Color(0, 0, 0));
        jButton3.setText("Employees");

        jButton3.addActionListener(evt -> jButton3ActionPerformed(evt));

        getContentPane().add(
                jButton3,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        80, 520, -1, -1
                )
        );

        jButton4.setBackground(new java.awt.Color(219, 20, 20));
        jButton4.setForeground(new java.awt.Color(0, 0, 0));
        jButton4.setText("Restaurants");
        jButton4.setIconTextGap(0);
        jButton4.setMaximumSize(new java.awt.Dimension(99, 23));
        jButton4.setMinimumSize(new java.awt.Dimension(99, 23));
        jButton4.setPreferredSize(new java.awt.Dimension(99, 23));

        jButton4.addActionListener(evt -> jButton4ActionPerformed(evt));

        getContentPane().add(
                jButton4,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        80, 260, 100, -1
                )
        );

        jButton5.setBackground(new java.awt.Color(219, 20, 20));
        jButton5.setForeground(new java.awt.Color(0, 0, 0));
        jButton5.setText("Orders");

        jButton5.addActionListener(evt -> jButton5ActionPerformed(evt));

        getContentPane().add(
                jButton5,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        330, 260, 100, -1
                )
        );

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

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 16));
        jLabel7.setForeground(new java.awt.Color(153, 0, 51));
        jLabel7.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );
        jLabel7.setText("Welcome");

        getContentPane().add(
                jLabel7,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        0, 0, 310, 30
                )
        );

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

        jButton7.setBackground(new java.awt.Color(255, 102, 0));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jButton7.setForeground(new java.awt.Color(0, 0, 0));
        jButton7.setText("Log out");

        jButton7.addActionListener(evt -> jButton7ActionPerformed(evt));

        getContentPane().add(
                jButton7,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        10, 570, -1, -1
                )
        );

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

        pack();
    }
    // </editor-fold>

    /**
     * Opens the Orders screen.
     */
    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {

      /*  Orders orders = new Orders(this, userId, role);

        orders.setVisible(true);
        this.setVisible(false);*/
    }

    /**
     * Opens the Restaurants screen.
     */
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {

       /* Restaurants restaurants = new Restaurants(this, userId, role);

        restaurants.setVisible(true);
        this.setVisible(false);*/
    }

    /**
     * Opens the Customers screen.
     */
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {

       /* Customers customers = new Customers(this, userId, role);

        customers.setVisible(true);
        this.setVisible(false);*/
    }

    /**
     * Opens the Employees screen.
     */
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
/*
        Employees employees = new Employees(this, userId, role);

        employees.setVisible(true);
        this.setVisible(false);*/
    }

    /**
     * Logs out and returns to the login screen.
     */
    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {

        if (mainFrame != null) {
            mainFrame.setVisible(true);
        }

        this.dispose();
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> {
            new Start().setVisible(true);
        });
    }

    // Variables declaration - do not modify
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton7;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration
}
