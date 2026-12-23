# Campus Equipment Lending — LAB 02

A Spring Boot REST API for managing campus lending desks (`LendingDeskProfile`) and the individual physical equipment units (`EquipmentItem`) each desk owns, backed by PostgreSQL and Spring Data JPA.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Prerequisites](#prerequisites)
3. [Project Structure](#project-structure)
4. [PostgreSQL Configuration](#postgresql-configuration)
5. [How to Run the Project](#how-to-run-the-project)
6. [All 13 API Endpoints](#all-13-api-endpoints)
7. [Example Request and Response JSON](#example-request-and-response-json)
8. [DTO Design & PUT vs PATCH Rules](#dto-design--put-vs-patch-rules)
9. [How to Test the APIs](#how-to-test-the-apis)
10. [Beginner's Architecture & Learning Guide](#beginners-architecture--learning-guide)
11. [Likely LAB Viva Questions & Answers](#likely-lab-viva-questions--answers)

---

## Project Overview

This project implements **LAB 02: Campus Equipment Lending** using a standard Spring Boot layered architecture:

- **`LendingDeskProfile`**: Represents a campus lending desk (name, unique contact email, equipment summary, and supported category tags).
- **`EquipmentItem`**: Represents a physical equipment unit (asset name, description, category tags, and a `@ManyToOne` relationship to its owning `LendingDeskProfile`).

---

## Prerequisites

- **Java 25** (JDK 25)
- **Maven 3.9+** (or IntelliJ IDEA bundled Maven)
- **PostgreSQL 19** running locally on port `5432`
- `curl` or **Postman** for testing endpoints

---

## Project Structure

```text
Campus-Project/
├── pom.xml
├── .env.example
├── postman_collection.json
├── README.md
└── src/
    ├── main/
    │   ├── java/edu/sst/campusequipmentlending/
    │   │   ├── CampusEquipmentLendingApplication.java
    │   │   ├── controller/
    │   │   │   ├── EquipmentItemController.java
    │   │   │   └── LendingDeskProfileController.java
    │   │   ├── dto/
    │   │   │   ├── EquipmentItemCreateRequest.java
    │   │   │   ├── EquipmentItemPatchRequest.java
    │   │   │   ├── EquipmentItemReplaceRequest.java
    │   │   │   ├── EquipmentItemResponse.java
    │   │   │   ├── LendingDeskProfileCreateRequest.java
    │   │   │   ├── LendingDeskProfilePatchRequest.java
    │   │   │   ├── LendingDeskProfileReplaceRequest.java
    │   │   │   └── LendingDeskProfileResponse.java
    │   │   ├── entity/
    │   │   │   ├── EquipmentItem.java
    │   │   │   └── LendingDeskProfile.java
    │   │   ├── repository/
    │   │   │   ├── EquipmentItemRepository.java
    │   │   │   └── LendingDeskProfileRepository.java
    │   │   └── service/
    │   │       ├── EquipmentItemService.java
    │   │       └── LendingDeskProfileService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/edu/sst/campusequipmentlending/
            ├── controller/
            │   └── CampusEquipmentLendingControllerTest.java
            └── service/
                ├── EquipmentItemServiceTest.java
                └── LendingDeskProfileServiceTest.java
```

---

## PostgreSQL Configuration

This project uses its own dedicated database named **`campus_equipment_lending`** (separate from any earlier project databases such as `devconnect`).

### 1. Create the database in PostgreSQL

```sql
CREATE DATABASE campus_equipment_lending;
```

### 2. Configure credentials via environment variables

`src/main/resources/application.properties` reads database settings from environment variables with safe defaults:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/campus_equipment_lending}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
```

Before running the app, export your PostgreSQL password (never commit real passwords to Git):

```bash
export DB_URL="jdbc:postgresql://localhost:5432/campus_equipment_lending"
export DB_USERNAME="postgres"
export DB_PASSWORD="your_postgres_password"
```

Because `spring.jpa.hibernate.ddl-auto=update` is used, Hibernate creates/updates the tables automatically and **preserves your data across application restarts**.

---

## How to Run the Project

### Run automated tests

```bash
mvn test
```

### Start the Spring Boot server

```bash
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

---

## All 13 API Endpoints

### Lending Desk Profiles (`/api/profiles`)

| Method | Path | Controller Method | Success Status | Description |
|--------|------|-------------------|----------------|-------------|
| `POST` | `/api/profiles` | `create` | `201 Created` | Create a new lending desk profile |
| `GET` | `/api/profiles` | `findAll` | `200 OK` | List all lending desk profiles |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` | Get a profile by ID |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` | Replace full editable state of a profile |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` | Partially update a profile |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200 OK` | Search profiles by exact tag (case-insensitive) |

### Equipment Item Listings (`/api/listings`)

| Method | Path | Controller Method | Success Status | Description |
|--------|------|-------------------|----------------|-------------|
| `POST` | `/api/listings` | `create` | `201 Created` | Create a new equipment item under an existing desk |
| `GET` | `/api/listings` | `findAll` | `200 OK` | List all equipment items |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` | Get an equipment item by ID |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` | Replace full editable state of an item |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` | Partially update an item |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200 OK` | Search items by exact tag (case-insensitive) |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` | List all items owned by a desk (404 if owner missing) |

### Error Status Codes

- `400 Bad Request`: Invalid input (blank required fields, invalid email format, blank patch field).
- `404 Not Found`: Missing profile ID, missing listing ID, or unknown `ownerId`.
- `409 Conflict`: Duplicate contact email (case-insensitive) when creating or updating a profile.

---

## Example Request and Response JSON

### Create a Lending Desk Profile (`POST /api/profiles`)

**Request:**
```json
{
  "name": "Media Lab Lending Desk",
  "email": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "tags": ["media"]
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "name": "Media Lab Lending Desk",
  "email": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "tags": ["media"]
}
```

### Create an Equipment Item (`POST /api/listings`)

**Request:**
```json
{
  "name": "Camera CAM-014",
  "description": "Mirrorless camera kit with battery and bag",
  "tags": ["camera"],
  "ownerId": 1
}
```

**Response (`201 Created`):**
```json
{
  "id": 1,
  "name": "Camera CAM-014",
  "description": "Mirrorless camera kit with battery and bag",
  "tags": ["camera"],
  "ownerId": 1,
  "ownerName": "Media Lab Lending Desk"
}
```

---

## DTO Design & PUT vs PATCH Rules

- **Create & Replace (`*CreateRequest`, `*ReplaceRequest`)**: All fields (`name`, `email`/`description`, `equipmentSummary`, `tags`, `ownerId`) are required and validated with `@NotBlank` / `@NotNull` / `@Email`.
- **PUT (`/api/profiles/{id}`, `/api/listings/{id}`)**: Replaces the entire editable state of the resource while preserving the database-generated `id`.
- **PATCH (`/api/profiles/{id}`, `/api/listings/{id}`)**: Partially updates only the fields provided.
  - **Explicit `null` handling**: Omitted fields and fields explicitly sent as `null` are ignored so the existing stored value is preserved.
  - Any non-null string field is validated to ensure it is not blank (`400 Bad Request` if blank) and emails are valid.

---

## How to Test the APIs

Import `postman_collection.json` into Postman, or run `curl` commands against `http://localhost:8080`:

```bash
# 1. Create profile
curl -s -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{"name":"Media Lab Lending Desk","email":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","tags":["media"]}'

# 2. Create equipment item
curl -s -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}'

# 3. Search by tag (case-insensitive)
curl -s "http://localhost:8080/api/profiles/search?tag=MEDIA"
curl -s "http://localhost:8080/api/listings/search?tag=Camera"

# 4. Find items by owner
curl -s http://localhost:8080/api/listings/by-owner/1
```

---

## Beginner's Architecture & Learning Guide

### 1. What Each Package Does
- **`entity`**: Java classes mapped to PostgreSQL tables (`LendingDeskProfile`, `EquipmentItem`).
- **`dto`**: Data Transfer Objects (Java `record`s) defining the exact JSON shape accepted and returned by the API.
- **`repository`**: Spring Data JPA interfaces that talk to PostgreSQL (`LendingDeskProfileRepository`, `EquipmentItemRepository`).
- **`service`**: Business logic, validation rules, duplicate email checks, owner checks, and Entity ↔ DTO mapping.
- **`controller`**: HTTP layer (`@RestController`) that maps URLs, validates request JSON (`@Valid`), and delegates to services.

### 2. How a Request Travels
`HTTP Request` → **Controller** (`@PostMapping` + `@Valid`) → **Service** (checks rules & `@Transactional`) → **Repository** (Spring Data JPA / JPQL) → **PostgreSQL** → back up as **Response DTO** → `HTTP JSON Response`.

### 3. How JPA Maps Java Objects to Tables
- `@Entity` + `@Table(name = "lending_desk_profiles")` maps the class to a database table.
- `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` tells PostgreSQL to auto-generate primary keys.
- `@ElementCollection` stores the `Set<String> tags` in a separate join table (`lending_desk_profile_tags` / `equipment_item_tags`).
- `@ManyToOne` on `EquipmentItem.owner` creates an `owner_id` foreign key column pointing to `lending_desk_profiles(id)`.

### 4. Why We Use DTOs Instead of Entities
- **Security & Encapsulation**: Entities represent database tables and may have lazy relationships (`owner`, `equipmentItems`) or internal fields.
- **No Infinite Recursion**: `LendingDeskProfile` has `List<EquipmentItem>` and `EquipmentItem` has `LendingDeskProfile`. Returning entities directly can cause `StackOverflowError` during JSON serialization or `LazyInitializationException`.
- **Separate Validation**: Create, Replace (PUT), and Patch (PATCH) have different validation rules, so separate request DTOs make each contract explicit.

### 5. How Constructor-Based Dependency Injection Works
Instead of creating objects with `new LendingDeskProfileService()`, Spring creates the repository and service beans at startup and passes them into the constructor:
```java
public LendingDeskProfileController(LendingDeskProfileService profileService) {
    this.profileService = profileService;
}
```
This makes dependencies explicit, `final`, and easy to test with mocks.

### 6. How Custom Repository Queries Work
```java
@Query("""
        SELECT DISTINCT e
        FROM EquipmentItem e
        JOIN e.tags t
        WHERE LOWER(t) = LOWER(:tag)
        """)
List<EquipmentItem> findDistinctByTag(@Param("tag") String tag);
```
- **JPQL** queries Java entity fields (`EquipmentItem e`, `e.tags`) rather than raw SQL table names.
- **`LOWER(t) = LOWER(:tag)`** performs a case-insensitive exact match.
- **`DISTINCT`** guarantees each record is returned once even if it has multiple matching tags.
- **`:tag` + `@Param("tag")`** uses bound parameters to prevent SQL injection.
- **`findByOwner_Id(Long ownerId)`** uses Spring Data JPA's derived query syntax to traverse `EquipmentItem.owner.id`.

---

## Likely LAB Viva Questions & Answers

1. **Why shouldn't we return JPA entities directly from a REST controller?**
   Returning entities exposes database internals, risks `LazyInitializationException` when `open-in-view=false`, and can cause infinite JSON loops in bidirectional `@OneToMany` / `@ManyToOne` relationships.
2. **What is the difference between `PUT` and `PATCH`?**
   `PUT` replaces the entire editable resource (all fields required), whereas `PATCH` applies a partial update where omitted or `null` fields remain unchanged.
3. **Why do we check `profileRepository.existsById(ownerId)` in `findByOwnerId`?**
   If we only ran `findByOwner_Id(ownerId)`, an unknown `ownerId` would silently return `200 OK []`. Checking existence first lets us return `404 Not Found` for an invalid owner while still returning `200 OK []` for a valid owner with zero items.
4. **How does `LOWER(t) = LOWER(:tag)` differ from `LIKE`?**
   `=` matches the **complete tag** without regard to case, whereas `LIKE '%tag%'` would match partial substrings.
5. **Why is `spring.jpa.open-in-view=false` set in `application.properties`, and how do we handle lazy loading?**
   Keeping `open-in-view=false` prevents database connections from staying open during HTTP rendering. We annotate service methods with `@Transactional` / `@Transactional(readOnly = true)` so all lazy fields (like `item.getOwner().getName()`) are loaded cleanly inside the service layer before mapping to DTOs.
6. **How do we prevent duplicate contact emails in `LendingDeskProfile`?**
   Both at the database level (`@Column(unique = true)`) and in the service layer via `findByEmailIgnoreCase(email)`, throwing `409 Conflict` before saving. On `PUT`/`PATCH`, we allow a profile to keep its own existing email by checking `!existing.get().getId().equals(currentProfileId)`.
