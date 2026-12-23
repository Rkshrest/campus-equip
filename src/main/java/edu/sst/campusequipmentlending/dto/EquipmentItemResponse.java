package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Response body representing an equipment item listing.
 */
public record EquipmentItemResponse(
        Long id,
        String name,
        String description,
        List<String> tags,
        Long ownerId,
        String ownerName
) {
}
