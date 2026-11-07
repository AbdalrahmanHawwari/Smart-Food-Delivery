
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

        jPasswordField6.setBackground(new Color(53, 18, 15));
        jPasswordField6.setForeground(new Color(255, 240, 217));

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

            passwordChars = jPasswordField6.getPassword();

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

            jPasswordField6.setText("");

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

            jPasswordField6.setText("");
        }
    }

    // INITIALIZE COMPONENTS

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel2 = new JPanel();

        jButton5 = new JButton();

        jLabel1 = new JLabel();
        jLabel3 = new JLabel();
        jLabel4 = new JLabel();
        jLabel5 = new JLabel();
        jLabel6 = new JLabel();
        jLabel7 = new JLabel();
        jLabel10 = new JLabel();
        jLabel11 = new JLabel();
        jLabel12 = new JLabel();
        jLabel13 = new JLabel();

        jDateChooser1 = new com.toedter.calendar.JDateChooser();

        jTextField4 = new JTextField();
        jTextField5 = new JTextField();
        jPasswordField6 = new JPasswordField();
        jTextField7 = new JTextField();
        jTextField9 = new JTextField();
        jTextField11 = new JTextField();
        jTextField12 = new JTextField();

        jComboBoxJob = new JComboBox<>(
                new String[]{"Admin", "Driver"}
        );

        setBackground(null);
        setForeground(null);
        setOpaque(false);

        jPanel2.setForeground(null);
        jPanel2.setOpaque(false);

        // BUTTON

        jButton5.setBackground(new Color(230, 162, 60));
        jButton5.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton5.setForeground(Color.BLACK);
        jButton5.setText("Update");

        jButton5.addActionListener(evt -> updateEmployee());

        // TITLE

        jLabel1.setBackground(new Color(255, 204, 153));
        jLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel1.setForeground(Color.BLACK);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setText("Update Employee");
        jLabel1.setBorder(BorderFactory.createMatteBorder(
                2, 2, 2, 2, Color.BLACK
        ));
        jLabel1.setOpaque(true);

        // EMPLOYEE ID

        jLabel3.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel3.setForeground(Color.BLACK);
        jLabel3.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel3.setText("Employee ID");

        // EMAIL

        jLabel5.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel5.setForeground(Color.BLACK);
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setText("Email");

        // PASSWORD

        jLabel6.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel6.setForeground(Color.BLACK);
        jLabel6.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel6.setText("Password");

        // FIRST NAME

        jLabel4.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel4.setForeground(Color.BLACK);
        jLabel4.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel4.setText("First Name");

        // LAST NAME

        jLabel7.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel7.setForeground(Color.BLACK);
        jLabel7.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel7.setText("Last Name");

        // PHONE

        jLabel11.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel11.setForeground(Color.BLACK);
        jLabel11.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel11.setText("Phone Num");

        // JOB

        jLabel12.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel12.setForeground(Color.BLACK);
        jLabel12.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel12.setText("Job");

        // SALARY

        jLabel13.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel13.setForeground(Color.BLACK);
        jLabel13.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel13.setText("Salary");

        // HIRE DATE

        jLabel10.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        jLabel10.setForeground(Color.BLACK);
        jLabel10.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel10.setText("Hire Date");

        // DATE CHOOSER

        jDateChooser1.setBackground(new Color(105, 90, 80));
        jDateChooser1.setForeground(new Color(255, 240, 217));
        jDateChooser1.setOpaque(false);

        // TEXT FIELDS COLORS

        JTextField[] fields = {
            jTextField4, jTextField5, jTextField7,
            jTextField9, jTextField11, jTextField12
        };

        for (JTextField field : fields) {
            field.setBackground(new Color(53, 18, 15));
            field.setForeground(new Color(255, 240, 217));
        }

        jPasswordField6.setBackground(new Color(53, 18, 15));
        jPasswordField6.setForeground(new Color(255, 240, 217));

        // JOB OPTIONS

        jComboBoxJob.setBackground(new Color(53, 18, 15));
        jComboBoxJob.setForeground(new Color(255, 240, 217));
        jComboBoxJob.setPreferredSize(new Dimension(140, 40));

        // ORIGINAL GROUP LAYOUT

        javax.swing.GroupLayout jPanel2Layout =
                new javax.swing.GroupLayout(jPanel2);

        jPanel2.setLayout(jPanel2Layout);

        // HORIZONTAL GROUP

        jPanel2Layout.setHorizontalGroup(

            jPanel2Layout.createParallelGroup(
                    GroupLayout.Alignment.LEADING
            )

            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.LEADING
                )

                    .addGroup(jPanel2Layout.createSequentialGroup()

                        .addGroup(jPanel2Layout.createParallelGroup(
                                GroupLayout.Alignment.LEADING, false
                        )

                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel3, 140, 140, 140)
                                .addPreferredGap(
                                        LayoutStyle.ComponentPlacement.RELATED,
                                        GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )
                                .addComponent(jLabel5, 140, 140, 140)
                            )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addGroup(jPanel2Layout.createParallelGroup(
                                        GroupLayout.Alignment.LEADING
                                )
                                    .addComponent(jTextField4, 140, 140, 140)
                                    .addComponent(jLabel4, 140, 140, 140)
                                    .addComponent(jTextField7, 140, 140, 140)
                                    .addComponent(jLabel12, 140, 140, 140)
                                    .addComponent(jComboBoxJob, 140, 140, 140)
                                )

                                .addGap(111, 111, 111)

                                .addGroup(jPanel2Layout.createParallelGroup(
                                        GroupLayout.Alignment.LEADING
                                )
                                    .addComponent(jDateChooser1, 140, 140, 140)
                                    .addComponent(jLabel10, 140, 140, 140)
                                    .addComponent(jTextField12, 140, 140, 140)
                                    .addComponent(jLabel11, 140, 140, 140)
                                    .addComponent(jTextField5, 140, 140, 140)
                                )
                            )
                        )

                        .addPreferredGap(
                                LayoutStyle.ComponentPlacement.RELATED,
                                117,
                                Short.MAX_VALUE
                        )

                        .addGroup(jPanel2Layout.createParallelGroup(
                                GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jTextField9,
                                    GroupLayout.Alignment.TRAILING, 140, 140, 140)
                            .addComponent(jPasswordField6,
                                    GroupLayout.Alignment.TRAILING, 140, 140, 140)
                            .addComponent(jLabel6,
                                    GroupLayout.Alignment.TRAILING, 140, 140, 140)
                            .addComponent(jTextField11,
                                    GroupLayout.Alignment.TRAILING, 140, 140, 140)
                            .addComponent(jLabel13,
                                    GroupLayout.Alignment.TRAILING, 140, 140, 140)
                            .addComponent(jLabel7,
                                    GroupLayout.Alignment.TRAILING, 140, 140, 140)
                        )
                    )

                    // UPDATE BUTTON

                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(252, 252, 252)
                        .addComponent(jButton5, 108, 108, 108)
                        .addGap(0, 0, Short.MAX_VALUE)
                    )
                )

                .addContainerGap()
            )

            // TITLE

            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(227, 227, 227)
                .addComponent(jLabel1, 203, 203, 203)
                .addContainerGap(
                        GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
            )
        );

        // VERTICAL GROUP

        jPanel2Layout.setVerticalGroup(

            jPanel2Layout.createParallelGroup(
                    GroupLayout.Alignment.LEADING
            )

            .addGroup(jPanel2Layout.createSequentialGroup()

                .addContainerGap()

                .addComponent(jLabel1, 44, 44, 44)

                .addGap(35, 35, 35)

                // FIRST ROW

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jLabel3, 39, 39, 39)
                    .addComponent(jLabel5, 39, 39, 39)
                    .addComponent(jLabel6, 39, 39, 39)
                )

                .addGap(18, 18, 18)

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jTextField4, 40, 40, 40)
                    .addComponent(jPasswordField6, 40, 40, 40)
                    .addComponent(jTextField5, 40, 40, 40)
                )

                .addGap(18, 18, 18)

                // SECOND ROW

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jLabel4, 39, 39, 39)
                    .addComponent(jLabel7, 39, 39, 39)
                    .addComponent(jLabel11, 39, 39, 39)
                )

                .addGap(18, 18, 18)

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jTextField9, 40, 40, 40)
                    .addComponent(jTextField7, 40, 40, 40)
                    .addComponent(jTextField12, 40, 40, 40)
                )

                .addGap(18, 18, 18)

                // THIRD ROW LABELS:
                // JOB - HIRE DATE - SALARY

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jLabel12, 39, 39, 39)
                    .addComponent(jLabel10, 39, 39, 39)
                    .addComponent(jLabel13, 39, 39, 39)
                )

                .addGap(18, 18, 18)

                // THIRD ROW FIELDS:
                // JOB - HIRE DATE - SALARY

                .addGroup(jPanel2Layout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jComboBoxJob, 40, 40, 40)
                    .addComponent(jDateChooser1, 40, 40, 40)
                    .addComponent(jTextField11, 40, 40, 40)
                )

                // BUTTON AT THE BOTTOM

                .addPreferredGap(
                        LayoutStyle.ComponentPlacement.RELATED,
                        55,
                        Short.MAX_VALUE
                )

                .addComponent(jButton5, 42, 42, 42)

                .addGap(24, 24, 24)
            )
        );

        // OUTER LAYOUT

        GroupLayout layout = new GroupLayout(this);
        this.setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(
                        jPanel2,
                        GroupLayout.DEFAULT_SIZE,
                        GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addComponent(
                        jPanel2,
                        GroupLayout.DEFAULT_SIZE,
                        GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
        );
    }

    // UPDATE BUTTON ACTION

    private void jButton5ActionPerformed(
            java.awt.event.ActionEvent evt) {

        updateEmployee();
    }

    // VARIABLES

    private JButton jButton5;

    private com.toedter.calendar.JDateChooser jDateChooser1;

    private JLabel jLabel1;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel6;
    private JLabel jLabel7;
    private JLabel jLabel10;
    private JLabel jLabel11;
    private JLabel jLabel12;
    private JLabel jLabel13;

    private JPanel jPanel2;

    private JTextField jTextField4;
    private JTextField jTextField5;
    private JTextField jTextField7;
    private JTextField jTextField9;
    private JTextField jTextField11;
    private JTextField jTextField12;

    private JPasswordField jPasswordField6;

    private JComboBox<String> jComboBoxJob;
}

