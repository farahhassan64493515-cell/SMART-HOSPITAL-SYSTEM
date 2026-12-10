---Notes for Team---

this documentation contains the information needed about the following:
- `Identifiable` interface
- `Repository` interface
- `FileRepository` concrete class
- `Validator` class (all static methods)
- `exception` package

--> **most important part is for you guys to read the parts about how to use the FileRepository class, and which interfaces you need to implement when creating your model classes**

---
---
---

## `Identifiable<ID>` Interface Reference

**Package:** `model`  
**Purpose:** Gives every entity (User, Doctor, Patient, Appointment, Medication, Invoice) a guaranteed `getId()` method so the generic `FileRepository` can look up or store (`save(...)`) any model object by its `ID` without knowing what specific class it is.

### Method
| Method | What It Does | Behavior & Edge Cases |
| :--- | :--- | :--- |
| **`ID getId()`** | Returns the unique identifier of the entity. | Must return a non-null, unique ID (such as `"U-101"` or `"D-101"`). Every model class stored in `FileRepository` (`User`, `Doctor`, `Patient`, `Appointment`, `Medication`, `Invoice`) must implement `Identifiable<String>`. |

---
---
---

## `Repository<T, ID>` Method Reference

**Package:** `repository`

| Method | What It Does | Behavior & Edge Cases |
| :--- | :--- | :--- |
| **`void save(T entity)`** | Inserts a new entity or updates an existing one in storage. | Extracts `entity.getId()`. If that ID does not exist yet, it adds the entity; if the ID already exists, it overwrites the old record with the updated `entity` (upsert). Rejects `null` entities or `null` IDs. |
| **`T findById(ID id)`** | Looks up a single entity by its unique ID. | Returns the matching `T` object if found, or returns `null` if no record has that ID. |
| **`List<T> findAll()`** | Retrieves every stored entity of type `T`. | Returns a `List<T>` containing all saved records (or an empty list if nothing has been saved yet—never `null`). Returning a copy (such as `new ArrayList<>(data.values())`) prevents callers from accidentally modifying the repository's internal map. |
| **`boolean deleteById(ID id)`** | Removes the entity with the given ID from storage. | Returns `true` if a matching record was found and removed (and updates the file), or `false` if no record with that ID existed. |
| **`boolean searchById(ID id)`** | Checks whether an entity with the given ID is already stored. | Returns `true` if the ID exists in storage, or `false` otherwise—useful for checking duplicate IDs without loading the full object. |

---

- Repository is a general interface that lists basic save, find, and delete actions without caring where the data is stored. FileRepository is a class that implements this interface to save and load data using files. Because the rest of the app only talks to Repository, we can easily add new storage types later (like a database or memory storage) just by creating a new class that implements Repository—without touching any existing code.
- Repository is a general interface for storing and retrieving data, while FileRepository is the specific class that handles saving data to files. By having our services talk only to the Repository interface instead of FileRepository directly, we follow the Dependency Inversion and Open/Closed principles. If we ever want to switch to a different storage method—like an in-memory repository for testing or a real database later—we just add a new class that implements Repository without changing our business logic.

---
---
---

# `FileRepository<T, ID>` — Persistence Guide

**Package:** `repository`  
**Implements:** `Repository<T, ID>`  
**Class Signature:** `public class FileRepository<T extends Identifiable<ID> & Serializable, ID> implements Repository<T, ID>`

`FileRepository` is a generic, binary-file persistence engine for storing and retrieving domain entities in `.dat` files using Java Serialization. Every change made through `save(...)` or `deleteById(...)` is automatically persisted to disk, while reads are served from an in-memory `LinkedHashMap<ID, T>` for $O(1)$ lookups in insertion order.

---

## 1. Internal Architecture & Mechanics

* **In-Memory Cache (`LinkedHashMap<ID, T>`):** Loads all records into memory once on startup so `findById`, `findAll`, and `existsById` run in memory without repeated disk reads, while preserving insertion order for GUI tables.
* **Automatic Startup Recovery (`loadFromFile`):** On construction, if the `.dat` file does not exist or is `0` bytes, `FileRepository` starts cleanly with an empty map. Otherwise, it deserializes the saved `Map<ID, T>` via `ObjectInputStream`.
* **Crash-Safe Atomic Writes (`saveToFile`):**
  1. Automatically creates missing parent directories (e.g., `data/`) via `mkdirs()`.
  2. Serializes the map to a temporary file (`<filePath>.tmp`) via `ObjectOutputStream`.
  3. Closes the output stream before replacing the target file via `Files.move(..., StandardCopyOption.REPLACE_EXISTING)`—preventing Windows file-lock errors and protecting existing data from corruption if a crash occurs mid-write.
