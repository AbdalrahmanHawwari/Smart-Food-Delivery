
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcEmployeeRepository;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.net.URL;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

public class Employees extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Employees.class.getName());

    private final JFrame mainFrame;
    private final EmployeeService employeeService;
    private final boolean canManageEmployees;

    private CardLayout card;

    private Employee_Search ESE;
    private Employee_Add EA;
    private Employee_Display ED;
    private Employee_Update EUP;

    private final Color normalColor = new Color(240, 90, 40);
    private final Color selectedColor = new Color(200, 62, 37);
    private final Color displaySelectedColor = new Color(200, 62, 37);

    public Employees(JFrame parent, EmployeeService employeeService,
                     boolean canManageEmployees) {

        if (employeeService == null) {
            throw new IllegalArgumentException("EmployeeService cannot be null.");
        }

        this.mainFrame = parent;
        this.employeeService = employeeService;
        this.canManageEmployees = canManageEmployees;

        initComponents();
        initializePages();
        setLocationRelativeTo(parent);
    }

    // INITIALIZE PAGES

    private void initializePages() {

        card = new CardLayout();
        TopPanel.setLayout(card);

        ED = new Employee_Display(employeeService);
        ESE = new Employee_Search(employeeService);

        TopPanel.add(ED, "display");
        TopPanel.add(ESE, "search");

        if (canManageEmployees) {

            EA = new Employee_Add(employeeService);
            EUP = new Employee_Update(employeeService);

            TopPanel.add(EA, "add");
            TopPanel.add(EUP, "update");

        } else {

            hideButton(jButton3);
            hideButton(jButton4);

            hideButton(ESE.getb1());
            hideButton(ESE.getb2());
            hideButton(ESE.getb3());
        }

        showPage("display");
    }

    private void hideButton(JButton button) {
        button.setEnabled(false);
        button.setText("");
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
    }

    // NAVIGATION

    private void showPage(String pageName) {

        if (!canManageEmployees &&
                ("add".equals(pageName) || "update".equals(pageName))) {
            return;
        }

        card.show(TopPanel, pageName);
        resetButtonColors();

        switch (pageName) {

            case "display":
                jButton1.setBackground(displaySelectedColor);
                ED.refreshEmployeeData();
                break;

            case "search":
                jButton2.setBackground(selectedColor);
                ESE.refreshEmployeeData();
                break;

            case "update":
                jButton3.setBackground(selectedColor);
                break;

            case "add":
                jButton4.setBackground(selectedColor);
                break;
        }

        TopPanel.revalidate();
        TopPanel.repaint();
    }

    private void resetButtonColors() {
        jButton1.setBackground(normalColor);
        jButton2.setBackground(normalColor);
        jButton3.setBackground(normalColor);
        jButton4.setBackground(normalColor);
    }

    // INITIALIZE FORM

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();

        jPanel2 = new javax.swing.JPanel();
        TopPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new Color(200, 62, 37));
        setResizable(false);

        jPanel1.setBackground(new Color(53, 18, 15));

        jButton1.setBackground(normalColor);
        jButton1.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jButton1.setForeground(new Color(255, 240, 217));
        jButton1.setText("Display");
        jButton1.setActionCommand("");
        jButton1.setBorder(javax.swing.BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED));

        jButton2.setBackground(normalColor);
        jButton2.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jButton2.setForeground(new Color(255, 240, 217));
        jButton2.setText("Search");
        jButton2.setBorder(javax.swing.BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED));

        jButton3.setBackground(normalColor);
        jButton3.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jButton3.setForeground(new Color(255, 240, 217));
        jButton3.setText("Update");
        jButton3.setBorder(javax.swing.BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED));

        jButton4.setBackground(normalColor);
        jButton4.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jButton4.setForeground(new Color(255, 240, 217));
        jButton4.setText("Add");
        jButton4.setBorder(javax.swing.BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED));

        jButton1.addActionListener(e -> showPage("display"));
        jButton2.addActionListener(e -> showPage("search"));
        jButton3.addActionListener(e -> showPage("update"));
        jButton4.addActionListener(e -> showPage("add"));

        URL sideURL = getClass().getResource("/3.33.3.jpg");
        if (sideURL != null) {
            jLabel2.setIcon(new ImageIcon(sideURL));
        }
        jLabel2.setBorder(new javax.swing.border.MatteBorder(null));

        jButton5.setBackground(new Color(230, 162, 60));
        jButton5.setForeground(Color.BLACK);
        jButton5.setText("Back");
        jButton5.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.setVisible(true);
            }
            dispose();
        });

        // LEFT PANEL - ORIGINAL GROUP LAYOUT

        javax.swing.GroupLayout jPanel1Layout =
                new javax.swing.GroupLayout(jPanel1);

        jPanel1.setLayout(jPanel1Layout);

        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addComponent(jButton5)
                .addContainerGap(
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2,
                            javax.swing.GroupLayout.PREFERRED_SIZE, 0,
                            Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2,
                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton3,
                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING,
                        jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton1,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton4,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    200, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1,
                        javax.swing.GroupLayout.PREFERRED_SIZE, 80,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2,
                        javax.swing.GroupLayout.PREFERRED_SIZE, 80,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton3,
                        javax.swing.GroupLayout.PREFERRED_SIZE, 80,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton4,
                        javax.swing.GroupLayout.PREFERRED_SIZE, 80,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2,
                        javax.swing.GroupLayout.PREFERRED_SIZE, 172,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5,
                        javax.swing.GroupLayout.PREFERRED_SIZE, 39,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE))
        );

        // RIGHT PANEL

        jPanel2.setLayout(new AbsoluteLayout());

        // Important: fix the right panel dimensions.

        jPanel2.setPreferredSize(new Dimension(670, 610));
        jPanel2.setMinimumSize(new Dimension(670, 610));
        jPanel2.setBackground(new Color(53, 18, 15));
        jPanel2.setOpaque(true);

        TopPanel.setOpaque(false);

        TopPanel.setLayout(new CardLayout());

        jPanel2.add(
                TopPanel,
                new AbsoluteConstraints(7, 3, 660, 610)
        );

        // Scale the background image to cover the complete right panel.

        URL backgroundURL = getClass().getResource("/1.2.34.png");

        if (backgroundURL != null) {

            ImageIcon originalIcon = new ImageIcon(backgroundURL);

            Image scaledImage = originalIcon.getImage().getScaledInstance(
                    670,
                    610,
                    Image.SCALE_SMOOTH
            );

            jLabel1.setIcon(new ImageIcon(scaledImage));
        }

        // Background image covers the whole right panel.

        jPanel2.add(
                jLabel1,
                new AbsoluteConstraints(0, 0, 670, 610)
        );

        // Keep content above the background image.

        jPanel2.setComponentZOrder(TopPanel, 0);
        jPanel2.setComponentZOrder(jLabel1, 1);

        // MAIN WINDOW GROUP LAYOUT

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(getContentPane());

        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(jPanel2,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        670,
                        javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING,
                        false)
                    .addComponent(jPanel2,
                            javax.swing.GroupLayout.DEFAULT_SIZE,
                            610,
                            Short.MAX_VALUE)
                    .addComponent(jPanel1,
                            javax.swing.GroupLayout.DEFAULT_SIZE,
                            javax.swing.GroupLayout.DEFAULT_SIZE,
                            Short.MAX_VALUE))
        ));

        pack();
    }

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> {

            try {
                for (javax.swing.UIManager.LookAndFeelInfo info
                        : javax.swing.UIManager.getInstalledLookAndFeels()) {

                    if ("Nimbus".equals(info.getName())) {
                        javax.swing.UIManager.setLookAndFeel(
                                info.getClassName());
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

            EmployeeService service =
                    new EmployeeService(new JdbcEmployeeRepository());

            Employees employees =
                    new Employees(null, service, true);

            employees.setVisible(true);
        });
    }

    // VARIABLES

    private javax.swing.JPanel TopPanel;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
}

