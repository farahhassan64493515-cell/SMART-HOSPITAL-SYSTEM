---Notes for Team---

this documentation contains the information needed about the following:
- `Identifiable` interface
- `Repository` interface
- `FileRepository` concrete class
- `Validator` class (all static methods)
- `exception` package
- `IdGenerator` class (all static methods)
- `PasswordHasher` class (all static methods)
- `SessionManager` class (all static methods)
- `Authservice` class

--> There should be **one single** `Repository<User, String>` (persisting to `users.dat`) for all staff users regardless of whether they are an `Admin, Doctor, Pharmacist, Receptionist, or Accountant`.

--> also check how the utility classes should be used.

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
| **`void save(T entity)`** | Inserts a new entity or updates an existing one in storage. (acts as both save and update) | Extracts `entity.getId()`. If that ID does not exist yet, it adds the entity; if the ID already exists, it overwrites the old record with the updated `entity` (upsert). Rejects `null` entities or `null` IDs. |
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
- since `User` already implements these interfaces, the model classes (`Doctor, Patient, Admin, Receptionist, Accountant`) should just have `extends User` (like the `Admin` class)
3. Define:
 ```java
   private static final long serialVersionUID = 1L;
   ``` 
   so adding helper methods later does not invalidate existing `.dat` files.
- this line/field is needed because we use serialization to store the objects' data in the files, and this is a Java Serialization requirement
4. Only contain `Serializable` fields (standard types like `String`, `primitives/wrappers`, `LocalDate`, `LocalTime`, `Enum`, `ArrayList`, and `Map` already implement `Serializable`).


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

# `IdGenerator` — Sequential ID Utility

**Package:** `utility`  
**Class Signature:** `public class IdGenerator` (non-instantiable static utility class)

`IdGenerator` generates consistent, collision-free string identifiers in the format `<PREFIX>-<NUMBER>` (e.g., `P-101`, `D-102`, `INV-103`) by scanning existing records rather than relying on an in-memory counter that resets when the application restarts.

---

## 1. How It Works

* **Baseline Numbering (`101`):** Scans all existing IDs for the highest numeric suffix after the last `'-'` (starting from a baseline of `100`) and returns `<PREFIX>-<MAX + 1>`. If no records exist yet, the first generated ID is `<PREFIX>-101`.
* **Restart-Safe Persistence:** Because it inspects existing records loaded from `FileRepository`, restarting the application never resets the sequence or overwrites previously saved entities.
* **Input Normalization & Null Safety:** Trims and uppercases `prefix` automatically (throws `IllegalArgumentException` if `prefix` is null or blank), safely ignores `null` lists/elements, and skips any malformed non-numeric ID suffixes without crashing.

---

## 2. Method Reference

| Method | Signature | Behavior & Edge Cases |
| :--- | :--- | :--- |
| **Generate from Entities (Recommended)** | `public static <T extends Identifiable<String>> String generateNextIDFromEntities(String prefix, List<T> entities)` | Extracts `entity.getId()` from every non-null entity in `entities` (such as `repository.findAll()`) and delegates to `generateNextID`. |
| **Generate from ID Strings** | `public static String generateNextID(String prefix, List<String> existingIds)` | Scans `existingIds` for numeric suffixes after `'-'`, finds the maximum (`>= 100`), and returns `prefix.trim().toUpperCase() + "-" + (max + 1)`. |

---

## 3. How to Use `IdGenerator` in Services

### Option A: Directly from `repository.findAll()` (Recommended)
Since every domain model implements `Identifiable<String>`, pass `repository.findAll()` straight into `generateNextIDFromEntities`:

```java
package service;

import model.Patient;
import repository.Repository;
import utility.IdGenerator;

public class PatientService {
    private final Repository<Patient, String> patientRepo;

    public PatientService(Repository<Patient, String> patientRepo) {
        this.patientRepo = patientRepo;
    }

    public Patient registerPatient(String name, String phone) {
        // Automatically generates "P-101", "P-102", etc.
        String newId = IdGenerator.generateNextIDFromEntities("P", patientRepo.findAll());

        Patient patient = new Patient(newId, name, phone);
        patientRepo.save(patient);
        return patient;
    }
}
```

