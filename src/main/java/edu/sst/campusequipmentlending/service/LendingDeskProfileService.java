package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Business logic layer for managing {@link LendingDeskProfile} records.
 * <p>
 * Keeps controllers thin by handling validation rules, duplicate email checks,
 * entity-to-DTO mapping, and transaction boundaries here.
 */
@Service
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository profileRepository;

    // Constructor-based dependency injection (recommended in Spring Boot)
    public LendingDeskProfileService(LendingDeskProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    /**
     * Creates a new lending desk profile after ensuring the contact email is unique.
     */
    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        String normalizedEmail = request.email().trim();
        ensureEmailAvailable(normalizedEmail, null);

        LendingDeskProfile profile = new LendingDeskProfile(
                request.name().trim(),
                normalizedEmail,
                request.equipmentSummary().trim(),
                normalizeTags(request.tags())
        );

        LendingDeskProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    /**
     * Returns all lending desk profiles as response DTOs.
     */
    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return profileRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a single lending desk profile by ID, or throws 404 if not found.
     */
    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        LendingDeskProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    /**
     * Replaces the full editable state of an existing lending desk profile (PUT semantics).
     * Preserves the generated ID and checks that the updated email does not belong to another desk.
     */
    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = getProfileOrThrow(id);
        String normalizedEmail = request.email().trim();
        ensureEmailAvailable(normalizedEmail, id);

        profile.setName(request.name().trim());
        profile.setEmail(normalizedEmail);
        profile.setEquipmentSummary(request.equipmentSummary().trim());
        profile.setTags(normalizeTags(request.tags()));

        LendingDeskProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    /**
     * Partially updates an existing lending desk profile (PATCH semantics).
     * <p>
     * Omitted fields or fields explicitly set to {@code null} are ignored so existing
     * values are preserved. Non-null string fields must not be blank.
     */
    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = getProfileOrThrow(id);

        if (request.name() != null) {
            profile.setName(requireNonBlank(request.name(), "Desk name must not be blank"));
        }
        if (request.email() != null) {
            String normalizedEmail = requireNonBlank(request.email(), "Contact email must not be blank");
            ensureEmailAvailable(normalizedEmail, id);
            profile.setEmail(normalizedEmail);
        }
        if (request.equipmentSummary() != null) {
            profile.setEquipmentSummary(
                    requireNonBlank(request.equipmentSummary(), "Equipment summary must not be blank")
            );
        }
        if (request.tags() != null) {
            profile.setTags(normalizeTags(request.tags()));
        }

        LendingDeskProfile saved = profileRepository.save(profile);
        return toResponse(saved);
    }

    /**
     * Finds all profiles matching the given tag (case-insensitive, distinct results).
     */
    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "Search tag must not be blank");
        return profileRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private LendingDeskProfile getProfileOrThrow(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lending desk profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        Optional<LendingDeskProfile> existing = profileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(currentProfileId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A lending desk profile with email '" + email + "' already exists"
            );
        }
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private Set<String> normalizeTags(List<String> rawTags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : rawTags) {
            normalized.add(tag.trim());
        }
        return normalized;
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getEquipmentSummary(),
                List.copyOf(profile.getTags())
        );
    }
}
