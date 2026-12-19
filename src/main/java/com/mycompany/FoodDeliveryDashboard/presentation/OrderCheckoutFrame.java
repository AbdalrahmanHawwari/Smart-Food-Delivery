package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.application.services.OrderCheckoutService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItemSelection;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderCreationRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.DeliveryQuote;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.SerpApiDistanceService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcOrderCreationRepository;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

/** Customer checkout: Google Maps city/routing validation, menu quantities and cart. */
public final class OrderCheckoutFrame extends JFrame {
    private static final Color DARK = new Color(53, 18, 15);
    private static final Color NAV = new Color(240, 90, 40);
    private static final Color GOLD = new Color(230, 162, 60);
    private static final DecimalFormat MONEY = new DecimalFormat("0.00");

    private final JFrame parentFrame;
    private final AuthenticatedUser user;
    private final RestaurantsDTO restaurant;
    private final MealService mealService;
    private final java.util.Map<Integer, Integer> initialQuantities;
    private final OrderCheckoutService checkoutService;
    private final java.awt.CardLayout cardLayout = new java.awt.CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private final JTextField deliveryAddressField = new JTextField(34);
    private final JLabel quoteLabel = new JLabel("Enter your delivery address to calculate the fee.");
    private final JButton continueButton = new JButton("Continue to Menu");
    private DeliveryQuote deliveryQuote;

    private DefaultTableModel menuModel;
    private DefaultTableModel cartModel;
    private JTable menuTable;
    private JLabel mealsTotalLabel;
    private JLabel deliveryFeeLabel;
    private JLabel finalTotalLabel;
    private boolean changingModel;

    public OrderCheckoutFrame(JFrame parentFrame, AuthenticatedUser user,
                              RestaurantsDTO restaurant, MealService mealService) {
        this(parentFrame, user, restaurant, mealService, null);
    }

    /**
     * @param initialQuantities meal ID to quantity pre-selected by the customer
     *                          (for example from the customer menu cart); may be null
     */
    public OrderCheckoutFrame(JFrame parentFrame, AuthenticatedUser user,
                              RestaurantsDTO restaurant, MealService mealService,
                              java.util.Map<Integer, Integer> initialQuantities) {
        if (parentFrame == null || user == null || restaurant == null || mealService == null) {
            throw new IllegalArgumentException("Checkout parent, customer, restaurant and meal service are required.");
        }
        if (!(user.isCustomer()
                || "CUSTOMER".equalsIgnoreCase(safe(user.getAccountType()))
                || "CUSTOMER".equalsIgnoreCase(safe(user.getRole())))) {
            throw new OrderException("Only customers can place orders.");
        }

        this.parentFrame = parentFrame;
        this.user = user;
        this.restaurant = restaurant;
        this.mealService = mealService;
        this.initialQuantities = initialQuantities == null
                ? new java.util.HashMap<Integer, Integer>()
                : new java.util.HashMap<Integer, Integer>(initialQuantities);
        this.checkoutService = new OrderCheckoutService(
                new JdbcOrderCreationRepository(), new SerpApiDistanceService());

        setTitle("Place Order - " + restaurant.getRestaurantsName());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1020, 700);
        setMinimumSize(new java.awt.Dimension(900, 620));
        setLocationRelativeTo(parentFrame);

