package com.webapp.bankingportal.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.webapp.bankingportal.dto.OtpRequest;
import com.webapp.bankingportal.dto.OtpVerificationRequest;
import com.webapp.bankingportal.dto.ResetPasswordRequest;
import com.webapp.bankingportal.entity.PasswordResetToken;
import com.webapp.bankingportal.entity.User;
import com.webapp.bankingportal.exception.UnauthorizedException;
import com.webapp.bankingportal.repository.PasswordResetTokenRepository;
import com.webapp.bankingportal.util.ApiMessages;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int EXPIRATION_HOURS = 24;

    private final OtpService otpService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserService userService;

    @Override
    public String generatePasswordResetToken(User user) {

        PasswordResetToken existingToken =
                passwordResetTokenRepository.findByUser(user);

        if (isExistingTokenValid(existingToken)) {
            return existingToken.getToken();
        }

        String token = UUID.randomUUID().toString();

        LocalDateTime expiryDateTime =
                LocalDateTime.now().plusHours(EXPIRATION_HOURS);

        PasswordResetToken resetToken =
                new PasswordResetToken(
                        token,
                        user,
                        expiryDateTime);

        passwordResetTokenRepository.save(resetToken);

        return token;
    }

    @Override
    public boolean verifyPasswordResetToken(
            String token,
            User user) {

        return passwordResetTokenRepository
                .findByToken(token)
                .map(resetToken -> {

                    deletePasswordResetToken(token);

                    return user.equals(resetToken.getUser())
                            && resetToken.isTokenValid();

                })
                .orElse(false);
    }

    @Override
    public void deletePasswordResetToken(String token) {
        passwordResetTokenRepository.deleteByToken(token);
    }

    @Override
    public String sendOtpForPasswordReset(
            OtpRequest otpRequest) {

        log.info(
                "Received OTP request for identifier: {}",
                otpRequest.identifier());

        User user =
                userService.getUserByIdentifier(
                        otpRequest.identifier());

        String accountNumber =
                user.getAccount().getAccountNumber();

        String generatedOtp =
                otpService.generateOTP(accountNumber);

        sendOtpEmail(
                user,
                accountNumber,
                generatedOtp);

        return String.format(
                ApiMessages.OTP_SENT_SUCCESS.getMessage(),
                user.getEmail());
    }

    @Override
    public String verifyOtpAndIssueResetToken(
            OtpVerificationRequest request) {

        validateOtpRequest(request);

        User user =
                userService.getUserByIdentifier(
                        request.identifier());

        String accountNumber =
                user.getAccount().getAccountNumber();

        if (!otpService.validateOTP(
                accountNumber,
                request.otp())) {

            throw new UnauthorizedException(
                    ApiMessages.OTP_INVALID_ERROR.getMessage());
        }

        String resetToken =
                generatePasswordResetToken(user);

        return String.format(
                ApiMessages.PASSWORD_RESET_TOKEN_ISSUED
                        .getMessage(),
                resetToken);
    }

    @Override
    @Transactional
    public String resetPassword(
            ResetPasswordRequest request) {

        User user =
                userService.getUserByIdentifier(
                        request.identifier());

        if (!verifyPasswordResetToken(
                request.resetToken(),
                user)) {

            throw new UnauthorizedException(
                    ApiMessages.TOKEN_INVALID_ERROR.getMessage());
        }

        boolean success =
                userService.resetPassword(
                        user,
                        request.newPassword());

        if (!success) {

            throw new RuntimeException(
                    ApiMessages.PASSWORD_RESET_FAILURE
                            .getMessage());
        }

        return ApiMessages.PASSWORD_RESET_SUCCESS
                .getMessage();
    }

    private boolean isExistingTokenValid(
            PasswordResetToken existingToken) {

        return existingToken != null
                && existingToken.getExpiryDateTime()
                        .isAfter(
                                LocalDateTime.now()
                                        .plusMinutes(5));
    }

    private void sendOtpEmail(
            User user,
            String accountNumber,
            String generatedOtp) {

        otpService.sendOTPByEmail(
                user.getEmail(),
                user.getName(),
                accountNumber,
                generatedOtp);
    }

    private void validateOtpRequest(
            OtpVerificationRequest request) {

        if (request.identifier() == null
                || request.identifier().isBlank()) {

            throw new IllegalArgumentException(
                    ApiMessages.IDENTIFIER_MISSING_ERROR
                            .getMessage());
        }

        if (request.otp() == null
                || request.otp().isBlank()) {

            throw new IllegalArgumentException(
                    ApiMessages.OTP_MISSING_ERROR
                            .getMessage());
        }
    }
}