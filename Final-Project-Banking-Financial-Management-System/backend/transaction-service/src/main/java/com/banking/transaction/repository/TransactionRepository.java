package com.banking.transaction.repository;

import com.banking.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDateTime;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerIdOrderByTransactionDateDesc(
            Long customerId);

    List<Transaction>
        findByCustomerIdAndAccountNumberOrderByTransactionDateDesc(
            Long customerId, String accountNumber);

    List<Transaction> findByCustomerIdAndTransactionReference(
            Long customerId, String transactionReference);

    List<Transaction>
        findByCustomerIdAndTransactionTypeOrderByTransactionDateDesc(
            Long customerId, String transactionType);

    List<Transaction>
        findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long customerId,
            LocalDateTime start,
            LocalDateTime end);

    List<Transaction> findAllByOrderByTransactionDateDesc();

    boolean existsByTransactionReferenceAndAccountIdAndEntryType(
            String transactionReference,
            Long accountId,
            String entryType);
}
