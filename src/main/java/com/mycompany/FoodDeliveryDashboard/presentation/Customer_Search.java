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

/**
 * Represents the search panel interface for querying, filtering, and managing customer records.
 * Handles search parameters, status filtering, table display formatting, and administrative actions like deletion or deactivation.
 */
public class Customer_Search extends JPanel {

    // Logger instance for recording system operations, warnings, and runtime errors within this class.
    private static final Logger LOGGER =
            Logger.getLogger(Customer_Search.class.getName());

    // Service layer dependency responsible for handling customer search and management queries.
    private final CustomerService customerService;

    // UI panel container for form components.

    // Text fields for capturing search query criteria (ID, First Name, Last Name, Email).

    // Action buttons for performing searches and administrative state changes.

    // Status checkboxes used to filter customer records by active or inactive states.

    // UI labels defining field titles and layout headers.

    // Scroll pane and table components for presenting search results.

    // Table model managing rows, columns, and data states for customer search results.
    private DefaultTableModel tableModel;

    /**
     * Constructs a new Customer_Search panel with the specified customer service dependency.
     * Validates the service instance, initializes UI components, configures tables, filters, and action listeners.
     * 
     * @param customerService the business logic service used to query and manage customer records
     */
    public Customer_Search(CustomerService customerService) {

        // Validate that the injected customer service dependency is not null to prevent null pointer exceptions.
        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.customerService = customerService;

        // Initialize user interface components, table properties, input filters, and event actions.
        initComponents();
        installTableModel();
        styleSearchLabels();
        configureTable();
        configureFilters();
    }

