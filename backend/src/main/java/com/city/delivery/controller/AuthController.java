package com.city.delivery.controller;

import com.city.delivery.common.Result;
import com.city.delivery.dto.request.LoginRequest;
import com.city.delivery.dto.response.LoginResponse;
import com.city.delivery.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.<LoginResponse>success(response);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody LoginRequest request) {
        authService.register(request);
        return Result.success();
    }

    @PutMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody LoginRequest request) {
        authService.resetPassword(request);
        return Result.success();
    }
}
