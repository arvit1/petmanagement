package com.example.petmanagement.service;

import com.example.petmanagement.model.Pet;
import com.example.petmanagement.repository.PetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PetService {
  private final PetRepository petRepository;

  public PetService(PetRepository petRepository) {
    this.petRepository = petRepository;
  }

  public Pet createPet(Pet pet) {
    pet.setId(null); // Ensure new pet has no ID
    return petRepository.save(pet);
  }

  public Optional<Pet> getPetById(Long id) {
    return petRepository.findById(id);
  }

  public List<Pet> getAllPets() {
    return petRepository.findAll();
  }

  public Optional<Pet> updatePet(Long id, Pet petDetails) {
    return petRepository.findById(id)
        .map(existingPet -> {
          existingPet.setName(petDetails.getName());
          existingPet.setSpecies(petDetails.getSpecies());
          existingPet.setAge(petDetails.getAge());
          existingPet.setOwnerName(petDetails.getOwnerName());
          return petRepository.save(existingPet);
        });
  }

  public boolean deletePet(Long id) {
    if (petRepository.existsById(id)) {
      petRepository.deleteById(id);
      return true;
    }
    return false;
  }
}