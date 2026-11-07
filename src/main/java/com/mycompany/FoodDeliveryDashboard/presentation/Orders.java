package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.infrastructure.notifications.SmtpOrderEmailNotifier;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcOrderRepository;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Main Orders window. Status changes are always manual; no timed auto-completion exists. */
public class Orders extends JFrame {
    private static final Color SIDEBAR = new Color(53, 18, 15);
    private static final Color NAVIGATION = new Color(240, 90, 40);
    private static final Color SELECTED = new Color(200, 62, 37);
    private static final Color NAV_TEXT = new Color(255, 240, 217);
    private static final Color GOLD = new Color(230, 162, 60);

    private final JFrame parentFrame;
    private final AuthenticatedUser authenticatedUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final JButton pendingButton = navigationButton("Pending Requests");
    private final JButton approvedButton = navigationButton("Approved Requests");
    private final JButton cancelledButton = navigationButton("Cancelled Requests");
    private final JButton completedButton = navigationButton("Completed Requests");
    private final JButton activeButton = navigationButton("Active Requests");

    public Orders(JFrame parent, AuthenticatedUser user) {
        if (user == null) throw new IllegalArgumentException("AuthenticatedUser cannot be null.");
        this.parentFrame = parent;
        this.authenticatedUser = user;

        OrderService service = new OrderService(
                new JdbcOrderRepository(), new SmtpOrderEmailNotifier());

        setTitle("Orders Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(910, 640);
        setResizable(false);
        setLocationRelativeTo(parent);

        pages.setOpaque(false);
        pages.add(new Orders_Pending_Requests(service, user), OrderService.PENDING);
        pages.add(new Orders_Approved_Requests(service, user), OrderService.APPROVED);
        pages.add(new Orders_Active(service, user), OrderService.OUT_FOR_DELIVERY);
        pages.add(new Orders_Completed_Requests(service, user), OrderService.COMPLETED);
        pages.add(new Orders_Cancelled_Requests(service, user), OrderService.CANCELLED);

        buildWindow();
        configureNavigation();
        showPage(OrderService.PENDING, pendingButton);
    }

    /** Compatibility constructor for older code using (parent, userId, role). */
    public Orders(JFrame parent, int userId, String role) {
        this(parent, new AuthenticatedUser(userId, role,
                "CUSTOMER".equalsIgnoreCase(role) ? "CUSTOMER" : "EMPLOYEE"));
    }

    private void buildWindow() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(250, 242, 230));

        JPanel sidebar = new JPanel(new BorderLayout(8, 8));
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(215, 640));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 5, 18, 5));

        JLabel title = new JLabel("ORDERS", JLabel.CENTER);
        title.setForeground(NAV_TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setPreferredSize(new Dimension(205, 65));
        sidebar.add(title, BorderLayout.NORTH);

        JPanel navigation = new JPanel(new GridLayout(5, 1, 0, 9));
        navigation.setOpaque(false);
        navigation.add(pendingButton);
        navigation.add(approvedButton);
        navigation.add(activeButton);
        navigation.add(completedButton);
        navigation.add(cancelledButton);
        sidebar.add(navigation, BorderLayout.CENTER);

        JButton backButton = new JButton("Back");
        backButton.setBackground(GOLD);
        backButton.setForeground(Color.BLACK);
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        backButton.setFocusPainted(false);
        backButton.addActionListener(event -> goBack());
        JPanel backPanel = new JPanel();
        backPanel.setOpaque(false);
        backPanel.add(backButton);
        sidebar.add(backPanel, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        content.add(pages, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JButton navigationButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(NAVIGATION);
        button.setForeground(NAV_TEXT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        return button;
    }

    private void configureNavigation() {
        pendingButton.addActionListener(event -> showPage(OrderService.PENDING, pendingButton));
        approvedButton.addActionListener(event -> showPage(OrderService.APPROVED, approvedButton));
        activeButton.addActionListener(event -> showPage(OrderService.OUT_FOR_DELIVERY, activeButton));
        completedButton.addActionListener(event -> showPage(OrderService.COMPLETED, completedButton));
        cancelledButton.addActionListener(event -> showPage(OrderService.CANCELLED, cancelledButton));
    }

    private void showPage(String name, JButton selected) {
        cardLayout.show(pages, name);
        JButton[] buttons = {pendingButton, approvedButton, activeButton, completedButton, cancelledButton};
        for (JButton button : buttons) button.setBackground(NAVIGATION);
        selected.setBackground(SELECTED);
    }

    private void goBack() {
        if (parentFrame != null) parentFrame.setVisible(true);
        dispose();
    }
}
