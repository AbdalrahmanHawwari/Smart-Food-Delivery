package com.fooddelivery.model;

public class User implements Identifiable{

	private int id;
	private final String username;
	private final String passwordHash;
	private final String fullName;
	private final Role role;
	
	public User(String username, String passwordHash, String fullName, Role role) {
		this.username = username;
		this.passwordHash = passwordHash;
		this.fullName = fullName;
		this.role = role;
	}
	
	@Override
	public int getId() {
		return this.id;
	}
	
	@Override
	public void setId(int id) {
		this.id = id;
	}
	
	public String getUsername() {
		return this.username;
	}
	
	public String getPasswordHash() {
		return this.passwordHash;
	}
	
	public String getFullName() {
		return this.fullName;
	}
	
	public Role getRole() {
		return this.role;
	}
	
	
	@Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
	
	
}