### Option B: From a `List<String>` of Existing IDs
If you already have a list of ID strings:

```java
List<String> existingIds = List.of("D-101", "D-102", "D-105");
String nextDoctorId = IdGenerator.generateNextID("D", existingIds); // Returns "D-106"
```

---

## 4. Standard Entity Prefixes

Use consistent prefixes across all services and `.dat` files:

| Entity | Prefix | Example Output |
| :--- | :--- | :--- |
| **Admin** | `"ADM"` | `ADM-101` |
| **Doctor** | `"DOC"` | `DOC-101` |
| **Receptionist** | `"REC"` | `REC-101` |
| **Pharmacist** | `"PH"` | `PH-101` |
| **Accountant** | `"ACC"` | `ACC-101` |
| **Patient** | `"PAT"` | `PAT-101` |
| **Appointment** | `"APP"` | `APP-101` |
| **Medication** | `"MED"` | `MED-101` |
| **Invoice** | `"INV"` | `INV-101` |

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

# `PasswordHasher` — Password Hashing & Verification Utility

**Package:** `utility`  
**Class Signature:** `public class PasswordHasher` (non-instantiable static utility class)

`PasswordHasher` provides one-way cryptographic password hashing using **SHA-256** and plain-text-to-hash verification so raw user passwords are never stored in memory or serialized into `.dat` files.

---

## 1. How It Works

* **One-Way SHA-256 Digest:** Encodes the raw password as UTF-8 bytes, computes a 256-bit SHA-256 digest via `java.security.MessageDigest`, and formats the output as a lowercase 64-character hexadecimal string using `java.util.HexFormat`.
* **Deterministic Verification:** Re-hashes the candidate password during login and compares it against the stored hex digest without ever decrypting or storing plain-text credentials.
* **Strict Input Validation:** Validates that inputs are neither `null` nor blank via `Validator.isEmpty(...)`, throwing `ValidationException` before performing any cryptographic operation.

---

## 2. Method Reference

| Method | Signature | Description & Exceptions |
| :--- | :--- | :--- |
| **Hash Password** | `public static String hash(String rawPass)` | Computes and returns the 64-character SHA-256 hex digest of `rawPass`. Throws `ValidationException` if `rawPass` is `null` or blank. |
| **Verify Password** | `public static boolean verify(String rawPass, String hashedPass)` | Hashes `rawPass` and returns `true` if it matches `hashedPass`, or `false` otherwise. Throws `ValidationException` if either `rawPass` or `hashedPass` is `null` or blank. |

---

## 3. Usage Examples

### Hashing a Password Before Saving a `User`
Validate password strength rules (e.g., `Validator.isValidPassword(...)`) in the service layer first, then pass the hashed result into the `User` / `Admin` constructor:

```java
import exception.ValidationException;
import model.Admin;
import utility.PasswordHasher;
import utility.Validator;

if (!Validator.isValidPassword(rawPassword)) {
    throw new ValidationException("Password must be at least 8 characters with no spaces.");
}

String hashedPassword = PasswordHasher.hash(rawPassword);
Admin admin = new Admin("U-101", "System Admin", "admin", hashedPassword);
userRepository.save(admin);
```

### Verifying a Password During Login (`AuthService`)
Compare the user's login input against the stored hash returned by `user.getPassword()`:

```java
import utility.PasswordHasher;

boolean isMatch = PasswordHasher.verify(enteredPassword, user.getPassword());
if (!isMatch) {
    throw new UnauthorizedAccessException("Invalid username or password.");
}
```

---
---
---

### `SessionManager` Documentation

#### 1. Overview & Purpose
`SessionManager` (`utility` package) is a non-instantiable utility class that maintains the active user session in memory across the Smart Hospital Management System. It decouples authentication state and role-based access control (RBAC) from both the presentation layer (GUI) and business services, eliminating the need to pass the logged-in `User` object through method signatures across layers.

