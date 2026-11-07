
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;

import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.net.URL;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.Arrays;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class Employee_Add extends javax.swing.JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Employee_Add.class.getName());

    private final EmployeeService employeeService;

    private final javax.swing.border.Border border1 =
            BorderFactory.createLineBorder(Color.BLACK, 2);

    public Employee_Add(EmployeeService employeeService) {

        if (employeeService == null) {
            throw new IllegalArgumentException(
                    "EmployeeService cannot be null."
            );
        }

        this.employeeService = employeeService;

        initComponents();

        JLabel[] labels = {
            jLabel2, jLabel4, jLabel5, jLabel6,
            jLabel7, jLabel9, jLabel10, jLabel12, jLabel13
        };

        for (JLabel lbl : labels) {

            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

            lbl.setBackground(new Color(255, 204, 0));

            lbl.setOpaque(true);

            lbl.setBorder(border1);

            lbl.setPreferredSize(new Dimension(80, 30));
        }

        // Salary filter
        ((AbstractDocument) jTextField9.getDocument())
                .setDocumentFilter(new DecimalFilter());

        // Phone number filter
        ((AbstractDocument) jTextField10.getDocument())
                .setDocumentFilter(new NumericFilter());
    }

    // =========================================================
    // ADD EMPLOYEE
    // =========================================================

    private void addEmployee() {

        char[] passwordChars = null;

        try {

            String firstName =
                    jTextField13.getText().trim();

            String lastName =
                    jTextField11.getText().trim();

            String email =
                    jTextField5.getText().trim();

            String phone =
                    jTextField10.getText().trim();

            String salaryText =
                    jTextField9.getText().trim();

            String job =
                    (String) jComboBoxJob.getSelectedItem();

            Date selectedDate =
                    jDateChooser1.getDate();

            passwordChars =
                    jTextField6.getPassword();

            String gender = null;

            if (jCheckBox1.isSelected()) {

                gender = "M";

            } else if (jCheckBox2.isSelected()) {

                gender = "F";
            }

            // Check required fields.
            if (firstName.isEmpty()
                    || lastName.isEmpty()
                    || email.isEmpty()
                    || phone.isEmpty()
                    || salaryText.isEmpty()
                    || passwordChars.length == 0
                    || selectedDate == null
                    || gender == null
                    || job == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all fields and select gender!",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Validate salary.
            double salary =
                    Double.parseDouble(salaryText);

            // Convert Date to LocalDate.
            LocalDate hireDate = selectedDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            String password =
                    new String(passwordChars);

            // Call EmployeeService.
            int employeeId = employeeService.addEmployee(
                    firstName,
                    lastName,
                    email,
                    phone,
                    gender,
                    job,
                    hireDate,
                    salary,
                    password
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Employee added successfully!\n"
                    + "Employee ID: " + employeeId,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Salary must contain a valid number.",
                    "Invalid Salary",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (RuntimeException ex) {

            LOGGER.log(
                    Level.SEVERE,
                    "Unable to add employee.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage() != null
                            ? ex.getMessage()
                            : "Error adding employee.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            if (passwordChars != null) {

                Arrays.fill(passwordChars, '\0');
            }

            jTextField6.setText("");
        }
    }

    // =========================================================
    // CLEAR FIELDS
    // =========================================================

    private void clearFields() {

        jTextField5.setText("");

        jTextField6.setText("");

        jComboBoxJob.setSelectedIndex(0);

        jTextField9.setText("");

        jTextField10.setText("");

        jTextField11.setText("");

        jTextField13.setText("");

        jCheckBox1.setSelected(false);

        jCheckBox2.setSelected(false);

        jDateChooser1.setDate(null);
    }


    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();

        jButton5 = new javax.swing.JButton();

        jLabel1 = new javax.swing.JLabel();

        jLabel2 = new javax.swing.JLabel();

        jCheckBox1 = new javax.swing.JCheckBox();

        jCheckBox2 = new javax.swing.JCheckBox();

        jDateChooser1 =
                new com.toedter.calendar.JDateChooser();

        jLabel5 = new javax.swing.JLabel();

        jLabel6 = new javax.swing.JLabel();

        jTextField5 = new javax.swing.JTextField();

        jTextField6 = new javax.swing.JPasswordField();

        jLabel4 = new javax.swing.JLabel();

        // Job: Admin or Driver only.
        jComboBoxJob = new javax.swing.JComboBox<>(
                new String[]{"Admin", "Driver"}
        );

        jLabel7 = new javax.swing.JLabel();

        jTextField9 = new javax.swing.JTextField();

        jLabel9 = new javax.swing.JLabel();

        jTextField10 = new javax.swing.JTextField();

        jLabel10 = new javax.swing.JLabel();

        jTextField11 = new javax.swing.JTextField();

        jLabel12 = new javax.swing.JLabel();

        jLabel13 = new javax.swing.JLabel();

        jTextField13 = new javax.swing.JTextField();

        jLabel8 = new javax.swing.JLabel();

        jLabel11 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(230, 162, 60));

        setOpaque(false);

        jPanel2.setBackground(
                new java.awt.Color(230, 162, 60)
        );

        jPanel2.setOpaque(false);

        jButton5.setBackground(
                new java.awt.Color(230, 162, 60)
        );

        jButton5.setFont(
                new java.awt.Font("Segoe UI", 0, 18)
        );

        jButton5.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jButton5.setText("Add");

        jButton5.addActionListener(evt ->
                jButton5ActionPerformed(evt)
        );

        jLabel1.setBackground(
                new java.awt.Color(255, 204, 153)
        );

        jLabel1.setFont(
                new java.awt.Font("Segoe UI", 0, 24)
        );

        jLabel1.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel1.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel1.setText("Add Employee");

        jLabel1.setBorder(
                javax.swing.BorderFactory.createMatteBorder(
                        2, 2, 2, 2,
                        new java.awt.Color(0, 0, 0)
                )
        );

        jLabel1.setOpaque(true);

        jLabel2.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel2.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel2.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel2.setText("Gender");

        jLabel2.setToolTipText("");

        jCheckBox1.setForeground(
                new java.awt.Color(255, 153, 0)
        );

        jCheckBox1.setText("M");

        jCheckBox1.addActionListener(evt ->
                jCheckBox1ActionPerformed(evt)
        );

        jCheckBox2.setForeground(
                new java.awt.Color(255, 153, 0)
        );

        jCheckBox2.setText("F");

        jCheckBox2.addActionListener(evt ->
                jCheckBox2ActionPerformed(evt)
        );

        jDateChooser1.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jDateChooser1.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jDateChooser1.setOpaque(false);

        jLabel5.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel5.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel5.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel5.setText("Email");

        jLabel6.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel6.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel6.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel6.setText("Password");

        jTextField5.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jTextField5.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jTextField6.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jTextField6.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jTextField6.setCaretColor(
                java.awt.Color.WHITE
        );

        jLabel4.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel4.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel4.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel4.setText("Job");

        jComboBoxJob.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jComboBoxJob.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jComboBoxJob.setFont(
                new java.awt.Font("Segoe UI", 0, 14)
        );

        jComboBoxJob.setPreferredSize(
                new java.awt.Dimension(140, 40)
        );

        jLabel7.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel7.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel7.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel7.setText("salary");

        jTextField9.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jTextField9.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jLabel9.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel9.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel9.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel9.setText("Phone Num");

        jTextField10.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jTextField10.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jLabel10.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel10.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel10.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel10.setText("Hire Date");

        jTextField11.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jTextField11.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        jLabel12.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel12.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel12.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel12.setText("First Name");

        jLabel13.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );

        jLabel13.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel13.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel13.setText("Last Name");

        jTextField13.setBackground(
                new java.awt.Color(53, 18, 15)
        );

        jTextField13.setForeground(
                new java.awt.Color(255, 240, 217)
        );

        // Preserve original image positions and appearance.
        URL femaleURL = getClass().getResource("/f1.jpg");

        if (femaleURL != null) {
            jLabel8.setIcon(new ImageIcon(femaleURL));
        }

        URL maleURL = getClass().getResource("/m1.jpg");

        if (maleURL != null) {
            jLabel11.setIcon(new ImageIcon(maleURL));
        }

     
        javax.swing.GroupLayout jPanel2Layout =
                new javax.swing.GroupLayout(jPanel2);

        jPanel2.setLayout(jPanel2Layout);

        jPanel2Layout.setHorizontalGroup(

            jPanel2Layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING
            )

            .addGroup(jPanel2Layout.createSequentialGroup()

                .addContainerGap()

                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )

                    .addGroup(
                            javax.swing.GroupLayout.Alignment.TRAILING,
                            jPanel2Layout.createSequentialGroup()

                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addComponent(
                                        jLabel12,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        140,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )

                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )
                            )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addComponent(
                                        jTextField13,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        140,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )

                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )

                                .addComponent(
                                        jDateChooser1,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        149,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )

                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                )
                            )
                        )

                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )

                            .addComponent(
                                    jLabel13,
                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )

                            .addComponent(
                                    jTextField11,
                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )
                        )
                    )

                    .addGroup(jPanel2Layout.createSequentialGroup()

                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )

                            .addComponent(
                                    jComboBoxJob,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )

                            .addComponent(
                                    jLabel4,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addComponent(
                                        jLabel5,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        140,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )

                                .addGap(109, 109, 109)

                                .addGroup(jPanel2Layout.createParallelGroup(
                                        javax.swing.GroupLayout.Alignment.LEADING
                                )

                                    .addComponent(
                                            jTextField10,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE
                                    )

                                    .addComponent(
                                            jLabel9,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE
                                    )

                                    .addComponent(
                                            jLabel10,
                                            javax.swing.GroupLayout.PREFERRED_SIZE,
                                            140,
                                            javax.swing.GroupLayout.PREFERRED_SIZE
                                    )
                                )
                            )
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
                                    jLabel7,
                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )

                            .addComponent(
                                    jTextField9,
                                    javax.swing.GroupLayout.Alignment.TRAILING,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )
                        )
                    )

                    .addGroup(jPanel2Layout.createSequentialGroup()

                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addGap(243, 243, 243)

                                .addComponent(
                                        jLabel1,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        169,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                            )

                            .addComponent(
                                    jTextField5,
                                    javax.swing.GroupLayout.PREFERRED_SIZE,
                                    140,
                                    javax.swing.GroupLayout.PREFERRED_SIZE
                            )
                        )

                        .addPreferredGap(
                                javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE
                        )

                        .addComponent(
                                jTextField6,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                140,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                    )

                    .addGroup(
                            javax.swing.GroupLayout.Alignment.TRAILING,
                            jPanel2Layout.createSequentialGroup()

                        .addGap(0, 0, Short.MAX_VALUE)

                        .addComponent(
                                jLabel6,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                140,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )
                    )
                )

                .addContainerGap()
            )

            .addGroup(jPanel2Layout.createSequentialGroup()

                .addGap(270, 270, 270)

                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )

                    .addGroup(jPanel2Layout.createSequentialGroup()

                        .addComponent(
                                jLabel2,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                101,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )

                        .addPreferredGap(
                                javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                30,
                                Short.MAX_VALUE
                        )

                        .addGroup(jPanel2Layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addComponent(jCheckBox1)

                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                                )

                                .addComponent(
                                        jLabel11,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                            )

                            .addGroup(jPanel2Layout.createSequentialGroup()

                                .addComponent(jCheckBox2)

                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.UNRELATED
                                )

                                .addComponent(
                                        jLabel8,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                            )
                        )

                        .addGap(178, 178, 178)
                    )

                    .addGroup(jPanel2Layout.createSequentialGroup()

                        .addComponent(
                                jButton5,
                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                108,
                                javax.swing.GroupLayout.PREFERRED_SIZE
                        )

                        .addContainerGap(
                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE
                        )
                    )
                )
            )
        );

        // =====================================================
        // ORIGINAL VERTICAL GROUP LAYOUT
        // Factory ID row removed.
        // =====================================================


