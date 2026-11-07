
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.CustomerDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;

import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.border.Border;

public class Customer_Update extends JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Customer_Update.class.getName());

    private final CustomerService customerService;

    Border border2 = BorderFactory.createLineBorder(Color.BLACK, 2);

    public Customer_Update(CustomerService customerService) {

        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.customerService = customerService;

        initComponents();

        JLabel[] labels = {
            jLabel3, jLabel4, jLabel5, jLabel6, jLabel7, jLabel9
        };

        for (JLabel lbl : labels) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setBackground(new Color(255, 204, 0));
            lbl.setOpaque(true);
            lbl.setBorder(border2);
            lbl.setPreferredSize(new Dimension(80, 30));
        }

        NumericDocumentFilter filter = new NumericDocumentFilter();

        ((AbstractDocument) jTextField4.getDocument())
                .setDocumentFilter(filter);

        ((AbstractDocument) jTextField10.getDocument())
                .setDocumentFilter(filter);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JPasswordField();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jTextField9 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jTextField10 = new javax.swing.JTextField();

        setOpaque(false);

        jPanel2.setForeground(new java.awt.Color(255, 255, 51));
        jPanel2.setOpaque(false);

        jButton5.setBackground(new java.awt.Color(230, 162, 60));
        jButton5.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton5.setForeground(new java.awt.Color(0, 0, 0));
        jButton5.setText("Update");
        jButton5.addActionListener(evt -> jButton5ActionPerformed(evt));

        jLabel1.setBackground(new java.awt.Color(255, 204, 153));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Update Customer");
        jLabel1.setBorder(javax.swing.BorderFactory.createMatteBorder(
                2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        jLabel1.setOpaque(true);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Customer ID");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Email");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Password");

        jTextField4.setBackground(new java.awt.Color(53, 18, 15));
        jTextField4.setForeground(new java.awt.Color(255, 240, 217));

        jTextField5.setBackground(new java.awt.Color(53, 18, 15));
        jTextField5.setForeground(new java.awt.Color(255, 240, 217));

        jTextField6.setBackground(new java.awt.Color(53, 18, 15));
        jTextField6.setForeground(new java.awt.Color(255, 240, 217));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("First Name");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Last Name");

        jTextField7.setBackground(new java.awt.Color(53, 18, 15));
        jTextField7.setForeground(new java.awt.Color(255, 240, 217));

        jTextField9.setBackground(new java.awt.Color(53, 18, 15));
        jTextField9.setForeground(new java.awt.Color(255, 240, 217));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Phone Num");

        jTextField10.setBackground(new java.awt.Color(53, 18, 15));
        jTextField10.setForeground(new java.awt.Color(255, 240, 217));

        javax.swing.GroupLayout jPanel2Layout =
                new javax.swing.GroupLayout(jPanel2);

        jPanel2.setLayout(jPanel2Layout);

        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(229, 229, 229)
                        .addComponent(jLabel1,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                202,
                                javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 223, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextField4,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField7,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(jTextField10,
                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                140,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(106, 106, 106)
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jButton5,
                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                108,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                                            jPanel2Layout.createSequentialGroup()
                                        .addGap(0, 0, Short.MAX_VALUE)
                                        .addGroup(jPanel2Layout.createParallelGroup(
                                                javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jTextField9,
                                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                                    140,
                                                    javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel7,
                                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                                    140,
                                                    javax.swing.GroupLayout.PREFERRED_SIZE)))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField6,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel5,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextField5,
                                            javax.swing.GroupLayout.Alignment.TRAILING,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap())
        );

        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        44,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            39,
                            javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            39,
                            javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField4,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField7,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                        45,
                        Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            39,
                            javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            39,
                            javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField6,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField5,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(68, 68, 68)
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            39,
                            javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            39,
                            javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField10,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField9,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(55, 55, 55)
                .addComponent(jButton5,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        42,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        this.setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    Short.MAX_VALUE)
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE,
                    Short.MAX_VALUE)
        );
    }

  private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {

    char[] passwordChars = null;

    try {
        String firstName = jTextField7.getText().trim();
        String lastName = jTextField9.getText().trim();
        String email = jTextField5.getText().trim();
        String phone = jTextField10.getText().trim();
        String customerIdStr = jTextField4.getText().trim();

        passwordChars = jTextField6.getPassword();
        String password = new String(passwordChars);

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || customerIdStr.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "All fields except Password must be filled!"
            );
            return;
        }

        int customerId = Integer.parseInt(customerIdStr);

        // Retrieve the existing customer.
        List<CustomerDTO> customers =
                customerService.searchCustomers(
                        customerId, null, null, null, null
                );

        if (customers == null || customers.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Customer ID not found."
            );
            return;
        }

        // Preserve the existing value without displaying or editing it.
        String existingGender = customers.get(0).getGender();

        customerService.updateCustomer(
                customerId,
                firstName,
                lastName,
                email,
                phone,
                existingGender,
                password
        );

        JOptionPane.showMessageDialog(
                this,
                "Customer updated successfully!"
        );

        jTextField6.setText("");

    } catch (NumberFormatException nfe) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a valid Customer ID!"
        );

    } catch (Exception e) {

        LOGGER.log(Level.SEVERE, "Error updating customer.", e);

        JOptionPane.showMessageDialog(
                this,
                "Error updating Customer: " + e.getMessage()
        );

    } finally {
        if (passwordChars != null) {
            Arrays.fill(passwordChars, '\0');
        }
    }
}
    private static class NumericDocumentFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String string,
                AttributeSet attr) throws BadLocationException {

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
                AttributeSet attrs) throws BadLocationException {

            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // Variables declaration
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private JPasswordField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField9;
}
