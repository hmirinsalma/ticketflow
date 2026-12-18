package com.ticketflow.customerservice.controllers;

import com.ticketflow.customerservice.dto.AuthResponse;
import com.ticketflow.customerservice.dto.ErrorResponse;
import com.ticketflow.customerservice.dto.LoginRequest;
import com.ticketflow.customerservice.dto.RegisterRequest;
import com.ticketflow.customerservice.exceptions.AccountNotFoundException;
import com.ticketflow.customerservice.exceptions.DuplicateEmailException;
import com.ticketflow.customerservice.exceptions.InvalidCredentialsException;
import com.ticketflow.customerservice.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> requestMap) {
        try {
            RegisterRequest request = new RegisterRequest(
                requestMap.get("firstName"),
                requestMap.get("lastName"),
                requestMap.get("email"),
                requestMap.get("phone"),
                requestMap.get("password")
            );
            
            AuthResponse response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(400).body(new ErrorResponse("DUPLICATE_EMAIL", e.getMessage()));
        } catch (Exception e) {
            System.err.println("❌ Erreur inscription: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ErrorResponse("SERVER_ERROR", "Erreur serveur. Veuillez réessayer."));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (AccountNotFoundException e) {
            // Retourner 200 avec success: false au lieu de 404
            return ResponseEntity.ok(Map.of(
                "success", false,
                "code", "ACCOUNT_NOT_FOUND",
                "message", e.getMessage()
            ));
        } catch (InvalidCredentialsException e) {
            // Retourner 200 avec success: false au lieu de 401
            return ResponseEntity.ok(Map.of(
                "success", false,
                "code", "INVALID_CREDENTIALS",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur login: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(Map.of(
                "success", false,
                "code", "SERVER_ERROR",
                "message", "Erreur serveur. Veuillez réessayer."
            ));
        }
    }
}
