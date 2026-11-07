package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Meals_Add extends JPanel {

    private static final Color DARK = new Color(53, 18, 15);
    private static final Color LABEL_GOLD = new Color(255, 204, 0);
    private static final Color TITLE_COLOR = new Color(255, 204, 153);
    private static final Color FIELD_COLOR = new Color(105, 90, 80);
    private static final Color BUTTON_GOLD = new Color(230, 162, 60);

    private final MealService mealService;
    private final Integer fixedRestaurantId;

    private final JTextField nameField = new JTextField(22);
    private final JTextField priceField = new JTextField(22);
    private final JTextField typeField = new JTextField(22);
    private final JTextField restaurantIdField = new JTextField(22);

    public Meals_Add(MealService mealService, Integer fixedRestaurantId) {
        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }
        this.mealService = mealService;
        this.fixedRestaurantId = fixedRestaurantId;

        setOpaque(true);
        setBackground(DARK);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Add Meal", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TITLE_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 20, 8));

        configureField(nameField);
        configureField(priceField);
        configureField(typeField);
        configureField(restaurantIdField);
        if (fixedRestaurantId != null) {
            restaurantIdField.setText(String.valueOf(fixedRestaurantId));
            restaurantIdField.setEditable(false);
        }

        JButton addButton = new JButton("Add");
        styleButton(addButton);
        addButton.addActionListener(event -> addMeal());

        JButton clearButton = new JButton("Clear");
        styleButton(clearButton);
        clearButton.addActionListener(event -> clearFields());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        add(title, c);

        c.gridwidth = 1;
        c.weightx = 0.35;
        addFieldRow("Meals Name", nameField, 1, c);
        addFieldRow("Price", priceField, 2, c);
        addFieldRow("Type", typeField, 3, c);
        addFieldRow("Restaurants ID", restaurantIdField, 4, c);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(clearButton);
        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 2;
        c.weightx = 1;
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
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(LABEL_GOLD);
        add(label, labelConstraints);

        GridBagConstraints fieldConstraints = (GridBagConstraints) base.clone();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 0.65;
        add(field, fieldConstraints);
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

    private void configureField(JTextField field) {
        field.setBackground(FIELD_COLOR);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
    }

    private void styleButton(JButton button) {
        button.setBackground(BUTTON_GOLD);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setFocusPainted(false);
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}
