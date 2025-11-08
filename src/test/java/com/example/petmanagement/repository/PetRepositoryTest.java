package com.example.petmanagement.repository;

import com.example.petmanagement.model.Pet;
import com.example.petmanagement.util.TestUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class PetRepositoryTest {

  @Autowired
  private PetRepository petRepository;

  @Test
  public void whenDelete_thenPetIsRemoved() {
    Pet pet = new Pet(TestUtil.BUDDY, TestUtil.DOG, TestUtil.AGE_BUDDY);
    petRepository.save(pet);

    petRepository.deleteById(pet.getId());

    Optional<Pet> deletedPet = petRepository.findById(pet.getId());
    assertThat(deletedPet).isNotPresent();
  }

  @Test
  public void whenFindAll_thenReturnAllPets() {
    Pet pet1 = new Pet(TestUtil.BUDDY, TestUtil.DOG, TestUtil.AGE_BUDDY);
    petRepository.save(pet1);

    Pet pet2 = new Pet(TestUtil.WHISKERS, TestUtil.CAT, TestUtil.AGE_WHISKERS);
    petRepository.save(pet2);

    List<Pet> pets = petRepository.findAll();

    assertThat(pets).hasSize(2);
    TestUtil.assertPetEquals(pets.get(0), pet1);
    TestUtil.assertPetEquals(pets.get(1), pet2);
  }

  @Test
  public void whenFindById_thenReturnPet() {
    Pet pet = new Pet(TestUtil.BUDDY, TestUtil.DOG, TestUtil.AGE_BUDDY);
    petRepository.save(pet);

    Optional<Pet> foundPet = petRepository.findById(pet.getId());

    assertThat(foundPet).isPresent();
    assertEquals(TestUtil.BUDDY, foundPet.get().getName());
  }

  @Test
  public void whenSavePet_thenPetIsSaved() {
    Pet pet = new Pet(TestUtil.BUDDY, TestUtil.DOG, TestUtil.AGE_BUDDY);
    Pet savedPet = petRepository.save(pet);

    assertThat(savedPet).isNotNull();
    assertNotNull(savedPet.getId());
    assertEquals(TestUtil.BUDDY, savedPet.getName());
  }

  @Test
  public void whenUpdate_thenPetIsUpdated() {
    Pet pet = new Pet(TestUtil.BUDDY, TestUtil.DOG, TestUtil.AGE_BUDDY);
    petRepository.save(pet);

    Pet foundPet = petRepository.findById(pet.getId()).get();
    foundPet.setName(TestUtil.BUDDY);
    petRepository.save(foundPet);

    Pet updatedPet = petRepository.findById(pet.getId()).get();
    assertEquals(TestUtil.BUDDY, updatedPet.getName());
  }
}