* **Exception Translation:** Wraps low-level `IOException` and `ClassNotFoundException` errors in the unchecked `DataPersistenceException` so service methods do not need `throws IOException` declarations.

---

## 2. Method Reference

| Method / Constructor | Signature | Behavior & Edge Cases |
| :--- | :--- | :--- |
| **Constructor** | `public FileRepository(String path)` | Validates `path` using `Validator.isEmpty(path)` (throws `IllegalArgumentException` if null/blank), initializes the `LinkedHashMap`, and loads existing records from `path`. |
| **Save (Upsert)** | `public void save(T entity)` | Inserts a new entity or overwrites an existing entity with the same `entity.getId()`, then saves to disk. Throws `IllegalArgumentException` if `entity` or `entity.getId()` is `null`. |
| **Find by ID** | `public T findById(ID id)` | Returns the matching entity if found, or `null` if `id` is `null` or does not exist. |
| **Find All** | `public List<T> findAll()` | Returns a defensive `new ArrayList<>(data.values())` copy of all stored entities in insertion order (empty list if none exist, never `null`). |
| **Delete by ID** | `public boolean deleteById(ID id)` | Removes the entity if `id` exists, persists the updated map to disk, and returns `true`; returns `false` without touching the disk if `id` is `null` or not found. |
| **Exists by ID** | `public boolean existsById(ID id)` | Returns `true` if `id` is non-null and present in storage; `false` otherwise. |

---

## 3. How to Use `FileRepository`

### Step 1: Prepare Domain Models
Any model class stored in `FileRepository` **must**:
1. Implement `Identifiable<ID>` (`model.Identifiable`) and return a non-null unique key from `getId()`.
2. Implement `java.io.Serializable`.
3. Define:
 ```java
   private static final long serialVersionUID = 1L;
   ``` 
   so adding helper methods later does not invalidate existing `.dat` files.
4. Only contain `Serializable` fields (standard types like `String`, `primitives/wrappers`, `LocalDate`, `LocalTime`, `Enum`, `ArrayList`, and `Map` already implement `Serializable`).

```java
package model;

import java.io.Serializable;

public class Patient implements Identifiable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String fullName;
    private String phone;

    public Patient(String id, String fullName, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
    }

    @Override
    public String getId() {
        return id;
    }

    // Getters and setters...
}
```

### Step 2: Inject `Repository<T, ID>` into Services
Depend on the `Repository<T, ID>` interface in your service constructors rather than instantiating `FileRepository` inside services:

```java
package service;

import exception.EntityNotFoundException;
import model.Patient;
import repository.Repository;
import java.util.List;

public class PatientService {
    private final Repository<Patient, String> patientRepo;

    public PatientService(Repository<Patient, String> patientRepo) {
        this.patientRepo = patientRepo;
    }

    public void addPatient(Patient patient) {
        if (patientRepo.existsById(patient.getId())) {
            throw new IllegalArgumentException("Duplicate patient ID: " + patient.getId());
        }
        patientRepo.save(patient);
    }

    public Patient getPatient(String id) {
        Patient patient = patientRepo.findById(id);
        if (patient == null) {
            throw new EntityNotFoundException("Patient not found: " + id);
        }
        return patient;
    }

    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    public void deletePatient(String id) {
        if (!patientRepo.deleteById(id)) {
            throw new EntityNotFoundException("Cannot delete; patient not found: " + id);
        }
    }
}
```

### Step 3: Instantiate Once at Application Startup
Create **one shared `FileRepository` instance per `.dat` file** in your application entry point (`Main`) and pass it to all services that need it:

```java
Repository<Doctor, String> doctorRepo = new FileRepository<>("data/doctors.dat");
Repository<Patient, String> patientRepo = new FileRepository<>("data/patients.dat");
Repository<Appointment, String> appointmentRepo = new FileRepository<>("data/appointments.dat");

PatientService patientService = new PatientService(patientRepo);
```

---

## 4. Team Rules & Pitfalls to Avoid

* **One instance per `.dat` file:** Never create two separate `new FileRepository<>("data/patients.dat")` instances in different classes. Each instance holds its own in-memory `LinkedHashMap`, so saving through one would overwrite changes made by the other.
* **Do not edit `.dat` files manually:** `.dat` files store binary serialized objects; inspect or reset test data by deleting the `.dat` file or querying through `findAll()`.
* **GUI error handling:** Catch `DataPersistenceException` at the UI boundary to show an error dialog if disk permissions or storage failures occur.

---
---
---

# `Validator` Utility Class Reference

**Package:** `utility`  
**Purpose:** Provides static input-validation helper methods across all modules (Admin, Front Desk, Clinical Flow, Pharmacy & Billing) without needing to instantiate the class.

---

## Available Methods

