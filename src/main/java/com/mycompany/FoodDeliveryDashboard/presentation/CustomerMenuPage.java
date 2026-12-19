package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Customer "Menu" page. The customer chooses a city, then a restaurant that has
 * branches in that city, then a branch, and finally sees the menu with a cart.
 */
final class CustomerMenuPage extends JPanel {

    private static final String STEP_CITIES = "cities";
    private static final String STEP_BRANDS = "brands";
    private static final String STEP_BRANCHES = "branches";
    private static final String STEP_MENU = "menu";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final CustomerPortal portal;
    private final CardLayout steps = new CardLayout();
    private final JPanel stepPanel = new JPanel(steps);
    private final JPanel breadcrumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

    private final CustomerUi.WrapPanel citiesGrid = new CustomerUi.WrapPanel();
    private final CustomerUi.WrapPanel brandsGrid = new CustomerUi.WrapPanel();
    private final CustomerUi.WrapPanel branchesGrid = new CustomerUi.WrapPanel();
    private final CustomerUi.WrapPanel mealsGrid = new CustomerUi.WrapPanel();

    private final JPanel cartRows = new JPanel();
    private final JLabel cartTotal = CustomerUi.heading("0.00 ILS", 18);
    private final JLabel menuTitle = CustomerUi.heading("", 22);
    private final JLabel menuSubtitle = CustomerUi.muted("");
    private final JButton placeOrderButton = CustomerUi.goldButton("Place Order");

    private List<RestaurantsDTO> restaurants = new ArrayList<RestaurantsDTO>();
    private String selectedCity;
    private String selectedBrandKey;
    private RestaurantsDTO selectedBranch;
    private String currentStep = STEP_CITIES;

    private final Map<Integer, MealDTO> menuById = new LinkedHashMap<Integer, MealDTO>();
    private final Map<Integer, Integer> cart = new LinkedHashMap<Integer, Integer>();

