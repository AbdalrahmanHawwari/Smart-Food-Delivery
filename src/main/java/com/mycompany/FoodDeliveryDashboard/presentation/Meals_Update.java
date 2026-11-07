package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Meals_Update extends JPanel {

    private static final Color DARK = new Color(53, 18, 15);
    private static final Color LABEL_GOLD = new Color(255, 204, 0);
    private static final Color TITLE_COLOR = new Color(255, 204, 153);
    private static final Color FIELD_COLOR = new Color(105, 90, 80);
    private static final Color BUTTON_GOLD = new Color(230, 162, 60);

    private final MealService mealService;
    private final Integer fixedRestaurantId;

    private final JTextField idField = new JTextField(22);
    private final JTextField nameField = new JTextField(22);
    private final JTextField priceField = new JTextField(22);
    private final JTextField typeField = new JTextField(22);
    private final JTextField restaurantIdField = new JTextField(22);

    private boolean mealLoaded;

    public Meals_Update(MealService mealService, Integer fixedRestaurantId) {
        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }
        this.mealService = mealService;
        this.fixedRestaurantId = fixedRestaurantId;

        setOpaque(true);
        setBackground(DARK);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 22, 15, 22));

        JLabel title = new JLabel("Update Meal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TITLE_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(6, 6, 12, 6));

        configureField(idField);
        configureField(nameField);
        configureField(priceField);
        configureField(typeField);
        configureField(restaurantIdField);

        if (fixedRestaurantId != null) {
            restaurantIdField.setText(String.valueOf(fixedRestaurantId));
            restaurantIdField.setEditable(false);
        }
        setDetailsEnabled(false);

        JButton loadButton = new JButton("Load Meal");
        styleButton(loadButton);
        loadButton.addActionListener(event -> loadMeal());

        JButton updateButton = new JButton("Update");
        styleButton(updateButton);
        updateButton.addActionListener(event -> updateMeal());

        JButton clearButton = new JButton("Clear");
        styleButton(clearButton);
        clearButton.addActionListener(event -> clearForm());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 7, 6, 7);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        add(title, c);

        addFieldRow("Meals ID", idField, 1, c);
        JPanel loadPanel = new JPanel();
        loadPanel.setOpaque(false);
        loadPanel.add(loadButton);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        add(loadPanel, c);

        addFieldRow("Meals Name", nameField, 3, c);
        addFieldRow("Price", priceField, 4, c);
        addFieldRow("Type", typeField, 5, c);
        addFieldRow("Restaurants ID", restaurantIdField, 6, c);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(updateButton);
        buttons.add(clearButton);
        c.gridx = 0;
        c.gridy = 7;
        c.gridwidth = 2;
        add(buttons, c);
    }

    private void addFieldRow(String labelText, JTextField field,
                             int row, GridBagConstraints base) {
        GridBagConstraints labelConstraints = (GridBagConstraints) base.clone();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.gridwidth = 1;
        labelConstraints.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(LABEL_GOLD);
        add(label, labelConstraints);

        GridBagConstraints fieldConstraints = (GridBagConstraints) base.clone();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 0.65;
        add(field, fieldConstraints);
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

    private void configureField(JTextField field) {
        field.setBackground(FIELD_COLOR);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
    }

    private void styleButton(JButton button) {
        button.setBackground(BUTTON_GOLD);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setFocusPainted(false);
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}
