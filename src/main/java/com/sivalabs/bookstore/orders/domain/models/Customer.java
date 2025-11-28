package com.sivalabs.bookstore.orders.domain.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Customer(
        @NotBlank(message = "Customer Name is required") @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters") String name,
        @NotBlank(message = "Customer email is required") @Email(message = "Invalid email format") @Pattern(
                        regexp = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$",
                        message = "Invalid email format")
                String email,
        @NotBlank(message = "Customer Phone number is required") @Pattern(regexp = "^[+]?[0-9\\s()-]{7,20}$", message = "Invalid phone number format")
                String phone) {}
