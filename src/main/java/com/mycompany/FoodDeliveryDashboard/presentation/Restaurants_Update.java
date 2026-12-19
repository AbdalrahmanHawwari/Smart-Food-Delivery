package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;

import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class Restaurants_Update extends javax.swing.JPanel {

    private static final Logger LOGGER = Logger.getLogger(Restaurants_Update.class.getName());

    private final RestaurantsService restaurantsService;

    private final Border border1 = BorderFactory.createLineBorder(Color.BLACK, 2);

    public Restaurants_Update(RestaurantsService restaurantsService) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException("RestaurantsService cannot be null.");
        }

        this.restaurantsService = restaurantsService;

        initComponents();

        JLabel[] labels = { jLabel14, jLabel12, jLabel15, jLabel1, jLabel3, jLabel2, jLabel4 };

        for (JLabel lbl : labels) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setBackground(new Color(153, 153, 153));
            lbl.setOpaque(true);
            lbl.setBorder(border1);
            lbl.setPreferredSize(new Dimension(80, 30));
        }

        for (JTextField field : new JTextField[] { jTextField2, jTextField10, jTextField12, jTextField13, jTextField3, jTextField4, jTextField5 }) {
            field.setCaretColor(Color.WHITE);
        }

        ((AbstractDocument) jTextField2.getDocument()).setDocumentFilter(new PositiveIntegerFilter());
    }

    /** Opens Google Maps so the exact coordinates of the restaurant can be copied. */
    private void openGoogleMaps() {
        try {
            String query = (jTextField3.getText().trim() + ", " + jTextField12.getText().trim()).trim();

            if (query.equals(",") || query.isEmpty()) {
                query = "Palestine";
            }

            String url = "https://www.google.com/maps/search/?api=1&query="
                    + URLEncoder.encode(query, StandardCharsets.UTF_8);

            if (!Desktop.isDesktopSupported()) {
                throw new IllegalStateException(
                        "Desktop browser opening is not supported on this computer.");
            }

            Desktop.getDesktop().browse(new URI(url));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not open Google Maps: " + ex.getMessage(),
                    "Google Maps", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Parses "latitude, longitude" copied from Google Maps. */
    private static double[] parseCoordinates(String text) {

        String[] parts = text.trim().split("[,;\\s]+");

        if (parts.length != 2) {
            throw new NumberFormatException("Coordinates must be 'latitude, longitude'.");
        }

        return new double[] {
            Double.parseDouble(parts[0]),
            Double.parseDouble(parts[1])
        };
    }

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {
        openGoogleMaps();
    }

    private void clearFields() {
        jTextField2.setText("");
        jTextField10.setText("");
        jTextField12.setText("");
        jTextField13.setText("");
        jTextField3.setText("");
        jTextField4.setText("");
        jTextField5.setText("");
    }

    /** Loads the restaurant whose ID is typed in the ID field into the form. */
    private void loadRestaurant() {
        try {
            String idText = jTextField2.getText().trim();

            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a Restaurant ID first.");
                return;
            }

            List<RestaurantsDTO> result =
                    restaurantsService.searchRestaurants(Integer.parseInt(idText), null, null);

            if (result == null || result.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Restaurant ID not found.");
                return;
            }

            RestaurantsDTO restaurant = result.get(0);
            DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm");

            jTextField10.setText(restaurant.getRestaurantsName());
            jTextField12.setText(restaurant.getCity());
            jTextField13.setText(String.format(Locale.US, "%.6f, %.6f",
                    restaurant.getLatitude(), restaurant.getLongitude()));
            jTextField3.setText(restaurant.getLocation());
            jTextField4.setText(restaurant.getOpeningTime().format(time));
            jTextField5.setText(restaurant.getClosingTime().format(time));

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Restaurant ID must be a whole number.");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to load restaurant.", ex);
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Load Restaurant Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Validates the form and updates the restaurant through the service layer. */
    private void updateRestaurant() {
        try {
            String id = jTextField2.getText().trim();
            String name = jTextField10.getText().trim();
            String city = jTextField12.getText().trim();
            String coordinates = jTextField13.getText().trim();
            String address = jTextField3.getText().trim();
            String opening = jTextField4.getText().trim();
            String closing = jTextField5.getText().trim();

            if (id.isEmpty() || name.isEmpty() || city.isEmpty() || coordinates.isEmpty()
                    || address.isEmpty() || opening.isEmpty() || closing.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields, including exact latitude and longitude.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double[] point = parseCoordinates(coordinates);

            restaurantsService.updateRestaurant(Integer.parseInt(id), name, address, city,
                    point[0], point[1],
                    LocalTime.parse(opening), LocalTime.parse(closing));

            JOptionPane.showMessageDialog(this, "Restaurant updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            clearFields();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "ID must be an integer and Location must be 'latitude, longitude'.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter times in HH:mm format. Example: 17:00",
                    "Invalid Time", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to update restaurant.", ex);
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Update Restaurant Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {
        updateRestaurant();
    }

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {
        loadRestaurant();
    }

    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel11.setBackground(new java.awt.Color(255, 204, 153));
        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Update Restaurant");
        jLabel11.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        jLabel11.setOpaque(true);
        jLabel14 = new javax.swing.JLabel();
        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("Restaurants ID");
        jTextField2 = new javax.swing.JTextField();
        jTextField2.setBackground(new java.awt.Color(53, 18, 15));
        jTextField2.setForeground(new java.awt.Color(255, 240, 217));
        jLabel12 = new javax.swing.JLabel();
        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Restaurants Name");
        jTextField10 = new javax.swing.JTextField();
        jTextField10.setBackground(new java.awt.Color(53, 18, 15));
        jTextField10.setForeground(new java.awt.Color(255, 240, 217));
        jLabel15 = new javax.swing.JLabel();
        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("City");
        jTextField12 = new javax.swing.JTextField();
        jTextField12.setBackground(new java.awt.Color(53, 18, 15));
        jTextField12.setForeground(new java.awt.Color(255, 240, 217));
        jLabel1 = new javax.swing.JLabel();
        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Location");
        jTextField13 = new javax.swing.JTextField();
        jTextField13.setBackground(new java.awt.Color(53, 18, 15));
        jTextField13.setForeground(new java.awt.Color(255, 240, 217));
        jTextField13.setToolTipText("Latitude, Longitude (e.g. 32.2211, 35.2544)");
        jLabel3 = new javax.swing.JLabel();
        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Address");
        jTextField3 = new javax.swing.JTextField();
        jTextField3.setBackground(new java.awt.Color(53, 18, 15));
        jTextField3.setForeground(new java.awt.Color(255, 240, 217));
        jLabel2 = new javax.swing.JLabel();
        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Opening Time");
        jTextField4 = new javax.swing.JTextField();
        jTextField4.setBackground(new java.awt.Color(53, 18, 15));
        jTextField4.setForeground(new java.awt.Color(255, 240, 217));
        jTextField4.setToolTipText("HH:mm  (e.g. 09:00)");
        jLabel4 = new javax.swing.JLabel();
        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Closing Time");
        jTextField5 = new javax.swing.JTextField();
        jTextField5.setBackground(new java.awt.Color(53, 18, 15));
        jTextField5.setForeground(new java.awt.Color(255, 240, 217));
        jTextField5.setToolTipText("HH:mm  (e.g. 23:00)");
        jButton9 = new javax.swing.JButton();
        jButton9.setBackground(new java.awt.Color(230, 162, 60));
        jButton9.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton9.setForeground(new java.awt.Color(0, 0, 0));
        jButton9.setText("Maps");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });
        jButton8 = new javax.swing.JButton();
        jButton8.setBackground(new java.awt.Color(230, 162, 60));
        jButton8.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton8.setForeground(new java.awt.Color(0, 0, 0));
        jButton8.setText("Load");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });
        jButton7 = new javax.swing.JButton();
        jButton7.setBackground(new java.awt.Color(230, 162, 60));
        jButton7.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton7.setForeground(new java.awt.Color(0, 0, 0));
        jButton7.setText("Update");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });
        jPanel4.setOpaque(false);

        setOpaque(false);
        jPanel4.setOpaque(false);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addGap(213, 213, 213)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE))
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }


    private static class PositiveIntegerFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            if (text == null || text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attr)
                throws BadLocationException {
            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attr);
            }
        }
    }

    // Variables declaration
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    // End of variables declaration
}
