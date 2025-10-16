package com.example.bankcards.service.implementations;

import com.example.bankcards.dto.security.JwtResponse;
import com.example.bankcards.dto.security.LoginRequest;
import com.example.bankcards.security.JwtUtils;
import com.example.bankcards.service.interfaces.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtUtils jwtUtils;

    @Override
    public JwtResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        String jwtToken = jwtUtils.generate(authentication);

        return new JwtResponse(jwtToken, "Bearer", jwtUtils.getExpirationTime());
    }
}
