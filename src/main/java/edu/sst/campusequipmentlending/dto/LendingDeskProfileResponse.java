package edu.sst.campusequipmentlending.dto;

import java.util.List;

/**
 * Response body representing a lending desk profile.
 */
public record LendingDeskProfileResponse(
        Long id,
        String name,
        String email,
        String equipmentSummary,
        List<String> tags
) {
}
