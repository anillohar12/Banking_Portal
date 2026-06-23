package com.webapp.bankingportal.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.webapp.bankingportal.dto.TransactionDTO;
import com.webapp.bankingportal.entity.Transaction;
import com.webapp.bankingportal.mapper.TransactionMapper;
import com.webapp.bankingportal.repository.AccountRepository;
import com.webapp.bankingportal.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final EmailService emailService;
    private final AccountRepository accountRepository;

    @Override
    public List<TransactionDTO> getAllTransactionsByAccountNumber(String accountNumber) {

        return transactionRepository
                .findBySourceAccount_AccountNumberOrTargetAccount_AccountNumber(
                        accountNumber,
                        accountNumber)
                .stream()
                .map(transactionMapper::toDto)
                .sorted((t1, t2) ->
                        t2.getTransactionDate().compareTo(t1.getTransactionDate()))
                .toList();
    }

    @Override
    public void sendBankStatementByEmail(String accountNumber) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Account number must not be null or empty");
        }

        List<TransactionDTO> transactions =
                getAllTransactionsByAccountNumber(accountNumber);

        StringBuilder statement = new StringBuilder();
        statement.append("Bank Statement for Account: ")
                .append(accountNumber)
                .append("\n\n");

        for (TransactionDTO txn : transactions) {
            statement.append("Date: ")
                    .append(txn.getTransactionDate())
                    .append(", Type: ")
                    .append(txn.getTransactionType())
                    .append(", Amount: ")
                    .append(txn.getAmount())
                    .append("\n");
        }

        var account = accountRepository.findByAccountNumber(accountNumber);

        if (account == null || account.getUser() == null) {
            throw new RuntimeException(
                    "Account or associated user not found");
        }

        String email = account.getUser().getEmail();

        emailService.sendEmail(
                email,
                "Your Bank Statement",
                statement.toString());
    }
}