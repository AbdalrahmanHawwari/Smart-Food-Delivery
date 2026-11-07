
package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.CustomerDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.GroupLayout;
import javax.swing.LayoutStyle;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class Customer_Search extends JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Customer_Search.class.getName());

    private final CustomerService customerService;

    private JPanel jPanel6;

    private JTextField jTextField25;
    private JTextField jTextField26;
    private JTextField jTextField27;
    private JTextField jTextField28;

    private JButton jButton9;
    private JButton jButton3;
    private JButton jButton2;
    private JButton jButton1;

    private JCheckBox jCheckBox1;
    private JCheckBox jCheckBox2;

    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel14;

    private JScrollPane jScrollPane2;
    private JTable jTable1;

    private DefaultTableModel tableModel;

    public Customer_Search(CustomerService customerService) {

        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.customerService = customerService;

        initComponents();
        configureTable();
        configureFilters();
        configureActions();
    }

    private void initComponents() {

        jPanel6 = new JPanel();

        jTextField25 = new JTextField();
        jTextField26 = new JTextField();
        jTextField27 = new JTextField();
        jTextField28 = new JTextField();

        jButton9 = new JButton("Search");
        jButton3 = new JButton("Reactivate");
        jButton2 = new JButton("Deactivate");
        jButton1 = new JButton("Delete");

        jCheckBox1 = new JCheckBox("Active");
        jCheckBox2 = new JCheckBox("InActive");

        jLabel1 = new JLabel("Email");
        jLabel2 = new JLabel("Frst Name");
        jLabel3 = new JLabel("Last Name");
        jLabel4 = new JLabel("Customer ID");
        jLabel5 = new JLabel("Search By");
        jLabel14 = new JLabel("Status");

        tableModel = new DefaultTableModel(
        new Object[][]{},
        new String[]{
            "Customer ID",
            "First Name",
            "Last Name",
            "Email",
            "Phone",
            "Gender",
            "Status"
        }
) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};

        jTable1 = new JTable(tableModel);
        jScrollPane2 = new JScrollPane(jTable1);

        setOpaque(false);
        jPanel6.setOpaque(false);

        configureLabels();
        configureTextFields();
        configureButtons();

        // Original checkbox appearance
        jCheckBox1.setBackground(new Color(53, 18, 15));
        jCheckBox2.setBackground(new Color(53, 18, 15));

        jCheckBox1.setOpaque(true);
        jCheckBox2.setOpaque(true);

        // Original Search By title
        jLabel5.setBackground(new Color(255, 204, 153));
        jLabel5.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel5.setForeground(Color.BLACK);
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setBorder(
                BorderFactory.createMatteBorder(
                        2, 2, 2, 2, Color.BLACK
                )
        );
        jLabel5.setOpaque(true);

        // Original Status label
        jLabel14.setBackground(new Color(255, 204, 0));
        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jLabel14.setForeground(Color.BLACK);
        jLabel14.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel14.setBorder(
                BorderFactory.createMatteBorder(
                        2, 2, 2, 2, Color.BLACK
                )
        );
        jLabel14.setOpaque(true);

        // Original table settings
        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jTable1.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        jScrollPane2.setOpaque(false);

        GroupLayout panelLayout = new GroupLayout(jPanel6);
        jPanel6.setLayout(panelLayout);

        // =====================================================
        // ORIGINAL HORIZONTAL GROUP LAYOUT
        // =====================================================

        panelLayout.setHorizontalGroup(
            panelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(panelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelLayout.createParallelGroup(
                        GroupLayout.Alignment.LEADING)
                    .addGroup(panelLayout.createSequentialGroup()
                        .addGroup(panelLayout.createParallelGroup(
                                GroupLayout.Alignment.LEADING, false)
                            .addComponent(
                                    jLabel4,
                                    GroupLayout.DEFAULT_SIZE,
                                    150,
                                    Short.MAX_VALUE
                            )
                            .addComponent(
                                    jTextField25,
                                    GroupLayout.DEFAULT_SIZE,
                                    150,
                                    Short.MAX_VALUE
                            ))
                        .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(panelLayout.createParallelGroup(
                                GroupLayout.Alignment.LEADING)
                            .addGroup(panelLayout.createSequentialGroup()
                                .addComponent(
                                        jTextField26,
                                        GroupLayout.PREFERRED_SIZE,
                                        150,
                                        GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(24, 24, 24)
                                .addComponent(
                                        jTextField27,
                                        GroupLayout.PREFERRED_SIZE,
                                        150,
                                        GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        LayoutStyle.ComponentPlacement.UNRELATED
                                )
                                .addComponent(jTextField28))
                            .addGroup(panelLayout.createSequentialGroup()
                                .addComponent(
                                        jLabel1,
                                        GroupLayout.PREFERRED_SIZE,
                                        150,
                                        GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(24, 24, 24)
                                .addComponent(
                                        jLabel2,
                                        GroupLayout.PREFERRED_SIZE,
                                        150,
                                        GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        LayoutStyle.ComponentPlacement.UNRELATED
                                )
                                .addComponent(
                                        jLabel3,
                                        GroupLayout.DEFAULT_SIZE,
                                        GroupLayout.DEFAULT_SIZE,
                                        Short.MAX_VALUE
                                ))))
                    .addGroup(panelLayout.createSequentialGroup()
                        .addComponent(
                                jLabel14,
                                GroupLayout.PREFERRED_SIZE,
                                63,
                                GroupLayout.PREFERRED_SIZE
                        )
                        .addGap(18, 18, 18)
                        .addComponent(
                                jCheckBox1,
                                GroupLayout.DEFAULT_SIZE,
                                65,
                                Short.MAX_VALUE
                        )
                        .addGap(18, 18, 18)
                        .addComponent(
                                jCheckBox2,
                                GroupLayout.DEFAULT_SIZE,
                                GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE
                        )
                        .addGap(311, 311, 311)
                        .addComponent(
                                jButton9,
                                GroupLayout.PREFERRED_SIZE,
                                108,
                                GroupLayout.PREFERRED_SIZE
                        ))
                    .addComponent(
                            jScrollPane2,
                            GroupLayout.Alignment.TRAILING
                    )
                    .addGroup(
                            GroupLayout.Alignment.TRAILING,
                            panelLayout.createSequentialGroup()
                        .addComponent(
                                jButton3,
                                GroupLayout.PREFERRED_SIZE,
                                154,
                                GroupLayout.PREFERRED_SIZE
                        )
                        .addGap(94, 94, 94)
                        .addComponent(
                                jButton1,
                                GroupLayout.PREFERRED_SIZE,
                                150,
                                GroupLayout.PREFERRED_SIZE
                        )
                        .addPreferredGap(
                                LayoutStyle.ComponentPlacement.RELATED,
                                GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE
                        )
                        .addComponent(
                                jButton2,
                                GroupLayout.PREFERRED_SIZE,
                                150,
                                GroupLayout.PREFERRED_SIZE
                        )))
                .addContainerGap())
            .addGroup(panelLayout.createSequentialGroup()
                .addGap(268, 268, 268)
                .addComponent(
                        jLabel5,
                        GroupLayout.PREFERRED_SIZE,
                        123,
                        GroupLayout.PREFERRED_SIZE
                )
                .addContainerGap(
                        GroupLayout.DEFAULT_SIZE,
                        Short.MAX_VALUE
                ))
        );

        // ORIGINAL VERTICAL GROUP LAYOUT

        panelLayout.setVerticalGroup(
            panelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(panelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(
                        jLabel5,
                        GroupLayout.PREFERRED_SIZE,
                        44,
                        GroupLayout.PREFERRED_SIZE
                )
                .addGap(4, 4, 4)
                .addGroup(panelLayout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE)
                    .addComponent(
                            jLabel4,
                            GroupLayout.PREFERRED_SIZE,
                            30,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jLabel1,
                            GroupLayout.PREFERRED_SIZE,
                            30,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jLabel2,
                            GroupLayout.PREFERRED_SIZE,
                            30,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jLabel3,
                            GroupLayout.PREFERRED_SIZE,
                            30,
                            GroupLayout.PREFERRED_SIZE
                    ))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelLayout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE)
                    .addComponent(
                            jTextField25,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jTextField27,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jTextField26,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jTextField28,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    ))
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelLayout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE)
                    .addComponent(
                            jButton9,
                            GroupLayout.PREFERRED_SIZE,
                            42,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jLabel14,
                            GroupLayout.PREFERRED_SIZE,
                            30,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(jCheckBox1)
                    .addComponent(jCheckBox2))
                .addGap(18, 18, 18)
                .addComponent(
                            jScrollPane2,
        GroupLayout.PREFERRED_SIZE,
        280,
        GroupLayout.PREFERRED_SIZE
                )
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelLayout.createParallelGroup(
                        GroupLayout.Alignment.BASELINE)
                    .addComponent(
                            jButton2,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jButton3,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    )
                    .addComponent(
                            jButton1,
                            GroupLayout.PREFERRED_SIZE,
                            40,
                            GroupLayout.PREFERRED_SIZE
                    ))
                .addContainerGap())
        );

        GroupLayout mainLayout = new GroupLayout(this);
        setLayout(mainLayout);

        mainLayout.setHorizontalGroup(
            mainLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(
                    jPanel6,
                    GroupLayout.DEFAULT_SIZE,
                    GroupLayout.DEFAULT_SIZE,
                    Short.MAX_VALUE
            )
        );

        mainLayout.setVerticalGroup(
            mainLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addComponent(
                    jPanel6,
                    GroupLayout.Alignment.TRAILING,
                    GroupLayout.PREFERRED_SIZE,
                    GroupLayout.DEFAULT_SIZE,
                    GroupLayout.PREFERRED_SIZE
            )
        );
    }

    private void configureLabels() {

        JLabel[] labels = {
            jLabel1, jLabel2, jLabel3, jLabel4
        };

        for (JLabel label : labels) {

            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            label.setBackground(new Color(255, 204, 0));
            label.setForeground(Color.BLACK);
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setBorder(
                    BorderFactory.createLineBorder(Color.BLACK, 2)
            );
            label.setPreferredSize(new Dimension(80, 30));
        }
    }

    private void configureTextFields() {

        JTextField[] fields = {
            jTextField25,
            jTextField26,
            jTextField27,
            jTextField28
        };

        for (JTextField field : fields) {

            field.setBackground(new Color(53, 18, 15));
            field.setForeground(Color.WHITE);
            field.setHorizontalAlignment(JTextField.CENTER);
        }
    }

    private void configureButtons() {

        JButton[] buttons = {
            jButton9, jButton1, jButton2, jButton3
        };

        for (JButton button : buttons) {

            button.setBackground(new Color(230, 162, 60));
            button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            button.setForeground(Color.BLACK);

            button.setBorder(
                    BorderFactory.createBevelBorder(
                            javax.swing.border.BevelBorder.RAISED
                    )
            );
        }
    }

    private void configureTable() {

        jTable1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        jTable1.setRowHeight(25);
        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jTable1.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        jTable1.getTableHeader().setReorderingAllowed(false);

        jTable1.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        int[] widths = {
            100, 120, 120, 220, 120, 90, 100
        };

        TableColumnModel columns = jTable1.getColumnModel();

        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
            columns.getColumn(i).setResizable(false);
        }

        for (int i = 0; i < columns.getColumnCount(); i++) {
            columns.getColumn(i).setCellRenderer(
                    new CustomerTableRenderer()
            );
        }
    }

    private void configureFilters() {

        ((AbstractDocument) jTextField25.getDocument())
                .setDocumentFilter(new NumericFilter());
    }

    private void configureActions() {

        jButton9.addActionListener(e -> performSearch());

        jButton1.addActionListener(e -> deleteSelectedCustomer());

        jButton2.addActionListener(e -> deactivateSelectedCustomer());

        jButton3.addActionListener(e -> reactivateSelectedCustomer());
    }

    private void performSearch() {

        boolean active = jCheckBox1.isSelected();
        boolean inactive = jCheckBox2.isSelected();

        if (!active && !inactive) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select at least Active or Inactive to search!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String status = null;

        if (active && !inactive) {
            status = "active";
        } else if (!active && inactive) {
            status = "inactive";
        }

        loadCustomers(status);
    }

    private void loadCustomers(String status) {

        try {

            Integer id = null;

            String idText = jTextField25.getText().trim();

            if (!idText.isEmpty()) {
                id = Integer.parseInt(idText);
            }

            List<CustomerDTO> customers =
                    customerService.searchCustomers(
                            id,
                            jTextField27.getText().trim(),
                            jTextField28.getText().trim(),
                            jTextField26.getText().trim(),
                            status
                    );

            tableModel.setRowCount(0);

            for (CustomerDTO customer : customers) {

                tableModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFirstName(),
                    customer.getLastName(),
                    customer.getEmail(),
                    customer.getPhone(),
                    customer.getGender(),
                    customer.getStatus()
                });
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Customer ID must be a valid number.",
                    "Invalid ID",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (RuntimeException ex) {

            LOGGER.log(
                    Level.SEVERE,
                    "Could not search customers.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteSelectedCustomer() {

        Integer customerId = getSelectedCustomerId();

        if (customerId == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this Customer?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            customerService.deleteCustomer(customerId);

            JOptionPane.showMessageDialog(
                    this,
                    "Customer deleted successfully."
            );

            refreshAfterAction();

        } catch (RuntimeException ex) {

            LOGGER.log(Level.SEVERE, "Could not delete customer.", ex);

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deactivateSelectedCustomer() {

        Integer customerId = getSelectedCustomerId();

        if (customerId == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to deactivate this Customer?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            customerService.deactivateCustomer(customerId);

            JOptionPane.showMessageDialog(
                    this,
                    "Customer deactivated successfully."
            );

            refreshAfterAction();

        } catch (RuntimeException ex) {

            LOGGER.log(
                    Level.SEVERE,
                    "Could not deactivate customer.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Deactivation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void reactivateSelectedCustomer() {

        Integer customerId = getSelectedCustomerId();

        if (customerId == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to reactivate this Customer?",
                "Confirm Reactivation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            customerService.reactivateCustomer(customerId);

            JOptionPane.showMessageDialog(
                    this,
                    "Customer reactivated successfully."
            );

            refreshAfterAction();

        } catch (RuntimeException ex) {

            LOGGER.log(
                    Level.SEVERE,
                    "Could not reactivate customer.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    getErrorMessage(ex),
                    "Reactivation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Integer getSelectedCustomerId() {

        int selectedRow = jTable1.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a Customer first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        int modelRow = jTable1.convertRowIndexToModel(selectedRow);

        return (Integer) tableModel.getValueAt(modelRow, 0);
    }

    private void refreshAfterAction() {

        boolean active = jCheckBox1.isSelected();
        boolean inactive = jCheckBox2.isSelected();

        String status = null;

        if (active && !inactive) {
            status = "active";
        } else if (!active && inactive) {
            status = "inactive";
        }

        loadCustomers(status);
    }

    private String getErrorMessage(Throwable ex) {

        Throwable current = ex;

        while (current.getCause() != null) {
            current = current.getCause();
        }

        String message = current.getMessage();

        if (message == null || message.trim().isEmpty()) {
            return "An unexpected error occurred.";
        }

        return message;
    }

    public JButton getb1() {
        return jButton1;
    }

    public JButton getb2() {
        return jButton2;
    }

    public JButton getb3() {
        return jButton3;
    }

    public JTable getCustomerTable() {
        return jTable1;
    }

    private static class CustomerTableRenderer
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

            int modelRow = table.convertRowIndexToModel(row);

            Object statusValue =
                    table.getModel().getValueAt(modelRow, 6);

            if (isSelected) {

                component.setBackground(new Color(180, 180, 255));

            } else if (statusValue != null
                    && "inactive".equalsIgnoreCase(
                            statusValue.toString()
                    )) {

                component.setBackground(new Color(255, 200, 200));

            } else if (statusValue != null
                    && "active".equalsIgnoreCase(
                            statusValue.toString()
                    )) {

                component.setBackground(new Color(200, 255, 200));

            } else {

                component.setBackground(Color.WHITE);
            }

            return component;
        }
    }

    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String string,
                AttributeSet attr)
                throws BadLocationException {

            if (string == null || string.matches("[0-9]+")) {
                super.insertString(fb, offset, string, attr);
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

            if (text == null || text.matches("[0-9]+")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }
}
