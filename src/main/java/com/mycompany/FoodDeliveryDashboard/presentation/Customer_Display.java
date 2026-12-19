package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.CustomerDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;

import java.awt.Color;
import java.awt.Component;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Represents the display panel interface for viewing existing customer records in a tabular format.
 * Manages table configuration, custom cell rendering for customer status, and data loading from the service layer.
 */
public class Customer_Display extends JPanel {

    // Logger instance for recording system operations, warnings, and runtime errors within this class.
    private static final Logger logger =
            Logger.getLogger(Customer_Display.class.getName());

    // Service layer dependency responsible for fetching customer data from the database.
    private final CustomerService customerService;

    // UI component declarations for layout, scrolling, and data presentation.
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable3;

    // Table model managing rows, columns, and data states for the customer table.
    private DefaultTableModel tableModel;

    /**
     * Constructs a new Customer_Display panel with the specified customer service dependency.
     * Validates the service instance, initializes UI components, and configures table properties.
     * 
     * @param customerService the business logic service used to retrieve customer data
     */
    public Customer_Display(CustomerService customerService) {

        // Validate that the injected customer service dependency is not null to prevent null pointer exceptions.
        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.customerService = customerService;

        // Initialize user interface components and configure table structure and behavior.
        initComponents();
        configureTable();
    }

    // =========================================================
    // TABLE CONFIGURATION
    // =========================================================

