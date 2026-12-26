package com.banking.customer.repository;

import com.banking.customer.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BeneficiaryRepository
        extends JpaRepository<Beneficiary, Long> {

    List<Beneficiary> findByCustomerIdOrderByIdDesc(
        Long customerId);

    Optional<Beneficiary> findByIdAndCustomerId(
        Long id, Long customerId);

    boolean existsByCustomerIdAndAccountNumber(
        Long customerId, String accountNumber);

    boolean existsByCustomerIdAndAccountNumberAndIdNot(
        Long customerId, String accountNumber, Long id);
}
