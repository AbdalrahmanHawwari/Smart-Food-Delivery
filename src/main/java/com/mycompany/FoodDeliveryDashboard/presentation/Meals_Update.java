package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.math.BigDecimal;
import java.util.Optional;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Form for loading an existing meal by ID and updating its details.
 */
public class Meals_Update extends JPanel {

    private final MealService mealService;
    private final Integer fixedRestaurantId;

    private final JTextField idField = UiTheme.field();
    private final JTextField nameField = UiTheme.field();
    private final JTextField priceField = UiTheme.field();
    private final JTextField typeField = UiTheme.field();
    private final JTextField restaurantIdField = UiTheme.field();

    private boolean mealLoaded;

    public Meals_Update(MealService mealService, Integer fixedRestaurantId) {

        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }

        this.mealService = mealService;
        this.fixedRestaurantId = fixedRestaurantId;

        if (fixedRestaurantId != null) {
            restaurantIdField.setText(String.valueOf(fixedRestaurantId));
            restaurantIdField.setEditable(false);
        }

        setDetailsEnabled(false);
        setOpaque(false);

        JLabel title = UiTheme.title("Update Meal");

        JButton loadButton = UiTheme.button("Load");
        loadButton.addActionListener(event -> loadMeal());

        JButton clearButton = UiTheme.button("Clear");
        clearButton.addActionListener(event -> clearForm());

        JButton updateButton = UiTheme.button("Update");
        updateButton.addActionListener(event -> updateMeal());

        JComponent[][] rows = {
            {UiTheme.formLabel("Meals ID"), idField},
            {UiTheme.formLabel("Meals Name"), nameField},
            {UiTheme.formLabel("Price"), priceField},
            {UiTheme.formLabel("Type"), typeField},
            {UiTheme.formLabel("Restaurants ID"), restaurantIdField}
        };

        UiTheme.buildForm(this, title, rows, new JButton[]{loadButton, clearButton, updateButton});
    }

    private void loadMeal() {

        String idText = idField.getText().trim();

        if (idText.isEmpty()) {
            showMessage("Enter the Meals ID first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int mealId = Integer.parseInt(idText);
            Optional<MealDTO> result = mealService.findMealById(mealId);

            if (!result.isPresent()) {
                mealLoaded = false;
                setDetailsEnabled(false);
                showMessage("Meal ID was not found.", "Not found", JOptionPane.WARNING_MESSAGE);
                return;
            }

            MealDTO meal = result.get();

            if (fixedRestaurantId != null
                    && meal.getRestaurantsId() != fixedRestaurantId.intValue()) {
                mealLoaded = false;
                setDetailsEnabled(false);
                showMessage("This meal does not belong to the selected restaurant.",
                        "Access denied", JOptionPane.WARNING_MESSAGE);
                return;
            }

            nameField.setText(meal.getMealsName());
            priceField.setText(meal.getPrice().toPlainString());
            typeField.setText(meal.getType());
            restaurantIdField.setText(String.valueOf(meal.getRestaurantsId()));

            mealLoaded = true;
            setDetailsEnabled(true);

        } catch (NumberFormatException ex) {
            showMessage("Meals ID must be a valid integer.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);

        } catch (MealException ex) {
            showMessage("Could not load meal.\n" + ex.getMessage(),
                    "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMeal() {

        if (!mealLoaded) {
            showMessage("Load a meal before updating it.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int mealId = Integer.parseInt(idField.getText().trim());

            int restaurantsId = fixedRestaurantId == null
                    ? Integer.parseInt(restaurantIdField.getText().trim())
                    : fixedRestaurantId.intValue();

            mealService.updateMeal(
                    mealId,
                    nameField.getText().trim(),
                    new BigDecimal(priceField.getText().trim()),
                    typeField.getText().trim(),
                    restaurantsId
            );

            showMessage("Meal updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            clearForm();

        } catch (NumberFormatException ex) {
            showMessage("Meals ID, Price and Restaurant ID must be valid numbers.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);

        } catch (MealException ex) {
            showMessage("Could not update meal.\n" + ex.getMessage(),
                    "Update Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        typeField.setText("");
        restaurantIdField.setText(fixedRestaurantId == null
                ? "" : String.valueOf(fixedRestaurantId));

        mealLoaded = false;
        setDetailsEnabled(false);
    }

    private void setDetailsEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        priceField.setEnabled(enabled);
        typeField.setEnabled(enabled);
        restaurantIdField.setEnabled(enabled && fixedRestaurantId == null);
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}