    /** Builds the visual layout of this panel. */
        private void initComponents() {

        jPanel6 = new javax.swing.JPanel();
        jTextField25 = new javax.swing.JTextField();
        jTextField26 = new javax.swing.JTextField();
        jTextField27 = new javax.swing.JTextField();
        jButton9 = new javax.swing.JButton();
        jTextField28 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jButton3 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();

        setOpaque(false);

        jPanel6.setOpaque(false);

        jTextField25.setBackground(new java.awt.Color(53, 18, 15));
        jTextField25.setForeground(new java.awt.Color(255, 255, 255));
        jTextField25.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jTextField26.setBackground(new java.awt.Color(53, 18, 15));
        jTextField26.setForeground(new java.awt.Color(255, 255, 255));
        jTextField26.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jTextField26.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField26ActionPerformed(evt);
            }
        });

        jTextField27.setBackground(new java.awt.Color(53, 18, 15));
        jTextField27.setForeground(new java.awt.Color(255, 255, 255));
        jTextField27.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jButton9.setBackground(new java.awt.Color(230, 162, 60));
        jButton9.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton9.setForeground(new java.awt.Color(0, 0, 0));
        jButton9.setText("Search");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jTextField28.setBackground(new java.awt.Color(53, 18, 15));
        jTextField28.setForeground(new java.awt.Color(255, 255, 255));
        jTextField28.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jTextField28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField28ActionPerformed(evt);
            }
        });

        jLabel5.setBackground(new java.awt.Color(255, 204, 153));
        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 24));
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Search By");
        jLabel5.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        jLabel5.setOpaque(true);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Email");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("First Name");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Last Name");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Customer ID");

        jScrollPane2.setOpaque(false);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Customer ID", "FirstName ", "LastName ", "Email", "Password", "Phone", "Gender", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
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
        }

        jLabel14.setBackground(new java.awt.Color(255, 204, 0));
        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("Status");
        jLabel14.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        jLabel14.setOpaque(true);

        jCheckBox1.setBackground(new java.awt.Color(53, 18, 15));
        jCheckBox1.setText("Active");
        jCheckBox1.setOpaque(true);
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });

        jCheckBox2.setBackground(new java.awt.Color(53, 18, 15));
        jCheckBox2.setText("InActive");
        jCheckBox2.setOpaque(true);
        jCheckBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox2ActionPerformed(evt);
            }
        });

        jButton3.setBackground(new java.awt.Color(230, 162, 60));
        jButton3.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton3.setForeground(new java.awt.Color(0, 0, 0));
        jButton3.setText("Reactivate");
        jButton3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(230, 162, 60));
        jButton2.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton2.setForeground(new java.awt.Color(0, 0, 0));
        jButton2.setText("Deactivate");
        jButton2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton1.setBackground(new java.awt.Color(230, 162, 60));
        jButton1.setFont(new java.awt.Font("Segoe UI", 0, 18));
        jButton1.setForeground(new java.awt.Color(0, 0, 0));
        jButton1.setText("Delete");
        jButton1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jCheckBox1, javax.swing.GroupLayout.DEFAULT_SIZE, 81, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jCheckBox2, javax.swing.GroupLayout.DEFAULT_SIZE, 86, Short.MAX_VALUE)
                        .addGap(280, 280, 280)
                        .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                            .addComponent(jTextField25, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, 24, Short.MAX_VALUE)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                                .addComponent(jTextField26, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jTextField27, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(jTextField28, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap())
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(94, 94, 94)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6))))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(268, 268, 268)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField25, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField27, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField26, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField28, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox1)
                    .addComponent(jCheckBox2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }




    /**
     * Configures table row height, column widths, selection modes, and custom cell renderers.
     */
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

    /**
     * Attaches numeric validation document filters to ID-specific text fields.
     */
    private void configureFilters() {

        ((AbstractDocument) jTextField25.getDocument())
                .setDocumentFilter(new NumericFilter());
    }


    /**
     * Validates status checkbox selections and initiates customer search routines.
     */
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

    /**
     * Queries the service layer using search field values and status filters, then populates the table model.
     * 
     * @param status the customer status filter string (active, inactive, or null)
     */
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

    /**
     * Deletes the currently selected customer record after user confirmation.
     */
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

    /**
     * Deactivates the currently selected customer account after user confirmation.
     */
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

    /**
     * Reactivates the currently selected customer account after user confirmation.
     */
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

    /**
     * Retrieves the unique customer ID corresponding to the currently selected table row.
     * 
     * @return the customer ID integer, or null if no row is selected
     */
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

    /**
     * Refreshes search results after performing an administrative mutation action.
     */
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

    /**
     * Unwraps exception causes to extract a clean, descriptive error message.
     * 
     * @param ex the throwable exception object
     * @return a user-friendly error message string
     */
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

    /**
     * Returns the underlying JTable component used to display search results.
     * 
     * @return the search result JTable instance
     */
    public JTable getCustomerTable() {
        return jTable1;
    }

    /**
     * A custom table cell renderer that dynamically colors table rows based on selection state and customer status.
     */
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

            // Apply distinct background highlighting based on selection and status values.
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

    /**
     * A custom document filter that restricts text input strictly to numeric digits (0-9).
     */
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

    /** Applies the shared label styling and readable checkbox text of the new design. */
    private void styleSearchLabels() {
        JLabel[] labels = { jLabel1, jLabel2, jLabel3, jLabel4 };

        for (JLabel label : labels) {
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            label.setBackground(new Color(255, 204, 0));
            label.setOpaque(true);
            label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            label.setPreferredSize(new Dimension(80, 30));
        }

        jCheckBox1.setForeground(new Color(255, 240, 217));
        jCheckBox2.setForeground(new Color(255, 240, 217));

        for (JTextField field : new JTextField[] {
            jTextField25, jTextField26, jTextField27, jTextField28}) {
            field.setCaretColor(Color.WHITE);
        }
    }
    /** Replaces the designer's placeholder model with the real customer table model. */
    private void installTableModel() {
        tableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Customer ID", "First Name", "Last Name",
                    "Email", "Phone", "Gender", "Status"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jTable1.setModel(tableModel);
    }

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {
        performSearch();
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        deleteSelectedCustomer();
    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {
        deactivateSelectedCustomer();
    }

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        reactivateSelectedCustomer();
    }

    private void jTextField26ActionPerformed(java.awt.event.ActionEvent evt) {
        performSearch();
    }

    private void jTextField28ActionPerformed(java.awt.event.ActionEvent evt) {
        performSearch();
    }

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {
        // The status filter is read when the search button is pressed.
    }

    private void jCheckBox2ActionPerformed(java.awt.event.ActionEvent evt) {
        // The status filter is read when the search button is pressed.
    }

    // Variables declaration - do not modify
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton9;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField25;
    private javax.swing.JTextField jTextField26;
    private javax.swing.JTextField jTextField27;
    private javax.swing.JTextField jTextField28;
    // End of variables declaration
}
