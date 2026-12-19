package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Customer "Restaurants" page: restaurant brands as picture cards; selecting a brand
 * lists its branches (for example one in Rafidia, one at the Circle, ...).
 */
final class CustomerRestaurantsPage extends JPanel {

    private static final String VIEW_BRANDS = "brands";
    private static final String VIEW_BRANCHES = "branches";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final CustomerPortal portal;
    private final CardLayout views = new CardLayout();

    private final CustomerUi.WrapPanel brandsGrid = new CustomerUi.WrapPanel();
    private final CustomerUi.WrapPanel branchesGrid = new CustomerUi.WrapPanel();
    private final JTextField searchField = new JTextField();
    private final JLabel branchesTitle = CustomerUi.heading("", 24);
    private final JLabel branchesSubtitle = CustomerUi.muted("");

    private List<RestaurantsDTO> restaurants = new ArrayList<RestaurantsDTO>();
    private String selectedBrandKey;

    CustomerRestaurantsPage(CustomerPortal portal) {
        this.portal = portal;

        setLayout(views);
        setBackground(CustomerUi.BACKGROUND);

        add(buildBrandsView(), VIEW_BRANDS);
        add(buildBranchesView(), VIEW_BRANCHES);
    }

    private JPanel buildBrandsView() {

        JPanel view = new JPanel(new BorderLayout());
        view.setBackground(CustomerUi.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(CustomerUi.BACKGROUND);
        top.setBorder(BorderFactory.createEmptyBorder(14, 22, 4, 22));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new javax.swing.BoxLayout(titles, javax.swing.BoxLayout.Y_AXIS));
        titles.add(CustomerUi.heading("Choose a restaurant", 26));
        titles.add(CustomerUi.muted("Pick a restaurant to see all of its branches."));
        top.add(titles, BorderLayout.WEST);

        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        searchField.setToolTipText("Search restaurants");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CustomerUi.HEADER, 2),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { rebuildBrands(); }
            @Override public void removeUpdate(DocumentEvent e) { rebuildBrands(); }
            @Override public void changedUpdate(DocumentEvent e) { rebuildBrands(); }
        });

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 14));
        search.setOpaque(false);
        search.add(CustomerUi.muted("Search:"));
        search.add(searchField);
        top.add(search, BorderLayout.EAST);

        view.add(top, BorderLayout.NORTH);
        view.add(CustomerUi.scroll(brandsGrid), BorderLayout.CENTER);
        return view;
    }

    private JPanel buildBranchesView() {

        JPanel view = new JPanel(new BorderLayout());
        view.setBackground(CustomerUi.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setBackground(CustomerUi.BACKGROUND);
        top.setBorder(BorderFactory.createEmptyBorder(14, 22, 4, 22));

        JButton back = CustomerUi.goldButton("\u2190 All restaurants");
        back.addActionListener(event -> views.show(this, VIEW_BRANDS));
        top.add(back, BorderLayout.WEST);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new javax.swing.BoxLayout(titles, javax.swing.BoxLayout.Y_AXIS));
        titles.add(branchesTitle);
        titles.add(branchesSubtitle);
        top.add(titles, BorderLayout.CENTER);

        view.add(top, BorderLayout.NORTH);
        view.add(CustomerUi.scroll(branchesGrid), BorderLayout.CENTER);
        return view;
    }

    /** Reloads the restaurants and shows the brand list. */
    void refresh() {
        restaurants = portal.activeRestaurants();
        rebuildBrands();
        views.show(this, VIEW_BRANDS);
    }

    private void rebuildBrands() {

        String filter = searchField.getText().trim().toLowerCase(Locale.ROOT);
        Map<String, List<RestaurantsDTO>> brands = groupByBrand(restaurants);

        brandsGrid.removeAll();

        for (Map.Entry<String, List<RestaurantsDTO>> entry : brands.entrySet()) {

            List<RestaurantsDTO> branches = entry.getValue();
            String name = branches.get(0).getRestaurantsName();

            if (!filter.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }

            TreeSet<String> cities = new TreeSet<String>();
            boolean anyOpen = false;
            for (RestaurantsDTO branch : branches) {
                cities.add(branch.getCity());
                anyOpen |= CustomerPortal.isOpen(branch);
            }

            String subtitle = branches.size() + (branches.size() == 1 ? " branch" : " branches")
                    + " \u2022 " + String.join(", ", cities);

            java.awt.image.BufferedImage picture = CustomerUi.withBadge(
                    CustomerUi.cover(CustomerUi.bannerFor(name),
                            CustomerUi.CARD_WIDTH - 4, CustomerUi.IMAGE_HEIGHT),
                    anyOpen ? "Open now" : "Closed",
                    anyOpen ? CustomerUi.GREEN : CustomerUi.RED);

            JButton view = CustomerUi.button("View branches");
            final String key = entry.getKey();
            view.addActionListener(event -> showBranches(key));

            brandsGrid.add(CustomerUi.card(picture, name, subtitle, view));
        }

        if (brandsGrid.getComponentCount() == 0) {
            brandsGrid.add(CustomerUi.centered("<html>No restaurants are available right now.</html>"));
        }

        brandsGrid.revalidate();
        brandsGrid.repaint();
    }

    private void showBranches(String brandKey) {

        selectedBrandKey = brandKey;
        List<RestaurantsDTO> branches = groupByBrand(restaurants).get(brandKey);

        branchesGrid.removeAll();

        if (branches == null || branches.isEmpty()) {
            views.show(this, VIEW_BRANDS);
            return;
        }

        String name = branches.get(0).getRestaurantsName();
        branchesTitle.setText(name);
        branchesSubtitle.setText(branches.size() + (branches.size() == 1 ? " branch" : " branches")
                + " - choose a branch to see its menu");

        branches.sort(Comparator.comparing(RestaurantsDTO::getCity, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(b -> b.getLocation() == null ? "" : b.getLocation(),
                        String.CASE_INSENSITIVE_ORDER));

        for (RestaurantsDTO branch : branches) {

            boolean open = CustomerPortal.isOpen(branch);

            java.awt.image.BufferedImage picture = CustomerUi.withBadge(
                    CustomerUi.cover(CustomerUi.bannerFor(name),
                            CustomerUi.CARD_WIDTH - 4, CustomerUi.IMAGE_HEIGHT),
                    open ? "Open" : "Closed",
                    open ? CustomerUi.GREEN : CustomerUi.RED);

            String place = (branch.getLocation() == null || branch.getLocation().trim().isEmpty())
                    ? branch.getCity()
                    : branch.getLocation().trim() + ", " + branch.getCity();

            String hours = branch.getOpeningTime() == null || branch.getClosingTime() == null
                    ? ""
                    : branch.getOpeningTime().format(TIME) + " - " + branch.getClosingTime().format(TIME);

            JButton menu = CustomerUi.button("View menu");
            menu.addActionListener(event -> portal.openMenuForBranch(branch));

            branchesGrid.add(CustomerUi.card(picture, place, hours, menu));
        }

        branchesGrid.revalidate();
        branchesGrid.repaint();
        views.show(this, VIEW_BRANCHES);
    }

    /** Groups branches by restaurant name (case-insensitive), sorted by name. */
    static Map<String, List<RestaurantsDTO>> groupByBrand(List<RestaurantsDTO> source) {

        List<RestaurantsDTO> sorted = new ArrayList<RestaurantsDTO>(source);
        sorted.sort(Comparator.comparing(r -> r.getRestaurantsName() == null ? "" : r.getRestaurantsName(),
                String.CASE_INSENSITIVE_ORDER));

        Map<String, List<RestaurantsDTO>> result = new LinkedHashMap<String, List<RestaurantsDTO>>();

        for (RestaurantsDTO restaurant : sorted) {
            String key = brandKey(restaurant.getRestaurantsName());
            result.computeIfAbsent(key, k -> new ArrayList<RestaurantsDTO>()).add(restaurant);
        }

        return result;
    }

    static String brandKey(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }
}
