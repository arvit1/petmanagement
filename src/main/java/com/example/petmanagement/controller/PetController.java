package com.example.petmanagement.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.petmanagement.converter.PetConverter;
import com.example.petmanagement.dto.PetDto;
import com.example.petmanagement.model.Pet;
import com.example.petmanagement.service.PetService;

@RestController
@RequestMapping("/api/pets")
public class PetController {
  private final PetConverter petConverter;
  private final PetService petService;

  public PetController(PetService petService, PetConverter petConverter) {
    this.petService = petService;
    this.petConverter = petConverter;
  }

  @PostMapping
  public ResponseEntity<PetDto> createPet(@Valid @RequestBody PetDto petDto) {
    Pet pet = petConverter.toEntity(petDto);
    Pet createdPet = petService.createPet(pet);
    return ResponseEntity.status(HttpStatus.CREATED).body(petConverter.toDto(createdPet));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePet(@PathVariable Long id) {
    if (petService.deletePet(id)) {
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.notFound().build();
  }

  @GetMapping
  public ResponseEntity<List<PetDto>> getAllPets() {
    List<Pet> pets = petService.getAllPets();
    List<PetDto> petDtos = petConverter.toDtoList(pets);
    return ResponseEntity.ok(petDtos);
  }

  @GetMapping("/{id}")
  public ResponseEntity<PetDto> getPetById(@PathVariable Long id) {
    return petService.getPetById(id)
        .map(pet -> ResponseEntity.ok(petConverter.toDto(pet)))
        .orElse(ResponseEntity.notFound().build());
  }

  @PutMapping("/{id}")
  public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @Valid @RequestBody PetDto petDto) {
    Pet pet = petConverter.toEntity(petDto);
    return petService.updatePet(id, pet)
        .map(updatedPet -> ResponseEntity.ok(petConverter.toDto(updatedPet)))
        .orElse(ResponseEntity.notFound().build());
  }
}