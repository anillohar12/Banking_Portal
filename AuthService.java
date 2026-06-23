package com.webapp.bankingportal.service;

import com.webapp.bankingportal.dto.OtpRequest;
import com.webapp.bankingportal.dto.OtpVerificationRequest;
import com.webapp.bankingportal.dto.ResetPasswordRequest;
import com.webapp.bankingportal.entity.User;

public interface AuthService {

    String generatePasswordResetToken(User user);

    boolean verifyPasswordResetToken(String token, User user);

    void deletePasswordResetToken(String token);

    String sendOtpForPasswordReset(OtpRequest otpRequest);

    String verifyOtpAndIssueResetToken(
            OtpVerificationRequest otpVerificationRequest);

    String resetPassword(
            ResetPasswordRequest resetPasswordRequest);
}