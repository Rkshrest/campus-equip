package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for partially updating an equipment item (PATCH /api/listings/{id}).
 * <p>
 * Explicit null handling: omitted fields and fields explicitly set to {@code null}
 * are ignored, leaving the existing stored value unchanged. Any non-null field is
 * validated (for example, blank strings return HTTP 400 and unknown {@code ownerId}
 * values return HTTP 404).
 */
public record EquipmentItemPatchRequest(
        @Size(max = 150, message = "Asset name must be at most 150 characters")
        String name,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        List<@NotBlank(message = "Tags must not contain blank values")
             @Size(max = 60, message = "Each tag must be at most 60 characters") String> tags,

        Long ownerId
) {
}
