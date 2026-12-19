package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Restaurants_Display extends JPanel {

    private static final Logger LOGGER =
            Logger.getLogger(Restaurants_Display.class.getName());

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    private final RestaurantsService restaurantsService;
    private final boolean canManageRestaurants;
    private final JFrame parentFrame;

    private DefaultTableModel tableModel;
    private Timer refreshTimer;
    private RestaurantNavigationHandler navigationHandler;

    public interface RestaurantNavigationHandler {
        void openMenu(JFrame parent, int restaurantId);
        void viewRestaurantForCustomers(JFrame parent, int restaurantId);
    }

    public Restaurants_Display(
            JFrame parent,
            RestaurantsService restaurantsService,
            boolean canManageRestaurants) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException(
                    "RestaurantsService cannot be null."
            );
        }

        this.parentFrame = parent;
        this.restaurantsService = restaurantsService;
        this.canManageRestaurants = canManageRestaurants;

        initComponents();
        configureTable();
        configureAppearance();
        configureActions();

        refreshRestaurantData();

        refreshTimer = new Timer(5000, e -> refreshRestaurantData(false));
        refreshTimer.start();
    }

    public void setNavigationHandler(RestaurantNavigationHandler handler) {
        this.navigationHandler = handler;
    }

    private void configureAppearance() {

        jLabel1.setBackground(new Color(153, 153, 153));
        jLabel1.setForeground(Color.BLACK);

        JButton[] buttons = {jButton2, jButton3};
        for (JButton button : buttons) {
            button.setBackground(new Color(230, 162, 60));
            button.setForeground(Color.BLACK);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            button.setFocusPainted(false);
        }

        // This action belongs to the management side of the module.
        if (!canManageRestaurants) {
            jButton3.setEnabled(false);
            jButton3.setText("");
            jButton3.setOpaque(false);
            jButton3.setContentAreaFilled(false);
            jButton3.setBorderPainted(false);
        }
    }

    private void configureActions() {
        jButton2.addActionListener(e -> openMenu());
        jButton3.addActionListener(e -> viewRestaurantForCustomers());
    }

    private void configureTable() {

        tableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Restaurant ID",
                    "Restaurant Name",
                    "Location",
                    "City",
                    "Opening Time",
                    "Closing Time",
                    "Status",
                    "Mode",
                    "Latitude",
                    "Longitude"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jTable1.setModel(tableModel);
        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jTable1.setRowHeight(25);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        jTable1.getTableHeader().setReorderingAllowed(false);
        jTable1.setFillsViewportHeight(true);

        int[] widths = {85, 145, 150, 95, 95, 95, 85, 85, 105, 105};

        for (int i = 0; i < widths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            jTable1.getColumnModel().getColumn(i).setResizable(false);
        }

        jTable1.setDefaultRenderer(Object.class, new RestaurantTableRenderer());

        jScrollPane2.setHorizontalScrollBarPolicy(
                javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        jScrollPane2.setVerticalScrollBarPolicy(
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        jScrollPane2.setOpaque(false);
        jScrollPane2.getViewport().setOpaque(false);
    }

    public void refreshRestaurantData() {
        refreshRestaurantData(true);
    }

    private void refreshRestaurantData(boolean showError) {

        tableModel.setRowCount(0);

        try {
            List<RestaurantsDTO> restaurants = canManageRestaurants
                    ? restaurantsService.getAllRestaurants()
                    : restaurantsService.getAvailableRestaurants();

            for (RestaurantsDTO restaurant : restaurants) {
                tableModel.addRow(new Object[]{
                    restaurant.getRestaurantsId(),
                    restaurant.getRestaurantsName(),
                    restaurant.getLocation(),
                    restaurant.getCity(),
                    restaurant.getOpeningTime().format(TIME_FORMAT),
                    restaurant.getClosingTime().format(TIME_FORMAT),
                    restaurant.getRestaurantStatus(),
                    restaurant.getRestaurantMode(),
                    coordinateText(restaurant.getLatitude()),
                    coordinateText(restaurant.getLongitude())
                });
            }

        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to load restaurants.", ex);
            if (showError) {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to load restaurants.\n" + ex.getMessage(),
                        "Restaurant Loading Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        jTable1.revalidate();
        jTable1.repaint();
    }

    private String coordinateText(Double value) {
        return value == null ? "Not set" : String.format(java.util.Locale.US, "%.7f", value);
    }

    private Integer getSelectedRestaurantId() {

        int selectedRow = jTable1.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a restaurant first.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        int modelRow = jTable1.convertRowIndexToModel(selectedRow);
        return (Integer) tableModel.getValueAt(modelRow, 0);
    }

    private void openMenu() {

        Integer restaurantId = getSelectedRestaurantId();
        if (restaurantId == null) {
            return;
        }

        if (navigationHandler == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "The restaurant menu page has not been connected yet.",
                    "Navigation",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        navigationHandler.openMenu(parentFrame, restaurantId);
    }

    private void viewRestaurantForCustomers() {

        Integer restaurantId = getSelectedRestaurantId();
        if (restaurantId == null) {
            return;
        }

        if (navigationHandler == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "The customer restaurant page has not been connected yet.",
                    "Navigation",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        navigationHandler.viewRestaurantForCustomers(parentFrame, restaurantId);
    }

    public JTable getRestaurantTable() {
        return jTable1;
    }

    @Override
    public void removeNotify() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (refreshTimer != null && !refreshTimer.isRunning()) {
            refreshTimer.start();
        }
    }

    private static class RestaurantTableRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
            );

            int modelRow = table.convertRowIndexToModel(row);
            String status = String.valueOf(table.getModel().getValueAt(modelRow, 6));
            String mode = String.valueOf(table.getModel().getValueAt(modelRow, 7));

            if (isSelected) {
                component.setBackground(new Color(180, 180, 255));
            } else if ("inactive".equalsIgnoreCase(status)) {
                component.setBackground(new Color(255, 200, 200));
            } else if ("closed".equalsIgnoreCase(mode)) {
                component.setBackground(new Color(255, 244, 204));
            } else {
                component.setBackground(new Color(200, 255, 200));
            }

            return component;
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setOpaque(false);
        jPanel1.setOpaque(false);

        jLabel1.setBackground(new Color(153, 153, 153));
        jLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel1.setForeground(Color.BLACK);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setText("View");
        jLabel1.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel1.setOpaque(true);

        jButton2.setBackground(new Color(230, 162, 60));
        jButton2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton2.setForeground(Color.BLACK);
        jButton2.setText("Menu");
        jButton2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jButton3.setBackground(new Color(230, 162, 60));
        jButton3.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton3.setForeground(Color.BLACK);
        jButton3.setText("View for Customers");
        jButton3.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jScrollPane2.setOpaque(false);
        jTable1.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Restaurant ID", "Restaurant Name", "Location", "City",
                    "Opening Time", "Closing Time", "Status", "Mode", "Latitude", "Longitude"
                }
        ));
        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jScrollPane2.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(43, 43, 43))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 485, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGap(0, 660, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING,
                            javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGap(0, 623, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE,
                            javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }

    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
}
