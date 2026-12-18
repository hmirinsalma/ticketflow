package com.ticketflow.customerservice.services;

import com.ticketflow.customerservice.dto.AuthResponse;
import com.ticketflow.customerservice.dto.LoginRequest;
import com.ticketflow.customerservice.dto.RegisterRequest;
import com.ticketflow.customerservice.entities.Customer;
import com.ticketflow.customerservice.repos.CustomerRepo;
import com.ticketflow.customerservice.security.JwtService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final CustomerRepo customerRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(CustomerRepo customerRepository, JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Enregistrer un nouveau client
     */
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email existe déjà
        if (customerRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Hasher le mot de passe
        String hashedPassword = passwordEncoder.encode(request.password());

        // Créer le client
        Customer customer = new Customer(
            request.firstName(),
            request.lastName(),
            request.email(),
            request.phone(),
            hashedPassword,
            Customer.Role.CLIENT
        );

        customer = customerRepository.save(customer);

        // Générer le token JWT
        String token = jwtService.generateToken(
            customer.getId(),
            customer.getEmail(),
            customer.getRole().name()
        );

        return AuthResponse.from(customer, token);
    }

    /**
     * Connexion d'un client
     */
    public AuthResponse login(LoginRequest request) {
        // Trouver le client par email
        Customer customer = customerRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Vérifier le mot de passe
        if (!passwordEncoder.matches(request.password(), customer.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Générer le token JWT
        String token = jwtService.generateToken(
            customer.getId(),
            customer.getEmail(),
            customer.getRole().name()
        );

        return AuthResponse.from(customer, token);
    }

    /**
     * Récupérer le profil d'un client par ID
     */
    public Customer getProfile(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    /**
     * Vérifier un token JWT
     */
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }

    /**
     * Extraire l'ID utilisateur du token
     */
    public Long extractUserId(String token) {
        return jwtService.extractUserId(token);
    }
}
