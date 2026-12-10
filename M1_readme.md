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

# `FileRepository<T, ID>` Documentation

**Package:** `repository`  
**Implements:** `Repository<T, ID>`  
**Generic Bounds:** `<T extends Identifiable<ID> & Serializable, ID>`

## Overview
`FileRepository` is a generic, file-backed persistence class that stores domain entities in a `.dat` binary file using Java Serialization. It maintains an in-memory `LinkedHashMap<ID, T>` for $O(1)$ lookups while preserving insertion order, and automatically persists changes to disk using atomic temporary-file replacement (`*.tmp`) so existing data is never corrupted if an error occurs mid-write.

---

## Requirements for Domain Models
Before storing any model class (e.g., `Doctor`, `Patient`, `Appointment`, `Medication`, `Invoice`) in `FileRepository`, the model **must**:

1. **Implement `Identifiable<ID>`** (`model.Identifiable`) and provide `public ID getId()`.
2. **Implement `Serializable`** (`java.io.Serializable`).
3. **Define `serialVersionUID`** so future edits to model methods do not break existing `.dat` files:
   ```java
   private static final long serialVersionUID = 1L;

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



