package com.smartreservation.api.dto;

import com.smartreservation.common.enums.UserCategory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Sign-up only accepts student, freelancer and external member. Other categories are set by an operator. */
public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Size(max = 150) String fullName,
        @NotNull UserCategory category,
        @Size(max = 255) String universityEmail) {
}