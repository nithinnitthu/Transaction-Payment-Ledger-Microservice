package com.nithin.ledger.repository;

import com.nithin.ledger.model.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<LedgerTransaction, Long> {
    Optional<LedgerTransaction> findByIdempotencyKey(String idempotencyKey);
    List<LedgerTransaction> findBySourceAccountOrderByCreatedAtDesc(String sourceAccount);
}
