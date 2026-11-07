
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.EmployeeDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;

import java.awt.Color;
import java.awt.Component;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author HP
 */
public class Employee_Display extends javax.swing.JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Employee_Display.class.getName());

    private final EmployeeService employeeService;

    public Employee_Display(EmployeeService employeeService) {

        if (employeeService == null) {
            throw new IllegalArgumentException(
                    "EmployeeService cannot be null."
            );
        }

        this.employeeService = employeeService;

        initComponents();

        configureTable();

        refreshEmployeeData();
    }

    // CONFIGURE TABLE

    private void configureTable() {

        jTable1.setAutoResizeMode(
                javax.swing.JTable.AUTO_RESIZE_OFF
        );

        jTable1.getTableHeader().setReorderingAllowed(false);

        // Original column widths, excluding Password and Factories.

        int[] widths = {
            70,   // Employee ID
            70,   // First Name
            70,   // Last Name
            170,  // Email
            100,  // Phone
            100,  // Job
            100,  // Hire Date
            90,   // Salary
            50,   // Gender
            60    // Status
        };

        for (int i = 0; i < widths.length; i++) {

            jTable1.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);

            jTable1.getColumnModel()
                    .getColumn(i)
                    .setResizable(false);
        }

        jTable1.setDefaultRenderer(
                Object.class,
                new EmployeeStatusRenderer()
        );
    }

    // REFRESH EMPLOYEES DATA

    public void refreshEmployeeData() {

        DefaultTableModel model =
                (DefaultTableModel) jTable1.getModel();

        model.setRowCount(0);

        try {

            List<EmployeeDTO> employees =
                    employeeService.getAllEmployees();

            if (employees == null) {

                throw new IllegalStateException(
                        "Employee service returned a null result."
                );
            }

            for (EmployeeDTO employee : employees) {

                Object[] row = new Object[10];

                row[0] = employee.getEmployeeId();
                row[1] = employee.getFirstName();
                row[2] = employee.getLastName();
                row[3] = employee.getEmail();
                row[4] = employee.getPhone();
                row[5] = employee.getJob();
                row[6] = employee.getHireDate();
                row[7] = employee.getSalary();
                row[8] = employee.getGender();
                row[9] = employee.getStatus();

                model.addRow(row);
            }

        } catch (RuntimeException ex) {

            LOGGER.log(
                    Level.SEVERE,
                    "Unable to load employees data.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load employees.\n"
                    + getErrorMessage(ex),
                    "Employee Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        jTable1.revalidate();
        jTable1.repaint();
    }

    // GET ERROR MESSAGE

    private String getErrorMessage(Throwable ex) {

        Throwable current = ex;

        while (current.getCause() != null) {
            current = current.getCause();
        }

        String message = current.getMessage();

        return message == null || message.trim().isEmpty()
                ? "An unexpected error occurred."
                : message;
    }

    // GET TABLE

    public JTable getEmployeeTable() {
        return jTable1;
    }

    // STATUS RENDERER

    private static class EmployeeStatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            Component component =
                    super.getTableCellRendererComponent(
                            table,
                            value,
                            isSelected,
                            hasFocus,
                            row,
                            column
                    );

            Object statusValue =
                    table.getModel().getValueAt(row, 9);

            String status = statusValue == null
                    ? ""
                    : statusValue.toString();

            if (isSelected) {

                component.setBackground(
                        new Color(180, 180, 255)
                );

            } else if ("inactive".equalsIgnoreCase(status)) {

                component.setBackground(
                        new Color(255, 200, 200)
                );

            } else if ("active".equalsIgnoreCase(status)) {

                component.setBackground(
                        new Color(200, 255, 200)
                );

            } else {

                component.setBackground(Color.WHITE);
            }

            return component;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        jComboBox1.setModel(
                new javax.swing.DefaultComboBoxModel<>(
                        new String[]{
                            "Item 1",
                            "Item 2",
                            "Item 3",
                            "Item 4"
                        }
                )
        );

        setBackground(null);
        setForeground(null);
        setOpaque(false);

        jLabel1.setBackground(new java.awt.Color(255, 204, 153));

        jLabel1.setFont(
                new java.awt.Font("Segoe UI", 0, 24)
        );

        jLabel1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel1.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel1.setText("View");

        jLabel1.setBorder(
                javax.swing.BorderFactory.createMatteBorder(
                        2, 2, 2, 2,
                        new java.awt.Color(0, 0, 0)
                )
        );

        jLabel1.setOpaque(true);

        jScrollPane2.setOpaque(false);

        jTable1.setModel(
                new javax.swing.table.DefaultTableModel(
                        new Object[][]{
                            {null, null, null, null, null, null, null, null, null, null},
                            {null, null, null, null, null, null, null, null, null, null},
                            {null, null, null, null, null, null, null, null, null, null},
                            {null, null, null, null, null, null, null, null, null, null}
                        },
                        new String[]{
                            "Employee ID",
                            "FirstName ",
                            "LastName ",
                            "Email",
                            "Phone",
                            "Job",
                            "HireDate",
                            "Salary",
                            "Gender",
                            "Status"
                        }
                ) {

                    boolean[] canEdit = new boolean[]{
                        false, false, false, false, false,
                        false, false, false, false, false
                    };

                    @Override
                    public boolean isCellEditable(
                            int rowIndex,
                            int columnIndex) {

                        return canEdit[columnIndex];
                    }
                }
        );

        jTable1.setAutoResizeMode(
                javax.swing.JTable.AUTO_RESIZE_OFF
        );

        jScrollPane2.setViewportView(jTable1);

        if (jTable1.getColumnModel().getColumnCount() > 0) {

            jTable1.getColumnModel().getColumn(0).setResizable(false);
            jTable1.getColumnModel().getColumn(1).setResizable(false);
            jTable1.getColumnModel().getColumn(2).setResizable(false);
            jTable1.getColumnModel().getColumn(3).setResizable(false);
            jTable1.getColumnModel().getColumn(4).setResizable(false);
            jTable1.getColumnModel().getColumn(5).setResizable(false);
            jTable1.getColumnModel().getColumn(6).setResizable(false);
            jTable1.getColumnModel().getColumn(7).setResizable(false);
            jTable1.getColumnModel().getColumn(8).setResizable(false);
            jTable1.getColumnModel().getColumn(9).setResizable(false);
        }

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        this.setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING
            )
            .addGroup(layout.createSequentialGroup()
                .addGap(255, 255, 255)
                .addComponent(
                        jLabel1,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        150,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
                .addContainerGap(
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
            )
            .addGroup(
                javax.swing.GroupLayout.Alignment.TRAILING,
                layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(
                            jScrollPane2,
                            javax.swing.GroupLayout.DEFAULT_SIZE,
                            648,
                            Short.MAX_VALUE
                    )
                    .addContainerGap()
            )
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(
                    javax.swing.GroupLayout.Alignment.LEADING
            )
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(
                        jLabel1,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        50,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
                .addGap(31, 31, 31)
                .addComponent(
                        jScrollPane2,
                        javax.swing.GroupLayout.PREFERRED_SIZE,
                        504,
                        javax.swing.GroupLayout.PREFERRED_SIZE
                )
                .addContainerGap(
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
            )
        );
    }
    // </editor-fold>

    // Variables declaration - do not modify

    private javax.swing.JComboBox<String> jComboBox1;

    private javax.swing.JLabel jLabel1;

    private javax.swing.JScrollPane jScrollPane2;

    private javax.swing.JTable jTable1;

    // End of variables declaration
}
