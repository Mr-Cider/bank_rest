package com.example.bankcards.service.interfaces;

import com.example.bankcards.dto.security.JwtResponse;
import com.example.bankcards.dto.security.LoginRequest;

public interface AuthService {
    JwtResponse login(LoginRequest loginRequest);
}
