package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Represents the "Restaurants Update" panel in the Food Delivery Dashboard application.
 * Provides a form interface for administrators to update existing restaurant details
 * (name, ID, city, location, opening time, and closing time) via RestaurantsService.
 * 
 * @author Abdalrahman Hawwari
 */
public class Restaurants_Update extends JPanel {

    /** Service responsible for business logic regarding restaurants. */
    private final RestaurantsService restaurantsService;
    
    /** Standard line border applied to form labels. */
    private final Border border1 = BorderFactory.createLineBorder(Color.BLACK, 2);

    /**
     * Constructs a new Restaurants_Update panel.
     * Validates dependencies, initializes components, configures appearance,
     * and attaches numeric document filters to the ID text field.
     *
     * @param restaurantsService The restaurants service instance.
     * @throws IllegalArgumentException if restaurantsService is null.
     */
    public Restaurants_Update(RestaurantsService restaurantsService) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException(
                    "RestaurantsService cannot be null."
            );
        }

        this.restaurantsService = restaurantsService;

        initComponents();
        configureAppearance();
        
        // Restrict the restaurant ID text field to accept numbers only
        ((AbstractDocument) jTextField12.getDocument())
                .setDocumentFilter(new NumericFilter());
    }

    /**
     * Configures the custom fonts, background/foreground colors, borders, alignments, and visual styles
     * for form labels, input text fields, and the update action button.
     */
    private void configureAppearance() {

        JLabel[] labels = {
            jLabel11, jLabel1, jLabel12, jLabel14,
            jLabel15, jLabel2, jLabel3
        };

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
        jLabel11.setFont(new Font("Segoe UI", Font.PLAIN, 24));

        JTextField[] fields = {
            jTextField10, jTextField12, jTextField13,
            jTextField2, jTextField4, jTextField3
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
     * Gathers form inputs, validates required fields, parses restaurant ID and operating times (HH:mm),
     * invokes the service layer to perform the update, and displays success or error dialogs.
     */
    private void updateRestaurant() {

        try {
            String name = jTextField10.getText().trim();
            String idText = jTextField12.getText().trim();
            String city = jTextField13.getText().trim();
            String location = jTextField2.getText().trim();

            // Validate that all required text fields are populated
            if (name.isEmpty() || idText.isEmpty()
                    || city.isEmpty() || location.isEmpty()
                    || jTextField4.getText().trim().isEmpty()
                    || jTextField3.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all required fields.",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // In the original layout, field 4 is in the left column (Opening Time),
            // and field 3 is in the right column (Closing Time).
            LocalTime openingTime = LocalTime.parse(jTextField4.getText().trim());
            LocalTime closingTime = LocalTime.parse(jTextField3.getText().trim());

            int restaurantId = Integer.parseInt(idText);

            // Call service layer to update the restaurant record
            restaurantsService.updateRestaurant(
                    restaurantId,
                    name,
                    location,
                    city,
                    openingTime,
                    closingTime
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Restaurant updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Restaurant ID must be a valid number.",
                    "Invalid ID",
                    JOptionPane.ERROR_MESSAGE
            );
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
                    "Update Restaurant Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Clears all input text fields after a successful restaurant update.
     */
    private void clearFields() {
        jTextField10.setText("");
        jTextField12.setText("");
        jTextField13.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
    }

    /**
     * Document filter restricting text input strictly to numeric digits [0-9].
     */
    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String text,
                AttributeSet attributes) throws BadLocationException {

            if (text == null || text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attributes);
            }
        }

        @Override
        public void replace(
                FilterBypass fb,
                int offset,
                int length,
                String text,
                AttributeSet attributes) throws BadLocationException {

            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attributes);
            }
        }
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
        jLabel1 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();

        setOpaque(false);
        jPanel4.setOpaque(false);

        jButton7.setBackground(new Color(230, 162, 60));
        jButton7.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton7.setForeground(Color.BLACK);
        jButton7.setText("Update");
        jButton7.addActionListener(evt -> updateRestaurant());

        jLabel11.setBackground(new Color(255, 204, 153));
        jLabel11.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel11.setForeground(Color.BLACK);
        jLabel11.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel11.setText("Update Restaurant");
        jLabel11.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel11.setOpaque(true);

        jLabel12.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel12.setForeground(Color.BLACK);
        jLabel12.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel12.setText("Restaurants Name");

        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel14.setForeground(Color.BLACK);
        jLabel14.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel14.setText("Restaurants ID");

        jTextField10.setBackground(new Color(53, 18, 15));
        jTextField10.setForeground(Color.WHITE);

        jTextField12.setBackground(new Color(53, 18, 15));
        jTextField12.setForeground(Color.WHITE);

        jLabel15.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel15.setForeground(Color.BLACK);
        jLabel15.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel15.setText("City");

        jTextField13.setBackground(new Color(53, 18, 15));
        jTextField13.setForeground(Color.WHITE);

        jLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel1.setForeground(Color.BLACK);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setText("Location");

        jTextField2.setBackground(new Color(53, 18, 15));
        jTextField2.setForeground(Color.WHITE);

        jLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel2.setForeground(Color.BLACK);
        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel2.setText("Opening Time (HH:mm)");

        jLabel3.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel3.setForeground(Color.BLACK);
        jLabel3.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel3.setText("Closing Time (HH:mm)");

        jTextField3.setBackground(new Color(53, 18, 15));
        jTextField3.setForeground(Color.WHITE);

        jTextField4.setBackground(new Color(53, 18, 15));
        jTextField4.setForeground(Color.WHITE);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(266, 266, 266))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(239, 239, 239)
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jTextField13)
                                    .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                                    .addComponent(jTextField12)
                                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 119, Short.MAX_VALUE)
                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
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
                .addGap(32, 32, 32)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 102, Short.MAX_VALUE)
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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    // End of variables declaration //
}