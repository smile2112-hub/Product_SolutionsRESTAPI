package com.zest.zest.service;

import com.zest.zest.dto.AuthResponse;
import com.zest.zest.dto.LoginRequest;
import com.zest.zest.dto.RefreshTokenRequest;
import com.zest.zest.dto.RegisterRequest;

public interface AuthService {
    com.zest.zest.entity.User register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
}
