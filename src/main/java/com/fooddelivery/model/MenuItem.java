package com.fooddelivery.model;

public class MenuItem {
	
	private final int id;
	private final String name;
	private final double price;
    private boolean available;
    
    public MenuItem(int id, String name, double price, boolean available) {
    	
    	this.id = id;
    	this.name = name;
    	this.price = price;
    	this.available = available;
    }
    
    public int getId() {
    	return this.id;
    }
    
    public String getName() {
    	return this.name;
    }
    
    public double getPrice() {
    	return price;
    }
    
    public boolean isAvailable() {
    	return this.available;
    }
    
    public void setAvailable(boolean available) {
    	this.available = available;
    }
    
    @Override
    public String toString() {
        return name + " - " + String.format("%.2f", price);
    }
    
}
