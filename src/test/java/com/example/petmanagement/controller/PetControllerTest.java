package com.example.petmanagement.controller;

import com.example.petmanagement.converter.PetConverter;
import com.example.petmanagement.dto.PetDto;
import com.example.petmanagement.model.Pet;
import com.example.petmanagement.service.PetService;
import com.example.petmanagement.util.TestUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PetController.class)
class PetControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockBean
  private PetService petService;

  @MockBean
  private PetConverter petConverter;

  private Pet testPet;
  private PetDto testPetDto;

  @BeforeEach
  void setUp() {
    testPet = TestUtil.createPetWithId1();
    testPetDto = TestUtil.createTestPetDto1();
  }

  @Test
  void createPet_WithValidData_ShouldReturn201() throws Exception {
    // Arrange
    PetDto newPetDto = TestUtil.createNewPetDto();
    Pet newPet = TestUtil.createNewPet();

    when(petConverter.toEntity(any(PetDto.class))).thenReturn(newPet);
    when(petService.createPet(any(Pet.class))).thenReturn(testPet);
    when(petConverter.toDto(any(Pet.class))).thenReturn(testPetDto);

    // Act & Assert
    mockMvc.perform(post("/api/pets")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(newPetDto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(testPetDto.getId()))
        .andExpect(jsonPath("$.name").value(testPetDto.getName()))
        .andExpect(jsonPath("$.species").value(testPetDto.getSpecies()))
        .andExpect(jsonPath("$.age").value(testPetDto.getAge()))
        .andExpect(jsonPath("$.ownerName").value(testPetDto.getOwnerName()));

    verify(petConverter, times(1)).toEntity(any(PetDto.class));
    verify(petService, times(1)).createPet(any(Pet.class));
    verify(petConverter, times(1)).toDto(any(Pet.class));
  }

  @Test
  void createPet_WithMissingName_ShouldReturn400() throws Exception {
    // Arrange
    PetDto invalidPetDto = TestUtil.createNewPetDto();
    invalidPetDto.setName("");

    // Act & Assert
    mockMvc.perform(post("/api/pets")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidPetDto)))
        .andExpect(status().isBadRequest());

    verify(petService, never()).createPet(any(Pet.class));
  }

    @Test
    void createPet_WithMissingSpecies_ShouldReturn400() throws Exception {
        // Arrange
        PetDto invalidPetDto = TestUtil.createNewPetDto();
        invalidPetDto.setSpecies("");

        // Act & Assert
        mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidPetDto)))
                .andExpect(status().isBadRequest());

        verify(petService, never()).createPet(any(Pet.class));
    }

  @Test
  void createPet_WithNegativeAge_ShouldReturn400() throws Exception {
    // Arrange
    PetDto invalidPetDto = TestUtil.createNewPetDto();
    invalidPetDto.setAge(-1);

    // Act & Assert
    mockMvc.perform(post("/api/pets")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidPetDto)))
        .andExpect(status().isBadRequest());

    verify(petService, never()).createPet(any(Pet.class));
  }

  @Test
  void getPetById_WhenExists_ShouldReturn200() throws Exception {
    // Arrange
    when(petService.getPetById(TestUtil.ID_1)).thenReturn(Optional.of(testPet));
    when(petConverter.toDto(testPet)).thenReturn(testPetDto);

    // Act & Assert
    mockMvc.perform(get("/api/pets/" + TestUtil.ID_1))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(testPet.getId()))
        .andExpect(jsonPath("$.name").value(testPet.getName()));

    verify(petService, times(1)).getPetById(TestUtil.ID_1);
    verify(petConverter, times(1)).toDto(testPet);
  }

  @Test
  void getPetById_WhenNotExists_ShouldReturn404() throws Exception {
    // Arrange
    when(petService.getPetById(TestUtil.ID_999)).thenReturn(Optional.empty());

    // Act & Assert
    mockMvc.perform(get("/api/pets/" + TestUtil.ID_999))
        .andExpect(status().isNotFound());

    verify(petService, times(1)).getPetById(TestUtil.ID_999);
    verify(petConverter, never()).toDto(any());
  }

  @Test
  void getAllPets_ShouldReturn200WithList() throws Exception {
    // Arrange
    Pet pet2 = TestUtil.createPetWithId2();
    List<Pet> pets = Arrays.asList(testPet, pet2);
    List<PetDto> petDtos = Arrays.asList(testPetDto, TestUtil.createTestPetDto2());

    when(petService.getAllPets()).thenReturn(pets);
    when(petConverter.toDtoList(pets)).thenReturn(petDtos);

    // Act & Assert
    mockMvc.perform(get("/api/pets"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value(testPet.getName()))
        .andExpect(jsonPath("$[1].name").value(pet2.getName()));

    verify(petService, times(1)).getAllPets();
    verify(petConverter, times(1)).toDtoList(pets);
  }

  @Test
  void getAllPets_WhenEmpty_ShouldReturn200WithEmptyList() throws Exception {
    // Arrange
    when(petService.getAllPets()).thenReturn(Arrays.asList());
    when(petConverter.toDtoList(anyList())).thenReturn(Arrays.asList());

    // Act & Assert
    mockMvc.perform(get("/api/pets"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));

    verify(petService, times(1)).getAllPets();
  }

  @Test
  void updatePet_WhenExists_ShouldReturn200() throws Exception {
    // Arrange
    PetDto updatedPetDto = TestUtil.createUpdatedPetDto();
    Pet updatedPet = TestUtil.createUpdatedPet();

    when(petConverter.toEntity(any(PetDto.class))).thenReturn(updatedPet);
    when(petService.updatePet(eq(TestUtil.ID_1), any(Pet.class))).thenReturn(Optional.of(updatedPet));
    when(petConverter.toDto(any(Pet.class))).thenReturn(updatedPetDto);

    // Act & Assert
    mockMvc.perform(put("/api/pets/" + TestUtil.ID_1)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updatedPetDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value(updatedPet.getName()))
        .andExpect(jsonPath("$.age").value(updatedPet.getAge()));

    verify(petService, times(1)).updatePet(eq(TestUtil.ID_1), any(Pet.class));
  }

  @Test
  void updatePet_WhenNotExists_ShouldReturn404() throws Exception {
    // Arrange
    PetDto updatedPetDto = TestUtil.createUpdatedPetDto();
    Pet updatedPet = TestUtil.createUpdatedPet();
    when(petConverter.toEntity(any(PetDto.class))).thenReturn(updatedPet);
    when(petService.updatePet(eq(TestUtil.ID_999), any(Pet.class))).thenReturn(Optional.empty());

    // Act & Assert
    mockMvc.perform(put("/api/pets/" + TestUtil.ID_999)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updatedPetDto)))
        .andExpect(status().isNotFound());

    verify(petService, times(1)).updatePet(eq(TestUtil.ID_999), any(Pet.class));
  }

  @Test
  void updatePet_WithInvalidData_ShouldReturn400() throws Exception {
    // Arrange
    PetDto invalidPetDto = TestUtil.createUpdatedPetDto();
    invalidPetDto.setName("");

    // Act & Assert
    mockMvc.perform(put("/api/pets/" + TestUtil.ID_1)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidPetDto)))
        .andExpect(status().isBadRequest());

    verify(petService, never()).updatePet(anyLong(), any(Pet.class));
  }

  @Test
  void deletePet_WhenExists_ShouldReturn204() throws Exception {
    // Arrange
    when(petService.deletePet(TestUtil.ID_1)).thenReturn(true);

    // Act & Assert
    mockMvc.perform(delete("/api/pets/" + TestUtil.ID_1))
        .andExpect(status().isNoContent());

    verify(petService, times(1)).deletePet(TestUtil.ID_1);
  }

  @Test
  void deletePet_WhenNotExists_ShouldReturn404() throws Exception {
    // Arrange
    when(petService.deletePet(TestUtil.ID_999)).thenReturn(false);

    // Act & Assert
    mockMvc.perform(delete("/api/pets/" + TestUtil.ID_999))
        .andExpect(status().isNotFound());

    verify(petService, times(1)).deletePet(TestUtil.ID_999);
  }
}