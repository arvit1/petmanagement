package com.example.petmanagement.util;

import com.example.petmanagement.dto.PetDto;
import com.example.petmanagement.model.Pet;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestUtil {
  public static final int AGE_BUDDY = 3;
  public static final int AGE_BUDDY_UPDATED = 4;
  public static final int AGE_WHISKERS = 2;
  public static final String BUDDY = "Buddy";
  public static final String BUDDY_UPDATED = "Buddy Updated";
  public static final String CAT = "Cat";
  public static final String DOG = "Dog";
  public static final Long ID_1 = 1L;
  public static final Long ID_2 = 2L;
  public static final Long ID_999 = 999L;
  public static final String JANE_SMITH = "Jane Smith";
  public static final String JOHN_DOE = "John Doe";
  public static final String JOHN_DOE_JR = "John Doe Jr";
  public static final String WHISKERS = "Whiskers";

  /**
   * Asserts that two PetDto objects are equal by comparing all fields.
   */
  public static void assertPetDtoEquals(PetDto expected, PetDto actual) {
    assertNotNull(actual);
    assertEquals(expected.getId(), actual.getId());
    assertEquals(expected.getName(), actual.getName());
    assertEquals(expected.getSpecies(), actual.getSpecies());
    assertEquals(expected.getAge(), actual.getAge());
    assertEquals(expected.getOwnerName(), actual.getOwnerName());
  }

  /**
   * Asserts that a PetDto object from a response matches the expected values.
   */
  public static void assertPetDtoResponseMatches(PetDto actual, Long expectedId, String expectedName,
      String expectedSpecies, int expectedAge, String expectedOwnerName) {
    assertNotNull(actual);
    if (expectedId != null) {
      assertEquals(actual.getId(), expectedId);
    } else {
      assertNotNull(actual.getId());
    }
    assertEquals(actual.getName(), expectedName);
    assertEquals(actual.getSpecies(), expectedSpecies);
    assertEquals(actual.getAge(), expectedAge);
    assertEquals(actual.getOwnerName(), expectedOwnerName);
  }

  /**
   * Asserts that two Pet objects are equal by comparing all fields.
   */
  public static void assertPetEquals(Pet expected, Pet actual) {
    assertNotNull(actual);
    assertEquals(expected.getId(), actual.getId());
    assertEquals(expected.getName(), actual.getName());
    assertEquals(expected.getSpecies(), actual.getSpecies());
    assertEquals(expected.getAge(), actual.getAge());
    assertEquals(expected.getOwnerName(), actual.getOwnerName());
  }

  /**
   * Asserts that a created Pet object matches the expected values.
   */
  public static void assertPetIsCreated(Pet result) {
    assertNotNull(result);
    assertEquals(result.getId(), ID_1);
    assertEquals(result.getName(), BUDDY);
  }

  /**
   * Asserts that an updated Pet object matches the expected values.
   */
  public static void assertPetIsUpdated(Pet result) {
    assertNotNull(result);
    assertEquals(result.getName(), BUDDY_UPDATED);
    assertEquals(result.getAge(), AGE_BUDDY_UPDATED);
  }

  /**
   * Asserts that a list of Pet objects matches the expected values.
   */
  public static void assertPetListIsReturned(List<Pet> result) {
    assertThat(result).hasSize(2);
    assertEquals(result.get(0).getName(), BUDDY);
    assertEquals(result.get(1).getName(), WHISKERS);
  }

  public static Pet createNewPet() {
    return new Pet(null, BUDDY, DOG, AGE_BUDDY, JOHN_DOE);
  }

  public static PetDto createNewPetDto() {
    return new PetDto(null, BUDDY, DOG, AGE_BUDDY, JOHN_DOE);
  }

  public static Pet createPetWithId1() {
    return new Pet(ID_1, BUDDY, DOG, AGE_BUDDY, JOHN_DOE);
  }

  public static Pet createPetWithId2() {
    return new Pet(ID_2, WHISKERS, CAT, AGE_WHISKERS, JANE_SMITH);
  }

  public static Pet createPetWithId999() {
    return new Pet(ID_999, BUDDY, DOG, AGE_BUDDY, JOHN_DOE);
  }

  public static PetDto createTestPetDto1() {
    return new PetDto(ID_1, BUDDY, DOG, AGE_BUDDY, JOHN_DOE);
  }

  public static PetDto createTestPetDto2() {
    return new PetDto(ID_2, WHISKERS, CAT, AGE_WHISKERS, JANE_SMITH);
  }

  public static Pet createUpdatedPet() {
    return new Pet(ID_1, BUDDY_UPDATED, DOG, AGE_BUDDY_UPDATED, JOHN_DOE_JR);
  }

  public static PetDto createUpdatedPetDto() {
    return new PetDto(ID_1, BUDDY_UPDATED, DOG, AGE_BUDDY_UPDATED, JOHN_DOE_JR);
  }
}
