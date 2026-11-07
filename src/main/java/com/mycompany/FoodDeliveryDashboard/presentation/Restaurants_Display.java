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

/**
 * Represents the "Restaurants Display" panel in the Food Delivery Dashboard application.
 * Manages displaying restaurants in a table, real-time data refreshing via Swing Timer,
 * custom row rendering based on status/mode, and navigation handling for menus and customer views.
 * 
 * @author Abdalrahman Hawwari
 */
public class Restaurants_Display extends JPanel {

    /** Logger instance for tracking application events and errors within this panel. */
    private static final Logger LOGGER =
            Logger.getLogger(Restaurants_Display.class.getName());

    /** Formatter for displaying restaurant opening and closing times (HH:mm). */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    /** Service responsible for business logic regarding restaurants. */
    private final RestaurantsService restaurantsService;
    
    /** Flag indicating whether the current user has management privileges. */
    private final boolean canManageRestaurants;
    
    /** Reference to the parent frame container. */
    private final JFrame parentFrame;

    /** Table model managing the restaurant rows and columns. */
    private DefaultTableModel tableModel;
    
    /** Timer for periodically auto-refreshing restaurant data from the database. */
    private Timer refreshTimer;
    
    /** Handler interface for managing navigation actions (opening menus or customer views). */
    private RestaurantNavigationHandler navigationHandler;

    /**
     * Interface defining navigation actions for restaurants.
     */
    public interface RestaurantNavigationHandler {
        void openMenu(JFrame parent, int restaurantId);
        void viewRestaurantForCustomers(JFrame parent, int restaurantId);
    }

    /**
     * Constructs a new Restaurants_Display panel.
     * Validates dependencies, initializes UI components, configures tables and appearance,
     * and starts the auto-refresh timer.
     *
     * @param parent               The parent JFrame.
     * @param restaurantsService   The restaurants service instance.
     * @param canManageRestaurants Boolean flag for administrative permissions.
     * @throws IllegalArgumentException if restaurantsService is null.
     */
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

        // Initialize and start a timer to refresh data every 5 seconds silently
        refreshTimer = new Timer(5000, e -> refreshRestaurantData(false));
        refreshTimer.start();
    }

    /**
     * Sets the navigation handler for handling menu and customer view transitions.
     *
     * @param handler The RestaurantNavigationHandler implementation.
     */
    public void setNavigationHandler(RestaurantNavigationHandler handler) {
        this.navigationHandler = handler;
    }

    /**
     * Configures visual styles, colors, and fonts for buttons and title labels,
     * and disables management buttons if the user lacks sufficient privileges.
     */
    private void configureAppearance() {

        jLabel1.setBackground(new Color(255, 204, 153));
        jLabel1.setForeground(Color.BLACK);

        JButton[] buttons = {jButton2, jButton3};
        for (JButton button : buttons) {
            button.setBackground(new Color(230, 162, 60));
            button.setForeground(Color.BLACK);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            button.setFocusPainted(false);
        }

        // If the user cannot manage restaurants, disable the customer view/management action button.
        if (!canManageRestaurants) {
            jButton3.setEnabled(false);
            jButton3.setText("");
            jButton3.setOpaque(false);
            jButton3.setContentAreaFilled(false);
            jButton3.setBorderPainted(false);
        }
    }

    /**
     * Binds action listeners to action buttons.
     */
    private void configureActions() {
        jButton2.addActionListener(e -> openMenu());
        jButton3.addActionListener(e -> viewRestaurantForCustomers());
    }

    /**
     * Configures the table model, column properties, row heights, and custom cell renderers.
     */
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
                    "Mode"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all table cells non-editable
            }
        };

        jTable1.setModel(tableModel);
        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        jTable1.setRowHeight(25);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        jTable1.getTableHeader().setReorderingAllowed(false);
        jTable1.setFillsViewportHeight(true);

        int[] widths = {85, 145, 115, 90, 95, 95, 85, 85};

        for (int i = 0; i < widths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            jTable1.getColumnModel().getColumn(i).setResizable(false);
        }

        // Apply custom cell renderer for dynamic row/cell coloring based on status and mode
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

    /**
     * Refreshes restaurant data and displays error dialogs if retrieval fails.
     */
    public void refreshRestaurantData() {
        refreshRestaurantData(true);
    }

    /**
     * Fetches the latest restaurant data from the service layer and populates the table.
     *
     * @param showError Flag indicating whether to display error message dialogs upon failure.
     */
    private void refreshRestaurantData(boolean showError) {

        tableModel.setRowCount(0);

        try {
            // Admins get all restaurants, regular users get available ones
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
                    restaurant.getRestaurantMode()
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

    /**
     * Retrieves the restaurant ID corresponding to the currently selected table row.
     *
     * @return The restaurant ID integer, or null if no row is selected.
     */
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

    /**
     * Opens the menu screen for the selected restaurant.
     */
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

    /**
     * Opens the customer view screen for the selected restaurant.
     */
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

    /**
     * Returns the underlying JTable instance.
     *
     * @return JTable displaying restaurants.
     */
    public JTable getRestaurantTable() {
        return jTable1;
    }

    @Override
    public void removeNotify() {
        // Stop the background refresh timer when the panel is removed/hidden
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Restart the timer when the panel becomes visible again
        if (refreshTimer != null && !refreshTimer.isRunning()) {
            refreshTimer.start();
        }
    }

    /**
     * Custom cell renderer for the restaurant table to dynamically color rows
     * based on operational status and mode (inactive, closed, active).
     */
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
                component.setBackground(new Color(255, 200, 200)); // Light red for inactive
            } else if ("closed".equalsIgnoreCase(mode)) {
                component.setBackground(new Color(255, 244, 204)); // Light yellow for closed
            } else {
                component.setBackground(new Color(200, 255, 200)); // Light green for active/open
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

        jLabel1.setBackground(new Color(255, 204, 153));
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
                    "Opening Time", "Closing Time", "Status", "Mode"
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

    // Variables declaration - DO NOT MODIFY //
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    // End of variables declaration //
}