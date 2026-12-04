package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.req.LoginReqDTO;
import com.deliverytech.delivery_api.dto.req.RegisterReqDTO;
import com.deliverytech.delivery_api.dto.res.LoginResDTO;
import com.deliverytech.delivery_api.dto.res.UserResDTO;
import com.deliverytech.delivery_api.model.User;
import com.deliverytech.delivery_api.security.JwtUtil;
import com.deliverytech.delivery_api.security.SecurityUtils;
import com.deliverytech.delivery_api.service.AuthService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginReqDTO loginRequest) {
        try {
            // Authenticate user
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getEmail(),
                    loginRequest.getPassword()
                )
            );

            // Load user details
            UserDetails userDetails = authService.loadUserByUsername(loginRequest.getEmail());

            // Generate JWT token
            String token = jwtUtil.generateToken(userDetails);

            // Build the response
            User user = (User) userDetails;
            UserResDTO userResponse = new UserResDTO(user);
            LoginResDTO loginResponse = new LoginResDTO(token, jwtExpiration, userResponse);

            return ResponseEntity.ok(loginResponse);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterReqDTO registerRequest) {
        try {
            // Check whether the email already exists
            if (authService.existsByEmail(registerRequest.getEmail())) {
                return ResponseEntity.badRequest().body("Email is already in use");
            }

            // Create new user
            User newUser = authService.createUser(registerRequest);

            // Return the user data (no token - the user must log in)
            UserResDTO userResponse = new UserResDTO(newUser);
            return ResponseEntity.status(201).body(userResponse);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error creating user: " + e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        try {
            User loggedUser = SecurityUtils.getCurrentUser();
            UserResDTO userResponse = new UserResDTO(loggedUser);
            return ResponseEntity.ok(userResponse);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("User not authenticated");
        }
    } 
}
