package com.ticketflow.customerservice.service;

import com.ticketflow.customerservice.dto.AuthResponse;
import com.ticketflow.customerservice.dto.LoginRequest;
import com.ticketflow.customerservice.dto.RegisterRequest;
import com.ticketflow.customerservice.entities.Customer;
import com.ticketflow.customerservice.exceptions.AccountNotFoundException;
import com.ticketflow.customerservice.exceptions.DuplicateEmailException;
import com.ticketflow.customerservice.exceptions.InvalidCredentialsException;
import com.ticketflow.customerservice.repos.CustomerRepo;
import com.ticketflow.customerservice.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final CustomerRepo customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(CustomerRepo customerRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email existe déjà
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateEmailException("Un compte existe déjà avec cet email");
        }

        // Hasher le mot de passe avec BCrypt
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        
        System.out.println("🔐 Création compte: " + request.getEmail());
        System.out.println("   Password length: " + request.getPassword().length());
        System.out.println("   Hash length: " + hashedPassword.length());

        // Créer le customer
        Customer customer = new Customer(
            request.getFirstName(),
            request.getLastName(),
            request.getEmail(),
            request.getPhone(),
            hashedPassword,
            "CLIENT"
        );

        customer = customerRepository.save(customer);
        System.out.println("✅ Compte créé ID: " + customer.getId());

        // Générer le token JWT
        String token = jwtUtil.generateToken(customer.getId(), customer.getEmail(), customer.getRole());

        return new AuthResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getRole(),
            token
        );
    }

    public AuthResponse login(LoginRequest request) {
        System.out.println("🔐 Tentative login: " + request.getEmail());
        
        // Chercher le compte
        Customer customer = customerRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> {
                System.out.println("❌ Compte introuvable: " + request.getEmail());
                return new AccountNotFoundException("Aucun compte associé à cette adresse email");
            });

        System.out.println("✓ Compte trouvé ID: " + customer.getId());
        System.out.println("   Password hash: " + customer.getPassword().substring(0, 20) + "...");
        
        // Vérifier le mot de passe avec BCrypt
        boolean passwordMatch = passwordEncoder.matches(request.getPassword(), customer.getPassword());
        System.out.println("   Password match: " + passwordMatch);
        
        if (!passwordMatch) {
            System.out.println("❌ Mot de passe incorrect");
            throw new InvalidCredentialsException("Mot de passe incorrect");
        }

        System.out.println("✅ Authentification réussie");
        
        // Générer le token JWT
        String token = jwtUtil.generateToken(customer.getId(), customer.getEmail(), customer.getRole());

        return new AuthResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getRole(),
            token
        );
    }
}
