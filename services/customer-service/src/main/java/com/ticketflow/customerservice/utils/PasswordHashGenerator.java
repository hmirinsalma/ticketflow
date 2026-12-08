package com.ticketflow.customerservice.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utilitaire pour générer des hashs BCrypt
 * Usage: Exécuter ce main pour obtenir les hashs à mettre dans les scripts SQL
 */
public class PasswordHashGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("=== HASH GENERATOR ===");
        System.out.println();
        
        // Admin password
        String adminPassword = "admin123";
        String adminHash = encoder.encode(adminPassword);
        System.out.println("Admin password: " + adminPassword);
        System.out.println("Admin hash: " + adminHash);
        System.out.println();
        
        // Client password
        String clientPassword = "client123";
        String clientHash = encoder.encode(clientPassword);
        System.out.println("Client password: " + clientPassword);
        System.out.println("Client hash: " + clientHash);
        System.out.println();
        
        // Test password
        String testPassword = "password123";
        String testHash = encoder.encode(testPassword);
        System.out.println("Test password: " + testPassword);
        System.out.println("Test hash: " + testHash);
        System.out.println();
        
        System.out.println("=== COPIER CES HASHS DANS LE SCRIPT SQL ===");
    }
}