### 1. Strings & General Numbers
| Method Signature | Validation Rule | Common Use Cases |
| :--- | :--- | :--- |
| `isEmpty(String str)` | Returns `true` if `str` is `null` or contains only whitespace (`str.trim().isEmpty()`). | Checking any required text input (names, notes, diagnoses, addresses). |
| `isValidInteger(String str)` | Returns `true` if `str` parses cleanly into a standard `int` (trims leading/trailing spaces). | Checking numeric IDs or integer form fields. |
| `isPositiveInteger(int num)`<br>`isPositiveInteger(String numStr)` | Returns `true` if the integer is strictly greater than zero (`> 0`). | Appointment slot durations (e.g., `15`, `30` mins), medication quantities, reorder thresholds. |

### 2. Age & Monetary Values
| Method Signature | Validation Rule | Common Use Cases |
| :--- | :--- | :--- |
| `isValidAge(int age)`<br>`isValidAge(String ageStr)` | Returns `true` if `0 <= age <= 135`. | Patient age validation (supports pediatric patients while blocking unrealistic typos). |
| `isNonNegativeDouble(double doub)`<br>`isNonNegativeDouble(String doubStr)` | Returns `true` if the value is finite and `>= 0` (zero is allowed). | Consultation fees or discount amounts where `0.0` is valid. |
| `isPositiveDouble(double doub)`<br>`isPositiveDouble(String doubStr)` | Returns `true` if the value is finite and `> 0` (zero is rejected). | Invoice payment amounts and medication unit prices. |

### 3. Schedules, Credentials & Roles
| Method Signature | Validation Rule | Common Use Cases |
| :--- | :--- | :--- |
| `isValidTimeRange(LocalTime start, LocalTime end)` | Returns `true` if neither time is `null` and `start` is strictly before `end`. | Doctor working shift start/end times. |
| `isValidUsername(String str)` | Returns `true` if non-empty and contains **no whitespace** characters anywhere. | User account creation and login forms. |
| `isValidPassword(String str)` | Returns `true` if non-empty, contains **no whitespace** characters, and is **at least 8 characters** long. | User account creation and password updates. |
| `isValidDepartment(String dep)` | Returns `true` if non-empty and does not equal `"-- Select Department --"` (case-insensitive). | Dropdown (`JComboBox` / `ComboBox`) validation for doctor and appointment forms. |
| `isValidRole(Role role)`<br>`isValidRole(String roleStr)` | Returns `true` if `role` is non-null, or if `roleStr` matches a constant in `model.Role` (ignores `"-- Select Role --"`). | Role assignment in Admin user management and login screens. |

---

## Usage Notes for the Team
* **Do not instantiate:** `Validator` has a `private` constructor—call methods directly via `Validator.methodName(...)`.
* **GUI vs. Service Layer:** Use `Validator` methods in GUI event handlers for quick form checks, or inside service methods before throwing `ValidationException` when business rules are violated.

---
---
---

# `exception` Package Reference

**Package:** `exception`  
**Purpose:** Provides a unified, unchecked custom exception hierarchy across all modules so business rule violations, missing records, unauthorized operations, and file I/O errors are handled consistently without crashing the UI.

---

## Class Hierarchy

```text
java.lang.RuntimeException
 └── HospitalException (base class for all application-specific errors)
      ├── ValidationException
      ├── EntityNotFoundException
      ├── UnauthorizedAccessException
      └── DataPersistenceException
```
---

## Exception Classes & When to Throw Them

| Class | Constructors | When to Throw |
| :--- | :--- | :--- |
| **`HospitalException`** | `HospitalException(String message)`<br>`HospitalException(String message, Throwable cause)` | Base class. Rarely thrown directly—catch `HospitalException` in GUI action listeners to display a clean error dialog for any domain failure. |
| **`ValidationException`** | `ValidationException(String message)` | Thrown in the service layer when input breaks a business rule (e.g., booking outside working hours, cancelling a completed appointment, negative/zero payment, dispensing more than available stock). |
| **`EntityNotFoundException`** | `EntityNotFoundException(String message)`<br>`EntityNotFoundException(String entityName, Object id)` | Thrown when looking up a required `Patient`, `Doctor`, `Appointment`, `Medication`, or `Invoice` by ID and no matching record exists. |
| **`UnauthorizedAccessException`** | `UnauthorizedAccessException(String message)` | Thrown by the Security Proxy when the logged-in user's `Role` does not have permission to perform an operation (e.g., a Receptionist trying to deactivate a doctor). |
| **`DataPersistenceException`** | `DataPersistenceException(String message)`<br>`DataPersistenceException(String message, Throwable cause)` | Thrown inside `FileRepository` when reading a corrupted file, failing to access storage, or encountering an `IOException` during a save operation (wrapping the original `Throwable cause`). |

---
---
---



