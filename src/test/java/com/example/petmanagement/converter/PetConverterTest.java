package com.example.petmanagement.converter;

import com.example.petmanagement.dto.PetDto;
import com.example.petmanagement.model.Pet;
import com.example.petmanagement.util.TestUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PetConverterTest {

  private PetConverter petConverter;

  @BeforeEach
  void setUp() {
    petConverter = new PetConverter();
  }

  @Test
  void toDtoList_ShouldConvertListOfPetsToListOfPetDtos() {
    // Arrange
    Pet pet1 = TestUtil.createPetWithId1();
    Pet pet2 = TestUtil.createPetWithId2();
    List<Pet> pets = Arrays.asList(pet1, pet2);

    // Act
    List<PetDto> petDtos = petConverter.toDtoList(pets);

    // Assert
    assertNotNull(petDtos);
    assertThat(petDtos).hasSize(2);
    TestUtil.assertPetDtoEquals(TestUtil.createTestPetDto1(), petDtos.get(0));
    TestUtil.assertPetDtoEquals(TestUtil.createTestPetDto2(), petDtos.get(1));
  }

  @Test
  void toDtoList_ShouldReturnNullForNullList() {
    assertThat(petConverter.toDtoList(null)).isNull();
  }

  @Test
  void toDto_ShouldConvertPetToPetDto() {
    // Arrange
    Pet pet = TestUtil.createPetWithId1();

    // Act
    PetDto petDto = petConverter.toDto(pet);

    // Assert
    TestUtil.assertPetDtoEquals(TestUtil.createTestPetDto1(), petDto);
  }

  @Test
  void toDto_ShouldReturnNullForNullPet() {
    assertThat(petConverter.toDto(null)).isNull();
  }

  @Test
  void toEntity_ShouldConvertPetDtoToPet() {
    // Arrange
    PetDto petDto = TestUtil.createTestPetDto1();

    // Act
    Pet pet = petConverter.toEntity(petDto);

    // Assert
    TestUtil.assertPetEquals(TestUtil.createPetWithId1(), pet);
  }

  @Test
  void toEntity_ShouldReturnNullForNullPetDto() {
    assertThat(petConverter.toEntity(null)).isNull();
  }
}
