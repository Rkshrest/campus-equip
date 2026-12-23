package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for replacing the full editable state of a lending desk profile (PUT /api/profiles/{id}).
 */
public record LendingDeskProfileReplaceRequest(
        @NotBlank(message = "Desk name is required")
        @Size(max = 150, message = "Desk name must be at most 150 characters")
        String name,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email must be a valid email address")
        @Size(max = 254, message = "Contact email must be at most 254 characters")
        String email,

        @NotBlank(message = "Equipment summary is required")
        @Size(max = 1000, message = "Equipment summary must be at most 1000 characters")
        String equipmentSummary,

        @NotNull(message = "Tags list is required")
        List<@NotBlank(message = "Tags must not contain blank values")
             @Size(max = 60, message = "Each tag must be at most 60 characters") String> tags
) {
}
