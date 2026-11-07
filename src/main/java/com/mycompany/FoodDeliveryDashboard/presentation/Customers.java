
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;
import com.mycompany.FoodDeliveryDashboard.presentation.Customer_Display;
import com.mycompany.FoodDeliveryDashboard.presentation.Customer_Search;
import com.mycompany.FoodDeliveryDashboard.presentation.Customer_Add;
import com.mycompany.FoodDeliveryDashboard.presentation.Customer_Update;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

public class Customers extends JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Customers.class.getName());

    // Application dependencies
    private final JFrame mainFrame;
    private final CustomerService customerService;
    private final boolean canManageCustomers;

    // Navigation
    private CardLayout card;
    private JPanel TopPanel1;

    // Customer pages
    private Customer_Search CustomerSearch;
    private Customer_Add CustomerAdd;
    private Customer_Display CustomerDisplay;
    private Customer_Update CustomerUpdate;

    // Original colors
    private final Color normalColor =
            new Color(240, 90, 40);

    private final Color selectedColor =
            new Color(200, 62, 37);

    private final Color sidebarColor =
            new Color(53, 18, 15);

    private final Color buttonForeground =
            new Color(255, 240, 217);

    // Original components
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JButton jButton10;

    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;

    private javax.swing.JPanel jPanel3;

    public Customers(
            JFrame parent,
            CustomerService customerService,
            boolean canManageCustomers) {

        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.mainFrame = parent;
        this.customerService = customerService;
        this.canManageCustomers = canManageCustomers;

        initComponents();

        initializePages();

        setLocationRelativeTo(parent);
    }

    // INITIALIZE CUSTOMER PAGES
    

    private void initializePages() {

        card = new CardLayout();

        TopPanel1.setLayout(card);

        CustomerDisplay =
                new Customer_Display(customerService);

        CustomerSearch =
                new Customer_Search(customerService);

        TopPanel1.add(CustomerDisplay, "display");
        TopPanel1.add(CustomerSearch, "search");

        if (canManageCustomers) {

            CustomerAdd =
                    new Customer_Add(customerService);

            CustomerUpdate =
                    new Customer_Update(customerService);

            TopPanel1.add(CustomerAdd, "add");
            TopPanel1.add(CustomerUpdate, "update");

        } else {

            hideButton(jButton8);
            hideButton(jButton9);

            hideSearchManagementButtons();
        }

        // Display is the default page.
        showPage("display");
    }

    // HIDE ADMIN CONTROLS

    private void hideButton(JButton button) {

        button.setEnabled(false);
        button.setText("");
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
    }

    private void hideSearchManagementButtons() {

        hideButton(CustomerSearch.getb1());
        hideButton(CustomerSearch.getb2());
        hideButton(CustomerSearch.getb3());
    }

    // PAGE NAVIGATION

    private void showPage(String pageName) {

        if (!canManageCustomers
                && ("add".equals(pageName)
                || "update".equals(pageName))) {

            return;
        }

        card.show(TopPanel1, pageName);

        resetButtonColors();

        switch (pageName) {

            case "display":

                jButton6.setBackground(selectedColor);

                // Reload customers whenever Display is opened.
                CustomerDisplay.refreshCustomerData();

                break;

            case "search":

                jButton7.setBackground(selectedColor);

                break;

            case "update":

                jButton8.setBackground(selectedColor);

                break;

            case "add":

                jButton9.setBackground(selectedColor);

                break;

            default:

                break;
        }

        TopPanel1.revalidate();
        TopPanel1.repaint();
    }

    private void resetButtonColors() {

        jButton6.setBackground(normalColor);
        jButton7.setBackground(normalColor);
        jButton8.setBackground(normalColor);
        jButton9.setBackground(normalColor);
    }

    // ORIGINAL NETBEANS UI DESIGN

    private void initComponents() {

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        setTitle("Customers");

        getContentPane().setLayout(
                new AbsoluteLayout()
        );

        // LEFT SIDEBAR

        jPanel3 = new javax.swing.JPanel();

        jPanel3.setBackground(
                new Color(53, 18, 15)
        );

jButton6 = createNavigationButton("Display");
jButton7 = createNavigationButton("Search");
jButton8 = createNavigationButton("Update");
jButton9 = createNavigationButton("Add");

// Connect navigation buttons to their actions.
jButton6.addActionListener(evt -> jButton6ActionPerformed(evt));
jButton7.addActionListener(evt -> jButton7ActionPerformed(evt));
jButton8.addActionListener(evt -> jButton8ActionPerformed(evt));
jButton9.addActionListener(evt -> jButton9ActionPerformed(evt));

        jButton10 = new javax.swing.JButton();

        jButton10.setBackground(
                new Color(230, 162, 60)
        );

        jButton10.setForeground(Color.BLACK);
        jButton10.setText("Back");

        jButton10.addActionListener(evt ->
                jButton10ActionPerformed(evt)
        );

        jLabel3 = new javax.swing.JLabel();

        jLabel3.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/6565.3.jpg")
                )
        );

        jLabel3.setBorder(
                new javax.swing.border.MatteBorder(null)
        );

        javax.swing.GroupLayout jPanel3Layout =
                new javax.swing.GroupLayout(jPanel3);

        jPanel3.setLayout(jPanel3Layout);

        jPanel3Layout.setHorizontalGroup(
                jPanel3Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(
                        jPanel3Layout.createSequentialGroup()
                                .addGroup(
                                        jPanel3Layout.createParallelGroup(
                                                javax.swing.GroupLayout.Alignment.LEADING
                                        )
                                        .addGroup(
                                                jPanel3Layout.createSequentialGroup()
                                                        .addContainerGap()
                                                        .addGroup(
                                                                jPanel3Layout.createParallelGroup(
                                                                        javax.swing.GroupLayout.Alignment.LEADING
                                                                )
                                                                .addGroup(
                                                                        javax.swing.GroupLayout.Alignment.TRAILING,
                                                                        jPanel3Layout.createSequentialGroup()
                                                                                .addGap(0, 0, Short.MAX_VALUE)
                                                                                .addGroup(
                                                                                        jPanel3Layout.createParallelGroup(
                                                                                                javax.swing.GroupLayout.Alignment.LEADING
                                                                                        )
                                                                                        .addComponent(
                                                                                                jButton7,
                                                                                                javax.swing.GroupLayout.Alignment.TRAILING,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                                200,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                                        )
                                                                                        .addComponent(
                                                                                                jButton8,
                                                                                                javax.swing.GroupLayout.Alignment.TRAILING,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                                200,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                                        )
                                                                                )
                                                                )
                                                                .addGroup(
                                                                        jPanel3Layout.createSequentialGroup()
                                                                                .addGroup(
                                                                                        jPanel3Layout.createParallelGroup(
                                                                                                javax.swing.GroupLayout.Alignment.LEADING
                                                                                        )
                                                                                        .addComponent(
                                                                                                jButton6,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                                200,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                                        )
                                                                                        .addComponent(
                                                                                                jButton9,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                                                200,
                                                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                                                        )
                                                                                )
                                                                                .addGap(0, 0, Short.MAX_VALUE)
                                                                )
                                                        )
                                        )
                                        .addGroup(
                                                jPanel3Layout.createSequentialGroup()
                                                        .addGap(21, 21, 21)
                                                        .addComponent(
                                                                jLabel3,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                166,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                                        )
                                                        .addGap(0, 0, Short.MAX_VALUE)
                                        )
                                )
                                .addContainerGap()
                )
                .addGroup(
                        jPanel3Layout.createSequentialGroup()
                                .addGap(65, 65, 65)
                                .addComponent(jButton10)
                                .addContainerGap(
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )
                )
        );

        jPanel3Layout.setVerticalGroup(
                jPanel3Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(
                        jPanel3Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(
                                        jButton6,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        80,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(18, 18, 18)
                                .addComponent(
                                        jButton7,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        80,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(18, 18, 18)
                                .addComponent(
                                        jButton8,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        80,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(18, 18, 18)
                                .addComponent(
                                        jButton9,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        80,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                                )
                                .addComponent(
                                        jLabel3,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        172,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                                )
                                .addComponent(
                                        jButton10,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        39,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addContainerGap(
                                        18,
                                        Short.MAX_VALUE
                                )
                )
        );

        // CONTENT PANEL

        TopPanel1 = new javax.swing.JPanel();

        TopPanel1.setOpaque(false);

        TopPanel1.setPreferredSize(
                new Dimension(650, 620)
        );

        // BACKGROUND IMAGE
        
        jLabel4 = new javax.swing.JLabel();

        jLabel4.setIcon(
                new javax.swing.ImageIcon(
                        getClass().getResource("/1.0223.png")
                )
        );

        // ADD COMPONENTS USING ORIGINAL POSITIONS

        getContentPane().add(
                jPanel3,
                new AbsoluteConstraints(
                        0, 0, -1, -1
                )
        );

        getContentPane().add(
                TopPanel1,
                new AbsoluteConstraints(
                        220, 0, 650, 620
                )
        );

        getContentPane().add(
                jLabel4,
                new AbsoluteConstraints(
                        210, 0, 730, 621
                )
        );

        // Ensure the background stays behind the content.
        getContentPane().setComponentZOrder(TopPanel1, 0);
        getContentPane().setComponentZOrder(jLabel4, 1);
        getContentPane().setComponentZOrder(jPanel3, 2);

        setPreferredSize(
                new Dimension(940, 640)
        );

        pack();
    }

    // NAVIGATION BUTTON DESIGN

    private JButton createNavigationButton(String text) {

        JButton button = new JButton();

        button.setBackground(normalColor);

        button.setFont(
                new Font("Segoe UI", Font.PLAIN, 24)
        );

        button.setForeground(buttonForeground);
        button.setText(text);

        button.setBorder(
                BorderFactory.createBevelBorder(
                        javax.swing.border.BevelBorder.RAISED
                )
        );

        button.setFocusPainted(false);

        return button;
    }

    // BUTTON ACTIONS

    private void jButton6ActionPerformed(
            java.awt.event.ActionEvent evt) {

        showPage("display");
    }

    private void jButton7ActionPerformed(
            java.awt.event.ActionEvent evt) {

        showPage("search");
    }

    private void jButton8ActionPerformed(
            java.awt.event.ActionEvent evt) {

        showPage("update");
    }

    private void jButton9ActionPerformed(
            java.awt.event.ActionEvent evt) {

        showPage("add");
    }

    private void jButton10ActionPerformed(
            java.awt.event.ActionEvent evt) {

        if (mainFrame != null) {
            mainFrame.setVisible(true);
        }

        dispose();
    }

    // MAIN - TESTING

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> {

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

            } catch (Exception ex) {

                logger.log(
                        java.util.logging.Level.SEVERE,
                        null,
                        ex
                );
            }

        });
    }
}
