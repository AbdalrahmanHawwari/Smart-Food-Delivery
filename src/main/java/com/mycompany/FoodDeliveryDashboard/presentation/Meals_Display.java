package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class Meals_Display extends JPanel {

    private static final Color DARK = new Color(53, 18, 15);
    private static final Color GOLD = new Color(255, 204, 0);
    private static final Color BUTTON_GOLD = new Color(230, 162, 60);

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

        setOpaque(false);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(22, 18, 18, 18));

        JLabel title = new JLabel("Meals", SwingConstants.CENTER);
        title.setOpaque(true);
        title.setBackground(DARK);
        title.setForeground(new Color(255, 240, 217));
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Meals ID", "Meals Name", "Price", "Type", "Restaurants ID"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(27);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(240, 90, 40));
        table.getTableHeader().setForeground(new Color(255, 240, 217));
        table.setSelectionBackground(new Color(255, 204, 153));
        table.setSelectionForeground(DARK);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        JButton refreshButton = new JButton("Refresh");
        styleActionButton(refreshButton);
        refreshButton.addActionListener(event -> refreshMealData());
        actions.add(refreshButton);

        if (canManageMeals) {
            JButton deleteButton = new JButton("Delete");
            styleActionButton(deleteButton);
            deleteButton.addActionListener(event -> deleteSelectedMeal());
            actions.add(deleteButton);
        }
        add(actions, BorderLayout.SOUTH);

        refreshMealData();
    }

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

    private void styleActionButton(JButton button) {
        button.setBackground(BUTTON_GOLD);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setFocusPainted(false);
    }
}