    /**
     * Configures the table model, columns, widths, cell editability restrictions,
     * scroll pane policies, and custom status cell renderers.
     */
    private void configureTable() {

        // Initialize the table model with defined column names and disable direct cell editing by users.
        tableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Customer ID",
                    "FirstName",
                    "LastName",
                    "Email",
                    "Phone",
                    "Gender",
                    "Status"
                }
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };

        jTable3.setModel(tableModel);

        // Enable horizontal scrolling and disable automatic column stretching.
        jTable3.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        // Define precise column width constraints to optimize layout presentation.
        int[] widths = {
            85,   // ID
            90,   // First Name
            90,   // Last Name
            160,  // Email
            90,   // Phone
            65,   // Gender
            75    // Status
        };

        for (int i = 0; i < widths.length; i++) {

            jTable3.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);

            jTable3.getColumnModel()
                    .getColumn(i)
                    .setResizable(false);
        }

        // Apply a custom cell renderer to dynamically color table rows/cells based on customer status.
        jTable3.setDefaultRenderer(
                Object.class,
                new CustomerStatusRenderer()
        );

        jTable3.setRowHeight(25);

        // Prevent users from reordering table columns via the header.
        jTable3.getTableHeader().setReorderingAllowed(false);

        // Configure scroll pane display policies and transparency settings.
        jScrollPane2.setHorizontalScrollBarPolicy(
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        jScrollPane2.setVerticalScrollBarPolicy(
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        jScrollPane2.setOpaque(false);
        jScrollPane2.getViewport().setOpaque(false);

        jTable3.setFillsViewportHeight(true);
    }

    // =========================================================
    // LOAD CUSTOMERS
    // =========================================================

    /**
     * Clears existing table records, fetches updated customer details from the service layer,
     * populates the table model, and refreshes the view.
     */
    public void refreshCustomerData() {

        // Always clear previous records first while preserving column headers.
        tableModel.setRowCount(0);

        try {

            // Retrieve all customer records from the backend service.
            List<CustomerDTO> customers =
                    customerService.getAllCustomers();

            if (customers == null) {
                throw new IllegalStateException(
                        "Customer service returned a null result."
                );
            }

            // Map each customer data transfer object to a table row and add it to the model.
            for (CustomerDTO customer : customers) {

                Object[] row = {
                    customer.getCustomerId(),
                    customer.getFirstName(),
                    customer.getLastName(),
                    customer.getEmail(),
                    customer.getPhone(),
                    customer.getGender(),
                    customer.getStatus()
                };

                tableModel.addRow(row);
            }

        } catch (RuntimeException ex) {

            // Log unexpected runtime exceptions and present an error dialog to the user.
            logger.log(
                    Level.SEVERE,
                    "Unable to load customers.",
                    ex
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load customers.\n"
                    + ex.getMessage(),
                    "Customer Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // Force the table to revalidate and repaint its layout with new data.
        jTable3.revalidate();
        jTable3.repaint();
    }

    // =========================================================
    // STATUS RENDERER
    // =========================================================

    /**
     * A custom table cell renderer that adjusts background cell colors dynamically
     * depending on the selection state and customer account status (active, inactive).
     */
    private static class CustomerStatusRenderer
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

            // Retrieve the status value from the model for the specified row.
            Object statusValue =
                    table.getModel().getValueAt(row, 6);

            String status = statusValue == null
                    ? ""
                    : statusValue.toString();

            // Apply distinct background colors based on row selection and active/inactive status.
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

    // =========================================================
    // GETTERS
    // =========================================================

    /**
     * Returns the underlying JTable component used to display customer records.
     * 
     * @return the customer JTable instance
     */
    public JTable getCustomerTable() {
        return jTable3;
    }

    // =========================================================
    // ORIGINAL NETBEANS DESIGN
    // =========================================================

    /**
     * Initializes, configures, and lays out all UI components generated by NetBeans Form Designer.
     */
    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();

        setOpaque(false);

        jPanel2.setOpaque(false);

        // Configure the header title label styling.
        jLabel2.setBackground(
                new java.awt.Color(255, 204, 153)
        );

        jLabel2.setFont(
                new java.awt.Font("Segoe UI", 0, 24)
        );

        jLabel2.setForeground(
                new java.awt.Color(0, 0, 0)
        );

        jLabel2.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER
        );

        jLabel2.setText("View");

        jLabel2.setBorder(
                javax.swing.BorderFactory.createMatteBorder(
                        2, 2, 2, 2,
                        new java.awt.Color(0, 0, 0)
                )
        );

        jLabel2.setOpaque(true);

        jScrollPane2.setOpaque(false);

        // Attach initial structural model to the table (subsequently overridden in configureTable).
        jTable3.setModel(
                new javax.swing.table.DefaultTableModel(
                        new Object[][]{},
                        new String[]{
                            "Customer ID",
                            "FirstName",
                            "LastName",
                            "Email",
                            "Phone",
                            "Gender",
                            "Status"
                        }
                )
        );

        jScrollPane2.setViewportView(jTable3);

        // Configure layout constraints for container panel elements.
        javax.swing.GroupLayout jPanel2Layout =
                new javax.swing.GroupLayout(jPanel2);

        jPanel2.setLayout(jPanel2Layout);

        jPanel2Layout.setHorizontalGroup(
                jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(
                        jPanel2Layout.createSequentialGroup()
                                .addGap(254, 254, 254)
                                .addComponent(
                                        jLabel2,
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
                        jPanel2Layout.createSequentialGroup()
                                .addComponent(
                                        jScrollPane2,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        658,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(0, 0, Short.MAX_VALUE)
                )
        );

        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(
                        jPanel2Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(
                                        jLabel2,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        50,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addPreferredGap(
                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED
                                )
                                .addComponent(
                                        jScrollPane2,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        542,
                                        Short.MAX_VALUE
                                )
                                .addContainerGap()
                )
        );

        javax.swing.GroupLayout layout =
                new javax.swing.GroupLayout(this);

        setLayout(layout);

        layout.setHorizontalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGap(0, 672, Short.MAX_VALUE)
                .addGroup(
                        layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                        .addGroup(
                                layout.createSequentialGroup()
                                        .addComponent(
                                                jPanel2,
                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE
                                        )
                                        .addGap(0, 0, Short.MAX_VALUE)
                        )
                )
        );

        layout.setVerticalGroup(
                layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGap(0, 610, Short.MAX_VALUE)
                .addGroup(
                        layout.createParallelGroup(
                                javax.swing.GroupLayout.Alignment.LEADING
                        )
                        .addComponent(
                                jPanel2,
                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                Short.MAX_VALUE
                        )
                )
        );
    }
}