#### 2. Design Decisions & SOLID Alignment
* **Single Responsibility Principle (SRP):** Focuses exclusively on tracking the currently authenticated `User` and enforcing role permissions, leaving credential verification and password hashing to `AuthService` and `PasswordHasher`.
* **Fail-Closed Security:** Rejects `null` or deactivated (`active == false`) user accounts during login, and blocks access immediately if a user's account becomes deactivated mid-session or if allowed roles are `null`/empty.
* **Non-Instantiable Utility Pattern:** Uses a `private` constructor alongside `static` state and methods so a single global session state is shared consistently across all Swing/JavaFX views and services.

---

#### 3. Fields & Methods Reference

| Member | Signature / Type | Visibility & Modifiers | Responsibility & Edge Cases |
| :--- | :--- | :--- | :--- |
| **`currentUser`** | `User` | `private static` | Stores the currently logged-in `User` instance, or `null` when no user is signed in. |
| **`SessionManager()`** | Constructor | `private` | Prevents instantiation of the utility class. |
| **`getCurrentUser()`** | `User` | `public static` | Returns the active `User` (or `null` if logged out) for GUI headers and audit logging. |
| **`login(User user)`** | `void` | `public static` | Sets `currentUser` if `user` is non-null and active; otherwise throws `ValidationException`. |
| **`logout()`** | `void` | `public static` | Clears the active session by resetting `currentUser` to `null`. |
| **`isLoggedIn()`** | `boolean` | `public static` | Returns `true` if `currentUser != null`, `false` otherwise. |
| **`hasRole(Role r)`** | `boolean` | `public static` | Safely checks if a user is logged in and their `Role` matches `r` (used for role-based UI visibility). |
| **`requireRole(Set<Role> roles)`** | `void` | `public static` | Guard method for service operations. Throws `IllegalArgumentException` if `roles` is `null`/empty, and `UnauthorizedAccessException` if unauthenticated, inactive, or lacking a matching role. It enforces role-based authorization across the entire CareFlow application, ensuring that only staff members with the proper permissions can execute sensitive hospital operations.|
| **`requireRole(Role... allowedRoles)`** | `void` | `public static` | Varargs overload of `requireRole` allowing concise permission guards (e.g., `SessionManager.requireRole(Role.ADMIN, Role.DOCTOR)`). |

---
---
---

# `AuthService` (`service.AuthService`)

Handles staff authentication, session lifecycle, role-based user registration, first-run default administrator seeding, and account management across a single polymorphic `Repository<User, String>`.

---

## Dependencies & Internal State

* **`userRepository` (`Repository<User, String>`):** Single persistent store for all `User` subclasses (`Admin`, `Doctor`, `Pharmacist`, `Receptionist`, `Accountant`). Injected via constructor.
* **`factories` (`Map<Role, UserFactory>`):** `EnumMap` mapping each `Role` constant to its concrete `UserFactory` (`AdminFactory`, `DoctorFactory`, `PharmacistFactory`, `ReceptionistFactory`, `AccountantFactory`) to instantiate role-specific user objects without coupling `AuthService` to concrete model subclasses.

---

## Constructor

### `AuthService(Repository<User, String> userRepository)`
Initializes the service with a user repository and registers all `Role` factories in an `EnumMap`.

* **Parameters:**
  * `userRepository` — Polymorphic repository managing all system `User` entities.
* **Throws:**
  * `IllegalArgumentException` — If `userRepository` is `null`.

---

## Public Methods

| Method | Access Guard | Returns | Description |
| :--- | :--- | :--- | :--- |
| `login(String username, String password, Role selectedRole)` | Public | `User` | Authenticates credentials against stored password hashes and starts a session. |
| `logout()` | Public | `void` | Ends the active user session via `SessionManager`. |
| `registerNewUser(String name, String username, String password, Role role)` | `Role.ADMIN` | `User` | Validates inputs, enforces unique usernames, generates a role-prefixed ID, hashes the password, creates the user via factory, and saves it. |
| `seedDefaultAdmin()` | System / Startup | `void` | Creates a default `Admin` (`admin` / `admin123`, or `admin0`, `admin1`, etc. on collision) if no `ADMIN` account exists yet. |
| `changePassword(String userId, String newPassword)` | Self or `Role.ADMIN` | `void` | Validates and hashes a new password for the target account and persists the update. |
| `setUserActiveStatus(String id, boolean active)` | `Role.ADMIN` | `void` | Activates or deactivates a staff account while preventing self-deactivation. |
| `getAllUsers()` | `Role.ADMIN` | `List<User>` | Returns all registered staff accounts from `userRepository`. |
| `getActiveUsersByRole(Role role)` | Any caller | `List<User>` | Returns all active (`activeStatus == true`) users matching the given `Role`. |

