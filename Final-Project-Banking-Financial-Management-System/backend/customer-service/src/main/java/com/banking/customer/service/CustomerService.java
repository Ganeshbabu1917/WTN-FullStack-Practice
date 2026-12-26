package com.banking.customer.service;

import com.banking.customer.dto.*;
import com.banking.customer.entity.*;
import com.banking.customer.repository.CustomerRepository;
import com.banking.customer.exception.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(
            Long userId,
            String email,
            CreateCustomerRequest request) {

        if (customerRepository.existsByUserId(userId)) {
            throw new CustomerAlreadyExistsException(
                    "Customer profile already exists"
            );
        }

        if (customerRepository.existsByEmail(email)) {
            throw new CustomerAlreadyExistsException(
                    "Email is already registered"
            );
        }

        if (customerRepository.existsByPhone(request.phone())) {
            throw new CustomerAlreadyExistsException(
                    "Phone number is already registered"
            );
        }

        Customer customer = new Customer();

        customer.setUserId(userId);
        customer.setEmail(email);
        customer.setFullName(request.fullName().trim());
        customer.setPhone(request.phone());
        customer.setAddress(request.address().trim());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setStatus(CustomerStatus.ACTIVE);

        try {
            return mapToResponse(
                    customerRepository.saveAndFlush(customer)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new CustomerAlreadyExistsException(
                    "Customer profile conflicts with existing data"
            );
        }
    }

    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(Long userId) {
        return mapToResponse(findByUserId(userId));
    }

    @Transactional
    public CustomerResponse updateMyProfile(
            Long userId,
            UpdateCustomerRequest request) {

        Customer customer = findByUserId(userId);

        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Customer profile is not active"
            );
        }

        if (customerRepository.existsByPhoneAndIdNot(
                request.phone(), customer.getId())) {

            throw new CustomerAlreadyExistsException(
                    "Phone number is already registered"
            );
        }

        customer.setFullName(request.fullName().trim());
        customer.setPhone(request.phone());
        customer.setAddress(request.address().trim());
        customer.setDateOfBirth(request.dateOfBirth());

        try {
            return mapToResponse(
                    customerRepository.saveAndFlush(customer)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new CustomerAlreadyExistsException(
                    "Customer profile conflicts with existing data"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        return mapToResponse(findById(id));
    }

    @Transactional
    public CustomerResponse updateCustomerStatus(
            Long id,
            CustomerStatus status) {

        Customer customer = findById(id);

        customer.setStatus(status);

        return mapToResponse(
                customerRepository.saveAndFlush(customer)
        );
    }

    private Customer findByUserId(Long userId) {

        return customerRepository.findByUserId(userId)
                .orElseThrow(() ->
                    new CustomerNotFoundException(
                        "Customer profile not found"
                    )
                );
    }

    private Customer findById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                    new CustomerNotFoundException(
                        "Customer not found"
                    )
                );
    }

    private CustomerResponse mapToResponse(Customer customer) {

        return new CustomerResponse(
                customer.getId(),
                customer.getUserId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getDateOfBirth(),
                customer.getStatus().name(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}
