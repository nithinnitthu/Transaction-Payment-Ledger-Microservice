package com.nithin.ledger.service;

import com.nithin.ledger.dto.PaymentRequest;
import com.nithin.ledger.model.Account;
import com.nithin.ledger.model.LedgerTransaction;
import com.nithin.ledger.repository.AccountRepository;
import com.nithin.ledger.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepo;

    @Mock
    private TransactionRepository txRepo;

    @InjectMocks
    private TransactionService txService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void processPayment_Success() {
        Account sender = new Account("ACC-101", new BigDecimal("500.00"));
        Account receiver = new Account("ACC-202", new BigDecimal("100.00"));
        PaymentRequest req = new PaymentRequest("idem-001", "ACC-101", "ACC-202", new BigDecimal("150.00"));

        when(txRepo.findByIdempotencyKey("idem-001")).thenReturn(Optional.empty());
        when(accountRepo.findByAccountNumber("ACC-101")).thenReturn(Optional.of(sender));
        when(accountRepo.findByAccountNumber("ACC-202")).thenReturn(Optional.of(receiver));
        when(txRepo.save(any(LedgerTransaction.class))).thenAnswer(i -> i.getArgument(0));

        LedgerTransaction result = txService.processPayment(req);

        assertEquals("COMPLETED", result.getStatus());
        assertEquals(new BigDecimal("350.00"), sender.getBalance());
        assertEquals(new BigDecimal("250.00"), receiver.getBalance());
        verify(txRepo, times(1)).save(any(LedgerTransaction.class));
    }

    @Test
    void processPayment_IdempotentReturnExisting() {
        LedgerTransaction existing = new LedgerTransaction("idem-001", "ACC-101", "ACC-202", new BigDecimal("150.00"), "COMPLETED");
        PaymentRequest req = new PaymentRequest("idem-001", "ACC-101", "ACC-202", new BigDecimal("150.00"));

        when(txRepo.findByIdempotencyKey("idem-001")).thenReturn(Optional.of(existing));

        LedgerTransaction result = txService.processPayment(req);

        assertEquals("idem-001", result.getIdempotencyKey());
        verify(accountRepo, never()).save(any());
    }

    @Test
    void processPayment_InsufficientBalanceThrows() {
        Account sender = new Account("ACC-101", new BigDecimal("50.00"));
        Account receiver = new Account("ACC-202", new BigDecimal("100.00"));
        PaymentRequest req = new PaymentRequest("idem-002", "ACC-101", "ACC-202", new BigDecimal("150.00"));

        when(txRepo.findByIdempotencyKey("idem-002")).thenReturn(Optional.empty());
        when(accountRepo.findByAccountNumber("ACC-101")).thenReturn(Optional.of(sender));
        when(accountRepo.findByAccountNumber("ACC-202")).thenReturn(Optional.of(receiver));

        assertThrows(IllegalStateException.class, () -> txService.processPayment(req));
    }
}
