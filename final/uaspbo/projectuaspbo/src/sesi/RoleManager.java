package sesi;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ahmad
 */
// RoleManager.java


public class RoleManager {
    public static boolean isAdmin(String role) {
        return "admin".equals(role);
    }
    
    public static boolean isKasir(String role) {
        return "kasir".equals(role);
    }
    
    public static boolean canAccessRiwayat(String role) {
        return "kasir".equals(role);
    }
    
    public static boolean canAccessStock(String role) {
        return "admin".equals(role);
    }
    
    public static boolean canAccessKasir(String role) {
        return "kasir".equals(role);
    }
}
