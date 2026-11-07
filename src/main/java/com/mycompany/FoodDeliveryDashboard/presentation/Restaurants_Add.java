package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

/**
 * Represents the "Add Restaurant" panel in the Food Delivery Dashboard application.
 * Provides a form interface for administrators to enter restaurant details and persist them via RestaurantsService.
 * 
 * @author Abdalrahman Hawwari
 */
public class Restaurants_Add extends JPanel {

    /** Service responsible for handling restaurant business logic and database operations. */
    private final RestaurantsService restaurantsService;
    
    /** Standard line border applied to form labels. */
    private final Border border1 = BorderFactory.createLineBorder(Color.BLACK, 2);

    /**
     * Constructs a new Restaurants_Add panel.
     * Validates that the restaurants service is not null, initializes components, and configures UI appearance.
     *
     * @param restaurantsService The restaurants service instance.
     * @throws IllegalArgumentException if restaurantsService is null.
     */
    public Restaurants_Add(RestaurantsService restaurantsService) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException(
                    "RestaurantsService cannot be null."
            );
        }

        this.restaurantsService = restaurantsService;

        initComponents();
        configureAppearance();
    }

    /**
     * Configures the custom fonts, colors, borders, alignments, and visual styles
     * for all form labels, input text fields, and action buttons.
     */
    private void configureAppearance() {

        JLabel[] labels = {jLabel12, jLabel15, jLabel14, jLabel17, jLabel18};

        for (JLabel label : labels) {
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            label.setBackground(new Color(255, 204, 0));
            label.setForeground(Color.BLACK);
            label.setOpaque(true);
            label.setBorder(border1);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setPreferredSize(new Dimension(80, 30));
        }

        jLabel11.setBackground(new Color(255, 204, 153));
        jLabel11.setForeground(Color.BLACK);

        JTextField[] fields = {
            jTextField10, jTextField12, jTextField13,
            jTextField14, jTextField16
        };

        for (JTextField field : fields) {
            field.setBackground(new Color(53, 18, 15));
            field.setForeground(Color.WHITE);
            field.setCaretColor(Color.WHITE);
            field.setHorizontalAlignment(JTextField.CENTER);
        }

        jButton7.setBackground(new Color(230, 162, 60));
        jButton7.setForeground(Color.BLACK);
        jButton7.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton7.setFocusPainted(false);
    }

    /**
     * Gathers user input from the form fields, validates empty fields and time formats (HH:mm),
     * invokes the service layer to add the restaurant, and provides success/error feedback dialogs.
     */
    private void addRestaurant() {

        try {
            String name = jTextField10.getText().trim();
            String city = jTextField12.getText().trim();
            String location = jTextField13.getText().trim();

            // Validate that all required text fields are populated
            if (name.isEmpty() || city.isEmpty() || location.isEmpty()
                    || jTextField14.getText().trim().isEmpty()
                    || jTextField16.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all required fields.",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Parse opening and closing times using standard HH:mm format
            LocalTime openingTime = LocalTime.parse(jTextField14.getText().trim());
            LocalTime closingTime = LocalTime.parse(jTextField16.getText().trim());

            // Call service layer to persist the new restaurant record
            int restaurantId = restaurantsService.addRestaurant(
                    name,
                    location,
                    city,
                    openingTime,
                    closingTime
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Restaurant added successfully. ID: " + restaurantId,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter opening and closing times in HH:mm format. Example: 17:00",
                    "Invalid Time",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Add Restaurant Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Clears all input text fields after a successful restaurant insertion.
     */
    private void clearFields() {
        jTextField10.setText("");
        jTextField12.setText("");
        jTextField13.setText("");
        jTextField14.setText("");
        jTextField16.setText("");
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        jButton7 = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jTextField10 = new javax.swing.JTextField();
        jTextField12 = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        jTextField13 = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        jTextField14 = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        jTextField16 = new javax.swing.JTextField();

        setOpaque(false);
        jPanel4.setOpaque(false);

        jButton7.setBackground(new Color(230, 162, 60));
        jButton7.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton7.setForeground(Color.BLACK);
        jButton7.setText("Add");
        jButton7.addActionListener(evt -> addRestaurant());

        jLabel11.setBackground(new Color(255, 204, 153));
        jLabel11.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel11.setForeground(Color.BLACK);
        jLabel11.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel11.setText("Add Restaurants");
        jLabel11.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel11.setOpaque(true);

        jLabel12.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel12.setForeground(Color.BLACK);
        jLabel12.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel12.setText("Restaurants Name");

        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel14.setForeground(Color.BLACK);
        jLabel14.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel14.setText("City");

        jTextField10.setBackground(new Color(53, 18, 15));
        jTextField10.setForeground(Color.WHITE);

        jTextField12.setBackground(new Color(53, 18, 15));
        jTextField12.setForeground(Color.WHITE);

        jLabel15.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel15.setForeground(Color.BLACK);
        jLabel15.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel15.setText("Location");

        jTextField13.setBackground(new Color(53, 18, 15));
        jTextField13.setForeground(Color.WHITE);

        jLabel17.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel17.setForeground(Color.BLACK);
        jLabel17.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel17.setText("Opening Time (HH:mm)");

        jTextField14.setBackground(new Color(53, 18, 15));
        jTextField14.setForeground(Color.WHITE);

        jLabel18.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel18.setForeground(Color.BLACK);
        jLabel18.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel18.setText("Closing Time (HH:mm)");

        jTextField16.setBackground(new Color(53, 18, 15));
        jTextField16.setForeground(Color.WHITE);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jTextField12)
                                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                                .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 128, Short.MAX_VALUE)
                                .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel4Layout.createSequentialGroup()
                                        .addGap(243, 243, 243)
                                        .addComponent(jLabel11)))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(266, 266, 266))))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(184, 184, 184)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(59, 59, 59)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(73, 73, 73)
                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE,
                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE,
                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }

    // Variables declaration - DO NOT MODIFY //
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField14;
    private javax.swing.JTextField jTextField16;
    // End of variables declaration //
}