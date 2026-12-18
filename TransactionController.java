package com.nithin.ledger.controller;

import com.nithin.ledger.dto.PaymentRequest;
import com.nithin.ledger.model.Account;
import com.nithin.ledger.model.LedgerTransaction;
import com.nithin.ledger.repository.AccountRepository;
import com.nithin.ledger.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ledger")
public class TransactionController {
    private final TransactionService txService;
    private final AccountRepository accountRepo;

    public TransactionController(TransactionService txService, AccountRepository accountRepo) {
        this.txService = txService;
        this.accountRepo = accountRepo;
    }

    @PostMapping("/accounts")
    public ResponseEntity<Account> createAccount(@RequestParam String accountNumber, @RequestParam BigDecimal initialBalance) {
        Account saved = accountRepo.save(new Account(accountNumber, initialBalance));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/payments")
    public ResponseEntity<LedgerTransaction> transfer(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(txService.processPayment(request));
    }

    @GetMapping("/transactions/{accountNumber}")
    public ResponseEntity<List<LedgerTransaction>> history(@PathVariable String accountNumber) {
        return ResponseEntity.ok(txService.getAccountHistory(accountNumber));
    }
}
