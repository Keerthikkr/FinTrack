package com.fintrack.service;

import com.fintrack.dto.AccountResponse;
import com.fintrack.dto.CreateAccountRequest;
import com.fintrack.dto.UpdateAccountRequest;
import com.fintrack.entity.Account;
import com.fintrack.entity.User;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository,
            UserRepository userRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    // =========================================================
    // CREATE ACCOUNT
    // =========================================================

    @Transactional
    public AccountResponse createAccount(
            String email,
            CreateAccountRequest request) {

        User user = getUser(email);

        Account account = new Account();

        account.setName(request.getName());
        account.setType(request.getType());
        account.setBalance(request.getBalance());
        account.setUser(user);

        Account savedAccount =
                accountRepository.save(account);

        return mapToResponse(savedAccount);
    }

    // =========================================================
    // GET ALL ACCOUNTS
    // =========================================================

    public List<AccountResponse> getAccounts(
            String email) {

        User user = getUser(email);

        return accountRepository
                .findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // GET SINGLE ACCOUNT
    // =========================================================

    public AccountResponse getAccount(
            String email,
            Long accountId) {

        User user = getUser(email);

        Account account =
                accountRepository
                        .findByIdAndUserId(
                                accountId,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Account not found"
                                ));

        return mapToResponse(account);
    }

    // =========================================================
    // DELETE ACCOUNT
    // =========================================================

    @Transactional
    public void deleteAccount(
            String email,
            Long accountId) {

        User user = getUser(email);

        Account account =
                accountRepository
                        .findByIdAndUserId(
                                accountId,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Account not found"
                                ));

        /*
         * An account should not be deleted if transactions
         * are associated with it.
         */
        if (transactionRepository.existsByAccountId(accountId)) {

            throw new BadRequestException(
                    "Cannot delete an account that has transactions"
            );
        }

        accountRepository.delete(account);
    }

    // =========================================================
    // UPDATE ACCOUNT
    // =========================================================

    @Transactional
    public AccountResponse updateAccount(
            String email,
            Long accountId,
            UpdateAccountRequest request) {

        User user = getUser(email);

        Account account =
                accountRepository
                        .findByIdAndUserId(
                                accountId,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Account not found"
                                ));

        account.setName(request.getName());
        account.setType(request.getType());

        return mapToResponse(account);
    }

    // =========================================================
    // FIND USER
    // =========================================================

    private User getUser(String email) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
    }

    // =========================================================
    // ENTITY → DTO
    // =========================================================

    private AccountResponse mapToResponse(
            Account account) {

        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }
}