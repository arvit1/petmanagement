package com.example.petmanagement;

import com.example.petmanagement.dto.PetDto;
import com.example.petmanagement.util.TestUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for the Pet Management API.
 * Tests all CRUD operations end-to-end using the full Spring Boot application context.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class PetManagementIntegrationTest {

  private String baseUrl;
  @LocalServerPort
  private int port;
  @Autowired
  private TestRestTemplate restTemplate;

  @BeforeEach
  public void setUp() {
    baseUrl = "http://localhost:" + port + "/api/pets";
  }

  @Test
  public void testCreateMultiplePetsAndRetrieveAll() {
    // Create multiple pets using TestUtil
    PetDto pet1 = TestUtil.createTestPetDto1();
    PetDto pet2 = TestUtil.createTestPetDto2();

    // Create both pets
    ResponseEntity<PetDto> createResponse1 = restTemplate.postForEntity(baseUrl, pet1, PetDto.class);
    ResponseEntity<PetDto> createResponse2 = restTemplate.postForEntity(baseUrl, pet2, PetDto.class);

    assertThat(createResponse1.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(createResponse2.getStatusCode()).isEqualTo(HttpStatus.CREATED);

    // Get all pets
    ResponseEntity<PetDto[]> getAllResponse = restTemplate.getForEntity(baseUrl, PetDto[].class);

    assertThat(getAllResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getAllResponse.getBody()).isNotNull();
    assertThat(getAllResponse.getBody().length).isEqualTo(2);

    // Verify both pets exist
    List<PetDto> petList = Arrays.asList(getAllResponse.getBody());
    assertThat(petList).anyMatch(pet -> pet.getName().equals(TestUtil.BUDDY) && pet.getSpecies().equals(TestUtil.DOG));
    assertThat(petList).anyMatch(pet -> pet.getName().equals(TestUtil.WHISKERS) && pet.getSpecies().equals(TestUtil.CAT));
  }

  @Test
  public void testFullCrudCycle() {
    // Step 1: CREATE - POST /api/pets
    PetDto newPetDto = TestUtil.createNewPetDto();
    ResponseEntity<PetDto> createResponse = restTemplate.postForEntity(baseUrl, newPetDto, PetDto.class);

    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    TestUtil.assertPetDtoResponseMatches(createResponse.getBody(), null, TestUtil.BUDDY,
        TestUtil.DOG, TestUtil.AGE_BUDDY, TestUtil.JOHN_DOE);

    Long createdPetId = createResponse.getBody().getId();

    // Step 2: READ SINGLE - GET /api/pets/{id}
    ResponseEntity<PetDto> getResponse = restTemplate.getForEntity(
        baseUrl + "/" + createdPetId, PetDto.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    TestUtil.assertPetDtoResponseMatches(getResponse.getBody(), createdPetId, TestUtil.BUDDY,
        TestUtil.DOG, TestUtil.AGE_BUDDY, TestUtil.JOHN_DOE);

    // Step 3: READ ALL - GET /api/pets
    ResponseEntity<PetDto[]> getAllResponse = restTemplate.getForEntity(baseUrl, PetDto[].class);

    assertThat(getAllResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getAllResponse.getBody()).isNotNull();
    assertThat(getAllResponse.getBody().length).isGreaterThanOrEqualTo(1);

    // Verify our created pet is in the list
    List<PetDto> petList = Arrays.asList(getAllResponse.getBody());
    boolean foundCreatedPet = petList.stream()
        .anyMatch(pet -> pet.getId().equals(createdPetId) &&
            pet.getName().equals(TestUtil.BUDDY) &&
            pet.getSpecies().equals(TestUtil.DOG));
    assertThat(foundCreatedPet).isTrue();

    // Step 4: UPDATE - PUT /api/pets/{id}
    PetDto updatedPetDto = TestUtil.createUpdatedPetDto();
    updatedPetDto.setId(createdPetId);
    restTemplate.put(baseUrl + "/" + createdPetId, updatedPetDto);

    // Step 5: READ SINGLE AFTER UPDATE - GET /api/pets/{id}
    ResponseEntity<PetDto> getAfterUpdateResponse = restTemplate.getForEntity(
        baseUrl + "/" + createdPetId, PetDto.class);

    assertThat(getAfterUpdateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    TestUtil.assertPetDtoResponseMatches(getAfterUpdateResponse.getBody(), createdPetId,
        TestUtil.BUDDY_UPDATED, TestUtil.DOG, TestUtil.AGE_BUDDY_UPDATED, TestUtil.JOHN_DOE_JR);

    // Step 6: DELETE - DELETE /api/pets/{id}
    restTemplate.delete(baseUrl + "/" + createdPetId);

    // Step 7: VERIFY DELETE - GET /api/pets/{id} should return 404
    ResponseEntity<PetDto> getAfterDeleteResponse = restTemplate.getForEntity(
        baseUrl + "/" + createdPetId, PetDto.class);

    assertThat(getAfterDeleteResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

    // Step 8: VERIFY DELETE FROM LIST - GET /api/pets
    ResponseEntity<PetDto[]> getAllAfterDeleteResponse = restTemplate.getForEntity(baseUrl, PetDto[].class);

    assertThat(getAllAfterDeleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getAllAfterDeleteResponse.getBody()).isNotNull();

    // Verify our created pet is NOT in the list anymore
    List<PetDto> petListAfterDelete = Arrays.asList(getAllAfterDeleteResponse.getBody());
    boolean foundDeletedPet = petListAfterDelete.stream()
        .anyMatch(pet -> pet.getId().equals(createdPetId));
    assertThat(foundDeletedPet).isFalse();
  }
}
