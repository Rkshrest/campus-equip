package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipmentItemServiceTest {

    @Mock
    private EquipmentItemRepository equipmentItemRepository;

    @Mock
    private LendingDeskProfileRepository profileRepository;

    @InjectMocks
    private EquipmentItemService equipmentItemService;

    private LendingDeskProfile sampleOwner() {
        LendingDeskProfile owner = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(owner, "id", 1L);
        return owner;
    }

    @Test
    void create_persistsItemWhenOwnerExists() {
        LendingDeskProfile owner = sampleOwner();
        when(profileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(equipmentItemRepository.save(any(EquipmentItem.class))).thenAnswer(inv -> {
            EquipmentItem item = inv.getArgument(0);
            ReflectionTestUtils.setField(item, "id", 10L);
            return item;
        });

        EquipmentItemCreateRequest request = new EquipmentItemCreateRequest(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                List.of("camera"),
                1L
        );

        EquipmentItemResponse response = equipmentItemService.create(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Camera CAM-014");
        assertThat(response.ownerId()).isEqualTo(1L);
        assertThat(response.ownerName()).isEqualTo("Media Lab Lending Desk");
    }

    @Test
    void create_throwsNotFoundWhenOwnerMissing() {
        when(profileRepository.findById(999L)).thenReturn(Optional.empty());

        EquipmentItemCreateRequest request = new EquipmentItemCreateRequest(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                List.of("camera"),
                999L
        );

        assertThatThrownBy(() -> equipmentItemService.create(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void replace_updatesAllEditableFields() {
        LendingDeskProfile owner = sampleOwner();
        EquipmentItem existing = new EquipmentItem(
                "Old Name",
                "Old description",
                Set.of("old"),
                owner
        );
        ReflectionTestUtils.setField(existing, "id", 10L);

        when(equipmentItemRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(profileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(equipmentItemRepository.save(any(EquipmentItem.class))).thenAnswer(inv -> inv.getArgument(0));

        EquipmentItemReplaceRequest request = new EquipmentItemReplaceRequest(
                "Camera CAM-014 Pro",
                "Updated kit with 2 batteries",
                List.of("camera", "video"),
                1L
        );

        EquipmentItemResponse response = equipmentItemService.replace(10L, request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Camera CAM-014 Pro");
        assertThat(response.tags()).containsExactly("camera", "video");
    }

    @Test
    void patch_preservesUnchangedFields() {
        LendingDeskProfile owner = sampleOwner();
        EquipmentItem existing = new EquipmentItem(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                owner
        );
        ReflectionTestUtils.setField(existing, "id", 10L);

        when(equipmentItemRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(equipmentItemRepository.save(any(EquipmentItem.class))).thenAnswer(inv -> inv.getArgument(0));

        EquipmentItemPatchRequest request = new EquipmentItemPatchRequest(
                null,
                "Mirrorless camera kit with two batteries and bag",
                null,
                null
        );

        EquipmentItemResponse response = equipmentItemService.patch(10L, request);

        assertThat(response.name()).isEqualTo("Camera CAM-014");
        assertThat(response.description()).isEqualTo("Mirrorless camera kit with two batteries and bag");
        assertThat(response.tags()).containsExactly("camera");
        assertThat(response.ownerId()).isEqualTo(1L);
    }

    @Test
    void findByOwnerId_throwsNotFoundWhenOwnerDoesNotExist() {
        when(profileRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> equipmentItemService.findByOwnerId(404L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void findByOwnerId_returnsItemsWhenOwnerExists() {
        LendingDeskProfile owner = sampleOwner();
        EquipmentItem item = new EquipmentItem(
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                Set.of("camera"),
                owner
        );
        ReflectionTestUtils.setField(item, "id", 10L);

        when(profileRepository.existsById(1L)).thenReturn(true);
        when(equipmentItemRepository.findByOwner_Id(1L)).thenReturn(List.of(item));

        List<EquipmentItemResponse> results = equipmentItemService.findByOwnerId(1L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).name()).isEqualTo("Camera CAM-014");
    }
}
