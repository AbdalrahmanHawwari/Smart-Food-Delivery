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

public class Restaurants_Add extends javax.swing.JPanel {

    private static final Logger LOGGER = Logger.getLogger(Restaurants_Add.class.getName());

    private final RestaurantsService restaurantsService;

    private final Border border1 = BorderFactory.createLineBorder(Color.BLACK, 2);

    public Restaurants_Add(RestaurantsService restaurantsService) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException("RestaurantsService cannot be null.");
        }

        this.restaurantsService = restaurantsService;

        initComponents();

        JLabel[] labels = { jLabel12, jLabel14, jLabel15, jLabel17, jLabel18, jLabel19 };

        for (JLabel lbl : labels) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setBackground(new Color(153, 153, 153));
            lbl.setOpaque(true);
            lbl.setBorder(border1);
            lbl.setPreferredSize(new Dimension(80, 30));
        }

        for (JTextField field : new JTextField[] { jTextField10, jTextField12, jTextField13, jTextField14, jTextField16, jTextField17 }) {
            field.setCaretColor(Color.WHITE);
        }
    }

    /** Opens Google Maps so the exact coordinates of the restaurant can be copied. */
    private void openGoogleMaps() {
        try {
            String query = (jTextField16.getText().trim() + ", " + jTextField12.getText().trim()).trim();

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

    /** Validates the form and creates the restaurant through the service layer. */
    private void addRestaurant() {
        try {
            String name = jTextField10.getText().trim();
            String city = jTextField12.getText().trim();
            String coordinates = jTextField13.getText().trim();
            String address = jTextField16.getText().trim();
            String opening = jTextField14.getText().trim();
            String closing = jTextField17.getText().trim();

            if (name.isEmpty() || city.isEmpty() || coordinates.isEmpty()
                    || address.isEmpty() || opening.isEmpty() || closing.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields, including exact latitude and longitude.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double[] point = parseCoordinates(coordinates);

            int id = restaurantsService.addRestaurant(name, address, city,
                    point[0], point[1],
                    LocalTime.parse(opening), LocalTime.parse(closing));

            JOptionPane.showMessageDialog(this,
                    "Restaurant added successfully. ID: " + id,
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            clearFields();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Location must be valid decimal coordinates: latitude, longitude.",
                    "Invalid Coordinates", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter times in HH:mm format. Example: 17:00",
                    "Invalid Time", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to add restaurant.", ex);
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Add Restaurant Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        jTextField10.setText("");
        jTextField12.setText("");
        jTextField13.setText("");
        jTextField14.setText("");
        jTextField16.setText("");
        jTextField17.setText("");
    }

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {
        addRestaurant();
    }

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {
        clearFields();
    }

    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel11.setBackground(new java.awt.Color(255, 204, 153));
        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Add Restaurants");
        jLabel11.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        jLabel11.setOpaque(true);
        jLabel12 = new javax.swing.JLabel();
        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Restaurants Name");
        jTextField10 = new javax.swing.JTextField();
        jTextField10.setBackground(new java.awt.Color(53, 18, 15));
        jTextField10.setForeground(new java.awt.Color(255, 240, 217));
        jLabel14 = new javax.swing.JLabel();
        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("City");
        jTextField12 = new javax.swing.JTextField();
        jTextField12.setBackground(new java.awt.Color(53, 18, 15));
        jTextField12.setForeground(new java.awt.Color(255, 240, 217));
        jLabel15 = new javax.swing.JLabel();
        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Location");
        jTextField13 = new javax.swing.JTextField();
        jTextField13.setBackground(new java.awt.Color(53, 18, 15));
        jTextField13.setForeground(new java.awt.Color(255, 240, 217));
        jTextField13.setToolTipText("Latitude, Longitude (e.g. 32.2211, 35.2544)");
        jLabel18 = new javax.swing.JLabel();
        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Address");
        jTextField16 = new javax.swing.JTextField();
        jTextField16.setBackground(new java.awt.Color(53, 18, 15));
        jTextField16.setForeground(new java.awt.Color(255, 240, 217));
        jLabel17 = new javax.swing.JLabel();
        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Opening Time");
        jTextField14 = new javax.swing.JTextField();
        jTextField14.setBackground(new java.awt.Color(53, 18, 15));
        jTextField14.setForeground(new java.awt.Color(255, 240, 217));
        jTextField14.setToolTipText("HH:mm  (e.g. 09:00)");
        jLabel19 = new javax.swing.JLabel();
        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel19.setForeground(new java.awt.Color(0, 0, 0));
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("Closing Time");
        jTextField17 = new javax.swing.JTextField();
        jTextField17.setBackground(new java.awt.Color(53, 18, 15));
        jTextField17.setForeground(new java.awt.Color(255, 240, 217));
        jTextField17.setToolTipText("HH:mm  (e.g. 23:00)");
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
        jButton6 = new javax.swing.JButton();
        jButton6.setBackground(new java.awt.Color(230, 162, 60));
        jButton6.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton6.setForeground(new java.awt.Color(0, 0, 0));
        jButton6.setText("Clear");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jButton7 = new javax.swing.JButton();
        jButton7.setBackground(new java.awt.Color(230, 162, 60));
        jButton7.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton7.setForeground(new java.awt.Color(0, 0, 0));
        jButton7.setText("Add");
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
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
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

    // Variables declaration
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField14;
    private javax.swing.JTextField jTextField16;
    private javax.swing.JTextField jTextField17;
    // End of variables declaration
}
