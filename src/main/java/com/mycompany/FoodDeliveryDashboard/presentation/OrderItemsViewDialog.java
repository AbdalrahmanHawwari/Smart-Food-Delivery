package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.OrderDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItem;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderItemsRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcOrderItemsRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Frame;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Displays an order's saved order_items plus delivery fee and final total. */
public final class OrderItemsViewDialog extends JDialog {
    private static final Color DARK = new Color(53, 18, 15);
    private static final Color GOLD = new Color(255, 204, 153);

    public OrderItemsViewDialog(Frame owner, OrderService orderService,
                                AuthenticatedUser user, int orderId) {
        super(owner, "Order Items #" + orderId, Dialog.ModalityType.APPLICATION_MODAL);
        if (orderService == null || user == null) throw new IllegalArgumentException("Order access context is required.");

        OrderDTO order = orderService.getOrder(orderId, user);
        OrderItemsRepository repository = new JdbcOrderItemsRepository();
        List<OrderItem> items = repository.findByOrderId(orderId);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 520);
        setResizable(false);
        setLocationRelativeTo(owner);
        setContentPane(UiTheme.backgroundPanel("/orders_bg.png", new BorderLayout(8, 8)));

        JLabel title = new JLabel("Order Items - Order #" + orderId, SwingConstants.CENTER);
        title.setOpaque(true);
        title.setBackground(UiTheme.TITLE_COLOR);
        title.setForeground(Color.BLACK);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        title.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        title.setPreferredSize(new java.awt.Dimension(300, 50));
        add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new Object[][]{},
                new String[]{"Meal ID", "Meal Name", "Quantity", "Unit Price", "Total Price"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        BigDecimal mealsTotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            model.addRow(new Object[]{item.getMealsId(), item.getMealsName(),
                item.getQuantity(), money(item.getUnitPrice()), money(item.getTotalPrice())});
            mealsTotal = mealsTotal.add(item.getTotalPrice());
        }
        JTable table = new JTable(model);
        table.setRowHeight(27);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        add(new JScrollPane(table), BorderLayout.CENTER);

        BigDecimal fee = order.getDeliveryFee() == null ? BigDecimal.ZERO : order.getDeliveryFee();
        BigDecimal finalTotal = mealsTotal.add(fee);
        String summaryText = "Restaurant ID: " + (order.getRestaurantsId() == null ? "-" : order.getRestaurantsId())
                + "     |     Meals: " + money(mealsTotal)
                + " ILS     |     Delivery: " + money(fee)
                + " ILS     |     Total: " + money(finalTotal) + " ILS";
        JLabel summary = new JLabel(summaryText, SwingConstants.CENTER);
        summary.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summary.setForeground(Color.BLACK);
        summary.setOpaque(true);
        summary.setBackground(UiTheme.TITLE_COLOR);
        summary.setBorder(BorderFactory.createEmptyBorder(10, 8, 12, 8));
        add(summary, BorderLayout.SOUTH);
    }

    private String money(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}
