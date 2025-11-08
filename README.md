# Pet Management REST API

A Spring Boot REST application for managing pets with support for CRUD operations.

## Requirements

- Java 17+
- Maven 3.6+

## Project Structure
```
src/main/java/com/example/petmanagement/
├── model/
│   └── Pet.java                    # Pet entity with validation
├── repository/
│   ├── PetRepository.java          # Repository interface (abstraction)
│   └── MongoPetRepository.java     # MongoDB implementation
├── service/
│   └── PetService.java             # Business logic layer
├── controller/
│   └── PetController.java          # REST API endpoints
└── PetManagementApplication.java   # Main application
```

## Architecture Highlights

### Repository Pattern
The application uses the **Repository Pattern** to abstract data access:
- `PetRepository` interface defines the contract
- `MongoPetRepository` provides current implementation
- Easy to swap with other implementations

### Migration Path
The application has been migrated to use MongoDB as its primary data store.

**Key changes include:**
1.  **`pom.xml`**: MongoDB dependency added.
2.  **`Pet.java`**: `@Document` annotation added for MongoDB mapping. The `id` field is now a `String`.
3.  **`PetRepository.java`**: Now extends `MongoRepository<Pet, String>`.
4.  **`application.properties`**: MongoDB URI configured.

## API Endpoints

### Create Pet
```http
POST /api/pets
Content-Type: application/json

{
  "name": "Buddy",
  "species": "Dog",
  "age": 3,
  "ownerName": "John Doe"
}
```

### Get All Pets
```http
GET /api/pets
```

### Get Pet by ID
```http
GET /api/pets/{id}
```

### Update Pet
```http
PUT /api/pets/{id}
Content-Type: application/json

{
  "name": "Buddy",
  "species": "Dog",
  "age": 4,
  "ownerName": "John Doe"
}
```

### Delete Pet
```http
DELETE /api/pets/{id}
```

## Running the Application
```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or run the JAR
java -jar target/pet-management-1.0.0.jar
```

The application will start on `http://localhost:8080`

## Running MongoDB with Docker

The project includes a `docker-compose.yml` file to easily run a MongoDB instance for local development.

To start the MongoDB container, run:
```bash
docker-compose up -d
```

This will start a MongoDB instance on `localhost:27017`. The `application.properties` file is already configured to connect to this instance.

To stop the container, run:
```bash
docker-compose down
```

## Testing the API

Using curl:
```bash
# Create a pet
curl -X POST http://localhost:8080/api/pets \
  -H "Content-Type: application/json" \
  -d '{"name":"Max","species":"Dog","age":2,"ownerName":"Alice"}' | jq
  
curl -X POST http://localhost:8080/api/pets \
  -H "Content-Type: application/json" \
  -d '{"name":"Mini","species":"Mouse","age":3,"ownerName":"Ben"}' | jq

# Get all pets
curl http://localhost:8080/api/pets | jq

# Get specific pet (replace {id} with an actual ID from the GET all pets response)
curl http://localhost:8080/api/pets/{id} | jq

# Update pet (replace {id} with an actual ID)
curl -X PUT http://localhost:8080/api/pets/{id} \
  -H "Content-Type: application/json" \
  -d '{"name":"Max","species":"Dog","age":3,"ownerName":"Alice"}' | jq

# Delete pet (replace {id} with an actual ID)
curl -X DELETE http://localhost:8080/api/pets/{id} | jq
```

## Validation Rules

- `name`: Required, cannot be blank
- `species`: Required, cannot be blank
- `age`: Optional, must be >= 0 if provided
- `ownerName`: Optional

## Response Codes

- `200 OK`: Successful GET/PUT
- `201 Created`: Successful POST
- `204 No Content`: Successful DELETE
- `404 Not Found`: Resource not found
- `400 Bad Request`: Validation error