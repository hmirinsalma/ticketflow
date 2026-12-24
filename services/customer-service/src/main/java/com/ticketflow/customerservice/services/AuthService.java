package com.ticketflow.customerservice.services;

import com.ticketflow.customerservice.dto.AuthResponse;
import com.ticketflow.customerservice.dto.LoginRequest;
import com.ticketflow.customerservice.dto.RegisterRequest;
import com.ticketflow.customerservice.entities.Customer;
import com.ticketflow.customerservice.exceptions.AccountNotFoundException;
import com.ticketflow.customerservice.exceptions.DuplicateEmailException;
import com.ticketflow.customerservice.exceptions.InvalidCredentialsException;
import com.ticketflow.customerservice.repos.CustomerRepo;
import com.ticketflow.customerservice.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final CustomerRepo customerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(CustomerRepo customerRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException("Un compte existe déjà avec cet email");
        }

        String hashedPassword = passwordEncoder.encode(request.password());
        Customer customer = new Customer(
            request.firstName().trim(),
            request.lastName().trim(),
            email,
            request.phone() != null ? request.phone().trim() : null,
            hashedPassword,
            Customer.Role.CLIENT
        );

        customer = customerRepository.save(customer);

        String token = jwtService.generateToken(
            customer.getId(),
            customer.getEmail(),
            customer.getRole().name()
        );

        return AuthResponse.from(customer, token);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalize(request.email());
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new AccountNotFoundException("Aucun compte associé à cette adresse email"));

        if (!passwordEncoder.matches(request.password(), customer.getPassword())) {
            throw new InvalidCredentialsException("Mot de passe incorrect");
        }

        String token = jwtService.generateToken(
            customer.getId(),
            customer.getEmail(),
            customer.getRole().name()
        );

        return AuthResponse.from(customer, token);
    }

    @Transactional(readOnly = true)
    public Customer getProfile(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new AccountNotFoundException("Customer not found"));
    }

    public Customer updateProfile(Long customerId, String firstName, String lastName, String phone) {
        Customer customer = getProfile(customerId);
        customer.update(
            firstName != null && !firstName.isBlank() ? firstName.trim() : customer.getFirstName(),
            lastName != null && !lastName.isBlank() ? lastName.trim() : customer.getLastName(),
            customer.getEmail(),
            phone != null ? phone.trim() : customer.getPhone()
        );
        return customerRepository.save(customer);
    }

    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }

    public Long extractUserId(String token) {
        return jwtService.extractUserId(token);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
