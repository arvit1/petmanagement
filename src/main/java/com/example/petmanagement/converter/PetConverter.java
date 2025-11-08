package com.example.petmanagement.converter;

import com.example.petmanagement.dto.PetDto;
import com.example.petmanagement.model.Pet;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PetConverter {

    public PetDto toDto(Pet pet) {
        if (pet == null) {
            return null;
        }
        PetDto dto = new PetDto();
        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setSpecies(pet.getSpecies());
        dto.setAge(pet.getAge());
        dto.setOwnerName(pet.getOwnerName());
        return dto;
    }

    public Pet toEntity(PetDto dto) {
        if (dto == null) {
            return null;
        }
        Pet pet = new Pet();
        // We don't set the ID from the DTO on creation, but we need it for updates.
        pet.setId(dto.getId());
        pet.setName(dto.getName());
        pet.setSpecies(dto.getSpecies());
        pet.setAge(dto.getAge());
        pet.setOwnerName(dto.getOwnerName());
        return pet;
    }

    public List<PetDto> toDtoList(List<Pet> pets) {
        if (pets == null) {
            return null;
        }
        return pets.stream().map(this::toDto).collect(Collectors.toList());
    }
}
