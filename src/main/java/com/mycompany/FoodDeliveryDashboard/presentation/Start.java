package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.AuthenticationService;
import com.mycompany.FoodDeliveryDashboard.application.session.UserSession;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.AccountInactiveException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmailNotFoundException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.InvalidPasswordException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.ApplicationFactory;

import java.awt.Color;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;

/**
 * Represents the main login window (JFrame) of the Food Delivery Dashboard application.
 * Handles user authentication input, UI state management, login delegation to {@link AuthenticationService},
 * and navigation to the main dashboard upon successful authentication.
 */
public class Start extends javax.swing.JFrame {

    /** Logger for recording application events, UI warnings, and errors. */
    private static final Logger logger =
            Logger.getLogger(Start.class.getName());

    /** Service responsible for handling user authentication logic. */
    private final AuthenticationService authenticationService;

    /** Tracks whether the password text field echo characters are visible. */
    private boolean visible = false;
    
    /** Stores the default password echo character for toggle visibility functionality. */
    private char defaultEchoChar;

    /**
     * Default constructor for the Start login frame.
     * Initializes the authentication service using the {@link ApplicationFactory}.
     */
    public Start() {
        this(ApplicationFactory.createAuthenticationService());
    }

    /**
     * Constructor injection for the Start login frame.
     *
     * @param authenticationService The authentication service instance to be used.
     * @throws IllegalArgumentException if authenticationService is null.
     */
    public Start(AuthenticationService authenticationService) {

        if (authenticationService == null) {
            throw new IllegalArgumentException(
                    "AuthenticationService cannot be null."
            );
        }

        this.authenticationService = authenticationService;

        initComponents();

        defaultEchoChar = jPasswordField1.getEchoChar();

        setLocationRelativeTo(null);
        jPanel1.setBackground(new Color(53, 18, 15));
        
        jButton1.setBackground(new java.awt.Color(230, 162, 60));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
    }

