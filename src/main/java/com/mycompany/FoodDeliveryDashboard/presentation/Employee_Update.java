
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Employee Update
 */
public class Employee_Update extends JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Employee_Update.class.getName());

    private final EmployeeService employeeService;

    private final Border border2 =
            BorderFactory.createLineBorder(Color.BLACK, 2);

    public Employee_Update(EmployeeService employeeService) {

        if (employeeService == null) {
            throw new IllegalArgumentException(
                    "EmployeeService cannot be null."
            );
        }

        this.employeeService = employeeService;

        initComponents();
        configureLabels();
        configureFields();
        configureFilters();
    }

    // LABEL CONFIGURATION

    private void configureLabels() {

        JLabel[] labels = {
            jLabel3, jLabel4, jLabel11, jLabel12,
            jLabel5, jLabel6, jLabel7, jLabel10, jLabel13
        };

        for (JLabel lbl : labels) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setBackground(new Color(255, 204, 0));
            lbl.setOpaque(true);
            lbl.setBorder(border2);
            lbl.setPreferredSize(new Dimension(80, 30));
        }
    }

    // FIELD CONFIGURATION

    private void configureFields() {

        JTextField[] fields = {
            jTextField4, jTextField5, jTextField7,
            jTextField9, jTextField11, jTextField12
        };

        for (JTextField field : fields) {
            field.setBackground(new Color(53, 18, 15));
            field.setForeground(new Color(255, 240, 217));
        }

        jTextField6.setBackground(new Color(53, 18, 15));
        jTextField6.setForeground(new Color(255, 240, 217));

        jComboBoxJob.setBackground(new Color(53, 18, 15));
        jComboBoxJob.setForeground(new Color(255, 240, 217));
    }

    // DOCUMENT FILTERS

    private void configureFilters() {

        ((AbstractDocument) jTextField4.getDocument())
                .setDocumentFilter(new NumericFilter());

        ((AbstractDocument) jTextField12.getDocument())
                .setDocumentFilter(new NumericFilter());

        ((AbstractDocument) jTextField11.getDocument())
                .setDocumentFilter(new DecimalFilter());
    }

    // NUMERIC FILTER

    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset,
                String text, AttributeSet attributes)
                throws BadLocationException {

            if (text == null || text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attributes);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length,
                String text, AttributeSet attributes)
                throws BadLocationException {

            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attributes);
            }
        }
    }

    // DECIMAL FILTER

    private static class DecimalFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset,
                String text, AttributeSet attributes)
                throws BadLocationException {

            if (text == null) return;

            String oldValue = fb.getDocument().getText(
                    0, fb.getDocument().getLength()
            );

            String newValue = oldValue.substring(0, offset)
                    + text + oldValue.substring(offset);

            if (newValue.matches("[0-9]*\\.?[0-9]*")) {
                super.insertString(fb, offset, text, attributes);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length,
                String text, AttributeSet attributes)
                throws BadLocationException {

            if (text == null) text = "";

            String oldValue = fb.getDocument().getText(
                    0, fb.getDocument().getLength()
            );

            String newValue = oldValue.substring(0, offset)
                    + text + oldValue.substring(offset + length);

            if (newValue.matches("[0-9]*\\.?[0-9]*")) {
                super.replace(fb, offset, length, text, attributes);
            }
        }
    }

    // UPDATE EMPLOYEE

    private void updateEmployee() {

        char[] passwordChars = null;

        try {

            String employeeIdText = jTextField4.getText().trim();
            String email = jTextField5.getText().trim();
            String firstName = jTextField7.getText().trim();
            String lastName = jTextField9.getText().trim();
            String salaryText = jTextField11.getText().trim();
            String phone = jTextField12.getText().trim();

            String job = (String) jComboBoxJob.getSelectedItem();

            Date selectedHireDate = jDateChooser1.getDate();

            passwordChars = jTextField6.getPassword();

            if (employeeIdText.isEmpty()
                    || email.isEmpty()
                    || firstName.isEmpty()
                    || lastName.isEmpty()
                    || salaryText.isEmpty()
                    || phone.isEmpty()
                    || job == null
                    || selectedHireDate == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "All fields must be filled except Password.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int employeeId = Integer.parseInt(employeeIdText);
            double salary = Double.parseDouble(salaryText);

            if (employeeId <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Employee ID must be greater than zero.",
                        "Invalid Employee ID",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!Double.isFinite(salary) || salary < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid salary.",
                        "Invalid Salary",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Convert Date to LocalDate.

            LocalDate hireDate = selectedHireDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate minimumDate = LocalDate.of(1900, 1, 1);
            LocalDate today = LocalDate.now();

            if (hireDate.isBefore(minimumDate)
                    || hireDate.isAfter(today)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid hire date!\n"
                        + "Date must be between 01-01-1900 and today.",
                        "Date Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Empty password means keep the existing password.

            String newPassword = passwordChars.length == 0
                    ? null
                    : new String(passwordChars);

            employeeService.updateEmployee(
                    employeeId,
                    firstName,
                    lastName,
                    email,
                    phone,
                    job,
                    hireDate,
                    salary,
                    newPassword
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Employee updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            jTextField6.setText("");

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Employee ID and Salary must contain valid numbers.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (RuntimeException ex) {

            LOGGER.log(Level.SEVERE, "Error updating employee.", ex);

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage() == null
                            ? "An unexpected error occurred."
                            : ex.getMessage(),
                    "Update Employee Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            if (passwordChars != null) {
                Arrays.fill(passwordChars, '\0');
            }

            jTextField6.setText("");
        }
    }

    // INITIALIZE COMPONENTS

    /** Builds the visual layout of this panel. */
        private void initComponents() {

        
        jPanel2 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JPasswordField();
        jLabel12 = new javax.swing.JLabel();
        jComboBoxJob = new javax.swing.JComboBox<>(new String[] { "Admin", "Driver" });
        jComboBoxJob.setBackground(new java.awt.Color(53, 18, 15));
        jComboBoxJob.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jComboBoxJob.setForeground(new java.awt.Color(255, 240, 217));
        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Job");
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jTextField9 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jTextField11 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jTextField12 = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jButton7 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();

        setBackground(null);
        setForeground(null);
        setOpaque(false);

        jPanel2.setForeground(null);
        jPanel2.setOpaque(false);

        jButton5.setBackground(new java.awt.Color(230, 162, 60));
        jButton5.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton5.setForeground(new java.awt.Color(0, 0, 0));
        jButton5.setText("Update");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jLabel1.setBackground(new java.awt.Color(255, 204, 153));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Update Employee");
        jLabel1.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        jLabel1.setOpaque(true);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Employee ID");

        jDateChooser1.setBackground(new java.awt.Color(105, 90, 80));
        jDateChooser1.setForeground(new java.awt.Color(255, 240, 217));
        jDateChooser1.setOpaque(false);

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

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("Hire Date");

        jTextField11.setBackground(new java.awt.Color(53, 18, 15));
        jTextField11.setForeground(new java.awt.Color(255, 240, 217));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Phone Num");

        jTextField12.setBackground(new java.awt.Color(53, 18, 15));
        jTextField12.setForeground(new java.awt.Color(255, 240, 217));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 20));
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Salary");

        jButton7.setBackground(new java.awt.Color(230, 162, 60));
        jButton7.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton7.setForeground(new java.awt.Color(0, 0, 0));
        jButton7.setText("Load");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jButton6.setBackground(new java.awt.Color(230, 162, 60));
        jButton6.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton6.setForeground(new java.awt.Color(0, 0, 0));
        jButton6.setText("Clear");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(213, 213, 213)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE))
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jComboBoxJob, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBoxJob, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
    }

    // UPDATE BUTTON ACTION

    private void jButton5ActionPerformed(
            java.awt.event.ActionEvent evt) {

        updateEmployee();
    }

    // VARIABLES

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {
        clearFields();
    }

    /** Loads the employee whose ID is typed in the ID field into the form. */
    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {

        String idText = jTextField4.getText().trim();

        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Employee ID first.");
            return;
        }

        try {
            int employeeId = Integer.parseInt(idText);

            java.util.List<com.mycompany.FoodDeliveryDashboard.application.dto.EmployeeDTO> result =
                    employeeService.searchEmployees(employeeId, null, null, null, null, null);

            if (result == null || result.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Employee ID not found.");
                return;
            }

            com.mycompany.FoodDeliveryDashboard.application.dto.EmployeeDTO employee = result.get(0);

            jTextField5.setText(employee.getEmail());
            jTextField12.setText(employee.getPhone());
            jTextField7.setText(employee.getFirstName());
            jTextField9.setText(employee.getLastName());
            jTextField11.setText(String.valueOf(employee.getSalary()));
            jTextField6.setText("");

            jComboBoxJob.setSelectedItem(
                    "driver".equalsIgnoreCase(employee.getJob()) ? "Driver" : "Admin");

            if (employee.getHireDate() != null) {
                jDateChooser1.setDate(Date.from(
                        employee.getHireDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Employee ID.");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Error loading employee.", ex);
            JOptionPane.showMessageDialog(this, "Error loading employee: " + ex.getMessage());
        }
    }

    private void clearFields() {
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField7.setText("");
        jTextField9.setText("");
        jTextField11.setText("");
        jTextField12.setText("");
        jComboBoxJob.setSelectedIndex(0);
        jDateChooser1.setDate(null);
    }

    // Variables declaration - do not modify
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JPasswordField jTextField6;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JComboBox<String> jComboBoxJob;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField9;
    // End of variables declaration
}
