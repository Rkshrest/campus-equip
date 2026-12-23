package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for creating a new equipment item (POST /api/listings).
 */
public record EquipmentItemCreateRequest(
        @NotBlank(message = "Asset name is required")
        @Size(max = 150, message = "Asset name must be at most 150 characters")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotNull(message = "Tags list is required")
        List<@NotBlank(message = "Tags must not contain blank values")
             @Size(max = 60, message = "Each tag must be at most 60 characters") String> tags,

        @NotNull(message = "Owner desk ID is required")
        Long ownerId
) {
}