    CustomerMenuPage(CustomerPortal portal) {
        this.portal = portal;

        setLayout(new BorderLayout());
        setBackground(CustomerUi.BACKGROUND);

        breadcrumb.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(CustomerUi.BACKGROUND);
        top.setBorder(BorderFactory.createEmptyBorder(12, 22, 2, 22));
        top.add(breadcrumb, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        stepPanel.setBackground(CustomerUi.BACKGROUND);
        stepPanel.add(wrapStep("Where do you want to order?",
                "Choose your city to see the restaurants that deliver there.", citiesGrid), STEP_CITIES);
        stepPanel.add(wrapStep("Choose a restaurant", "", brandsGrid), STEP_BRANDS);
        stepPanel.add(wrapStep("Choose a branch", "", branchesGrid), STEP_BRANCHES);
        stepPanel.add(buildMenuStep(), STEP_MENU);
        add(stepPanel, BorderLayout.CENTER);

        placeOrderButton.addActionListener(event -> placeOrder());
    }

    private JPanel wrapStep(String title, String subtitle, CustomerUi.WrapPanel grid) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CustomerUi.BACKGROUND);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(8, 22, 4, 22));
        JLabel heading = CustomerUi.heading(title, 24);
        heading.setName("stepTitle");
        header.add(heading);
        JLabel sub = CustomerUi.muted(subtitle);
        sub.setName("stepSubtitle");
        header.add(sub);

        panel.add(header, BorderLayout.NORTH);
        panel.add(CustomerUi.scroll(grid), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMenuStep() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CustomerUi.BACKGROUND);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(8, 22, 4, 22));
        header.add(menuTitle);
        header.add(menuSubtitle);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(header, BorderLayout.NORTH);
        left.add(CustomerUi.scroll(mealsGrid), BorderLayout.CENTER);
        panel.add(left, BorderLayout.CENTER);

        // ---- cart ----
        JPanel cartPanel = new JPanel(new BorderLayout(0, 8));
        cartPanel.setBackground(new Color(255, 252, 246));
        cartPanel.setPreferredSize(new Dimension(290, 0));
        cartPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 2, 0, 0, CustomerUi.HEADER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel cartTitle = CustomerUi.heading("Your cart", 20);
        cartPanel.add(cartTitle, BorderLayout.NORTH);

        cartRows.setOpaque(false);
        cartRows.setLayout(new BoxLayout(cartRows, BoxLayout.Y_AXIS));
        javax.swing.JScrollPane rowsScroll = CustomerUi.scroll(cartRows);
        rowsScroll.getViewport().setBackground(new Color(255, 252, 246));
        cartPanel.add(rowsScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(CustomerUi.heading("Meals total", 15), BorderLayout.WEST);
        totalRow.add(cartTotal, BorderLayout.EAST);
        bottom.add(totalRow);
        bottom.add(javax.swing.Box.createVerticalStrut(4));
        bottom.add(CustomerUi.muted("<html>Delivery fee is calculated at checkout.</html>"));
        bottom.add(javax.swing.Box.createVerticalStrut(10));

        placeOrderButton.setAlignmentX(0f);
        placeOrderButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        bottom.add(placeOrderButton);
        bottom.add(javax.swing.Box.createVerticalStrut(6));

        JButton clear = CustomerUi.button("Clear cart");
        clear.setAlignmentX(0f);
        clear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        clear.addActionListener(event -> {
            cart.clear();
            refreshCart();
            rebuildMeals();
        });
        bottom.add(clear);

        cartPanel.add(bottom, BorderLayout.SOUTH);
        panel.add(cartPanel, BorderLayout.EAST);
        return panel;
    }

    // ---------------------------------------------------------------- navigation

    /** Called when the Menu tab is selected: reloads data and shows the current step. */
    void refresh() {
        restaurants = portal.activeRestaurants();

        if (selectedBranch != null && !stillAvailable(selectedBranch)) {
            resetSelection();
        }

        showStep(currentStep);
    }

    private boolean stillAvailable(RestaurantsDTO branch) {
        for (RestaurantsDTO restaurant : restaurants) {
            if (restaurant.getRestaurantsId() == branch.getRestaurantsId()) {
                return true;
            }
        }
        return false;
    }

    private void resetSelection() {
        selectedCity = null;
        selectedBrandKey = null;
        selectedBranch = null;
        cart.clear();
        menuById.clear();
        currentStep = STEP_CITIES;
    }

    /** Jumps straight to a branch's menu (from the Restaurants page). */
    void openBranch(RestaurantsDTO branch) {
        restaurants = portal.activeRestaurants();

        if (selectedBranch == null || selectedBranch.getRestaurantsId() != branch.getRestaurantsId()) {
            cart.clear();
        }

        selectedCity = branch.getCity();
        selectedBrandKey = CustomerRestaurantsPage.brandKey(branch.getRestaurantsName());
        selectedBranch = branch;
        showStep(STEP_MENU);
    }

    private void showStep(String step) {

        currentStep = step;

        switch (step) {
            case STEP_BRANDS:
                buildBrandsStep();
                break;
            case STEP_BRANCHES:
                buildBranchesStep();
                break;
            case STEP_MENU:
                buildMenuContent();
                break;
            default:
                currentStep = STEP_CITIES;
                buildCitiesStep();
                break;
        }

        steps.show(stepPanel, currentStep);
        rebuildBreadcrumb();
    }

    private void rebuildBreadcrumb() {

        breadcrumb.removeAll();

        addCrumb("Cities", STEP_CITIES, !STEP_CITIES.equals(currentStep));

        if (selectedCity != null && !STEP_CITIES.equals(currentStep)) {
            addSeparator();
            addCrumb(selectedCity, STEP_BRANDS, !STEP_BRANDS.equals(currentStep));
        }

        if (selectedBrandKey != null && (STEP_BRANCHES.equals(currentStep) || STEP_MENU.equals(currentStep))) {
            addSeparator();
            String brandName = selectedBranch != null ? selectedBranch.getRestaurantsName() : selectedBrandKey;
            addCrumb(brandName, STEP_BRANCHES, !STEP_BRANCHES.equals(currentStep));
        }

        if (STEP_MENU.equals(currentStep) && selectedBranch != null) {
            addSeparator();
            addCrumb(branchLabel(selectedBranch), STEP_MENU, false);
        }

        breadcrumb.revalidate();
        breadcrumb.repaint();
    }

    private void addCrumb(String text, String step, boolean clickable) {
        JButton crumb = new JButton(text);
        crumb.setFont(new Font("Segoe UI", clickable ? Font.PLAIN : Font.BOLD, 14));
        crumb.setForeground(clickable ? CustomerUi.ACCENT_DARK : CustomerUi.TEXT);
        crumb.setContentAreaFilled(false);
        crumb.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        crumb.setFocusPainted(false);
        crumb.setEnabled(clickable);
        crumb.addActionListener(event -> showStep(step));
        breadcrumb.add(crumb);
    }

    private void addSeparator() {
        JLabel arrow = new JLabel("\u203A");
        arrow.setForeground(CustomerUi.MUTED);
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 18));
        breadcrumb.add(arrow);
    }

    // ------------------------------------------------------------------ steps

    private void buildCitiesStep() {

        citiesGrid.removeAll();

        Map<String, Integer> counts = new TreeMap<String, Integer>(String.CASE_INSENSITIVE_ORDER);
        Map<String, java.util.Set<String>> brandsPerCity =
                new TreeMap<String, java.util.Set<String>>(String.CASE_INSENSITIVE_ORDER);

        for (RestaurantsDTO restaurant : restaurants) {
            String city = restaurant.getCity() == null ? "" : restaurant.getCity().trim();
            if (city.isEmpty()) {
                continue;
            }
            counts.merge(city, 1, Integer::sum);
            brandsPerCity.computeIfAbsent(city, c -> new java.util.TreeSet<String>())
                    .add(CustomerRestaurantsPage.brandKey(restaurant.getRestaurantsName()));
        }

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {

            String city = entry.getKey();
            int brands = brandsPerCity.get(city).size();

            BufferedImage picture = CustomerUi.cityImage(city,
                    CustomerUi.CARD_WIDTH - 4, CustomerUi.IMAGE_HEIGHT);

            JButton choose = CustomerUi.button("Order in " + city);
            choose.addActionListener(event -> {
                selectedCity = city;
                selectedBrandKey = null;
                selectedBranch = null;
                cart.clear();
                showStep(STEP_BRANDS);
            });

            citiesGrid.add(CustomerUi.card(picture, city,
                    brands + (brands == 1 ? " restaurant" : " restaurants")
                            + " \u2022 " + entry.getValue() + (entry.getValue() == 1 ? " branch" : " branches"),
                    choose));
        }

        if (citiesGrid.getComponentCount() == 0) {
            citiesGrid.add(CustomerUi.centered("<html>No cities are available right now.</html>"));
        }

        citiesGrid.revalidate();
        citiesGrid.repaint();
    }

    private List<RestaurantsDTO> branchesInSelectedCity() {
        List<RestaurantsDTO> result = new ArrayList<RestaurantsDTO>();
        for (RestaurantsDTO restaurant : restaurants) {
            if (restaurant.getCity() != null && selectedCity != null
                    && restaurant.getCity().trim().equalsIgnoreCase(selectedCity.trim())) {
                result.add(restaurant);
            }
        }
        return result;
    }

    private void buildBrandsStep() {

        brandsGrid.removeAll();
        updateStepHeader(STEP_BRANDS, "Restaurants in " + selectedCity,
                "Pick a restaurant that has a branch in " + selectedCity + ".");

        Map<String, List<RestaurantsDTO>> brands =
                CustomerRestaurantsPage.groupByBrand(branchesInSelectedCity());

        for (Map.Entry<String, List<RestaurantsDTO>> entry : brands.entrySet()) {

            List<RestaurantsDTO> branches = entry.getValue();
            String name = branches.get(0).getRestaurantsName();

            boolean anyOpen = false;
            for (RestaurantsDTO branch : branches) {
                anyOpen |= CustomerPortal.isOpen(branch);
            }

            BufferedImage picture = CustomerUi.withBadge(
                    CustomerUi.cover(CustomerUi.bannerFor(name),
                            CustomerUi.CARD_WIDTH - 4, CustomerUi.IMAGE_HEIGHT),
                    anyOpen ? "Open now" : "Closed",
                    anyOpen ? CustomerUi.GREEN : CustomerUi.RED);

            JButton choose = CustomerUi.button("Choose branch");
            final String key = entry.getKey();
            choose.addActionListener(event -> {
                selectedBrandKey = key;
                selectedBranch = null;
                cart.clear();
                showStep(STEP_BRANCHES);
            });

            brandsGrid.add(CustomerUi.card(picture, name,
                    branches.size() + (branches.size() == 1 ? " branch" : " branches")
                            + " in " + selectedCity,
                    choose));
        }

        if (brandsGrid.getComponentCount() == 0) {
            brandsGrid.add(CustomerUi.centered(
                    "<html>No restaurants have a branch in this city yet.</html>"));
        }

        brandsGrid.revalidate();
        brandsGrid.repaint();
    }

    private void buildBranchesStep() {

        branchesGrid.removeAll();

        List<RestaurantsDTO> branches = new ArrayList<RestaurantsDTO>();
        for (RestaurantsDTO branch : branchesInSelectedCity()) {
            if (CustomerRestaurantsPage.brandKey(branch.getRestaurantsName()).equals(selectedBrandKey)) {
                branches.add(branch);
            }
        }

        String name = branches.isEmpty() ? "" : branches.get(0).getRestaurantsName();
        updateStepHeader(STEP_BRANCHES, name + " - branches in " + selectedCity,
                "Choose the branch you want to order from.");

        branches.sort(Comparator.comparing(b -> b.getLocation() == null ? "" : b.getLocation(),
                String.CASE_INSENSITIVE_ORDER));

        for (RestaurantsDTO branch : branches) {

            boolean open = CustomerPortal.isOpen(branch);

            BufferedImage picture = CustomerUi.withBadge(
                    CustomerUi.cover(CustomerUi.bannerFor(name),
                            CustomerUi.CARD_WIDTH - 4, CustomerUi.IMAGE_HEIGHT),
                    open ? "Open" : "Closed",
                    open ? CustomerUi.GREEN : CustomerUi.RED);

            String hours = branch.getOpeningTime() == null || branch.getClosingTime() == null
                    ? ""
                    : branch.getOpeningTime().format(TIME) + " - " + branch.getClosingTime().format(TIME);

            JButton choose = CustomerUi.button("Open menu");
            choose.addActionListener(event -> {
                if (selectedBranch == null
                        || selectedBranch.getRestaurantsId() != branch.getRestaurantsId()) {
                    cart.clear();
                }
                selectedBranch = branch;
                showStep(STEP_MENU);
            });

            branchesGrid.add(CustomerUi.card(picture, branchLabel(branch), hours, choose));
        }

        if (branchesGrid.getComponentCount() == 0) {
            branchesGrid.add(CustomerUi.centered("<html>No branches found.</html>"));
        }

        branchesGrid.revalidate();
        branchesGrid.repaint();
    }

    private void updateStepHeader(String step, String title, String subtitle) {
        JPanel panel = (JPanel) stepPanel.getComponent(indexOf(step));
        for (java.awt.Component component : ((JPanel) panel.getComponent(0)).getComponents()) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                if ("stepTitle".equals(label.getName())) {
                    label.setText(title);
                } else if ("stepSubtitle".equals(label.getName())) {
                    label.setText(subtitle);
                }
            }
        }
    }

    private int indexOf(String step) {
        switch (step) {
            case STEP_CITIES: return 0;
            case STEP_BRANDS: return 1;
            case STEP_BRANCHES: return 2;
            default: return 3;
        }
    }

    private static String branchLabel(RestaurantsDTO branch) {
        String location = branch.getLocation() == null ? "" : branch.getLocation().trim();
        return location.isEmpty() ? branch.getCity() : location + ", " + branch.getCity();
    }

    // ------------------------------------------------------------------ menu

    private void buildMenuContent() {

        if (selectedBranch == null) {
            showStep(STEP_CITIES);
            return;
        }

        menuTitle.setText(selectedBranch.getRestaurantsName());
        menuSubtitle.setText(branchLabel(selectedBranch)
                + (CustomerPortal.isOpen(selectedBranch) ? "  \u2022  Open now" : "  \u2022  Currently closed"));

        menuById.clear();

        try {
            for (MealDTO meal : portal.getMealService()
                    .getMealsByRestaurant(selectedBranch.getRestaurantsId())) {
                menuById.put(meal.getMealsId(), meal);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load the menu.\n" + ex.getMessage(),
                    "Menu Loading Error", JOptionPane.ERROR_MESSAGE);
        }

        cart.keySet().retainAll(menuById.keySet());

        rebuildMeals();
        refreshCart();
    }

    private void rebuildMeals() {

        mealsGrid.removeAll();

        for (MealDTO meal : menuById.values()) {
            mealsGrid.add(mealCard(meal));
        }

        if (menuById.isEmpty()) {
            mealsGrid.add(CustomerUi.centered("<html>This branch has no meals yet.</html>"));
        }

        mealsGrid.revalidate();
        mealsGrid.repaint();
    }

    private JPanel mealCard(MealDTO meal) {

        BufferedImage picture = CustomerUi.cover(
                CustomerUi.mealImageFor(meal.getMealsName(), meal.getType()),
                CustomerUi.CARD_WIDTH - 4, CustomerUi.IMAGE_HEIGHT);

        int quantity = cart.getOrDefault(meal.getMealsId(), 0);

        JLabel quantityLabel = new JLabel(String.valueOf(quantity), SwingConstants.CENTER);
        quantityLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        quantityLabel.setPreferredSize(new Dimension(34, 30));

        JButton minus = CustomerUi.button("\u2212");
        JButton plus = CustomerUi.button("+");
        for (JButton b : new JButton[] {minus, plus}) {
            b.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            b.setFont(new Font("Segoe UI", Font.BOLD, 18));
        }

        minus.addActionListener(event -> changeQuantity(meal, -1, quantityLabel));
        plus.addActionListener(event -> changeQuantity(meal, +1, quantityLabel));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        controls.setOpaque(false);
        controls.add(minus);
        controls.add(quantityLabel);
        controls.add(plus);

        String price = money(meal.getPrice()) + " ILS";
        String type = meal.getType() == null ? "" : meal.getType();

        return CustomerUi.card(picture, meal.getMealsName(), type + "  \u2022  " + price, controls);
    }

    private void changeQuantity(MealDTO meal, int delta, JLabel quantityLabel) {

        int current = cart.getOrDefault(meal.getMealsId(), 0);
        int next = Math.max(0, Math.min(99, current + delta));

        if (next == 0) {
            cart.remove(meal.getMealsId());
        } else {
            cart.put(meal.getMealsId(), next);
        }

        quantityLabel.setText(String.valueOf(next));
        refreshCart();
    }

    private void refreshCart() {

        cartRows.removeAll();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {

            MealDTO meal = menuById.get(entry.getKey());
            if (meal == null) {
                continue;
            }

            BigDecimal subtotal = meal.getPrice().multiply(BigDecimal.valueOf(entry.getValue()));
            total = total.add(subtotal);

            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

            JLabel name = new JLabel("<html>" + entry.getValue() + " \u00d7 "
                    + CustomerUi.escape(meal.getMealsName()) + "</html>");
            name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            row.add(name, BorderLayout.CENTER);

            JLabel price = new JLabel(money(subtotal));
            price.setFont(new Font("Segoe UI", Font.BOLD, 13));
            row.add(price, BorderLayout.EAST);

            cartRows.add(row);
        }

        if (cart.isEmpty()) {
            cartRows.add(CustomerUi.muted("<html>Your cart is empty.<br>Add meals with the + button.</html>"));
        }

        cartTotal.setText(money(total) + " ILS");

        boolean canOrder = !cart.isEmpty();
        placeOrderButton.setEnabled(canOrder);

        cartRows.revalidate();
        cartRows.repaint();
    }

    private void placeOrder() {

        if (selectedBranch == null || cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one meal to your cart first.",
                    "Empty Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (portal.isPreviewMode()) {
            JOptionPane.showMessageDialog(this,
                    "This is a customer preview. Only customer accounts can place orders.",
                    "Preview Mode", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (!CustomerPortal.isOpen(selectedBranch)) {
            JOptionPane.showMessageDialog(this,
                    "This branch is not currently accepting orders.",
                    "Branch Closed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            OrderCheckoutFrame checkout = new OrderCheckoutFrame(
                    portal, portal.getUser(), selectedBranch,
                    portal.getMealService(), new LinkedHashMap<Integer, Integer>(cart));

            cart.clear();
            refreshCart();
            rebuildMeals();

            portal.setVisible(false);
            checkout.setVisible(true);

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not start checkout:\n" + ex.getMessage(),
                    "Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String money(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
