package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for partially updating a lending desk profile (PATCH /api/profiles/{id}).
 * <p>
 * Explicit null handling: omitted fields and fields explicitly set to {@code null}
 * are ignored, leaving the existing stored value unchanged. Any non-null field is
 * validated (for example, blank strings or malformed emails return HTTP 400).
 */
public record LendingDeskProfilePatchRequest(
        @Size(max = 150, message = "Desk name must be at most 150 characters")
        String name,

        @Email(message = "Contact email must be a valid email address")
        @Size(max = 254, message = "Contact email must be at most 254 characters")
        String email,

        @Size(max = 1000, message = "Equipment summary must be at most 1000 characters")
        String equipmentSummary,

        List<@NotBlank(message = "Tags must not contain blank values")
             @Size(max = 60, message = "Each tag must be at most 60 characters") String> tags
) {
}
