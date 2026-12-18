package com.nithin.ledger.service;

import com.nithin.ledger.dto.PaymentRequest;
import com.nithin.ledger.model.Account;
import com.nithin.ledger.model.LedgerTransaction;
import com.nithin.ledger.repository.AccountRepository;
import com.nithin.ledger.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final AccountRepository accountRepo;
    private final TransactionRepository txRepo;

    public TransactionService(AccountRepository accountRepo, TransactionRepository txRepo) {
        this.accountRepo = accountRepo;
        this.txRepo = txRepo;
    }

    @Transactional
    public LedgerTransaction processPayment(PaymentRequest request) {
        Optional<LedgerTransaction> existing = txRepo.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            log.info("Duplicate payment request detected for key: {}", request.idempotencyKey());
            return existing.get();
        }

        Account sender = accountRepo.findByAccountNumber(request.sourceAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account receiver = accountRepo.findByAccountNumber(request.targetAccount())
                .orElseThrow(() -> new IllegalArgumentException("Target account not found"));

        if (sender.getBalance().compareTo(request.amount()) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(request.amount()));
        receiver.setBalance(receiver.getBalance().add(request.amount()));
        accountRepo.save(sender);
        accountRepo.save(receiver);

        LedgerTransaction tx = new LedgerTransaction(
                request.idempotencyKey(),
                request.sourceAccount(),
                request.targetAccount(),
                request.amount(),
                "COMPLETED"
        );
        log.info("Processed payment {} from {} to {}", request.amount(), request.sourceAccount(), request.targetAccount());
        return txRepo.save(tx);
    }

    public List<LedgerTransaction> getAccountHistory(String accountNumber) {
        return txRepo.findBySourceAccountOrderByCreatedAtDesc(accountNumber);
    }
}
