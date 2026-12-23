package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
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
class LendingDeskProfileServiceTest {

    @Mock
    private LendingDeskProfileRepository profileRepository;

    @InjectMocks
    private LendingDeskProfileService profileService;

    @Test
    void create_persistsProfileAndReturnsDto() {
        LendingDeskProfileCreateRequest request = new LendingDeskProfileCreateRequest(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                List.of("media", "audio")
        );

        when(profileRepository.findByEmailIgnoreCase("media-desk@example.test"))
                .thenReturn(Optional.empty());
        when(profileRepository.save(any(LendingDeskProfile.class))).thenAnswer(invocation -> {
            LendingDeskProfile saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });

        LendingDeskProfileResponse response = profileService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Media Lab Lending Desk");
        assertThat(response.email()).isEqualTo("media-desk@example.test");
        assertThat(response.equipmentSummary()).isEqualTo("Camera and audio equipment");
        assertThat(response.tags()).containsExactly("media", "audio");
    }

    @Test
    void create_throwsConflictWhenEmailAlreadyExists() {
        LendingDeskProfile existing = new LendingDeskProfile(
                "Existing Desk",
                "media-desk@example.test",
                "Summary",
                Set.of("media")
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(profileRepository.findByEmailIgnoreCase("media-desk@example.test"))
                .thenReturn(Optional.of(existing));

        LendingDeskProfileCreateRequest request = new LendingDeskProfileCreateRequest(
                "Duplicate Desk",
                "media-desk@example.test",
                "Other summary",
                List.of("media")
        );

        assertThatThrownBy(() -> profileService.create(request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void findById_throwsNotFoundWhenMissing() {
        when(profileRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> profileService.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void replace_updatesAllEditableFieldsAndPreservesId() {
        LendingDeskProfile existing = new LendingDeskProfile(
                "Old Name",
                "old@example.test",
                "Old summary",
                Set.of("old")
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.findByEmailIgnoreCase("new@example.test")).thenReturn(Optional.empty());
        when(profileRepository.save(any(LendingDeskProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        LendingDeskProfileReplaceRequest request = new LendingDeskProfileReplaceRequest(
                "New Name",
                "new@example.test",
                "New summary",
                List.of("media", "video")
        );

        LendingDeskProfileResponse response = profileService.replace(1L, request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("New Name");
        assertThat(response.email()).isEqualTo("new@example.test");
        assertThat(response.equipmentSummary()).isEqualTo("New summary");
        assertThat(response.tags()).containsExactly("media", "video");
    }

    @Test
    void patch_preservesNullFieldsAndUpdatesProvidedFields() {
        LendingDeskProfile existing = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(any(LendingDeskProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        LendingDeskProfilePatchRequest request = new LendingDeskProfilePatchRequest(
                null,
                null,
                "Updated camera and studio audio equipment",
                null
        );

        LendingDeskProfileResponse response = profileService.patch(1L, request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Media Lab Lending Desk");
        assertThat(response.email()).isEqualTo("media-desk@example.test");
        assertThat(response.equipmentSummary()).isEqualTo("Updated camera and studio audio equipment");
        assertThat(response.tags()).containsExactly("media");
    }

    @Test
    void patch_rejectsBlankStringWithBadRequest() {
        LendingDeskProfile existing = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));

        LendingDeskProfilePatchRequest request = new LendingDeskProfilePatchRequest(
                "   ",
                null,
                null,
                null
        );

        assertThatThrownBy(() -> profileService.patch(1L, request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void searchByTag_returnsMatchingProfiles() {
        LendingDeskProfile profile = new LendingDeskProfile(
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                Set.of("media")
        );
        ReflectionTestUtils.setField(profile, "id", 1L);

        when(profileRepository.findDistinctByTag("MEDIA")).thenReturn(List.of(profile));

        List<LendingDeskProfileResponse> results = profileService.searchByTag("MEDIA");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).name()).isEqualTo("Media Lab Lending Desk");
    }
}
