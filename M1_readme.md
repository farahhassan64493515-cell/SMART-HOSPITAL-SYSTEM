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