        cards.add(buildDeliveryLocationPage(), "location");
        cards.add(buildMenuPage(), "menu");
        setContentPane(cards);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent event) {
                if (OrderCheckoutFrame.this.parentFrame != null) {
                    OrderCheckoutFrame.this.parentFrame.setVisible(true);
                }
            }
        });
    }

    private JPanel buildDeliveryLocationPage() {
        JPanel root = UiTheme.backgroundPanel("/orders_bg.png", new BorderLayout(16, 16));
        root.setBackground(new Color(255, 240, 217));
        root.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JLabel title = titleLabel("Delivery Location");
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 8, 10, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.weightx = 1;
        JLabel restaurantLabel = new JLabel("Restaurant: " + restaurant.getRestaurantsName()
                + "  |  " + restaurant.getLocation() + ", " + restaurant.getCity());
        restaurantLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        restaurantLabel.setForeground(UiTheme.NAV_TEXT);
        form.add(restaurantLabel, c);

        c.gridy = 1; c.gridwidth = 1; c.weightx = 0.25;
        JLabel addressLabel = new JLabel("Your delivery address:");
        addressLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        addressLabel.setForeground(UiTheme.NAV_TEXT);
        form.add(addressLabel, c);

        c.gridx = 1; c.weightx = 0.75;
        styleField(deliveryAddressField);
        form.add(deliveryAddressField, c);

        JButton openMapsButton = styledButton("Open Google Maps");
        openMapsButton.addActionListener(event -> openGoogleMaps());
        JButton calculateButton = styledButton("Check City & Calculate Delivery Fee");
        calculateButton.addActionListener(event -> calculateQuote());
        continueButton.setEnabled(false);
        continueButton.setBackground(NAV);
        continueButton.setForeground(Color.WHITE);
        continueButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        continueButton.addActionListener(event -> showMenuPage());

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(openMapsButton);
        buttons.add(calculateButton);
        buttons.add(continueButton);

        quoteLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        quoteLabel.setHorizontalAlignment(SwingConstants.CENTER);
        quoteLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK, 1),
                BorderFactory.createEmptyBorder(18, 12, 18, 12)));
        quoteLabel.setOpaque(true);
        quoteLabel.setBackground(Color.WHITE);

        JLabel instructions = new JLabel(
                "<html><div style='text-align:center;'>Enter a full address, a supported Google Maps place link, or paste latitude,longitude from Google Maps. "
                + "The address must be in the same city as the restaurant.<br>"
                + "City lookup: © OpenStreetMap contributors (openstreetmap.org/copyright); "
                + "driving route: Google Maps via SerpApi.</div></html>",
                SwingConstants.CENTER);
        instructions.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instructions.setForeground(UiTheme.NAV_TEXT);

        JPanel center = new JPanel(new BorderLayout(12, 20));
        center.setOpaque(false);
        center.add(form, BorderLayout.NORTH);
        center.add(quoteLabel, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.setOpaque(false);
        south.add(instructions, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);
        center.add(south, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        deliveryAddressField.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                deliveryQuote = null;
                continueButton.setEnabled(false);
                quoteLabel.setText("Address changed. Recalculate the delivery fee.");
            }
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
        return root;
    }

    private JPanel buildMenuPage() {
        JPanel root = UiTheme.backgroundPanel("/orders_bg.png", new BorderLayout(10, 10));
        root.setBackground(new Color(255, 240, 217));
        root.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        root.add(titleLabel("Choose Meals - " + restaurant.getRestaurantsName()), BorderLayout.NORTH);

        menuModel = new DefaultTableModel(new Object[][]{},
                new String[]{"Meal ID", "Meal Name", "Type", "Unit Price (ILS)", "Quantity"}) {
            @Override public boolean isCellEditable(int row, int column) { return column == 4; }
            @Override public Class<?> getColumnClass(int column) {
                return column == 0 || column == 4 ? Integer.class : Object.class;
            }
        };
        menuTable = new JTable(menuModel);
        menuTable.setRowHeight(27);
        menuTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        menuModel.addTableModelListener(event -> {
            if (!changingModel && event.getType() == TableModelEvent.UPDATE && event.getColumn() == 4) {
                normalizeQuantity(event.getFirstRow());
                refreshCart();
            }
        });

        cartModel = new DefaultTableModel(new Object[][]{},
                new String[]{"Meal", "Qty", "Unit Price", "Subtotal"}) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel menuPanel = new JPanel(new BorderLayout(4, 4));
        menuPanel.setOpaque(false);
        menuPanel.add(sectionLabel("Menu (set quantity)"), BorderLayout.NORTH);
        menuPanel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel cartPanel = new JPanel(new BorderLayout(4, 4));
        cartPanel.setOpaque(false);
        cartPanel.add(sectionLabel("Your Cart"), BorderLayout.NORTH);
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        javax.swing.JSplitPane split = new javax.swing.JSplitPane(
                javax.swing.JSplitPane.HORIZONTAL_SPLIT, menuPanel, cartPanel);
        split.setResizeWeight(0.56);
        split.setDividerLocation(540);
        root.add(split, BorderLayout.CENTER);

        JPanel summary = new JPanel(new java.awt.GridLayout(2, 3, 8, 4));
        summary.setBackground(UiTheme.TITLE_COLOR);
        summary.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mealsTotalLabel = summaryValue("0.00 ILS");
        deliveryFeeLabel = summaryValue("0.00 ILS");
        finalTotalLabel = summaryValue("0.00 ILS");
        summary.add(summaryTitle("Meals Total"));
        summary.add(summaryTitle("Delivery Fee"));
        summary.add(summaryTitle("Final Total"));
        summary.add(mealsTotalLabel);
        summary.add(deliveryFeeLabel);
        summary.add(finalTotalLabel);

        JButton backButton = styledButton("Back to Delivery Location");
        backButton.addActionListener(event -> cardLayout.show(cards, "location"));
        JButton placeOrderButton = styledButton("Place Order");
        placeOrderButton.addActionListener(event -> placeOrder());
        JPanel footer = new JPanel(new BorderLayout(5, 5));
        footer.setOpaque(false);
        footer.add(summary, BorderLayout.CENTER);
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(backButton);
        actions.add(placeOrderButton);
        footer.add(actions, BorderLayout.SOUTH);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private void calculateQuote() {
        String address = deliveryAddressField.getText().trim();
        if (address.isEmpty()) {
            showMessage("Enter your delivery address first.", "Missing Address", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            deliveryQuote = checkoutService.calculateDeliveryQuote(restaurant, address);
            double km = deliveryQuote.getDistanceKm();
            quoteLabel.setText(String.format(
                    "Same city verified: %s  |  Driving distance: %.2f km  |  Delivery fee: %s ILS",
                    deliveryQuote.getCustomerCity(), km, money(deliveryQuote.getDeliveryFee())));
            continueButton.setEnabled(true);
        } catch (RuntimeException ex) {
            deliveryQuote = null;
            continueButton.setEnabled(false);
            quoteLabel.setText("Could not approve delivery location. See the message.");
            showMessage(ex.getMessage(), "Delivery Location Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMenuPage() {
        if (deliveryQuote == null) {
            showMessage("Calculate and verify the delivery fee first.", "Delivery Fee", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<MealDTO> meals = mealService.getMealsByRestaurant(restaurant.getRestaurantsId());
            if (meals.isEmpty()) {
                showMessage("This restaurant has no meals available yet.", "Menu Empty", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            changingModel = true;
            menuModel.setRowCount(0);
            for (MealDTO meal : meals) {
                Integer preselected = initialQuantities.get(meal.getMealsId());
                menuModel.addRow(new Object[]{meal.getMealsId(), meal.getMealsName(),
                    meal.getType(), meal.getPrice(),
                    Integer.valueOf(preselected == null ? 0 : preselected)});
            }
            changingModel = false;
            refreshCart();
            cardLayout.show(cards, "menu");
        } catch (RuntimeException ex) {
            changingModel = false;
            showMessage("Could not load restaurant menu.\n" + ex.getMessage(),
                    "Menu Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void normalizeQuantity(int row) {
        if (row < 0 || row >= menuModel.getRowCount()) return;
        Object value = menuModel.getValueAt(row, 4);
        int quantity;
        try {
            quantity = value instanceof Number ? ((Number) value).intValue()
                    : Integer.parseInt(String.valueOf(value).trim());
            if (quantity < 0 || quantity > 99) throw new NumberFormatException();
        } catch (Exception ex) {
            quantity = 0;
            showMessage("Quantity must be a whole number between 0 and 99.",
                    "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
        }
        changingModel = true;
        menuModel.setValueAt(Integer.valueOf(quantity), row, 4);
        changingModel = false;
    }

    private void refreshCart() {
        if (cartModel == null || menuModel == null) return;
        cartModel.setRowCount(0);
        BigDecimal mealsTotal = BigDecimal.ZERO;
        for (int row = 0; row < menuModel.getRowCount(); row++) {
            int quantity = ((Number) menuModel.getValueAt(row, 4)).intValue();
            if (quantity <= 0) continue;
            BigDecimal unit = asMoney(menuModel.getValueAt(row, 3));
            BigDecimal subtotal = unit.multiply(BigDecimal.valueOf(quantity))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            mealsTotal = mealsTotal.add(subtotal);
            cartModel.addRow(new Object[]{menuModel.getValueAt(row, 1), quantity,
                money(unit), money(subtotal)});
        }
        BigDecimal fee = deliveryQuote == null ? BigDecimal.ZERO : deliveryQuote.getDeliveryFee();
        mealsTotal = mealsTotal.setScale(2, java.math.RoundingMode.HALF_UP);
        if (mealsTotalLabel != null) mealsTotalLabel.setText(money(mealsTotal) + " ILS");
        if (deliveryFeeLabel != null) deliveryFeeLabel.setText(money(fee) + " ILS");
        if (finalTotalLabel != null) finalTotalLabel.setText(money(mealsTotal.add(fee)) + " ILS");
    }

    private void placeOrder() {
        if (deliveryQuote == null) {
            showMessage("Delivery fee is not verified. Go back and calculate it first.",
                    "Delivery Fee", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (menuTable.isEditing()) menuTable.getCellEditor().stopCellEditing();

        List<OrderItemSelection> selections = new ArrayList<OrderItemSelection>();
        for (int row = 0; row < menuModel.getRowCount(); row++) {
            int quantity = ((Number) menuModel.getValueAt(row, 4)).intValue();
            if (quantity > 0) {
                selections.add(new OrderItemSelection(
                        ((Number) menuModel.getValueAt(row, 0)).intValue(), quantity));
            }
        }
        if (selections.isEmpty()) {
            showMessage("Choose at least one meal and set its quantity.",
                    "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this,
                "Place this order?\nMeals: " + mealsTotalLabel.getText()
                + "\nDelivery: " + deliveryFeeLabel.getText()
                + "\nFinal: " + finalTotalLabel.getText(),
                "Confirm Order", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            OrderCreationRepository.OrderCreationResult result = checkoutService.placeOrder(
                    user, restaurant, deliveryAddressField.getText().trim(), deliveryQuote, selections);
            showMessage("Your order was created successfully.\nOrder ID: " + result.getOrderId()
                    + "\nMeals total: " + money(result.getMealsTotal()) + " ILS"
                    + "\nDelivery fee: " + money(result.getDeliveryFee()) + " ILS"
                    + "\nFinal total: " + money(result.getFinalTotal()) + " ILS"
                    + "\nStatus: Pending", "Order Submitted", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (RuntimeException ex) {
            showMessage("Could not place order.\n" + ex.getMessage(),
                    "Order Creation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openGoogleMaps() {
        String address = deliveryAddressField.getText().trim();
        try {
            String url = address.isEmpty()
                    ? "https://www.google.com/maps"
                    : "https://www.google.com/maps/search/?api=1&query="
                      + URLEncoder.encode(address, StandardCharsets.UTF_8.name());
            if (!Desktop.isDesktopSupported()) throw new IllegalStateException("Desktop browser is not available.");
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            showMessage("Could not open Google Maps: " + ex.getMessage(),
                    "Google Maps", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel titleLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(UiTheme.TITLE_COLOR);
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        label.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        label.setPreferredSize(new java.awt.Dimension(300, 46));
        return label;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setOpaque(true);
        label.setBackground(UiTheme.LABEL);
        label.setBorder(UiTheme.LABEL_BORDER);
        return label;
    }

    private JLabel summaryTitle(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JLabel summaryValue(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        return label;
    }

    private JButton styledButton(String text) {
        JButton button = new JButton(text);
        UiTheme.styleButton(button, 15);
        button.setMargin(new java.awt.Insets(10, 16, 10, 16));
        return button;
    }

    private void styleField(JTextField field) {
        field.setBackground(UiTheme.FIELD_COLOR);
        field.setForeground(UiTheme.FIELD_TEXT);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
    }

    private BigDecimal asMoney(Object value) {
        if (value instanceof BigDecimal) return (BigDecimal) value;
        return new BigDecimal(String.valueOf(value));
    }

    private String money(BigDecimal value) {
        return value == null ? "0.00" : MONEY.format(value);
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }

    private void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}
