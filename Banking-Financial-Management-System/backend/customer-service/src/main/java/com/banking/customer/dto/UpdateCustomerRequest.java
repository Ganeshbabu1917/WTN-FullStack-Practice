package com.banking.customer.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateCustomerRequest(

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    String fullName,

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10,15}$",
             message = "Phone must contain 10 to 15 digits")
    String phone,

    @NotBlank(message = "Address is required")
    @Size(max = 500)
    String address,

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    LocalDate dateOfBirth

) {}
