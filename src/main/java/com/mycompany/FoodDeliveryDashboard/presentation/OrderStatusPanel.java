package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.OrderDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Shared presentation for one order status. There is deliberately no auto-completion timer. */
abstract class OrderStatusPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Color GOLD = new Color(230, 162, 60);
    private static final Color DARK = new Color(53, 18, 15);

    private final OrderService orderService;
    private final AuthenticatedUser user;
    private final String status;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField orderIdField;
    private final JTextField customerIdField;
    private final JLabel customerIdLabel;
    private final JButton searchButton;
    private final JButton primaryButton;
    private final JButton secondaryButton;
    private final JButton detailsButton;
    private List<OrderDTO> currentOrders = new ArrayList<OrderDTO>();

    OrderStatusPanel(OrderService orderService, AuthenticatedUser user, String status) {
        if (orderService == null) throw new IllegalArgumentException("OrderService cannot be null.");
        if (user == null) throw new IllegalArgumentException("AuthenticatedUser cannot be null.");
        this.orderService = orderService;
        this.user = user;
        this.status = status;

        setOpaque(false);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = styledLabel(status + " Requests", 23);
        title.setPreferredSize(new java.awt.Dimension(660, 45));
        add(title, BorderLayout.NORTH);

        JPanel filters = new JPanel(new BorderLayout(8, 6));
        filters.setOpaque(false);
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 4));
        fields.setOpaque(false);
        fields.add(styledLabel("Order ID", 14));
        customerIdLabel = styledLabel("Customer ID", 14);
        fields.add(customerIdLabel);
        orderIdField = styledField();
        customerIdField = styledField();
        fields.add(orderIdField);
        fields.add(customerIdField);
        filters.add(fields, BorderLayout.CENTER);
        searchButton = styledButton("Search");
        JPanel searchBox = new JPanel();
        searchBox.setOpaque(false);
        searchBox.add(searchButton);
        filters.add(searchBox, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new Object[][]{}, new String[]{
            "Order ID", "Order Status", "Location", "Order Date",
            "Employee ID", "Customer ID", "Delivery Fee"
        }) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {65, 105, 115, 118, 78, 78, 85};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        configureVisibleColumns();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(DARK));

        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.setOpaque(false);
        center.add(filters, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        primaryButton = styledButton("Action");
        secondaryButton = styledButton("Action");
        detailsButton = styledButton("Order Details");
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(primaryButton);
        actions.add(secondaryButton);
        actions.add(detailsButton);
        add(actions, BorderLayout.SOUTH);

        configureActionButtons();
        configureActions();
        refreshOrdersTable(true);
    }

    private JLabel styledLabel(String text, int fontSize) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(255, 204, 153));
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        return label;
    }

    private JTextField styledField() {
        JTextField field = new JTextField();
        field.setBackground(new Color(105, 90, 80));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(GOLD);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setFocusPainted(false);
        return button;
    }

    private void configureVisibleColumns() {
        boolean customer = orderService.isCustomer(user);
        boolean driver = orderService.isDriverUser(user);
        customerIdField.setVisible(orderService.canManageOrders(user));
        customerIdLabel.setVisible(orderService.canManageOrders(user));

        if (customer) {
            hideColumn(4); // employee_id
            hideColumn(5); // customer_id
        } else if (driver) {
            hideColumn(5); // customer_id
        }
    }

    private void configureActionButtons() {
        boolean manager = orderService.canManageOrders(user);
        boolean customer = orderService.isCustomer(user);
        boolean driver = orderService.isDriverUser(user);

        primaryButton.setVisible(false);
        secondaryButton.setVisible(false);

        if (manager) {
            if (OrderService.PENDING.equals(status)) {
                primaryButton.setText("Approve + Assign Driver");
                secondaryButton.setText("Reject Order");
                primaryButton.setVisible(true);
                secondaryButton.setVisible(true);
            } else if (OrderService.APPROVED.equals(status)) {
                primaryButton.setText("Start Delivery");
                secondaryButton.setText("Cancel Order");
                primaryButton.setVisible(true);
                secondaryButton.setVisible(true);
            } else if (OrderService.OUT_FOR_DELIVERY.equals(status)) {
                primaryButton.setText("Mark Delivered");
                secondaryButton.setText("Cancel Order");
                primaryButton.setVisible(true);
                secondaryButton.setVisible(true);
            } else if (OrderService.CANCELLED.equals(status)) {
                primaryButton.setText("Restore + Assign Driver");
                secondaryButton.setText("Delete Order");
                primaryButton.setVisible(true);
                secondaryButton.setVisible(true);
            } else if (OrderService.COMPLETED.equals(status)) {
                primaryButton.setText("Delete Order");
                primaryButton.setVisible(true);
            }
        } else if (customer
                && (OrderService.PENDING.equals(status) || OrderService.APPROVED.equals(status))) {
            secondaryButton.setText("Cancel My Order");
            secondaryButton.setVisible(true);
        } else if (driver && OrderService.OUT_FOR_DELIVERY.equals(status)) {
            primaryButton.setText("Mark Delivered");
            primaryButton.setVisible(true);
        }
    }

    private void configureActions() {
        searchButton.addActionListener(event -> refreshOrdersTable(true));
        primaryButton.addActionListener(event -> performPrimaryAction());
        secondaryButton.addActionListener(event -> performSecondaryAction());
        detailsButton.addActionListener(event -> showSelectedOrderDetails());
    }

    public final void refreshOrdersTable() { refreshOrdersTable(true); }

    private void refreshOrdersTable(boolean showError) {
        try {
            Integer orderId = parseOptionalId(orderIdField, "Order ID");
            Integer customerId = orderService.canManageOrders(user)
                    ? parseOptionalId(customerIdField, "Customer ID") : null;
            List<OrderDTO> loaded = orderService.searchOrders(status, user, orderId, customerId);
            currentOrders = loaded;
            tableModel.setRowCount(0);
            for (OrderDTO order : loaded) {
                tableModel.addRow(new Object[]{
                    Integer.valueOf(order.getOrderId()), order.getOrderStatus(),
                    safe(order.getLocation()), formatDate(order.getOrderDate()),
                    order.getEmployeeId() == null ? "-" : order.getEmployeeId(),
                    order.getCustomerId() == null ? "-" : order.getCustomerId(),
                    formatMoney(order.getDeliveryFee())
                });
            }
        } catch (RuntimeException ex) {
            if (showError) {
                JOptionPane.showMessageDialog(this, "Could not load orders.\n" + ex.getMessage(),
                        "Orders Loading Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Integer parseOptionalId(JTextField field, String fieldName) {
        String value = field.getText().trim();
        if (value.isEmpty()) return null;
        try {
            int id = Integer.parseInt(value);
            if (id <= 0) throw new NumberFormatException();
            return Integer.valueOf(id);
        } catch (NumberFormatException ex) {
            throw new OrderException(fieldName + " must be a positive whole number.");
        }
    }

    private OrderDTO getSelectedOrder() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order first.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        int orderId = ((Number) tableModel.getValueAt(modelRow, 0)).intValue();
        for (OrderDTO order : currentOrders) {
            if (order.getOrderId() == orderId) return order;
        }
        JOptionPane.showMessageDialog(this, "The selected order is no longer available. Refresh the list.",
                "Order Not Found", JOptionPane.WARNING_MESSAGE);
        return null;
    }

    private void performPrimaryAction() {
        OrderDTO order = getSelectedOrder();
        if (order == null) return;

        if (orderService.canManageOrders(user)) {
            if (OrderService.PENDING.equals(status)) {
                changeStatus(order, OrderService.APPROVED, "Approve this order and assign an available driver?");
            } else if (OrderService.APPROVED.equals(status)) {
                changeStatus(order, OrderService.OUT_FOR_DELIVERY, "Start delivery for this order?");
            } else if (OrderService.OUT_FOR_DELIVERY.equals(status)) {
                changeStatus(order, OrderService.COMPLETED, "Confirm that this order has been delivered?");
            } else if (OrderService.CANCELLED.equals(status)) {
                changeStatus(order, OrderService.APPROVED, "Restore this order and assign an available driver?");
            } else if (OrderService.COMPLETED.equals(status)) {
                deleteSelectedOrder(order);
            }
        } else if (orderService.isDriverUser(user)
                && OrderService.OUT_FOR_DELIVERY.equals(status)) {
            changeStatus(order, OrderService.COMPLETED, "Confirm that you delivered this order?");
        }
    }

    private void performSecondaryAction() {
        OrderDTO order = getSelectedOrder();
        if (order == null) return;

        if (OrderService.CANCELLED.equals(status) || OrderService.COMPLETED.equals(status)) {
            if (orderService.canManageOrders(user)) deleteSelectedOrder(order);
            return;
        }

        String actorQuestion = orderService.isCustomer(user)
                ? "Are you sure you want to cancel your order?"
                : (OrderService.PENDING.equals(status) ? "Reject this order?" : "Cancel this order?");
        String newStatus = OrderService.CANCELLED;
        changeStatus(order, newStatus, actorQuestion);
    }

    private void changeStatus(OrderDTO order, String nextStatus, String confirmationText) {
        int answer = JOptionPane.showConfirmDialog(this, confirmationText,
                "Confirm Order Action", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            String message = orderService.changeStatus(
                    order.getOrderId(), order.getOrderStatus(), nextStatus, user);
            JOptionPane.showMessageDialog(this, message, "Order Updated",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshOrdersTable(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Action Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedOrder(OrderDTO order) {
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete order #" + order.getOrderId() + "? This action cannot be undone.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            orderService.deleteOrder(order.getOrderId(), user);
            JOptionPane.showMessageDialog(this, "Order deleted successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshOrdersTable(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Order Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSelectedOrderDetails() {
        OrderDTO order = getSelectedOrder();
        if (order == null) return;
        try {
            order = orderService.getOrder(order.getOrderId(), user);
            StringBuilder details = new StringBuilder();
            details.append("Order ID: ").append(order.getOrderId()).append('\n');
            details.append("Status: ").append(order.getOrderStatus()).append('\n');
            details.append("Location: ").append(safe(order.getLocation())).append('\n');
            details.append("Order Date: ").append(formatDate(order.getOrderDate())).append('\n');
            details.append("Delivery Fee: ").append(formatMoney(order.getDeliveryFee())).append('\n');
            if (!orderService.isCustomer(user)) {
                details.append("Employee ID: ")
                        .append(order.getEmployeeId() == null ? "Not assigned" : order.getEmployeeId())
                        .append('\n');
                details.append("Customer ID: ")
                        .append(order.getCustomerId() == null ? "-" : order.getCustomerId())
                        .append('\n');
            }
            JOptionPane.showMessageDialog(this, details.toString(),
                    "Order Details", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Details Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hideColumn(int columnIndex) {
        table.getColumnModel().getColumn(columnIndex).setMinWidth(0);
        table.getColumnModel().getColumn(columnIndex).setMaxWidth(0);
        table.getColumnModel().getColumn(columnIndex).setPreferredWidth(0);
    }

    private String formatDate(LocalDateTime date) {
        return date == null ? "-" : DATE_FORMAT.format(date);
    }

    private String formatMoney(BigDecimal amount) {
        return amount == null ? "-" : amount.toPlainString();
    }

    private String safe(String value) { return value == null ? "-" : value; }
}
