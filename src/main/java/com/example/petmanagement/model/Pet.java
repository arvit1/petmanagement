package com.example.petmanagement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import javax.annotation.processing.Generated;

@Entity
public class Pet {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank(message = "Name is required")
  private String name;

  @NotBlank(message = "Species is required")
  private String species;

  @Min(value = 0, message = "Age must be greater than or equal to 0")
  private Integer age;

  private String ownerName;

  public Pet() {}

  public Pet(String name, String species, Integer age) {
    this.name = name;
    this.species = species;
    this.age = age;
  }

  public Pet(Long id, String name, String species, Integer age, String ownerName) {
    this.id = id;
    this.name = name;
    this.species = species;
    this.age = age;
    this.ownerName = ownerName;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getSpecies() {
    return species;
  }

  public void setSpecies(String species) {
    this.species = species;
  }

  public Integer getAge() {
    return age;
  }

  public void setAge(Integer age) {
    this.age = age;
  }

  public String getOwnerName() {
    return ownerName;
  }

  public void setOwnerName(String ownerName) {
    this.ownerName = ownerName;
  }
}