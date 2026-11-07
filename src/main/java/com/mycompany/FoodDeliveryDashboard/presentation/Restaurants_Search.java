package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Represents the "Restaurants Search" panel in the Food Delivery Dashboard application.
 * Provides advanced filtering and searching capabilities by ID, Name, and Status,
 * along with administrative actions such as deleting, deactivating, reactivating, and changing restaurant operational modes.
 * 
 * @author Abdalrahman Hawwari
 */
public class Restaurants_Search extends JPanel {

    /** Logger instance for tracking search queries, administrative actions, and errors within this panel. */
    private static final Logger LOGGER =
            Logger.getLogger(Restaurants_Search.class.getName());

    /** Service responsible for business logic regarding restaurants. */
    private final RestaurantsService restaurantsService;
    
    /** Standard line border applied to form labels. */
    private final Border labelBorder = BorderFactory.createLineBorder(Color.BLACK, 2);
    
    /** Table model managing the search result rows and columns. */
    private DefaultTableModel tableModel;

    /**
     * Constructs a new Restaurants_Search panel.
     * Validates dependencies, initializes components, configures appearance, tables, filters, and action listeners.
     *
     * @param restaurantsService The restaurants service instance.
     * @throws IllegalArgumentException if restaurantsService is null.
     */
    public Restaurants_Search(RestaurantsService restaurantsService) {

        if (restaurantsService == null) {
            throw new IllegalArgumentException(
                    "RestaurantsService cannot be null."
            );
        }

        this.restaurantsService = restaurantsService;

        initComponents();
        configureAppearance();
        configureTable();
        configureFilters();
        configureActions();
    }

