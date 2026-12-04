package com.deliverytech.delivery_api.dto.res;

import com.deliverytech.delivery_api.model.User;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import com.deliverytech.delivery_api.enums.Role;

import java.time.LocalDateTime;

public class UserResDTO {
    
    private Long id;
    private String email;
    private String password;
    private String name;
    private Role role;
    private Boolean active;
    private LocalDateTime createdAt;
    private Long restaurantId;

    // Construtor
    public UserResDTO() {}

    public UserResDTO(User user) {

        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.active = user.getActive();
        this.createdAt = user.getCreatedAt();
        this.restaurantId = user.getRestaurantId();

    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

}
