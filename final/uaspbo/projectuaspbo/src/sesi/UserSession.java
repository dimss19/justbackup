package sesi;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ahmad
 */
// UserSession.java


public class UserSession {
    private static int userId;
    private static String username;
    private static String role;
    
    // Setters
    public static void setUserId(int id) { 
        userId = id; 
    }
    
    public static void setUsername(String user) { 
        username = user; 
    }
    
    public static void setRole(String userRole) { 
        role = userRole; 
    }
    
    // Getters
    public static int getUserId() { 
        return userId; 
    }
    
    public static String getUsername() { 
        return username; 
    }
    
    public static String getRole() { 
        return role; 
    }
    
    // Role Checks
    public static boolean isAdmin() {
        return RoleManager.isAdmin(role);
    }
    
    public static boolean isKasir() {
        return RoleManager.isKasir(role);
    }
    
    public static boolean canAccessRiwayat() {
        return RoleManager.canAccessRiwayat(role);
    }
    
    public static boolean canAccessStock() {
        return RoleManager.canAccessStock(role);
    }
    
    public static boolean canAccessKasir() {
        return RoleManager.canAccessKasir(role);
    }
    
    // Session Management
    public static void clear() {
        userId = 0;
        username = null;
        role = null;
    }
    
    public static boolean isLoggedIn() {
        return userId > 0 && username != null && role != null;
    }

    public static boolean canAccessProfil() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}