jPanel2Layout.setVerticalGroup(

    jPanel2Layout.createParallelGroup(
            javax.swing.GroupLayout.Alignment.LEADING
    )

    // Gender section: keep its original position.
    .addGroup(jPanel2Layout.createSequentialGroup()

        .addGap(352, 352, 352)

        .addGroup(jPanel2Layout.createParallelGroup(
                javax.swing.GroupLayout.Alignment.LEADING
        )

            .addGroup(jPanel2Layout.createSequentialGroup()

                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.TRAILING
                )

                    .addComponent(jCheckBox1)

                    .addComponent(
                            jLabel11,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE
                    )
                )

                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.UNRELATED
                )

                .addGroup(jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )

                    .addComponent(
                            jLabel8,
                            javax.swing.GroupLayout.PREFERRED_SIZE,
                            40,
                            javax.swing.GroupLayout.PREFERRED_SIZE
                    )

                    .addComponent(jCheckBox2)
                )
            )

            .addGroup(jPanel2Layout.createSequentialGroup()

                .addGap(20, 20, 20)

                .addComponent(
                        jLabel2,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
            )
        )

        .addGap(108, 108, 108)
    )

    // Main form.
    .addGroup(jPanel2Layout.createSequentialGroup()

        .addContainerGap()

        .addComponent(
                jLabel1,
                javax.swing.GroupLayout.PREFERRED_SIZE,
                44,
                javax.swing.GroupLayout.PREFERRED_SIZE
        )

        .addGap(35, 35, 35)

        // Three independent columns.
        .addGroup(jPanel2Layout.createParallelGroup(
                javax.swing.GroupLayout.Alignment.LEADING
        )

            // LEFT COLUMN
            .addGroup(jPanel2Layout.createSequentialGroup()

                .addComponent(
                        jLabel5,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jTextField5,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jLabel4,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jComboBoxJob,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jLabel12,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jTextField13,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
            )

            // MIDDLE COLUMN - RAISED
            .addGroup(jPanel2Layout.createSequentialGroup()

                .addComponent(
                        jLabel9,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jTextField10,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jLabel10,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        35,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jDateChooser1,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
            )

            // RIGHT COLUMN
            .addGroup(jPanel2Layout.createSequentialGroup()

                .addComponent(
                        jLabel6,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jTextField6,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jLabel7,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jTextField9,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jLabel13,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        39,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )

                .addGap(18, 18, 18)

                .addComponent(
                        jTextField11,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        40,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
            )
        )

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

        .addGap(53, 53, 53)
    )
);


        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        this.setLayout(layout);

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

    // GENDER CHECKBOX ACTIONS

    private void jCheckBox2ActionPerformed(
            java.awt.event.ActionEvent evt) {

        if (jCheckBox2.isSelected()) {
            jCheckBox1.setSelected(false);
        }
    }

    private void jCheckBox1ActionPerformed(
            java.awt.event.ActionEvent evt) {

        if (jCheckBox1.isSelected()) {
            jCheckBox2.setSelected(false);
        }
    }

    // ADD BUTTON ACTION

    private void jButton5ActionPerformed(
            java.awt.event.ActionEvent evt) {

        addEmployee();
    }

    // =========================================================
    // NUMERIC FILTER
    // =========================================================

    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String text,
                AttributeSet attr)
                throws BadLocationException {

            if (text != null && text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attr);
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

            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // DECIMAL FILTER

    private static class DecimalFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String text,
                AttributeSet attr)
                throws BadLocationException {

            if (text == null) {
                return;
            }

            String oldValue = fb.getDocument().getText(
                    0,
                    fb.getDocument().getLength()
            );

            String newValue =
                    oldValue.substring(0, offset)
                    + text
                    + oldValue.substring(offset);

            if (newValue.matches("[0-9]*\\.?[0-9]*")) {
                super.insertString(fb, offset, text, attr);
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

            if (text == null) {
                text = "";
            }

            String oldValue = fb.getDocument().getText(
                    0,
                    fb.getDocument().getLength()
            );

            String newValue =
                    oldValue.substring(0, offset)
                    + text
                    + oldValue.substring(offset + length);

            if (newValue.matches("[0-9]*\\.?[0-9]*")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // VARIABLES DECLARATION

    private javax.swing.JButton jButton5;

    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;

    private com.toedter.calendar.JDateChooser jDateChooser1;

    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;

    private javax.swing.JPanel jPanel2;

    private javax.swing.JTextField jTextField5;
    private javax.swing.JPasswordField jTextField6;
    private javax.swing.JTextField jTextField9;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JTextField jTextField13;

    private javax.swing.JComboBox<String> jComboBoxJob;
}
