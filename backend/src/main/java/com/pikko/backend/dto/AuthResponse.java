package com.pikko.backend.dto;

public record AuthResponse(
    String token
) {
    public AuthResponse(String token){
        this.token = token;
    }
}
