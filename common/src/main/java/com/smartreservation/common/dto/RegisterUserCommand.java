package com.smartreservation.common.dto;

import com.smartreservation.common.enums.UserCategory;
import java.io.Serializable;

/** universityEmail is required for students and optional for everyone else. */
public record RegisterUserCommand(
        String email,
        String passwordHash,
        String fullName,
        UserCategory category,
        String universityEmail) implements Serializable {
}