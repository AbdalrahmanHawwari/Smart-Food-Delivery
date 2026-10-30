package com.fooddelivery.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Restaurant implements Identifiable {
    private int id;
    private final String name;
    private final Location location;
    private final double deliveryRadiusKm;
    private final double minimumOrderValue;
    private boolean open;
    private final List<MenuItem> menu = new ArrayList<MenuItem>();

    public Restaurant(String name, Location location, double deliveryRadiusKm,
                      double minimumOrderValue, boolean open) {
        this.name = name;
        this.location = location;
        this.deliveryRadiusKm = deliveryRadiusKm;
        this.minimumOrderValue = minimumOrderValue;
        this.open = open;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public double getDeliveryRadiusKm() {
        return deliveryRadiusKm;
    }

    public double getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    /** Adds a menu item; the item id is unique inside this restaurant. */
    public MenuItem addMenuItem(String itemName, double price, boolean available) {
        MenuItem item = new MenuItem(menu.size() + 1, itemName, price, available);
        menu.add(item);
        return item;
    }

    /** @return the whole menu, including unavailable items (manager view) */
    public List<MenuItem> getFullMenu() {
        return new ArrayList<MenuItem>(menu);
    }

    /** @return only the menu items that can currently be ordered (customer view) */
    public List<MenuItem> getAvailableMenu() {
        List<MenuItem> result = new ArrayList<MenuItem>();
        for (MenuItem item : menu) {
            if (item.isAvailable()) {
                result.add(item);
            }
        }
        return result;
    }

    public Optional<MenuItem> findMenuItem(int itemId) {
        for (MenuItem item : menu) {
            if (item.getId() == itemId) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return name;
    }
}
