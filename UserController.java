package com.webapp.bankingportal.controller;

import com.webapp.bankingportal.dto.*;
import com.webapp.bankingportal.exception.InvalidTokenException;
import com.webapp.bankingportal.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody UserRegistrationRequest request) {

        log.info("Registration request received");

        return ResponseEntity.ok(
                userService.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request)
            throws InvalidTokenException {

        log.info("Login request received");

        return ResponseEntity.ok(
                userService.login(loginRequest, request));
    }

    @PostMapping("/generate-otp")
    public ResponseEntity<String> generateOtp(
            @Valid @RequestBody OtpRequest otpRequest) {

        return ResponseEntity.ok(
                userService.generateOtp(otpRequest));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtpAndLogin(
            @Valid @RequestBody OtpVerificationRequest request)
            throws InvalidTokenException {

        return ResponseEntity.ok(
                userService.verifyOtpAndLogin(request));
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateUser(
            @Valid @RequestBody UserUpdateRequest request) {

        return ResponseEntity.ok(
                userService.updateUser(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader("Authorization") String token)
            throws InvalidTokenException {

        return ResponseEntity.ok(
                userService.logout(token));
    }
}