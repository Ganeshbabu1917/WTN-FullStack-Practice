package com.banking.account.repository;

import com.banking.account.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransferLedgerRepository
        extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findByTransactionReference(
        String transactionReference
    );
}
