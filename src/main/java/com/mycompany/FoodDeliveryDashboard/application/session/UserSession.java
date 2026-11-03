package com.mycompany.FoodDeliveryDashboard.application.session;

public class UserSession {

   
    private static int userId;
    private static String role;

    private UserSession() {}

    public static int getUserId() {
        return userId;
    }

    public static String getRole() {
        return role;
    }

    public static void setUserId(int id) {
        userId = id;
    }

    public static void setRole(String r) {
        role = r;
    }

  
    public static void clear() {
        userId = 0;
        role = null;
    }
}
