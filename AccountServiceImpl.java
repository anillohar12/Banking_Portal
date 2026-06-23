package com.webapp.bankingportal.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.webapp.bankingportal.entity.Account;
import com.webapp.bankingportal.entity.Transaction;
import com.webapp.bankingportal.entity.TransactionType;
import com.webapp.bankingportal.exception.FundTransferException;
import com.webapp.bankingportal.exception.InsufficientBalanceException;
import com.webapp.bankingportal.exception.InvalidAmountException;
import com.webapp.bankingportal.exception.InvalidPinException;
import com.webapp.bankingportal.exception.NotFoundException;
import com.webapp.bankingportal.exception.UnauthorizedException;
import com.webapp.bankingportal.repository.AccountRepository;
import com.webapp.bankingportal.repository.TransactionRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionRepository transactionRepository;

    @Override
    public Account createAccount(User user) {

        Account account = new Account();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setBalance(0.0);
        account.setUser(user);

        return accountRepository.save(account);
    }

    @Override
    public boolean isPinCreated(String accountNumber) {

        Account account = getAccount(accountNumber);
        return account.getPin() != null;
    }

    private Account getAccount(String accountNumber) {

        Account account =
                accountRepository.findByAccountNumber(accountNumber);

        if (account == null) {
            throw new NotFoundException(
                    ApiMessages.ACCOUNT_NOT_FOUND.getMessage());
        }

        return account;
    }

    private String generateUniqueAccountNumber() {

        String accountNumber;

        do {
            accountNumber = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 12);

        } while (accountRepository
                .findByAccountNumber(accountNumber) != null);

        return accountNumber;
    }

    private void validatePinFormat(String pin) {

        if (pin == null || pin.isBlank()) {
            throw new InvalidPinException(
                    ApiMessages.PIN_EMPTY_ERROR.getMessage());
        }

        if (!pin.matches("\\d{4}")) {
            throw new InvalidPinException(
                    ApiMessages.PIN_FORMAT_INVALID_ERROR.getMessage());
        }
    }

    private void validatePin(String accountNumber, String pin) {

        Account account = getAccount(accountNumber);

        if (account.getPin() == null) {
            throw new UnauthorizedException(
                    ApiMessages.PIN_NOT_CREATED.getMessage());
        }

        if (pin == null || pin.isBlank()) {
            throw new UnauthorizedException(
                    ApiMessages.PIN_EMPTY_ERROR.getMessage());
        }

        if (!passwordEncoder.matches(pin, account.getPin())) {
            throw new UnauthorizedException(
                    ApiMessages.PIN_INVALID_ERROR.getMessage());
        }
    }

    private void validatePassword(
            String accountNumber,
            String password) {

        Account account = getAccount(accountNumber);

        if (password == null || password.isBlank()) {
            throw new UnauthorizedException(
                    ApiMessages.PASSWORD_EMPTY_ERROR.getMessage());
        }

        if (!passwordEncoder.matches(
                password,
                account.getUser().getPassword())) {

            throw new UnauthorizedException(
                    ApiMessages.PASSWORD_INVALID_ERROR.getMessage());
        }
    }

    private void validateAmount(double amount) {

        if (amount <= 0) {
            throw new InvalidAmountException(
                    ApiMessages.AMOUNT_NEGATIVE_ERROR.getMessage());
        }

        if (amount % 100 != 0) {
            throw new InvalidAmountException(
                    ApiMessages.AMOUNT_NOT_MULTIPLE_OF_100_ERROR.getMessage());
        }

        if (amount > 100000) {
            throw new InvalidAmountException(
                    ApiMessages.AMOUNT_EXCEED_100_000_ERROR.getMessage());
        }
    }

    private void saveTransaction(
            double amount,
            TransactionType type,
            Account source,
            Account target) {

        Transaction transaction = new Transaction();

        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setTransactionDate(new Date());
        transaction.setSourceAccount(source);
        transaction.setTargetAccount(target);

        transactionRepository.save(transaction);
    }

    @Override
    public void createPin(
            String accountNumber,
            String password,
            String pin) {

        validatePassword(accountNumber, password);
        validatePinFormat(pin);

        Account account = getAccount(accountNumber);

        if (account.getPin() != null) {
            throw new UnauthorizedException(
                    ApiMessages.PIN_ALREADY_EXISTS.getMessage());
        }

        account.setPin(passwordEncoder.encode(pin));

        accountRepository.save(account);
    }

    @Override
    public void updatePin(
            String accountNumber,
            String oldPin,
            String password,
            String newPin) {

        log.info("Updating PIN for account {}", accountNumber);

        validatePassword(accountNumber, password);
        validatePin(accountNumber, oldPin);
        validatePinFormat(newPin);

        Account account = getAccount(accountNumber);

        account.setPin(passwordEncoder.encode(newPin));

        accountRepository.save(account);
    }

    @Override
    public void cashDeposit(
            String accountNumber,
            String pin,
            double amount) {

        validatePin(accountNumber, pin);
        validateAmount(amount);

        Account account = getAccount(accountNumber);

        account.setBalance(
                account.getBalance() + amount);

        accountRepository.save(account);

        saveTransaction(
                amount,
                TransactionType.CASH_DEPOSIT,
                account,
                null);

        log.info(
                "Deposit successful. Account={}, Amount={}",
                accountNumber,
                amount);
    }

    @Override
    public void cashWithdrawal(
            String accountNumber,
            String pin,
            double amount) {

        validatePin(accountNumber, pin);
        validateAmount(amount);

        Account account = getAccount(accountNumber);

        if (account.getBalance() < amount) {
            throw new InsufficientBalanceException(
                    ApiMessages.BALANCE_INSUFFICIENT_ERROR.getMessage());
        }

        account.setBalance(
                account.getBalance() - amount);

        accountRepository.save(account);

        saveTransaction(
                amount,
                TransactionType.CASH_WITHDRAWAL,
                account,
                null);

        log.info(
                "Withdrawal successful. Account={}, Amount={}",
                accountNumber,
                amount);
    }

    @Override
    public void fundTransfer(
            String sourceAccountNumber,
            String targetAccountNumber,
            String pin,
            double amount) {

        validatePin(sourceAccountNumber, pin);
        validateAmount(amount);

        if (sourceAccountNumber.equals(targetAccountNumber)) {
            throw new FundTransferException(
                    ApiMessages.CASH_TRANSFER_SAME_ACCOUNT_ERROR.getMessage());
        }

        Account sourceAccount =
                getAccount(sourceAccountNumber);

        Account targetAccount =
                getAccount(targetAccountNumber);

        if (sourceAccount.getBalance() < amount) {
            throw new InsufficientBalanceException(
                    ApiMessages.BALANCE_INSUFFICIENT_ERROR.getMessage());
        }

        sourceAccount.setBalance(
                sourceAccount.getBalance() - amount);

        targetAccount.setBalance(
                targetAccount.getBalance() + amount);

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        saveTransaction(
                amount,
                TransactionType.CASH_TRANSFER,
                sourceAccount,
                targetAccount);

        log.info(
                "Transfer successful. From={}, To={}, Amount={}",
                sourceAccountNumber,
                targetAccountNumber,
                amount);
    }
}
