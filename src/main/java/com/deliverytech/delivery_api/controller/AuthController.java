package com.deliverytech.delivery_api.controller;

import com.deliverytech.delivery_api.dto.req.LoginReqDTO;
import com.deliverytech.delivery_api.dto.req.RegisterReqDTO;
import com.deliverytech.delivery_api.dto.res.LoginResDTO;
import com.deliverytech.delivery_api.dto.res.UserResDTO;
import com.deliverytech.delivery_api.model.User;
import com.deliverytech.delivery_api.security.JwtUtil;
import com.deliverytech.delivery_api.security.SecurityUtils;
import com.deliverytech.delivery_api.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Authentication", description = "Endpoints for login, registration and user session management")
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
    @Operation(summary = "Log in",
               description = "Authenticates the user and returns the JWT access token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login successful"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials"),
        @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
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
    @Operation(summary = "Register new user",
               description = "Creates a new user account in the system")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid data or email already in use")
    })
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
    @Operation(summary = "Get logged-in user",
               description = "Returns the data of the currently authenticated user based on the JWT token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User found successfully"),
        @ApiResponse(responseCode = "401", description = "User not authenticated or invalid token")
    })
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
