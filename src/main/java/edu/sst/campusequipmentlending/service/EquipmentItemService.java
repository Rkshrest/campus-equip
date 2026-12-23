package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Business logic layer for managing {@link EquipmentItem} listings.
 * <p>
 * Verifies owning {@link LendingDeskProfile} existence before creating, updating,
 * or listing equipment items by owner, and maps entities to response DTOs.
 */
@Service
public class EquipmentItemService {

    private final EquipmentItemRepository equipmentItemRepository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(
            EquipmentItemRepository equipmentItemRepository,
            LendingDeskProfileRepository profileRepository
    ) {
        this.equipmentItemRepository = equipmentItemRepository;
        this.profileRepository = profileRepository;
    }

    /**
     * Creates a new equipment item listing belonging to an existing lending desk profile.
     */
    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        LendingDeskProfile owner = getOwnerOrThrow(request.ownerId());

        EquipmentItem item = new EquipmentItem(
                request.name().trim(),
                request.description().trim(),
                normalizeTags(request.tags()),
                owner
        );

        EquipmentItem saved = equipmentItemRepository.save(item);
        return toResponse(saved);
    }

    /**
     * Returns all equipment item listings.
     */
    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() {
        return equipmentItemRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a single equipment item listing by ID, or throws 404 if not found.
     */
    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        EquipmentItem item = getItemOrThrow(id);
        return toResponse(item);
    }

    /**
     * Replaces the full editable state of an equipment item listing (PUT semantics).
     * Preserves the generated ID and verifies the target owner desk exists.
     */
    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = getItemOrThrow(id);
        LendingDeskProfile owner = getOwnerOrThrow(request.ownerId());

        item.setName(request.name().trim());
        item.setDescription(request.description().trim());
        item.setTags(normalizeTags(request.tags()));
        item.setOwner(owner);

        EquipmentItem saved = equipmentItemRepository.save(item);
        return toResponse(saved);
    }

    /**
     * Partially updates an equipment item listing (PATCH semantics).
     * <p>
     * Omitted fields or fields explicitly set to {@code null} are ignored so existing
     * values are preserved. Non-null string fields must not be blank.
     */
    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = getItemOrThrow(id);

        if (request.name() != null) {
            item.setName(requireNonBlank(request.name(), "Asset name must not be blank"));
        }
        if (request.description() != null) {
            item.setDescription(requireNonBlank(request.description(), "Description must not be blank"));
        }
        if (request.tags() != null) {
            item.setTags(normalizeTags(request.tags()));
        }
        if (request.ownerId() != null) {
            item.setOwner(getOwnerOrThrow(request.ownerId()));
        }

        EquipmentItem saved = equipmentItemRepository.save(item);
        return toResponse(saved);
    }

    /**
     * Finds all equipment items matching the given tag (case-insensitive, distinct results).
     */
    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "Search tag must not be blank");
        return equipmentItemRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns all equipment items owned by the given lending desk profile.
     * Verifies the owner profile exists first (returns 404 if unknown).
     */
    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Owning lending desk profile not found with id: " + ownerId
            );
        }

        return equipmentItemRepository.findByOwner_Id(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private EquipmentItem getItemOrThrow(Long id) {
        return equipmentItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment item not found with id: " + id
                ));
    }

    private LendingDeskProfile getOwnerOrThrow(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owning lending desk profile not found with id: " + ownerId
                ));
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

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        LendingDeskProfile owner = item.getOwner();
        return new EquipmentItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                List.copyOf(item.getTags()),
                owner.getId(),
                owner.getName()
        );
    }
}
