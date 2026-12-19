package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.math.BigDecimal;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Form for adding a new meal to a restaurant's menu.
 */
public class Meals_Add extends JPanel {

    private final MealService mealService;
    private final Integer fixedRestaurantId;

    private final JTextField nameField = UiTheme.field();
    private final JTextField priceField = UiTheme.field();
    private final JTextField typeField = UiTheme.field();
    private final JTextField restaurantIdField = UiTheme.field();

    public Meals_Add(MealService mealService, Integer fixedRestaurantId) {

        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }

        this.mealService = mealService;
        this.fixedRestaurantId = fixedRestaurantId;

        if (fixedRestaurantId != null) {
            restaurantIdField.setText(String.valueOf(fixedRestaurantId));
            restaurantIdField.setEditable(false);
        }

        setOpaque(false);

        JLabel title = UiTheme.title("Add Meal");

        JButton addButton = UiTheme.button("Add");
        addButton.addActionListener(event -> addMeal());

        JButton clearButton = UiTheme.button("Clear");
        clearButton.addActionListener(event -> clearFields());

        JComponent[][] rows = {
            {UiTheme.formLabel("Meals Name"), nameField},
            {UiTheme.formLabel("Price"), priceField},
            {UiTheme.formLabel("Type"), typeField},
            {UiTheme.formLabel("Restaurants ID"), restaurantIdField}
        };

        UiTheme.buildForm(this, title, rows, new JButton[]{clearButton, addButton});
    }

    private void addMeal() {

        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String type = typeField.getText().trim();
        String restaurantText = restaurantIdField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || type.isEmpty()
                || restaurantText.isEmpty()) {
            showMessage("Please fill all required fields.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            BigDecimal price = new BigDecimal(priceText);
            int restaurantId = Integer.parseInt(restaurantText);

            int newId = mealService.addMeal(name, price, type, restaurantId);

            showMessage("Meal added successfully. Meal ID: " + newId,
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            clearFields();

        } catch (NumberFormatException ex) {
            showMessage("Price and Restaurant ID must be valid numbers.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);

        } catch (MealException ex) {
            showMessage("Could not add meal.\n" + ex.getMessage(),
                    "Add Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        priceField.setText("");
        typeField.setText("");

        if (fixedRestaurantId == null) {
            restaurantIdField.setText("");
        }
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}
