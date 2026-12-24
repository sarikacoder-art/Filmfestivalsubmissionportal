# Film Festival Submission Portal

A Spring Boot REST API for managing filmmaker profiles and their film festival listings. Built using Java, Spring Boot, Spring Data JPA, and PostgreSQL.

## 1. Technology Stack

- Java 17
- Spring Boot 4.2.1
- Spring Web
- Spring Data JPA
- PostgreSQL 17
- Maven

## 2. Project Structure

```text
edu.sst.filmfestivalsubmissionportal
│
├── FilmFestivalSubmissionPortalApplication.java
│
├── controller
│   ├── FilmmakerProfileController.java
│   └── FilmEntryController.java
│
├── entity
│   ├── FilmmakerProfile.java
│   └── FilmEntry.java
│
├── repository
│   ├── FilmmakerProfileRepository.java
│   └── FilmEntryRepository.java
│
├── service
│   ├── FilmmakerProfileService.java
│   ├── FilmmakerProfileServiceImpl.java
│   ├── FilmEntryService.java
│   └── FilmEntryServiceImpl.java
│
└── dto
    ├── FilmmakerProfileCreateRequest.java
    ├── FilmmakerProfileReplaceRequest.java
    ├── FilmmakerProfilePatchRequest.java
    ├── FilmmakerProfileResponse.java
    ├── FilmEntryCreateRequest.java
    ├── FilmEntryReplaceRequest.java
    ├── FilmEntryPatchRequest.java
    └── FilmEntryResponse.java
```

## 3. Database Configuration

The application uses PostgreSQL.

Create a database named:

```sql
CREATE DATABASE filmfestivaldb;
```

Configure the following environment variables before starting the application:

**Windows PowerShell:**

```powershell
$env:DB_USERNAME = "postgres"

$securePassword = Read-Host "Enter your PostgreSQL password" -AsSecureString

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
```

The database configuration in `application.properties` is:

```properties
spring.application.name=Film Festival Submission Portal

spring.datasource.url=jdbc:postgresql://localhost:5432/filmfestivaldb
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8081
```

Hibernate automatically creates and updates the required database tables.

## 4. Running the Application

Make sure Java 17 and PostgreSQL are installed and running.

From the project root directory, execute:

```powershell
.\mvnw.cmd clean compile
```

```powershell
.\mvnw.cmd clean verify
```

Start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

`http://localhost:8081`

## 5. Data Models

### FilmmakerProfile

| Field | Description |
|---|---|
| id | Auto-generated primary key |
| name | Filmmaker name |
| email | Unique contact email |
| bio | Filmmaker biography |
| tags | Genre tags |

### FilmEntry

| Field | Description |
|---|---|
| id | Auto-generated primary key |
| title | Film title |
| synopsis | Film description |
| tags | Genre or format tags |
| owner | Reference to an existing filmmaker profile |

A filmmaker can own multiple film entries. Each film entry must reference an existing filmmaker profile.

## 6. REST API Endpoints

### Filmmaker Profile APIs

Base URL: `/api/profiles`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/profiles` | Create a filmmaker profile |
| GET | `/api/profiles` | Retrieve all profiles |
| GET | `/api/profiles/{id}` | Retrieve a profile by ID |
| PUT | `/api/profiles/{id}` | Replace a profile |
| PATCH | `/api/profiles/{id}` | Partially update a profile |
| GET | `/api/profiles/search?tag=documentary` | Search profiles by tag |

**Example create request:**

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

### Film Listing APIs

Base URL: `/api/listings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/listings` | Create a film listing |
| GET | `/api/listings` | Retrieve all listings |
| GET | `/api/listings/{id}` | Retrieve a listing by ID |
| PUT | `/api/listings/{id}` | Replace a listing |
| PATCH | `/api/listings/{id}` | Partially update a listing |
| GET | `/api/listings/search?tag=short-film` | Search listings by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Retrieve listings by filmmaker |

**Example create request:**

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

## 7. DTO Design Decisions

Separate DTOs are used for create, replace, patch, and response operations for both resources.

- **CreateRequest:** Contains the fields required to create a new record.
- **ReplaceRequest:** Contains the complete editable state of an existing record.
- **PatchRequest:** Contains fields that can be updated individually.
- **Response:** Returns the generated ID and relevant resource fields.

Controllers accept request DTOs and return response DTOs. Entity objects are kept within the persistence and service layers.

For film listings, the response includes `ownerId` rather than exposing the complete filmmaker entity.

### PUT and PATCH behavior

- PUT replaces the complete editable state.
- PATCH changes only the fields supplied in the request.
- Omitted fields and explicit JSON `null` are treated as unchanged in PATCH.
- An empty tags array (`[]`) clears all existing tags.
- Film listing updates preserve the existing owner.

## 8. Repository Methods

**FilmmakerProfileRepository**

- `findByEmailIgnoreCase()` — checks for an existing contact email.
- `findDistinctByTag()` — searches profiles by an exact tag, ignoring case.

**FilmEntryRepository**

- `findDistinctByTag()` — searches listings by an exact tag, ignoring case.
- `findByOwner_Id()` — retrieves listings belonging to a filmmaker.

Custom JPQL queries use bound parameters and `DISTINCT` to avoid duplicate results.

## 9. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Successful read or update |
| 201 | Resource created successfully |
| 400 | Invalid input |
| 404 | Record or owner not found |
| 409 | Duplicate contact email |

Searches and list operations with no matching records return an empty JSON array (`[]`).

## 10. Verification and Testing

The following API behaviors were tested using PowerShell HTTP requests:

| Test | Expected Result | Result |
|---|---|---|
| Create filmmaker profile | 201 | Passed |
| Create film listing | 201 | Passed |
| Retrieve all profiles | 200 | Passed |
| Retrieve profile by ID | 200 | Passed |
| Retrieve all listings | 200 | Passed |
| Retrieve listing by ID | 200 | Passed |
| Search profiles by mixed-case tag | Matching records | Passed |
| Search listings by mixed-case tag | Matching records | Passed |
| Retrieve listings by owner | Matching records | Passed |
| Replace filmmaker profile | 200 | Passed |
| Patch filmmaker profile | 200 | Passed |
| Replace film listing | 200 | Passed |
| Patch film listing | 200 | Passed |
| Search with no matching results | Empty array | Passed |
| Retrieve missing profile | 404 | Passed |
| Retrieve missing listing | 404 | Passed |
| Create profile with duplicate email | 409 | Passed |
| Create listing with unknown owner | 404 | Passed |
| Retrieve listings for unknown owner | 404 | Passed |
| Create profile with missing name | 400 | Passed |
| Create listing with missing title | 400 | Passed |
| Search using blank tag | 400 | Passed |
| Clear tags using empty array | Empty tags | Passed |
| Case-insensitive duplicate email | 409 | Passed |
| Verify profile after restart | Persisted | Passed |
| Verify listing after restart | Persisted | Passed |

## 11. Sample Walkthrough

The sample workflow used to verify the application:

1. Created filmmaker Mira Sen with email `mira@example.test`.
2. Created the Night Market film listing under Mira Sen's profile.
3. Searched for filmmaker and film records using their tags.
4. Retrieved the film listing through its owner ID.
5. Tested full and partial updates.
6. Verified error handling and database persistence after restarting the application.

## 12. Scope

This implementation covers the Lab 02 requirements for filmmaker profiles, film listings, JPA persistence, DTO-based REST APIs, and verification.

Features such as submission deadlines, screening links, poster uploads, jury assignments, publication, authentication, pagination, and a global error handler are outside the scope of this lab.