package com.webapp.bankingportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.webapp.bankingportal.service.DashboardService;
import com.webapp.bankingportal.util.LoggedinUser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/user")
    public ResponseEntity<?> getUserDetails() {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Fetching user details for account {}", accountNumber);

        val userResponse =
                dashboardService.getUserDetails(accountNumber);

        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("/account")
    public ResponseEntity<?> getAccountDetails() {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Fetching account details for account {}", accountNumber);

        val accountResponse =
                dashboardService.getAccountDetails(accountNumber);

        return ResponseEntity.ok(accountResponse);
    }
}