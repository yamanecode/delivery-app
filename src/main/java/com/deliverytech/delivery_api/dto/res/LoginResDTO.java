package com.deliverytech.delivery_api.dto.res;

public class LoginResDTO {

    /*
    Ideally, the best scenario for security
     is to have an access token and a separate refresh token
     refresh token
    */
    private String token;
    private String type = "Bearer";
    private Long expiration;
    private UserResDTO user;

    // Construtores
    public LoginResDTO() {}

    public LoginResDTO(String token, Long expiration, UserResDTO user) {
        this.token = token;
        this.expiration = expiration;
        this.user = user;
    }

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getExpiration() { return expiration; }
    public void setExpiration(Long expiration) { this.expiration = expiration; }

    public UserResDTO getUser() { return user; }
    public void setUser(UserResDTO user) { this.user = user; }

}
