package com.banking.customer.service;

import com.banking.customer.dto.*;
import com.banking.customer.entity.*;
import com.banking.customer.repository.*;
import com.banking.customer.exception.CustomerNotFoundException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository repository;
    private final CustomerRepository customerRepository;

    public BeneficiaryService(
            BeneficiaryRepository repository,
            CustomerRepository customerRepository) {

        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public BeneficiaryResponse addBeneficiary(
            Long userId, BeneficiaryRequest request) {

        Long customerId = getCustomerId(userId);

        if (repository.existsByCustomerIdAndAccountNumber(
                customerId, request.accountNumber())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Beneficiary already exists");
        }

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setCustomerId(customerId);

        applyRequest(beneficiary, request);

        return save(beneficiary);
    }

    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getMyBeneficiaries(
            Long userId) {

        Long customerId = getCustomerId(userId);

        return repository
            .findByCustomerIdOrderByIdDesc(customerId)
            .stream()
            .map(this::map)
            .toList();
    }

    @Transactional(readOnly = true)
    public BeneficiaryResponse getBeneficiary(
            Long userId, Long id) {

        return map(findOwnedBeneficiary(
            id, getCustomerId(userId)));
    }

    @Transactional
    public BeneficiaryResponse updateBeneficiary(
            Long userId,
            Long id,
            BeneficiaryRequest request) {

        Long customerId = getCustomerId(userId);

        Beneficiary beneficiary =
            findOwnedBeneficiary(id, customerId);

        if (repository
                .existsByCustomerIdAndAccountNumberAndIdNot(
                    customerId,
                    request.accountNumber(),
                    id)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Beneficiary already exists");
        }

        applyRequest(beneficiary, request);

        return save(beneficiary);
    }

    @Transactional
    public void deleteBeneficiary(Long userId, Long id) {

        Beneficiary beneficiary = findOwnedBeneficiary(
            id, getCustomerId(userId));

        repository.delete(beneficiary);
    }

    private Long getCustomerId(Long userId) {

        Customer customer = customerRepository
            .findByUserId(userId)
            .orElseThrow(() ->
                new CustomerNotFoundException(
                    "Customer profile not found"));

        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new AccessDeniedException(
                "Active customer profile required");
        }

        return customer.getId();
    }

    private Beneficiary findOwnedBeneficiary(
            Long id, Long customerId) {

        return repository.findByIdAndCustomerId(
                id, customerId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Beneficiary not found"));
    }

    private void applyRequest(
            Beneficiary beneficiary,
            BeneficiaryRequest request) {

        beneficiary.setBeneficiaryName(
            request.beneficiaryName().trim());

        beneficiary.setAccountNumber(
            request.accountNumber());

        beneficiary.setIfscCode(request.ifscCode());

        beneficiary.setNickname(
            request.nickname() == null
                ? null
                : request.nickname().trim());
    }

    private BeneficiaryResponse save(
            Beneficiary beneficiary) {

        try {
            return map(repository.saveAndFlush(beneficiary));
        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Beneficiary could not be saved");
        }
    }

    private BeneficiaryResponse map(Beneficiary b) {

        return new BeneficiaryResponse(
            b.getId(),
            b.getCustomerId(),
            b.getBeneficiaryName(),
            b.getAccountNumber(),
            b.getIfscCode(),
            b.getNickname(),
            b.getCreatedAt()
        );
    }
}
