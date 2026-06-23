package com.webapp.bankingportal.controller;

import com.webapp.bankingportal.dto.OtpRequest;
import com.webapp.bankingportal.dto.OtpVerificationRequest;
import com.webapp.bankingportal.dto.ResetPasswordRequest;
import com.webapp.bankingportal.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/password-reset/send-otp")
    public ResponseEntity<String> sendOtpForPasswordReset(
            @Valid @RequestBody OtpRequest otpRequest) {

        log.info("Password reset OTP requested");

        String response =
                authService.sendOtpForPasswordReset(otpRequest);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/password-reset/verify-otp")
    public ResponseEntity<String> verifyOtpAndIssueResetToken(
            @Valid @RequestBody OtpVerificationRequest request) {

        log.info("OTP verification request received");

        String response =
                authService.verifyOtpAndIssueResetToken(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/password-reset")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        log.info("Password reset request received");

        String response =
                authService.resetPassword(request);

        return ResponseEntity.ok(response);
    }
}