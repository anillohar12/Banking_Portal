package com.webapp.bankingportal.service;

import java.util.Date;
import java.util.function.Function;

import org.springframework.security.core.userdetails.UserDetails;

import com.webapp.bankingportal.exception.InvalidTokenException;

import io.jsonwebtoken.Claims;

public interface TokenService {

    String getUsernameFromToken(String token) throws InvalidTokenException;

    String generateToken(UserDetails userDetails);

    String generateToken(UserDetails userDetails, Date expiry);

    Date getExpirationDateFromToken(String token) throws InvalidTokenException;

    <T> T getClaimFromToken(String token,
                            Function<Claims, T> claimsResolver)
            throws InvalidTokenException;

    void saveToken(String token) throws InvalidTokenException;

    void validateToken(String token) throws InvalidTokenException;

    void invalidateToken(String token);
}