package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Searches meals by ID, name, type and restaurant, and lets managers delete a result.
 */
public class Meals_Search extends JPanel {

    private final MealService mealService;
    private final Integer fixedRestaurantId;

    private final JTextField idField = UiTheme.field();
    private final JTextField nameField = UiTheme.field();
    private final JTextField typeField = UiTheme.field();
    private final JTextField restaurantIdField = UiTheme.field();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public Meals_Search(MealService mealService, Integer fixedRestaurantId) {

        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }

        this.mealService = mealService;
        this.fixedRestaurantId = fixedRestaurantId;

        tableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Meals ID", "Meals Name", "Price", "Type", "Restaurants ID"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.setColumnWidths(table, 90, 210, 100, 130, 110);

        ((AbstractDocument) idField.getDocument()).setDocumentFilter(new DigitsOnlyFilter());
        ((AbstractDocument) restaurantIdField.getDocument()).setDocumentFilter(new DigitsOnlyFilter());

        if (fixedRestaurantId != null) {
            restaurantIdField.setText(String.valueOf(fixedRestaurantId));
            restaurantIdField.setEditable(false);
        }

        setOpaque(false);

        JLabel title = UiTheme.title("Search By");

        JPanel criteria = new JPanel(new GridLayout(2, 4, 12, 6));
        criteria.setOpaque(false);
        criteria.add(UiTheme.formLabel("Meal ID"));
        criteria.add(UiTheme.formLabel("Meal Name"));
        criteria.add(UiTheme.formLabel("Type"));
        criteria.add(UiTheme.formLabel("Restaurant ID"));
        criteria.add(idField);
        criteria.add(nameField);
        criteria.add(typeField);
        criteria.add(restaurantIdField);

        JButton searchButton = UiTheme.button("Search");
        searchButton.addActionListener(event -> performSearch());

        JButton clearButton = UiTheme.button("Clear");
        clearButton.addActionListener(event -> clearCriteria());

        JButton deleteButton = UiTheme.button("Delete");
        deleteButton.addActionListener(event -> deleteSelectedMeal());

        nameField.addActionListener(event -> performSearch());
        typeField.addActionListener(event -> performSearch());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        GroupLayout layout = new GroupLayout(this);
        setLayout(layout);

        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(title, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(criteria)
                        .addContainerGap())
                .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(clearButton, GroupLayout.PREFERRED_SIZE, 108, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED,
                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(searchButton, GroupLayout.PREFERRED_SIZE, 108, GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                .addComponent(scrollPane)
                .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(deleteButton, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)));

        layout.setVerticalGroup(
                layout.createSequentialGroup()
                .addGap(6)
                .addComponent(title, GroupLayout.PREFERRED_SIZE, 44, GroupLayout.PREFERRED_SIZE)
                .addGap(14)
                .addComponent(criteria, GroupLayout.PREFERRED_SIZE, 82, GroupLayout.PREFERRED_SIZE)
                .addGap(12)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(clearButton, GroupLayout.PREFERRED_SIZE, 42, GroupLayout.PREFERRED_SIZE)
                        .addComponent(searchButton, GroupLayout.PREFERRED_SIZE, 42, GroupLayout.PREFERRED_SIZE))
                .addGap(12)
                .addComponent(scrollPane, GroupLayout.DEFAULT_SIZE, 330, Short.MAX_VALUE)
                .addGap(10)
                .addComponent(deleteButton, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE)
                .addContainerGap());
    }

    private void performSearch() {

        try {
            Integer id = parseOptionalId(idField, "Meal ID");
            Integer restaurantId = fixedRestaurantId != null
                    ? fixedRestaurantId
                    : parseOptionalId(restaurantIdField, "Restaurant ID");

            List<MealDTO> meals = mealService.searchMeals(
                    id, nameField.getText(), typeField.getText(), restaurantId);

            tableModel.setRowCount(0);

            for (MealDTO meal : meals) {
                BigDecimal price = meal.getPrice();

                tableModel.addRow(new Object[]{
                    meal.getMealsId(),
                    meal.getMealsName(),
                    price == null ? "" : price.toPlainString(),
                    meal.getType(),
                    meal.getRestaurantsId()
                });
            }

            if (meals.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No meals matched your search.",
                        "Search", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not search meals.\n" + ex.getMessage(),
                    "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer parseOptionalId(JTextField field, String name) {

        String text = field.getText().trim();

        if (text.isEmpty()) {
            return null;
        }

        try {
            int value = Integer.parseInt(text);

            if (value <= 0) {
                throw new NumberFormatException();
            }

            return value;

        } catch (NumberFormatException ex) {
            throw new NumberFormatException(name + " must be a positive whole number.");
        }
    }

    private void clearCriteria() {
        idField.setText("");
        nameField.setText("");
        typeField.setText("");

        if (fixedRestaurantId == null) {
            restaurantIdField.setText("");
        }

        tableModel.setRowCount(0);
    }

    private void deleteSelectedMeal() {

        int selectedViewRow = table.getSelectedRow();

        if (selectedViewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a meal first.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.convertRowIndexToModel(selectedViewRow);
        int mealId = ((Number) tableModel.getValueAt(selectedRow, 0)).intValue();

        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this meal?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            mealService.deleteMeal(mealId);
            tableModel.removeRow(selectedRow);

            JOptionPane.showMessageDialog(this, "Meal deleted successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (MealException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not delete meal.\n" + ex.getMessage(),
                    "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class DigitsOnlyFilter extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                throws BadLocationException {
            if (text == null || text.matches("[0-9]+")) {
                super.insertString(fb, offset, text, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attr)
                throws BadLocationException {
            if (text == null || text.matches("[0-9]*")) {
                super.replace(fb, offset, length, text, attr);
            }
        }
    }
}