    /**
     * Configures the custom fonts, background/foreground colors, alignments, and visual styles
     * for form labels, input text fields, checkboxes, and action buttons.
     */
    private void configureAppearance() {

        JLabel[] labels = {jLabel5, jLabel11, jLabel13, jLabel14};

        for (JLabel label : labels) {
            label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            label.setBackground(new Color(255, 204, 0));
            label.setForeground(Color.BLACK);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setOpaque(true);
            label.setBorder(labelBorder);
            label.setPreferredSize(new Dimension(80, 30));
        }

        jLabel5.setBackground(new Color(255, 204, 153));
        jLabel5.setFont(new Font("Segoe UI", Font.PLAIN, 24));

        javax.swing.JTextField[] fields = {jTextField25, jTextField30};
        for (javax.swing.JTextField field : fields) {
            field.setBackground(new Color(53, 18, 15));
            field.setForeground(Color.WHITE);
            field.setCaretColor(Color.WHITE);
            field.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        }

        JCheckBox[] checks = {jCheckBox1, jCheckBox2};
        for (JCheckBox check : checks) {
            check.setBackground(new Color(53, 18, 15));
            check.setForeground(new Color(255, 240, 217));
            check.setOpaque(true);
        }

        JButton[] buttons = {
            jButton9, jButton5, jButton4, jButton1, jButton6, jButton7
        };

        for (JButton button : buttons) {
            button.setBackground(new Color(230, 162, 60));
            button.setForeground(Color.BLACK);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            button.setFocusPainted(false);
        }

        jButton9.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    /**
     * Configures document filters for text fields to restrict inputs (e.g., numeric-only for ID field).
     */
    private void configureFilters() {
        ((AbstractDocument) jTextField25.getDocument())
                .setDocumentFilter(new NumericFilter());
    }

    /**
     * Configures the table model, column widths, row heights, and custom cell renderers.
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
        jTable1.setDefaultRenderer(Object.class, new RestaurantTableRenderer());

        int[] widths = {85, 145, 115, 90, 95, 95, 85, 85};
        for (int i = 0; i < widths.length; i++) {
            jTable1.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            jTable1.getColumnModel().getColumn(i).setResizable(false);
        }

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
     * Binds action listeners to search and administrative buttons.
     */
    private void configureActions() {
        jButton9.addActionListener(e -> performSearch());
        jButton1.addActionListener(e -> deleteSelectedRestaurant());
        jButton5.addActionListener(e -> deactivateSelectedRestaurant());
        jButton4.addActionListener(e -> reactivateSelectedRestaurant());
        jButton6.addActionListener(e -> setSelectedRestaurantMode("closed"));
        jButton7.addActionListener(e -> setSelectedRestaurantMode("open"));
    }

    /**
     * Validates that at least one search criterion or status filter is provided before executing a search.
     *
     * @return true if valid, false otherwise.
     */
    private boolean isSearchValid() {

        if (jTextField25.getText().trim().isEmpty()
                && jTextField30.getText().trim().isEmpty()
                && !jCheckBox1.isSelected()
                && !jCheckBox2.isSelected()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill at least one field or select a status!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        return true;
    }

    /**
     * Gathers search parameters from input fields and checkboxes, calls the service layer,
     * and populates the table with search results.
     */
    private void performSearch() {

        if (!isSearchValid()) {
            return;
        }

        try {
            Integer restaurantId = null;
            String idText = jTextField25.getText().trim();

            if (!idText.isEmpty()) {
                restaurantId = Integer.parseInt(idText);
            }

            String name = jTextField30.getText().trim();
            if (name.isEmpty()) {
                name = null;
            }

            String status = getSelectedStatusFilter();

            loadRestaurants(
                    restaurantsService.searchRestaurants(
                            restaurantId,
                            name,
                            status
                    )
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Restaurant ID must be a valid number.",
                    "Invalid ID",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (RuntimeException ex) {
            showError("Search Error", ex);
        }
    }

    /**
     * Determines the status filter string based on selected checkboxes.
     *
     * @return "active", "inactive", or null if both/neither are selected.
     */
    private String getSelectedStatusFilter() {

        boolean active = jCheckBox1.isSelected();
        boolean inactive = jCheckBox2.isSelected();

        if (active && !inactive) {
            return "active";
        }

        if (!active && inactive) {
            return "inactive";
        }

        // Both selected means no status restriction.
        return null;
    }

    /**
     * Populates the table model with a list of restaurant DTOs.
     *
     * @param restaurants List of restaurants to display.
     */
    private void loadRestaurants(List<RestaurantsDTO> restaurants) {

        tableModel.setRowCount(0);

        for (RestaurantsDTO restaurant : restaurants) {
            tableModel.addRow(new Object[]{
                restaurant.getRestaurantsId(),
                restaurant.getRestaurantsName(),
                restaurant.getLocation(),
                restaurant.getCity(),
                restaurant.getOpeningTime().toString(),
                restaurant.getClosingTime().toString(),
                restaurant.getRestaurantStatus(),
                restaurant.getRestaurantMode()
            });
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
     * Prompts for confirmation and deletes the selected restaurant record.
     */
    private void deleteSelectedRestaurant() {

        Integer id = getSelectedRestaurantId();
        if (id == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this restaurant?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            restaurantsService.deleteRestaurant(id);
            JOptionPane.showMessageDialog(this, "Restaurant deleted successfully.");
            performSearchAfterAction();
        } catch (RuntimeException ex) {
            showError("Delete Restaurant Error", ex);
        }
    }

    /**
     * Prompts for confirmation and deactivates the selected restaurant.
     */
    private void deactivateSelectedRestaurant() {

        Integer id = getSelectedRestaurantId();
        if (id == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to deactivate this restaurant?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            restaurantsService.deactivateRestaurant(id);
            JOptionPane.showMessageDialog(this, "Restaurant deactivated successfully.");
            performSearchAfterAction();
        } catch (RuntimeException ex) {
            showError("Deactivate Restaurant Error", ex);
        }
    }

    /**
     * Reactivates the selected restaurant.
     */
    private void reactivateSelectedRestaurant() {

        Integer id = getSelectedRestaurantId();
        if (id == null) {
            return;
        }

        try {
            restaurantsService.reactivateRestaurant(id);
            JOptionPane.showMessageDialog(this, "Restaurant reactivated successfully.");
            performSearchAfterAction();
        } catch (RuntimeException ex) {
            showError("Reactivate Restaurant Error", ex);
        }
    }

    /**
     * Updates the operational mode (e.g., "open" or "closed") for the selected restaurant.
     *
     * @param mode The target mode string.
     */
    private void setSelectedRestaurantMode(String mode) {

        Integer id = getSelectedRestaurantId();
        if (id == null) {
            return;
        }

        try {
            restaurantsService.setRestaurantMode(id, mode);
            JOptionPane.showMessageDialog(
                    this,
                    "Restaurant mode changed to " + mode + ".",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
            performSearchAfterAction();
        } catch (RuntimeException ex) {
            showError("Restaurant Mode Error", ex);
        }
    }

    /**
     * Re-runs the search query automatically after any management action to keep table data fresh.
     */
    private void performSearchAfterAction() {

        // Keep the current search filters after any management action.
        Integer restaurantId = null;
        String idText = jTextField25.getText().trim();

        try {
            if (!idText.isEmpty()) {
                restaurantId = Integer.parseInt(idText);
            }
        } catch (NumberFormatException ex) {
            restaurantId = null;
        }

        String name = jTextField30.getText().trim();
        if (name.isEmpty()) {
            name = null;
        }

        loadRestaurants(
                restaurantsService.searchRestaurants(
                        restaurantId,
                        name,
                        getSelectedStatusFilter()
                )
        );
    }

    /**
     * Logs and displays error dialog messages.
     *
     * @param title Error dialog title.
     * @param ex    The runtime exception caught.
     */
    private void showError(String title, RuntimeException ex) {
        LOGGER.log(Level.SEVERE, title, ex);
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    public JButton getb1() {
        return jButton1;
    }

    public JButton getb2() {
        return jButton4;
    }

    public JButton getb3() {
        return jButton5;
    }

    public JTable getRestaurantTable() {
        return jTable1;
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

    /**
     * Document filter restricting text input strictly to numeric digits [0-9].
     */
    private static class NumericFilter extends DocumentFilter {

        @Override
        public void insertString(
                FilterBypass fb,
                int offset,
                String text,
                AttributeSet attributes) throws BadLocationException {

            if (text == null || text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attributes);
            }
        }

        @Override
        public void replace(
                FilterBypass fb,
                int offset,
                int length,
                String text,
                AttributeSet attributes) throws BadLocationException {

            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attributes);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel6 = new javax.swing.JPanel();
        jTextField25 = new javax.swing.JTextField();
        jButton9 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jTextField30 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jLabel14 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();

        setOpaque(false);
        jPanel6.setOpaque(false);

        jTextField25.setBackground(new Color(53, 18, 15));
        jTextField25.setForeground(Color.WHITE);
        jTextField25.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jButton9.setBackground(new Color(230, 162, 60));
        jButton9.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jButton9.setForeground(Color.BLACK);
        jButton9.setText("Search");

        jLabel5.setBackground(new Color(255, 204, 153));
        jLabel5.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        jLabel5.setForeground(Color.BLACK);
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setText("Search By");
        jLabel5.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel5.setOpaque(true);

        jTextField30.setBackground(new Color(53, 18, 15));
        jTextField30.setForeground(Color.WHITE);
        jTextField30.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        jLabel11.setBackground(new Color(255, 204, 0));
        jLabel11.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jLabel11.setForeground(Color.BLACK);
        jLabel11.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel11.setText("Restaurants ID");
        jLabel11.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel11.setOpaque(true);

        jLabel13.setBackground(new Color(255, 204, 0));
        jLabel13.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jLabel13.setForeground(Color.BLACK);
        jLabel13.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel13.setText("Restaurants Name");
        jLabel13.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel13.setOpaque(true);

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

        jCheckBox1.setBackground(new Color(53, 18, 15));
        jCheckBox1.setForeground(new Color(255, 240, 217));
        jCheckBox1.setText("Active");
        jCheckBox1.setOpaque(true);

        jCheckBox2.setBackground(new Color(53, 18, 15));
        jCheckBox2.setForeground(new Color(255, 240, 217));
        jCheckBox2.setText("Inactive");
        jCheckBox2.setOpaque(true);

        jLabel14.setBackground(new Color(255, 204, 0));
        jLabel14.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        jLabel14.setForeground(Color.BLACK);
        jLabel14.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel14.setText("Status");
        jLabel14.setBorder(BorderFactory.createMatteBorder(2, 2, 2, 2, Color.BLACK));
        jLabel14.setOpaque(true);

        jButton5.setBackground(new Color(230, 162, 60));
        jButton5.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton5.setForeground(Color.BLACK);
        jButton5.setText("Deactivate");
        jButton5.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jButton4.setBackground(new Color(230, 162, 60));
        jButton4.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton4.setForeground(Color.BLACK);
        jButton4.setText("Reactivate");
        jButton4.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jButton1.setBackground(new Color(230, 162, 60));
        jButton1.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton1.setForeground(Color.BLACK);
        jButton1.setText("Delete");
        jButton1.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jButton6.setBackground(new Color(230, 162, 60));
        jButton6.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton6.setForeground(Color.BLACK);
        jButton6.setText("Closed");
        jButton6.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jButton7.setBackground(new Color(230, 162, 60));
        jButton7.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jButton7.setForeground(Color.BLACK);
        jButton7.setText("Open");
        jButton7.setBorder(BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGap(257, 257, 257)
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                                        .addComponent(jTextField25, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jTextField30, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jCheckBox1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jCheckBox2))
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 54, Short.MAX_VALUE)
                                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField25, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField30, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox1)
                    .addComponent(jCheckBox2)
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE,
                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE,
                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
    }

    // Variables declaration - DO NOT MODIFY //
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton9;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField25;
    private javax.swing.JTextField jTextField30;
    // End of variables declaration //
}