package com.deliverytech.delivery_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Controller for the application's monitoring endpoints
 * Shows the use of modern Java 21 features
 */
@RestController
public class HealthController {

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
   /**
     * Endpoint to check the application status
     * @return Map with the application's health information
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        // Using Map.of() (Java 9+) to create an immutable map
        Map<String, String> healthInfo = Map.of(
            "status", "Up !!!",
            "timestamp", LocalDateTime.now().format(FORMATTER),
            "service", "Delivery API",
            "javaVersion", System.getProperty("java.version"),
            "springBootVersion", getClass().getPackage().getImplementationVersion() != null
                ? getClass().getPackage().getImplementationVersion() : "4.11.x",
            "environment", "development"
        );

        return ResponseEntity.ok(healthInfo);
    }   
/**
     * Endpoint with detailed application information
     * Shows the use of Records (Java 14+)
     * @return AppInfo with the application data
     */
    @GetMapping("/info")
    public ResponseEntity<AppInfo> info() {
        AppInfo appInfo = new AppInfo(
            "Delivery Tech API",
            "1.0.0",
            "Yamane",
            System.getProperty("java.version"),
            "Spring Boot 4.11.x",
            LocalDateTime.now().format(FORMATTER),
            "Modern delivery system built with the latest Java technologies"
        );

        return ResponseEntity.ok(appInfo);
    }   
 /**
     * Record to show a Java 14+ feature (available in JDK 21)
     * Records are immutable classes, ideal for DTOs
     */
    public record AppInfo(
        String application,
        String version,
        String developer,
        String javaVersion,
        String framework,
        String timestamp,
        String description
    ) {
        // Compact constructor for validation (optional)
        public AppInfo {
            if (application == null || application.isBlank()) {
                throw new IllegalArgumentException("Application name cannot be null or blank");
            }
        }
    }
}
