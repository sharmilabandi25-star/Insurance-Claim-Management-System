package com.insurance.user.service;

import com.insurance.user.dto.AuthResponse;
import com.insurance.user.dto.LoginRequest;
import com.insurance.user.dto.RegisterRequest;
import com.insurance.user.entity.User;
import com.insurance.user.repository.UserRepository;
import com.insurance.user.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    public String registerUser(RegisterRequest request) {
        // Validate username
        if (request.getUsername() == null || request.getUsername().length() < 3) {
            throw new RuntimeException("Username must be at least 3 characters");
        }
        
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Validate email - must have at least 3 characters before @gmail.com
        if (request.getEmail() == null || !request.getEmail().matches("^[a-zA-Z0-9]{3,}@gmail\\.com$")) {
            throw new RuntimeException("Email must have at least 3 characters before @gmail.com");
        }
        
        // Validate password - at least 6 characters with 1 uppercase and 1 number
        if (!isValidPassword(request.getPassword())) {
            throw new RuntimeException("Password must be at least 6 characters with 1 uppercase and 1 number");
        }
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Passwords do not match");
        }
        
        // Validate bank details - must start with SBI, ICICI, or KVB followed by 10 digits
        if (request.getBankDetails() == null || !request.getBankDetails().matches("^(SBI|ICICI|KVB)\\d{10}$")) {
            throw new RuntimeException("Bank details must start with SBI, ICICI, or KVB followed by 10 digits");
        }
        
        if (request.getGrade() == null || request.getGrade().isEmpty()) {
            throw new RuntimeException("Grade is required");
        }

        System.out.println("Registering user with data:");
        System.out.println("Username: " + request.getUsername());
        System.out.println("Email: " + request.getEmail());
        System.out.println("Grade: " + request.getGrade());
        System.out.println("BankDetails: " + request.getBankDetails());
        System.out.println("Role: " + request.getRole());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setBankDetails(request.getBankDetails());
        user.setGrade(request.getGrade());
        
        // Set claim limit based on grade
        Double claimLimit = getClaimLimitByGrade(request.getGrade());
        user.setClaimLimit(claimLimit);
        user.setUsedAmount(0.0);
        
        System.out.println("Calculated claim limit: " + claimLimit);

        User savedUser = userRepository.save(user);
        System.out.println("User saved with ID: " + savedUser.getId());
        System.out.println("Saved grade: " + savedUser.getGrade());
        System.out.println("Saved email: " + savedUser.getEmail());
        System.out.println("Saved bankDetails: " + savedUser.getBankDetails());
        System.out.println("Saved claimLimit: " + savedUser.getClaimLimit());
        
        return "User registered successfully";
    }
    
    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        
        boolean hasUppercase = false;
        boolean hasNumber = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUppercase = true;
            else if (Character.isDigit(c)) hasNumber = true;
        }
        
        return hasUppercase && hasNumber;
    }
    
    private Double getClaimLimitByGrade(String grade) {
        if (grade == null || grade.isEmpty()) {
            return 100000.0;
        }
        switch (grade.toUpperCase()) {
            case "C1": return 100000.0;
            case "C2": return 200000.0;
            case "C3": return 300000.0;
            case "C4": return 500000.0;
            default: 
                System.out.println("Unknown grade: " + grade + ", defaulting to 100000");
                return 100000.0;
        }
    }

    public AuthResponse loginUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        return new AuthResponse(token, user.getUsername(), user.getRole());
    }
    
    public Map<String, Object> getUserBalance(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Map<String, Object> balance = new HashMap<>();
        balance.put("claimLimit", user.getClaimLimit());
        balance.put("usedAmount", user.getUsedAmount());
        balance.put("remainingAmount", user.getClaimLimit() - user.getUsedAmount());
        balance.put("grade", user.getGrade());
        return balance;
    }
    
    public void updateUsedAmount(String username, Double amount) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setUsedAmount(user.getUsedAmount() + amount);
        userRepository.save(user);
    }
}
