package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.net.URL;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Represents the panel interface for adding new customers to the system.
 * Handles UI component initialization, input validation, and communication with the CustomerService layer.
 */
public class Customer_Add extends JPanel {

    // Logger instance for recording system events, warnings, and runtime errors within this class.
    private static final Logger LOGGER =
            Logger.getLogger(Customer_Add.class.getName());

    // Service layer dependency responsible for handling customer business logic and database persistence.
    private final CustomerService customerService;

    // Standard border configuration applied to UI labels for consistent styling.
    private final javax.swing.border.Border border1 =
            BorderFactory.createLineBorder(Color.BLACK, 2);

    /**
     * Constructs a new Customer_Add panel with the specified customer service dependency.
     * Validates the service instance, initializes UI components, applies custom styling, and configures document filters.
     * 
     * @param customerService the business logic service used to manage customer records
     */
    public Customer_Add(CustomerService customerService) {

        // Validate that the injected customer service dependency is not null to prevent null pointer exceptions.
        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.customerService = customerService;

        // Initialize and lay out all graphical components on the panel.
        initComponents();

        // Group form labels together to apply uniform visual styling in a loop.
        JLabel[] labels = {
            jLabel2, jLabel3, jLabel4,
            jLabel5, jLabel6, jLabel9
        };

        for (JLabel lbl : labels) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setBackground(new Color(255, 204, 0));
            lbl.setOpaque(true);
            lbl.setBorder(border1);
            lbl.setPreferredSize(new Dimension(80, 30));
        }

