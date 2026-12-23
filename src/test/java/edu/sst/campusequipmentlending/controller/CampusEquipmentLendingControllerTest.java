package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CampusEquipmentLendingControllerTest {

    @Mock
    private LendingDeskProfileService profileService;

    @Mock
    private EquipmentItemService equipmentItemService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new LendingDeskProfileController(profileService),
                        new EquipmentItemController(equipmentItemService)
                )
                .build();
    }

    @Test
    void createProfile_returns201AndResponseDto() throws Exception {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse(
                1L,
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                List.of("media")
        );
        when(profileService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Media Lab Lending Desk",
                                  "email": "media-desk@example.test",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "tags": ["media"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Media Lab Lending Desk"));
    }

    @Test
    void createProfile_returns400OnInvalidInput() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "equipmentSummary": "",
                                  "tags": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void profileEndpoints_delegateToServiceAndReturn200() throws Exception {
        LendingDeskProfileResponse response = new LendingDeskProfileResponse(
                1L,
                "Media Lab Lending Desk",
                "media-desk@example.test",
                "Camera and audio equipment",
                List.of("media")
        );
        when(profileService.findAll()).thenReturn(List.of(response));
        when(profileService.findById(1L)).thenReturn(response);
        when(profileService.replace(eq(1L), any())).thenReturn(response);
        when(profileService.patch(eq(1L), any())).thenReturn(response);
        when(profileService.searchByTag("media")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(get("/api/profiles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("media-desk@example.test"));

        mockMvc.perform(put("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Media Lab Lending Desk",
                                  "email": "media-desk@example.test",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "tags": ["media"]
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "equipmentSummary": "Camera and audio equipment"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/profiles/search").param("tag", "media"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tags[0]").value("media"));
    }

    @Test
    void listingEndpoints_delegateToServiceAndReturnExpectedStatuses() throws Exception {
        EquipmentItemResponse response = new EquipmentItemResponse(
                10L,
                "Camera CAM-014",
                "Mirrorless camera kit with battery and bag",
                List.of("camera"),
                1L,
                "Media Lab Lending Desk"
        );
        when(equipmentItemService.create(any())).thenReturn(response);
        when(equipmentItemService.findAll()).thenReturn(List.of(response));
        when(equipmentItemService.findById(10L)).thenReturn(response);
        when(equipmentItemService.replace(eq(10L), any())).thenReturn(response);
        when(equipmentItemService.patch(eq(10L), any())).thenReturn(response);
        when(equipmentItemService.searchByTag("camera")).thenReturn(List.of(response));
        when(equipmentItemService.findByOwnerId(1L)).thenReturn(List.of(response));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Camera CAM-014",
                                  "description": "Mirrorless camera kit with battery and bag",
                                  "tags": ["camera"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Camera CAM-014"));

        mockMvc.perform(get("/api/listings/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(1));

        mockMvc.perform(put("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Camera CAM-014",
                                  "description": "Mirrorless camera kit with battery and bag",
                                  "tags": ["camera"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/listings/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Mirrorless camera kit with battery and bag"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/listings/search").param("tag", "camera"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerName").value("Media Lab Lending Desk"));
    }
}
