package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.LayoutStyle;
import javax.swing.table.DefaultTableModel;

/**
 * Lists the meals of a restaurant (or of every restaurant for administrators).
 */
public class Meals_Display extends JPanel {

    private final MealService mealService;
    private final Integer restaurantId;
    private final boolean canManageMeals;

    private final DefaultTableModel tableModel;
    private final JTable table;

    public Meals_Display(MealService mealService, Integer restaurantId,
                         boolean canManageMeals) {

        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }

        this.mealService = mealService;
        this.restaurantId = restaurantId;
        this.canManageMeals = canManageMeals;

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
        UiTheme.setColumnWidths(table, 90, 210, 100, 130, 110);

        setOpaque(false);

        JLabel title = UiTheme.title("Menu");
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JButton refreshButton = UiTheme.button("Refresh");
        refreshButton.addActionListener(event -> refreshMealData());

        JButton deleteButton = UiTheme.button("Delete");
        deleteButton.addActionListener(event -> deleteSelectedMeal());
        deleteButton.setVisible(canManageMeals);

        GroupLayout layout = new GroupLayout(this);
        setLayout(layout);

        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(title, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                .addComponent(scrollPane)
                .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(refreshButton, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED,
                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(deleteButton, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                        .addContainerGap()));

        layout.setVerticalGroup(
                layout.createSequentialGroup()
                .addGap(6)
                .addComponent(title, GroupLayout.PREFERRED_SIZE, 50, GroupLayout.PREFERRED_SIZE)
                .addGap(12)
                .addComponent(scrollPane, GroupLayout.DEFAULT_SIZE, 470, Short.MAX_VALUE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(refreshButton, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE)
                        .addComponent(deleteButton, GroupLayout.PREFERRED_SIZE, 40, GroupLayout.PREFERRED_SIZE))
                .addContainerGap());

        refreshMealData();
    }

    /** Reloads the table from the service layer. */
    public final void refreshMealData() {

        tableModel.setRowCount(0);

        try {
            List<MealDTO> meals = restaurantId == null
                    ? mealService.getAllMeals()
                    : mealService.getMealsByRestaurant(restaurantId);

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

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load meals.\n" + ex.getMessage(),
                    "Meal Loading Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedMeal() {

        if (!canManageMeals) {
            JOptionPane.showMessageDialog(this,
                    "You are not authorized to delete meals.",
                    "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedViewRow = table.getSelectedRow();

        if (selectedViewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a meal first.",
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
            refreshMealData();

            JOptionPane.showMessageDialog(this,
                    "Meal deleted successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (MealException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not delete meal.\n" + ex.getMessage(),
                    "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