    /**
     * Initializes and lays out GUI components on the frame.
     * Generated automatically by the GUI builder and custom-styled.
     */
    private void initComponents() {

        jDesktopPane1 = new javax.swing.JDesktopPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jCheckBox1 = new javax.swing.JCheckBox();
        jButton1 = new javax.swing.JButton();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel10 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        javax.swing.GroupLayout jDesktopPane1Layout =
                new javax.swing.GroupLayout(jDesktopPane1);

        jDesktopPane1.setLayout(jDesktopPane1Layout);

        jDesktopPane1Layout.setHorizontalGroup(
                jDesktopPane1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGap(0, 100, Short.MAX_VALUE)
        );

        jDesktopPane1Layout.setVerticalGroup(
                jDesktopPane1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(870, 610));
        setResizable(false);

        getContentPane().setLayout(
                new org.netbeans.lib.awtextra.AbsoluteLayout()
        );

        jPanel1.setBackground(new java.awt.Color(53, 18, 15));

        jLabel2.setBackground(new java.awt.Color(192, 51, 51));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jLabel2.setForeground(new java.awt.Color(255, 240, 217));
        jLabel2.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );
        jLabel2.setText("Enter your email");
        jLabel2.setBorder(
                new javax.swing.border.MatteBorder(null)
        );
        jLabel2.setOpaque(true);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 28));
        jLabel3.setForeground(new java.awt.Color(240, 90, 40));
        jLabel3.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );
        jLabel3.setText("Welcome!");

        jLabel4.setBackground(new java.awt.Color(192, 51, 51));
        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jLabel4.setForeground(new java.awt.Color(255, 240, 217));
        jLabel4.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );
        jLabel4.setText("  Password");
        jLabel4.setBorder(
                new javax.swing.border.MatteBorder(null)
        );
        jLabel4.setOpaque(true);

        jTextField1.setBackground(new java.awt.Color(240, 90, 40));
        jTextField1.setForeground(new java.awt.Color(53, 18, 15));
        jTextField1.setBorder(
                javax.swing.BorderFactory.createEtchedBorder(
                        new java.awt.Color(0, 0, 153),
                        new java.awt.Color(0, 0, 0)
                )
        );

        jTextField1.addActionListener(evt ->
                jTextField1ActionPerformed(evt)
        );

        jCheckBox1.setForeground(new java.awt.Color(255, 51, 51));
        jCheckBox1.setText("show password");

        jCheckBox1.addActionListener(evt ->
                jCheckBox1ActionPerformed(evt)
        );

        jButton1.setBackground(new java.awt.Color(230, 162, 60));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
        jButton1.setText("Login");
        jButton1.setBorder(
                javax.swing.BorderFactory.createBevelBorder(
                        javax.swing.border.BevelBorder.RAISED
                )
        );

        jButton1.addActionListener(evt ->
                jButton1ActionPerformed(evt)
        );

        jPasswordField1.setBackground(
                new java.awt.Color(240, 90, 40)
        );
        jPasswordField1.setForeground(
                new java.awt.Color(53, 18, 15)
        );
        jPasswordField1.setBorder(
                javax.swing.BorderFactory.createEtchedBorder(
                        new java.awt.Color(0, 0, 153),
                        new java.awt.Color(0, 0, 0)
                )
        );

        jPasswordField1.addActionListener(evt ->
                jPasswordField1ActionPerformed(evt)
        );

        javax.swing.GroupLayout jPanel1Layout =
                new javax.swing.GroupLayout(jPanel1);

        jPanel1.setLayout(jPanel1Layout);

        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGroup(
                        jPanel1Layout.createSequentialGroup()
                                .addGroup(
                                        jPanel1Layout.createParallelGroup(
                                                javax.swing.GroupLayout.Alignment.LEADING
                                        )
                                        .addGroup(
                                                jPanel1Layout.createSequentialGroup()
                                                        .addGap(28, 28, 28)
                                                        .addGroup(
                                                                jPanel1Layout.createParallelGroup(
                                                                        javax.swing.GroupLayout.Alignment.LEADING
                                                                )
                                                                .addComponent(jCheckBox1)
                                                                .addGroup(
                                                                        jPanel1Layout.createParallelGroup(
                                                                                javax.swing.GroupLayout.Alignment.TRAILING
                                                                        )
                                                                        .addComponent(
                                                                                jTextField1,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                200,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                        )
                                                                        .addComponent(
                                                                                jLabel3,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                200,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                        )
                                                                        .addComponent(
                                                                                jLabel2,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                200,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                        )
                                                                        .addComponent(
                                                                                jLabel4,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                200,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                        )
                                                                        .addComponent(
                                                                                jPasswordField1,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                200,
                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                        )
                                                                )
                                                        )
                                        )
                                        .addGroup(
                                                jPanel1Layout.createSequentialGroup()
                                                        .addGap(74, 74, 74)
                                                        .addComponent(
                                                                jButton1,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                111,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                        )
                                )
                                .addContainerGap(32, Short.MAX_VALUE)
                )
        );

        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                ).addGroup(
                        jPanel1Layout.createSequentialGroup()
                                .addGap(23, 23, 23)
                                .addComponent(
                                        jLabel3,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(36, 36, 36)
                                .addComponent(
                                        jLabel2,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(18, 18, 18)
                                .addComponent(
                                        jTextField1,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(66, 66, 66)
                                .addComponent(
                                        jLabel4,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(18, 18, 18)
                                .addComponent(
                                        jPasswordField1,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.UNRELATED
                                )
                                .addComponent(jCheckBox1)
                                .addGap(63, 63, 63)
                                .addComponent(
                                        jButton1,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        42,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addContainerGap(132, Short.MAX_VALUE)
                )
        );

        getContentPane().add(
                jPanel1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        0, 0, 260, 630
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
                        520, 0, 270, 130
                )
        );

        jLabel1.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/98765.png")
                )
        );

        jLabel1.setToolTipText("");

        getContentPane().add(
                jLabel1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        260, 0, 800, 630
                )
        );

        pack();
    }

    /**
     * Handles action events on the email text field, shifting focus to the password field.
     *
     * @param evt The action event triggered.
     */
    private void jTextField1ActionPerformed(
            java.awt.event.ActionEvent evt
    ) {
        jPasswordField1.requestFocusInWindow();
    }

    /**
     * Shows or hides the password characters based on the checkbox selection state.
     *
     * @param evt The action event triggered by toggling the checkbox.
     */
    private void jCheckBox1ActionPerformed(
            java.awt.event.ActionEvent evt
    ) {

        if (jCheckBox1.isSelected()) {
            jPasswordField1.setEchoChar((char) 0);
        } else {
            jPasswordField1.setEchoChar(defaultEchoChar);
        }
    }

    /**
     * Handles action events on the password field, triggering login execution.
     *
     * @param evt The action event triggered.
     */
    private void jPasswordField1ActionPerformed(
            java.awt.event.ActionEvent evt
    ) {
        jButton1ActionPerformed(evt);
    }

    /**
     * Handles login button action events. Validates input fields, delegates authentication
     * to {@link AuthenticationService}, stores user session, and opens the main dashboard on success.
     * Catches and displays appropriate warning or error dialogs for domain and system exceptions.
     *
     * @param evt The action event triggered by clicking the login button.
     */
    private void jButton1ActionPerformed(
        java.awt.event.ActionEvent evt) {

        String email = jTextField1.getText().trim();
        char[] passwordChars = jPasswordField1.getPassword();

        if (email.isEmpty() || passwordChars.length == 0) {

            Arrays.fill(passwordChars, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both email and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        jButton1.setEnabled(false);

        try {

            AuthenticatedUser user =
                    authenticationService.login(email, password);

            UserSession.setUser(user);

            Home_Page homePage = new Home_Page(
                    this,
                    user,
                    ApplicationFactory.createUserProfileService()
            );

            jTextField1.setText("");
            jPasswordField1.setText("");

            homePage.setVisible(true);
            this.dispose();

        } catch (EmailNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No account was found with this email address.",
                    "Email Not Found",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (InvalidPasswordException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "The password you entered is incorrect.",
                    "Incorrect Password",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (AccountInactiveException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Inactive Account",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Information",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "System Error: " + e.getMessage(),
                    "System Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "An unexpected error occurred. Please try again.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            jButton1.setEnabled(true);
        }
    }

    /**
     * Main entry point for the application. Sets the Nimbus look and feel
     * and launches the login frame on the Event Dispatch Thread (EDT).
     *
     * @param args Command line arguments.
     */
    public static void main(String args[]) {

        try {

            for (javax.swing.UIManager.LookAndFeelInfo info
                    : javax.swing.UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(
                            info.getClassName()
                    );
                    break;
                }
            }

        } catch (
                ReflectiveOperationException
                | javax.swing.UnsupportedLookAndFeelException ex
        ) {

            logger.log(Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() ->
                new Start().setVisible(true)
        );
    }

    /* Swing GUI component declarations */
    private javax.swing.JButton jButton1;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JDesktopPane jDesktopPane1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTextField jTextField1;
}