package com.city.delivery.service;

import com.city.delivery.dto.request.LoginRequest;
import com.city.delivery.dto.response.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    void register(LoginRequest request);
    void resetPassword(LoginRequest request);
}
