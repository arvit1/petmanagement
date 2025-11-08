package com.example.petmanagement.repository;

import java.util.List;
import java.util.Optional;

import com.example.petmanagement.model.Pet;

/**
 * Repository interface for Pet entity.
 * This abstraction allows easy switching between different data storage implementations
 * (in-memory, SQL, MongoDB, etc.) without affecting the service layer.
 */
public interface PetRepository {
  Optional<Pet> findById(Long aLong);
  List<Pet> findAll();
  boolean existsById(Long aLong);
  <S extends Pet> S save(S entity);
  void deleteById(Long aLong);
  void deleteAll();
}