---

## Detailed Method Specifications

### `login(String username, String password, Role selectedRole)`
1. Validates that `username` and `password` are non-empty and `selectedRole` is non-null.
2. Searches `userRepository.findAll()` for a user matching `selectedRole`, `username`, and `PasswordHasher.verify(password, u.getPassword())`.
3. Verifies that `u.getActiveStatus()` is `true`, starts the session via `SessionManager.login(u)`, and returns the authenticated `User`.
* **Throws:**
  * `ValidationException` — If `username` or `password` is null/empty, `selectedRole` is null, or the matched account is deactivated.
  * `UnauthorizedAccessException` — If no user matches the entered username, password, and role.

### `logout()`
* Clears the current session state by calling `SessionManager.logout()`.

### `registerNewUser(String name, String username, String password, Role role)`
1. Enforces `SessionManager.requireRole(Role.ADMIN)`.
2. Validates `name` (non-empty), `username` (no whitespace, non-empty), `password` (at least 8 characters, no whitespace), and `role` (non-null).
3. Checks `userRepository.findAll()` to reject duplicate usernames across all roles.
4. Hashes `password`, resolves the matching `UserFactory`, generates the next role-prefixed ID via `IdGenerator.generateNextIDFromEntities`, instantiates the `User`, persists via `userRepository.save(u)`, and returns the created `User`.
* **Throws:**
  * `UnauthorizedAccessException` — If the current session does not belong to an `ADMIN`.
  * `ValidationException` — If any field fails validation or `username` already exists.

### `seedDefaultAdmin()`
1. Scans `userRepository.findAll()` for any existing `Role.ADMIN` user.
2. If none exists, resolves an available username starting with `"admin"` (incrementing `"admin0"`, `"admin1"`, etc., if `"admin"` is already taken by a non-admin account), generates a prefixed `ADMIN` ID, creates the account with default password `"admin123"`, and saves it to `userRepository`.

### `changePassword(String userId, String newPassword)`
1. Validates that `userId` and `newPassword` are non-empty and that a session is active (`SessionManager.isLoggedIn()`).
2. Confirms the logged-in user is either the owner of `userId` or holds `Role.ADMIN`.
3. Looks up `userId` via `userRepository.findById(userId)`, validates `newPassword` format (`Validator.isValidPassword`), hashes it, updates the entity, and calls `userRepository.save(u)`.
* **Throws:**
  * `ValidationException` — If `userId` or `newPassword` is null/empty, no user is logged in, or `newPassword` fails password rules.
  * `UnauthorizedAccessException` — If the logged-in user is neither the target user nor an `ADMIN`.
  * `EntityNotFoundException` — If no user exists with `userId`.

### `setUserActiveStatus(String id, boolean active)`
1. Enforces `SessionManager.requireRole(Role.ADMIN)` and checks that `id` is non-empty.
2. Blocks deactivating (`active == false`) the currently logged-in `ADMIN` account.
3. Fetches the user via `userRepository.findById(id)`, updates `activeStatus`, and persists via `userRepository.save(u)`.
* **Throws:**
  * `UnauthorizedAccessException` — If the current user is not an `ADMIN`.
  * `ValidationException` — If `id` is null/empty or the admin attempts to deactivate their own account.
  * `EntityNotFoundException` — If no user exists with `id`.

### `getAllUsers()`
* Enforces `SessionManager.requireRole(Role.ADMIN)` and returns `userRepository.findAll()`.
* **Throws:**
  * `UnauthorizedAccessException` — If the current user is not an `ADMIN`.

### `getActiveUsersByRole(Role role)`
* Validates that `role` is non-null and filters `userRepository.findAll()` for accounts where `u.getRole() == role && u.getActiveStatus()`.
* **Throws:**
  * `ValidationException` — If `role` is `null`.

---
---
---

