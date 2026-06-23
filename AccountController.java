package com.webapp.bankingportal.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.webapp.bankingportal.dto.AmountRequest;
import com.webapp.bankingportal.dto.FundTransferRequest;
import com.webapp.bankingportal.dto.PinRequest;
import com.webapp.bankingportal.dto.PinUpdateRequest;
import com.webapp.bankingportal.service.AccountService;
import com.webapp.bankingportal.service.TransactionService;
import com.webapp.bankingportal.util.ApiMessages;
import com.webapp.bankingportal.util.LoggedinUser;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    @GetMapping("/pin/check")
    public ResponseEntity<Map<String, String>> checkAccountPIN() {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Checking PIN status for account {}", accountNumber);

        boolean isPinCreated = accountService.isPinCreated(accountNumber);

        String message = isPinCreated
                ? ApiMessages.PIN_CREATED.getMessage()
                : ApiMessages.PIN_NOT_CREATED.getMessage();

        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/pin/create")
    public ResponseEntity<Map<String, String>> createPIN(
            @Valid @RequestBody PinRequest pinRequest) {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("PIN creation request for account {}", accountNumber);

        accountService.createPin(
                accountNumber,
                pinRequest.password(),
                pinRequest.pin());

        return ResponseEntity.ok(
                Map.of("message",
                        ApiMessages.PIN_CREATION_SUCCESS.getMessage()));
    }

    @PostMapping("/pin/update")
    public ResponseEntity<Map<String, String>> updatePIN(
            @Valid @RequestBody PinUpdateRequest pinUpdateRequest) {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("PIN update request for account {}", accountNumber);

        accountService.updatePin(
                accountNumber,
                pinUpdateRequest.oldPin(),
                pinUpdateRequest.password(),
                pinUpdateRequest.newPin());

        return ResponseEntity.ok(
                Map.of("message",
                        ApiMessages.PIN_UPDATE_SUCCESS.getMessage()));
    }

    @PostMapping("/deposit")
    public ResponseEntity<Map<String, String>> cashDeposit(
            @Valid @RequestBody AmountRequest amountRequest) {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Deposit request received for account {}", accountNumber);

        accountService.cashDeposit(
                accountNumber,
                amountRequest.pin(),
                amountRequest.amount());

        return ResponseEntity.ok(
                Map.of("message",
                        ApiMessages.CASH_DEPOSIT_SUCCESS.getMessage()));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, String>> cashWithdrawal(
            @Valid @RequestBody AmountRequest amountRequest) {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Withdrawal request received for account {}", accountNumber);

        accountService.cashWithdrawal(
                accountNumber,
                amountRequest.pin(),
                amountRequest.amount());

        return ResponseEntity.ok(
                Map.of("message",
                        ApiMessages.CASH_WITHDRAWAL_SUCCESS.getMessage()));
    }

    @PostMapping("/fund-transfer")
    public ResponseEntity<Map<String, String>> fundTransfer(
            @Valid @RequestBody FundTransferRequest request) {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Fund transfer request from account {}", accountNumber);

        accountService.fundTransfer(
                accountNumber,
                request.targetAccountNumber(),
                request.pin(),
                request.amount());

        return ResponseEntity.ok(
                Map.of("message",
                        ApiMessages.CASH_TRANSFER_SUCCESS.getMessage()));
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getAllTransactionsByAccountNumber() {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Fetching transaction history for account {}", accountNumber);

        val transactions =
                transactionService.getAllTransactionsByAccountNumber(accountNumber);

        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/statement/send")
    public ResponseEntity<Map<String, String>> sendBankStatement() {

        String accountNumber = LoggedinUser.getAccountNumber();

        log.info("Statement email request for account {}", accountNumber);

        transactionService.sendBankStatementByEmail(accountNumber);

        return ResponseEntity.ok(
                Map.of("message",
                        "Bank statement sent successfully to registered email."));
    }
}