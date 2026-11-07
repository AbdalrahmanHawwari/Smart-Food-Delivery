
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.EmployeeDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Employee Search
 */
public class Employee_Search extends JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Employee_Search.class.getName());

    private final EmployeeService employeeService;
    private final Border border =
            BorderFactory.createLineBorder(Color.BLACK, 2);

    public Employee_Search(EmployeeService employeeService) {

        if (employeeService == null) {
            throw new IllegalArgumentException("EmployeeService cannot be null.");
        }

        this.employeeService = employeeService;

        initComponents();
        configureLabels();
        configureFilters();
        configureTable();
        configureActions();
    }

    // LABELS

    private void configureLabels() {

        JLabel[] labels = {
            jLabel1, jLabel2, jLabel3, jLabel4, jLabel11
        };

        for (JLabel label : labels) {
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            label.setBackground(new Color(255, 204, 0));
            label.setOpaque(true);
            label.setBorder(border);
            label.setPreferredSize(new Dimension(80, 30));
        }
    }

    // FILTERS

    private void configureFilters() {
        ((AbstractDocument) jTextField25.getDocument())
                .setDocumentFilter(new NumericFilter());
    }

    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset,
                String text, AttributeSet attr) throws BadLocationException {

            if (text == null || text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length,
                String text, AttributeSet attr) throws BadLocationException {

            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attr);
            }
        }
    }

    // TABLE

    private void configureTable() {

        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable1.getTableHeader().setReorderingAllowed(false);

        int[] widths = {70, 70, 70, 170, 100, 100, 100, 90, 50, 70};

        for (int i = 0; i < widths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            jTable1.getColumnModel().getColumn(i).setResizable(false);
        }

        jTable1.setDefaultRenderer(Object.class, new EmployeeStatusRenderer());
    }

    // ACTIONS

    private void configureActions() {
        jButton9.addActionListener(e -> performSearch());
        jButton1.addActionListener(e -> deleteSelectedEmployee());
        jButton2.addActionListener(e -> deactivateSelectedEmployee());
        jButton3.addActionListener(e -> reactivateSelectedEmployee());
    }

    // SEARCH

    private void performSearch() {

        boolean hasCriteria =
                !jTextField25.getText().trim().isEmpty()
                || !jTextField26.getText().trim().isEmpty()
                || !jTextField27.getText().trim().isEmpty()
                || !jTextField28.getText().trim().isEmpty()
                || !jTextField29.getText().trim().isEmpty()
                || jCheckBox1.isSelected()
                || jCheckBox2.isSelected();

        if (!hasCriteria) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill at least one field or select a status!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        loadEmployees(getSelectedStatus());
    }

    private String getSelectedStatus() {

        if (jCheckBox1.isSelected() && !jCheckBox2.isSelected()) {
            return "active";
        }

        if (!jCheckBox1.isSelected() && jCheckBox2.isSelected()) {
            return "inactive";
        }

        return null;
    }

    private void loadEmployees(String status) {

        try {
            String idText = jTextField25.getText().trim();
            Integer employeeId = idText.isEmpty()
                    ? null : Integer.parseInt(idText);

            List<EmployeeDTO> employees =
                    employeeService.searchEmployees(
                            employeeId,
                            jTextField27.getText().trim(),
                            jTextField28.getText().trim(),
                            jTextField26.getText().trim(),
                            jTextField29.getText().trim(),
                            status
                    );

            if (employees == null) {
                throw new IllegalStateException(
                        "Employee service returned null."
                );
            }

            DefaultTableModel model =
                    (DefaultTableModel) jTable1.getModel();

            model.setRowCount(0);

            for (EmployeeDTO e : employees) {
                model.addRow(new Object[]{
                    e.getEmployeeId(),
                    e.getFirstName(),
                    e.getLastName(),
                    e.getEmail(),
                    e.getPhone(),
                    e.getJob(),
                    e.getHireDate(),
                    e.getSalary(),
                    e.getGender(),
                    e.getStatus()
                });
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Employee ID must be a valid number.",
                    "Invalid ID",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Employee search failed.", ex);

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DELETE

    private void deleteSelectedEmployee() {

        Integer id = getSelectedEmployeeId();
        if (id == null) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this employee?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) return;

        try {
            employeeService.deleteEmployee(id);

            JOptionPane.showMessageDialog(
                    this, "Employee deleted successfully."
            );

            refreshAfterAction();

        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Employee deletion failed.", ex);

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Cannot Delete Employee",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // DEACTIVATE

    private void deactivateSelectedEmployee() {

        Integer id = getSelectedEmployeeId();
        if (id == null) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to deactivate this employee?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) return;

        try {
            employeeService.deactivateEmployee(id);

            JOptionPane.showMessageDialog(
                    this, "Employee deactivated successfully."
            );

            refreshAfterAction();

        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Employee deactivation failed.", ex);

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Cannot Deactivate Employee",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // REACTIVATE

    private void reactivateSelectedEmployee() {

        Integer id = getSelectedEmployeeId();
        if (id == null) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to reactivate this employee?",
                "Confirm Reactivation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) return;

        try {
            employeeService.reactivateEmployee(id);

            JOptionPane.showMessageDialog(
                    this, "Employee reactivated successfully."
            );

            refreshAfterAction();

        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Employee reactivation failed.", ex);

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Reactivation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // SELECTED EMPLOYEE

    private Integer getSelectedEmployeeId() {

        int row = jTable1.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        row = jTable1.convertRowIndexToModel(row);

        Object value = jTable1.getModel().getValueAt(row, 0);

        return ((Number) value).intValue();
    }

    // REFRESH

    public void refreshEmployeeData() {
        loadEmployees(getSelectedStatus());
    }

    private void refreshAfterAction() {
        loadEmployees(getSelectedStatus());
    }

    // ERROR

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

    // BUTTON GETTERS

    public JButton getb1() { return jButton1; }
    public JButton getb2() { return jButton2; }
    public JButton getb3() { return jButton3; }

    public JTable getEmployeeTable() { return jTable1; }

    // STATUS RENDERER

    private static class EmployeeStatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {

            Component c = super.getTableCellRendererComponent(
                    table, value, selected, focus, row, column
            );

            int modelRow = table.convertRowIndexToModel(row);
            Object statusValue = table.getModel().getValueAt(modelRow, 9);
            String status = statusValue == null ? "" : statusValue.toString();

            if (selected) {
                c.setBackground(new Color(180, 180, 255));
            } else if ("inactive".equalsIgnoreCase(status)) {
                c.setBackground(new Color(255, 200, 200));
            } else if ("active".equalsIgnoreCase(status)) {
                c.setBackground(new Color(200, 255, 200));
            } else {
                c.setBackground(Color.WHITE);
            }

            return c;
        }
    }

    // ORIGINAL SWING DESIGN

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel6 = new JPanel();

        jTextField25 = new JTextField();
        jTextField26 = new JTextField();
        jTextField27 = new JTextField();
        jTextField28 = new JTextField();
        jTextField29 = new JTextField();

        jButton9 = new JButton();

        jLabel5 = new JLabel();
        jLabel1 = new JLabel();
        jLabel2 = new JLabel();
        jLabel3 = new JLabel();
        jLabel4 = new JLabel();
        jLabel11 = new JLabel();

        jScrollPane2 = new JScrollPane();
        jTable1 = new JTable();

        jLabel14 = new JLabel();

        jCheckBox2 = new JCheckBox();
        jCheckBox1 = new JCheckBox();

        jButton3 = new JButton();
        jButton1 = new JButton();
        jButton2 = new JButton();

        setOpaque(false);
        jPanel6.setOpaque(false);

        JTextField[] fields = {
            jTextField25, jTextField26, jTextField27,
            jTextField28, jTextField29
        };

        for (JTextField field : fields) {
            field.setBackground(new Color(53, 18, 15));
            field.setForeground(new Color(255, 240, 217));
            field.setHorizontalAlignment(JTextField.CENTER);
        }

        jButton9.setBackground(new Color(230, 162, 60));
        jButton9.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton9.setForeground(Color.BLACK);
        jButton9.setText("Search");

        jLabel5.setBackground(new Color(255, 204, 153));
        jLabel5.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel5.setForeground(Color.BLACK);
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setText("Search By");
        jLabel5.setBorder(BorderFactory.createMatteBorder(
                2, 2, 2, 2, Color.BLACK
        ));
        jLabel5.setOpaque(true);

        jLabel1.setText("Email");
        jLabel2.setText("Frst Name");
        jLabel3.setText("Last Name");
        jLabel4.setText("Employee ID");
        jLabel11.setText("Job");

        JLabel[] searchLabels = {
            jLabel1, jLabel2, jLabel3, jLabel4, jLabel11
        };

        for (JLabel label : searchLabels) {
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            label.setForeground(Color.BLACK);
            label.setHorizontalAlignment(SwingConstants.CENTER);
        }

        jLabel14.setBackground(new Color(255, 204, 0));
        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jLabel14.setForeground(Color.BLACK);
        jLabel14.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel14.setText("Status");
        jLabel14.setBorder(BorderFactory.createMatteBorder(
                2, 2, 2, 2, Color.BLACK
        ));
        jLabel14.setOpaque(true);

        jCheckBox1.setBackground(new Color(105, 90, 80));
        jCheckBox1.setText("Active");
        jCheckBox1.setOpaque(true);

        jCheckBox2.setBackground(new Color(105, 90, 80));
        jCheckBox2.setText("InActive");
        jCheckBox2.setOpaque(true);

        // Ten columns only: no Password and no Factories.

        jTable1.setModel(new DefaultTableModel(
                new Object[][]{
                    {null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null}
                },
                new String[]{
                    "Employee ID", "FirstName ", "LastName ", "Email",
                    "Phone", "Job", "HireDate", "Salary", "Gender", "Status"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jScrollPane2.setOpaque(false);
        jScrollPane2.setViewportView(jTable1);

        jButton3.setBackground(new Color(230, 162, 60));
        jButton3.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton3.setForeground(Color.BLACK);
        jButton3.setText("Reactivate");
        jButton3.setBorder(BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED
        ));

        jButton1.setBackground(new Color(230, 162, 60));
        jButton1.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton1.setForeground(Color.BLACK);
        jButton1.setText("Delet");
        jButton1.setBorder(BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED
        ));

        jButton2.setBackground(new Color(230, 162, 60));
        jButton2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton2.setForeground(Color.BLACK);
        jButton2.setText("Deactivate");
        jButton2.setBorder(BorderFactory.createBevelBorder(
                javax.swing.border.BevelBorder.RAISED
        ));

        // INNER GROUP LAYOUT

        javax.swing.GroupLayout p = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(p);

        p.setHorizontalGroup(
            p.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(p.createSequentialGroup()
                .addGap(267, 267, 267)
                .addComponent(jLabel5, 123, 123, 123)
                .addGap(0,0, Short.MAX_VALUE)
            )
            .addGroup(p.createSequentialGroup()
                .addContainerGap()
                .addGroup(p.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                    .addGroup(p.createSequentialGroup()
                        .addGroup(p.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jLabel4, 150, 150, 150)
                            .addComponent(jTextField25, 150, 150, 150)
                        )
                        .addGap(18, 18, 18)
                        .addGroup(p.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jLabel11, 150, 150, 150)
                            .addComponent(jTextField29, 150, 150, 150)
                        )
                        // Original Factory ID column space is retained.
                        .addGap(168, 168, 168)
                        .addGroup(p.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jLabel1, 150, 150, 150)
                            .addComponent(jTextField26, 150, 150, 150)
                        )
                    )
                    .addGroup(p.createSequentialGroup()
                        .addGroup(p.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jLabel2, 150, 150, 150)
                            .addComponent(jTextField27, 150, 150, 150)
                        )
                        .addGap(18, 18, 18)
                        .addGroup(p.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jLabel3, 150, 150, 150)
                            .addComponent(jTextField28, 150, 150, 150)
                        )
                        .addGap(18, 18, 18)
                        .addComponent(jLabel14, 63, 63, 63)
                        .addGap(12, 12, 12)
                        .addGroup(p.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                            .addComponent(jCheckBox1)
                            .addComponent(jCheckBox2)
                        )
                        .addPreferredGap(
                                javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE
                        )
                        .addComponent(jButton9, 108, 108, 108)
                        .addGap(20, 20, 20)
                    )
                    .addComponent(jScrollPane2, 648, 648, Short.MAX_VALUE)
                )
                .addContainerGap()
            )
        );

        p.setVerticalGroup(
            p.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, 44, 44, 44)
                .addGap(4, 4, 4)
                .addGroup(p.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jLabel4, 30, 30, 30)
                    .addComponent(jLabel11, 30, 30, 30)
                    .addComponent(jLabel1, 30, 30, 30)
                )
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                )
                .addGroup(p.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jTextField25, 40, 40, 40)
                    .addComponent(jTextField29, 40, 40, 40)
                    .addComponent(jTextField26, 40, 40, 40)
                )
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                )
                .addGroup(p.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jLabel2, 30, 30, 30)
                    .addComponent(jLabel3, 30, 30, 30)
                )
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                )
                .addGroup(p.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                    .addGroup(p.createParallelGroup(
                            javax.swing.GroupLayout.Alignment.BASELINE
                    )
                        .addComponent(jTextField27, 40, 40, 40)
                        .addComponent(jTextField28, 40, 40, 40)
                        .addComponent(jLabel14, 30, 30, 30)
                    )
                    .addGroup(p.createSequentialGroup()
                        .addComponent(jCheckBox1)
                        .addPreferredGap(
                                javax.swing.LayoutStyle.ComponentPlacement.RELATED
                        )
                        .addComponent(jCheckBox2)
                    )
                    .addComponent(jButton9, 42, 42, 42)
                )
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                )
                .addComponent(jScrollPane2, 330, 330, 330)
        );

        // OUTER GROUP LAYOUT

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE,
                    javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton3, 154, 154, 154)
                .addGap(96, 96, 96)
                .addComponent(jButton1, 150, 150, 150)
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                )
                .addComponent(jButton2, 150, 150, 150)
                .addContainerGap()
            )
        );

        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE,
                        javax.swing.GroupLayout.DEFAULT_SIZE,
                        javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(
                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                )
                .addGroup(layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.BASELINE
                )
                    .addComponent(jButton1, 40, 40, 40)
                    .addComponent(jButton2, 40, 40, 40)
                    .addComponent(jButton3, 40, 40, 40)
                )
                .addContainerGap()
        );
    }

    // VARIABLES

    private JButton jButton1, jButton2, jButton3, jButton9;
    private JCheckBox jCheckBox1, jCheckBox2;
    private JLabel jLabel1, jLabel2, jLabel3, jLabel4,
            jLabel5, jLabel11, jLabel14;
    private JPanel jPanel6;
    private JScrollPane jScrollPane2;
    private JTable jTable1;
    private JTextField jTextField25, jTextField26, jTextField27,
            jTextField28, jTextField29;
}
