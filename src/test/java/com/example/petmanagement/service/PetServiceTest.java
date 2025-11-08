package com.example.petmanagement.service;

import com.example.petmanagement.util.TestUtil;
import com.example.petmanagement.model.Pet;
import com.example.petmanagement.repository.PetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

  @Mock
  private PetRepository petRepository;

  @InjectMocks
  private PetService petService;

  private Pet testPet;

  @BeforeEach
  void setUp() {
    testPet = TestUtil.createPetWithId1();
  }

  @Test
  void createPet_ShouldSavePetWithoutId() {
    // Arrange
    Pet petWithoutId = TestUtil.createNewPet();
    Pet savedPet = TestUtil.createPetWithId1();
    when(petRepository.save(any(Pet.class))).thenReturn(savedPet);

    // Act
    Pet result = petService.createPet(petWithoutId);

    // Assert
    TestUtil.assertPetIsCreated(result);
    verify(petRepository, times(1)).save(any(Pet.class));
  }

  @Test
  void createPet_ShouldResetIdIfProvided() {
    // Arrange
    Pet petWithId = TestUtil.createPetWithId999();
    Pet savedPet = TestUtil.createPetWithId1();
    when(petRepository.save(any(Pet.class))).thenReturn(savedPet);

    // Act
    Pet result = petService.createPet(petWithId);

    // Assert
    TestUtil.assertPetIsCreated(result);
    verify(petRepository, times(1)).save(argThat(pet -> pet.getId() == null));
  }

  @Test
  void getPetById_WhenExists_ShouldReturnPet() {
    // Arrange
    when(petRepository.findById(TestUtil.ID_1)).thenReturn(Optional.of(testPet));

    // Act
    Optional<Pet> result = petService.getPetById(TestUtil.ID_1);

    // Assert
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo(TestUtil.BUDDY);
    verify(petRepository, times(1)).findById(TestUtil.ID_1);
  }

  @Test
  void getPetById_WhenNotExists_ShouldReturnEmpty() {
    // Arrange
    when(petRepository.findById(TestUtil.ID_999)).thenReturn(Optional.empty());

    // Act
    Optional<Pet> result = petService.getPetById(TestUtil.ID_999);

    // Assert
    assertThat(result).isNotPresent();
    verify(petRepository, times(1)).findById(TestUtil.ID_999);
  }

  @Test
  void getAllPets_ShouldReturnAllPets() {
    // Arrange
    Pet pet2 = TestUtil.createPetWithId2();
    List<Pet> pets = Arrays.asList(testPet, pet2);
    when(petRepository.findAll()).thenReturn(pets);

    // Act
    List<Pet> result = petService.getAllPets();

    // Assert
    TestUtil.assertPetListIsReturned(result);
    verify(petRepository, times(1)).findAll();
  }

  @Test
  void updatePet_WhenExists_ShouldUpdateAndReturnPet() {
    // Arrange
    Pet updatedDetails = new Pet(null, TestUtil.BUDDY_UPDATED, TestUtil.DOG, TestUtil.AGE_BUDDY_UPDATED, TestUtil.JOHN_DOE_JR);
    Pet updatedPet = TestUtil.createUpdatedPet();

    when(petRepository.findById(TestUtil.ID_1)).thenReturn(Optional.of(testPet));
    when(petRepository.save(any(Pet.class))).thenReturn(updatedPet);

    // Act
    Optional<Pet> result = petService.updatePet(TestUtil.ID_1, updatedDetails);

    // Assert
    assertThat(result).isPresent();
    TestUtil.assertPetIsUpdated(result.get());
    verify(petRepository, times(1)).findById(TestUtil.ID_1);
    verify(petRepository, times(1)).save(any(Pet.class));
  }

  @Test
  void updatePet_WhenNotExists_ShouldReturnEmpty() {
    // Arrange
    Pet updatedDetails = new Pet(null, TestUtil.BUDDY_UPDATED, TestUtil.DOG, TestUtil.AGE_BUDDY_UPDATED, TestUtil.JOHN_DOE_JR);
    when(petRepository.findById(TestUtil.ID_999)).thenReturn(Optional.empty());

    // Act
    Optional<Pet> result = petService.updatePet(TestUtil.ID_999, updatedDetails);

    // Assert
    assertThat(result).isNotPresent();
    verify(petRepository, times(1)).findById(TestUtil.ID_999);
    verify(petRepository, never()).save(any(Pet.class));
  }

  @Test
  void deletePet_WhenExists_ShouldReturnTrue() {
    // Arrange
    when(petRepository.existsById(TestUtil.ID_1)).thenReturn(true);

    // Act
    boolean result = petService.deletePet(TestUtil.ID_1);

    // Assert
    assertThat(result).isTrue();
    verify(petRepository, times(1)).existsById(TestUtil.ID_1);
    verify(petRepository, times(1)).deleteById(TestUtil.ID_1);
  }

  @Test
  void deletePet_WhenNotExists_ShouldReturnFalse() {
    // Arrange
    when(petRepository.existsById(TestUtil.ID_999)).thenReturn(false);

    // Act
    boolean result = petService.deletePet(TestUtil.ID_999);

    // Assert
    assertThat(result).isFalse();
    verify(petRepository, times(1)).existsById(TestUtil.ID_999);
    verify(petRepository, never()).deleteById(anyLong());
  }
}