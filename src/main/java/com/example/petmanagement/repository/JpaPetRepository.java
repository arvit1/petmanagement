package com.example.petmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.petmanagement.model.Pet;

/**
 * Repository interface for Pet entity.
 * This abstraction allows easy switching between different data storage implementations
 * (in-memory, SQL, MongoDB, etc.) without affecting the service layer.
 */
public interface JpaPetRepository extends JpaRepository<Pet, Long>, PetRepository {
}