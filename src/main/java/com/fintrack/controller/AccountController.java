package com.fintrack.controller;

import com.fintrack.dto.AccountResponse;
import com.fintrack.dto.CreateAccountRequest;
import com.fintrack.dto.UpdateAccountRequest;
import com.fintrack.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            Authentication authentication,
            @Valid @RequestBody CreateAccountRequest request) {

        String email = authentication.getName();

        AccountResponse response =
                accountService.createAccount(
                        email,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAccounts(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                accountService.getAccounts(email)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(
            Authentication authentication,
            @PathVariable Long id) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                accountService.getAccount(email, id)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(
            Authentication authentication,
            @PathVariable Long id) {

        String email = authentication.getName();

        accountService.deleteAccount(email, id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAccount(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateAccountRequest request) {

        return ResponseEntity.ok(
                accountService.updateAccount(
                        authentication.getName(),
                        id,
                        request
                )
        );
    }
}