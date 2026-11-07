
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

public class Customer_Display extends JPanel {

    private static final Logger logger =
            Logger.getLogger(Customer_Display.class.getName());

    private final CustomerService customerService;

    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable3;

    private DefaultTableModel tableModel;

    public Customer_Display(CustomerService customerService) {

        if (customerService == null) {
            throw new IllegalArgumentException(
                    "CustomerService cannot be null."
            );
        }

        this.customerService = customerService;

        initComponents();
        configureTable();
    }

    // =========================================================
    // TABLE CONFIGURATION
    // =========================================================

    private void configureTable() {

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

        jTable3.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        // Preserve the original column proportions,
        // adjusted for the removal of the Password column.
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

        jTable3.setDefaultRenderer(
                Object.class,
                new CustomerStatusRenderer()
        );

        jTable3.setRowHeight(25);

        jTable3.getTableHeader().setReorderingAllowed(false);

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

    public void refreshCustomerData() {

        // Always clear previous records first.
        // Column headers remain visible even when there are no records.
        tableModel.setRowCount(0);

        try {

            List<CustomerDTO> customers =
                    customerService.getAllCustomers();

            if (customers == null) {
                throw new IllegalStateException(
                        "Customer service returned a null result."
                );
            }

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

        jTable3.revalidate();
        jTable3.repaint();
    }

    // =========================================================
    // STATUS RENDERER
    // =========================================================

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

            Object statusValue =
                    table.getModel().getValueAt(row, 6);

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

    // =========================================================
    // GETTERS
    // =========================================================

    public JTable getCustomerTable() {
        return jTable3;
    }

    // =========================================================
    // ORIGINAL NETBEANS DESIGN
    // =========================================================

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();

        setOpaque(false);

        jPanel2.setOpaque(false);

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

        // The actual model is configured in configureTable().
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

        javax.swing.GroupLayout jPanel2Layout =
                new javax.swing.GroupLayout(jPanel2);

        jPanel2.setLayout(jPanel2Layout);

        jPanel2Layout.setHorizontalGroup(
                jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(
                        jPanel2Layout.createSequentialGroup()
                                .addGap(255, 255, 255)
                                .addComponent(
                                        jLabel2,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        150,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addContainerGap(
                                        267,
                                        Short.MAX_VALUE
                                )
                )
                .addComponent(
                        jScrollPane2,
                        javax.swing.GroupLayout.Alignment.TRAILING
                )
        );

        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(
                        javax.swing.GroupLayout.Alignment.LEADING
                )
                .addGroup(
                        jPanel2Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(
                                        jLabel2,
                                        javax.swing.GroupLayout.PREFERRED_SIZE,
                                        50,
                                        javax.swing.GroupLayout.PREFERRED_SIZE
                                )
                                .addGap(64, 64, 64)
                                .addComponent(
                                        jScrollPane2,
                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                        478,
                                        Short.MAX_VALUE
                                )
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