        // Attach a numeric document filter to the phone number text field to restrict input strictly to digits.
        ((AbstractDocument) jTextField4.getDocument())
                .setDocumentFilter(new NumericFilter());
    }

    /**
     * Initializes, configures, and positions all UI components (buttons, text fields, checkboxes, and labels)
     * within the panel using GroupLayout.
     */
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        jLabel2 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();

        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JPasswordField();

        jLabel4 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();

        jLabel9 = new javax.swing.JLabel();
        jTextField10 = new javax.swing.JTextField();

        jLabel11 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();

        setOpaque(false);

        jPanel2.setOpaque(false);

        // Configure the submission button styling and register its action event listener.
        jButton5.setBackground(new Color(230, 162, 60));
        jButton5.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton5.setForeground(Color.BLACK);
        jButton5.setText("Add");
        jButton5.addActionListener(evt -> addCustomers());

        // Configure the header title label appearance.
        jLabel1.setBackground(new Color(255, 204, 153));
        jLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel1.setForeground(Color.BLACK);
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Add Customer");
        jLabel1.setBorder(
                BorderFactory.createMatteBorder(
                        2, 2, 2, 2, Color.BLACK
                )
        );
        jLabel1.setOpaque(true);

        // Configure gender selection label and mutual exclusivity logic for male/female checkboxes.
        jLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel2.setForeground(Color.BLACK);
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Gender");

        jCheckBox1.setForeground(new Color(255, 153, 0));
        jCheckBox1.setText("M");
        jCheckBox1.setOpaque(false);
        jCheckBox1.addActionListener(evt -> {
            if (jCheckBox1.isSelected()) {
                jCheckBox2.setSelected(false);
            }
        });

        jCheckBox2.setForeground(new Color(255, 153, 0));
        jCheckBox2.setText("F");
        jCheckBox2.setOpaque(false);
        jCheckBox2.setPreferredSize(new Dimension(34, 20));
        jCheckBox2.addActionListener(evt -> {
            if (jCheckBox2.isSelected()) {
                jCheckBox1.setSelected(false);
            }
        });

        jLabel3.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel3.setForeground(Color.BLACK);
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Phone Num");

        jLabel5.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel5.setForeground(Color.BLACK);
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Email");

        jLabel6.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel6.setForeground(Color.BLACK);
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Password");

        // Apply custom color themes to all input fields.
        configureField(jTextField4);
        configureField(jTextField5);
        configureField(jTextField6);
        configureField(jTextField7);
        configureField(jTextField10);

        jLabel4.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel4.setForeground(Color.BLACK);
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("First Name");

        jLabel9.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel9.setForeground(Color.BLACK);
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Last Name");

        // Load visual indicator icons for gender selections.
        jLabel11.setIcon(loadImage("/m1.jpg"));
        jLabel8.setIcon(loadImage("/f1.jpg"));

        // Setup horizontal and vertical layout constraints for container panel components.
        javax.swing.GroupLayout jPanel2Layout =
                new javax.swing.GroupLayout(jPanel2);

        jPanel2.setLayout(jPanel2Layout);

        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING
            )
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(238, 238, 238)
                        .addComponent(
                                jLabel1,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                169,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                    )
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(
                                jLabel6,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                140,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                    )
                )
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
                .addComponent(jCheckBox1)
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.UNRELATED
                )
                .addComponent(
                        jLabel11,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
                .addContainerGap()
            )
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(266, 266, 266)
                        .addComponent(
                                jButton5,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                108,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                        .addGap(15, 280, Short.MAX_VALUE)
                    )
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(
                                        jTextField6,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        140,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )
                                .addComponent(jLabel2)
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                                )
                                .addComponent(
                                        jCheckBox2,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(8, 8, 8)
                                .addComponent(jLabel8)
                            )
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING
                                )
                                    .addComponent(jLabel5, 140, 140, 140)
                                    .addComponent(jTextField5, 140, 140, 140)
                                    .addComponent(jTextField4, 140, 140, 140)
                                    .addComponent(jLabel3, 140, 140, 140)
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING
                                )
                                    .addComponent(
                                            jTextField7,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            140, 140, 140
                                    )
                                    .addComponent(
                                            jTextField10,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            140, 140, 140
                                    )
                                    .addComponent(
                                            jLabel9,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            140, 140, 140
                                    )
                                    .addComponent(
                                            jLabel4,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            140, 140, 140
                                    )
                                )
                            )
                        )
                        .addContainerGap()
                    )
                )
            )
        );

        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(
                            jLabel1,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            44,
                            javax.swing.GroupLayout.PREFERRED_SIZE
                    )
                    .addGap(35, 35, 35)

                    .addGroup(jPanel2Layout.createParallelGroup(
                            javax.swing.GroupLayout.Alignment.BASELINE
                    )
                        .addComponent(jLabel3, 39, 39, 39)
                        .addComponent(jLabel4, 39, 39, 39)
                    )
                    .addGap(18, 18, 18)

                    .addGroup(jPanel2Layout.createParallelGroup(
                            javax.swing.GroupLayout.Alignment.BASELINE
                    )
                        .addComponent(jTextField4, 40, 40, 40)
                        .addComponent(jTextField7, 40, 40, 40)
                    )

                    .addGroup(jPanel2Layout.createParallelGroup(
                            javax.swing.GroupLayout.Alignment.LEADING
                    )
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGap(236, 236, 236)
                            .addComponent(jCheckBox1)
                            .addPreferredGap(
                                    javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                    javax.swing.GroupLayout.DEFAULT_SIZE,
                                    Short.MAX_VALUE
                            )
                            .addComponent(
                                    jButton5,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    42,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )
                            .addGap(16, 16, 16)
                        )
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                                jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(
                                    javax.swing.GroupLayout.Alignment.TRAILING
                            )
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addGap(51, 51, 51)
                                    .addGroup(jPanel2Layout.createParallelGroup(
                                            javax.swing.GroupLayout.Alignment.BASELINE
                                    )
                                        .addComponent(jLabel5, 39, 39, 39)
                                        .addComponent(jLabel9, 39, 39, 39)
                                    )
                                    .addGap(18, 18, 18)

                                    .addGroup(jPanel2Layout.createParallelGroup(
                                            javax.swing.GroupLayout.Alignment.BASELINE
                                    )
                                        .addComponent(jTextField5, 40, 40, 40)
                                        .addComponent(jTextField10, 40, 40, 40)
                                    )

                                    .addGroup(jPanel2Layout.createParallelGroup(
                                            javax.swing.GroupLayout.Alignment.LEADING
                                    )
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                            .addGap(73, 73, 73)
                                            .addComponent(jLabel6, 39, 39, 39)
                                            .addGap(18, 18, 18)
                                            .addGroup(jPanel2Layout.createParallelGroup(
                                                    javax.swing.GroupLayout.Alignment.LEADING
                                            )
                                                .addComponent(jTextField6, 40, 40, 40)
                                                .addComponent(jLabel2, 40, 40, 40)
                                            )
                                            .addPreferredGap(
                                                    javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                    15,
                                                    Short.MAX_VALUE
                                            )
                                        )
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                                                jPanel2Layout.createSequentialGroup()
                                            .addPreferredGap(
                                                    javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                    javax.swing.GroupLayout.DEFAULT_SIZE,
                                                    Short.MAX_VALUE
                                            )
                                            .addComponent(
                                                    jCheckBox2,
                                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                                    javax.swing.GroupLayout.DEFAULT_SIZE,
                                                    javax.swing.GroupLayout.PREFERRED_SIZE
                                            )
                                        )
                                    )
                                )
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addPreferredGap(
                                            javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                            javax.swing.GroupLayout.DEFAULT_SIZE,
                                            Short.MAX_VALUE
                                    )
                                    .addComponent(
                                            jLabel11,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            40,
                                            javax.swing.GroupLayout.PREFERRED_SIZE
                                    )
                                    .addGap(18, 18, 18)
                                    .addComponent(
                                            jLabel8,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            40,
                                            javax.swing.GroupLayout.PREFERRED_SIZE
                                    )
                                )
                            )
                            .addGap(95, 95, 95)
                        )
                    )
                )
            );

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING
            )
            .addComponent(
                    jPanel2,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    Short.MAX_VALUE
            )
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING
            )
            .addComponent(
                    jPanel2,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    Short.MAX_VALUE
            )
        );
    }

    /**
     * Applies standard custom color themes and caret properties to individual text input fields.
     * 
     * @param field the text field component to style
     */
    private void configureField(javax.swing.JTextField field) {
        field.setBackground(new Color(53, 18, 15));
        field.setForeground(new Color(255, 240, 217));
        field.setCaretColor(Color.WHITE);
    }

    /**
     * Loads an image resource safely from the classpath, logging a warning if the resource file cannot be located.
     * 
     * @param resourcePath the relative path of the image resource
     * @return an ImageIcon instance representing the loaded image, or an empty icon if missing
     */
    private ImageIcon loadImage(String resourcePath) {
        URL imageURL = getClass().getResource(resourcePath);

        if (imageURL == null) {
            LOGGER.warning("Image resource not found: " + resourcePath);
            return new ImageIcon();
        }

        return new ImageIcon(imageURL);
    }

    /**
     * Gathers user input data from form fields, validates completeness and constraints,
     * invokes the service layer to persist the new customer record, and clears the form upon success.
     */
    private void addCustomers() {

        // Retrieve and sanitize text input values from form fields.
        String firstName = jTextField7.getText().trim();
        String lastName = jTextField10.getText().trim();
        String email = jTextField5.getText().trim();
        String phone = jTextField4.getText().trim();

        char[] passwordChars = jTextField6.getPassword();

        String gender = null;

        if (jCheckBox1.isSelected()) {
            gender = "M";
        } else if (jCheckBox2.isSelected()) {
            gender = "F";
        }

        try {

            // Validate that all mandatory fields contain valid values.
            if (firstName.isEmpty()
                    || lastName.isEmpty()
                    || email.isEmpty()
                    || phone.isEmpty()
                    || passwordChars.length == 0
                    || gender == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all required fields and select gender!",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            String password = new String(passwordChars);

            // Forward customer details to the service layer for persistence.
            customerService.addCustomer(
                    firstName,
                    lastName,
                    email,
                    phone,
                    gender,
                    password
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Customer added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Reset input fields after successful record creation.
            clearFields();

        } catch (RuntimeException ex) {

            // Log runtime errors and present a descriptive error dialog to the user.
            LOGGER.log(
                    Level.SEVERE,
                    "Unable to add customer.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage() != null
                            ? ex.getMessage()
                            : "An error occurred while adding the customer.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            // Securely wipe sensitive password characters from memory.
            Arrays.fill(passwordChars, '\0');
        }
    }

    /**
     * Clears all text input fields and resets selection states for checkboxes on the panel.
     */
    private void clearFields() {
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField7.setText("");
        jTextField10.setText("");

        jCheckBox1.setSelected(false);
        jCheckBox2.setSelected(false);
    }

    /**
     * A custom document filter that restricts text input in text components strictly to numeric digits (0-9).
     */
    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String string,
                AttributeSet attr)
                throws BadLocationException {

            // Allow insertion only if the input text contains exclusively numeric digits.
            if (string != null && string.matches("[0-9]+")) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(
                FilterBypass fb,
                int offset,
                int length,
                String text,
                AttributeSet attrs)
                throws BadLocationException {

            // Allow replacement only if the replacement text is empty or strictly numeric.
            if (text == null || text.isEmpty()
                    || text.matches("[0-9]+")) {

                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // Variables declaration
    private javax.swing.JButton jButton5;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JPasswordField jTextField6;
    private javax.swing.JTextField jTextField7;
}