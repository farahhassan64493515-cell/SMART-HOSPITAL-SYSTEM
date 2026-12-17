---Notes for Team---

this documentation contains the information needed about the following:
- `AuthService` class
- `WorkingHours` class (helper for the Doctor class)
- `Doctor` class
- `Department` class
- `DepartmentService` class
- `DoctorService` class

---
---
---

# `AuthService` (service package)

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

# `WorkingHours` (model.WorkingHours)

Immutable value object representing a daily shift time window (`startTime` to `endTime`) used within `Doctor` weekly schedules. Implements `Serializable` for binary file persistence.

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `serialVersionUID` | `long` | `private static final` | Serialization version identifier (`1L`). |
| `startTime` | `LocalTime` | `private final` | Shift start time (e.g., `09:00`). |
| `endTime` | `LocalTime` | `private final` | Shift end time (e.g., `17:00`). |

---

## Constructor

### `WorkingHours(LocalTime start, LocalTime end)`
Constructs a validated daily time range.

* **Parameters:**
  * `start` — Shift start time (`LocalTime`).
  * `end` — Shift end time (`LocalTime`).
* **Validation:** Uses `Validator.isValidTimeRange(start, end)` to ensure neither time is `null` and `start` is strictly before `end`.
* **Throws:**
  * `ValidationException` — If `start` or `end` is `null`, or if `start` is not earlier than `end`.

---

## Public Methods

| Method | Returns | Description |
| :--- | :--- | :--- |
| `getStartTime()` | `LocalTime` | Returns the shift start time. |
| `getEndTime()` | `LocalTime` | Returns the shift end time. |

---
---
---

# `Doctor` (model.Doctor)

Domain model representing a hospital physician. Extends `User` with `Role.DOCTOR` and adds clinical specialty, department assignment, appointment slot duration, consultation fee, and a weekly `DayOfWeek` working schedule. Stored polymorphically in the shared `User` repository.

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `serialVersionUID` | `long` | `private static final` | Serialization version identifier (`1L`). |
| `specialty` | `String` | `private` | Clinical specialty (e.g., `"Cardiology"`). Defaults to `"unknown"` in the 4-argument constructor. |
| `departmentId` | `String` | `private` | Identifier of the assigned `Department`. Defaults to `"unknown"` in the 4-argument constructor. |
| `slotDurationMinutes` | `int` | `private` | Duration of each appointment slot in minutes. Defaults to `30`. |
| `consultationFee` | `double` | `private` | Standard consultation fee. Defaults to `250.0`. |
| `workingSchedule` | `Map<DayOfWeek, WorkingHours>` | `private final` | `EnumMap` mapping each working `DayOfWeek` to its shift `WorkingHours`. |

---

## Constructors

### `Doctor(String id, String name, String username, String password)`
Creates a `Doctor` account with `Role.DOCTOR` and default clinical attributes (`specialty = "unknown"`, `departmentId = "unknown"`, `slotDurationMinutes = 30`, `consultationFee = 250.0`, and an empty `workingSchedule`). Used by `DoctorFactory` during initial user registration.

* **Parameters:**
  * `id` — Unique staff identifier (e.g., `"DOC-001"`).
  * `name` — Full name of the doctor.
  * `username` — Login username.
  * `password` — Hashed password.

### `Doctor(String id, String name, String username, String password, String specialty, String departmentId, int slotDuration, double fee)`
Creates a fully configured `Doctor` account and validates all clinical fields via their respective setters.

* **Parameters:**
  * `id` — Unique staff identifier.
  * `name` — Full name of the doctor.
  * `username` — Login username.
  * `password` — Hashed password.
  * `specialty` — Clinical specialty.
  * `departmentId` — Assigned `Department` ID.
  * `slotDuration` — Appointment slot length in minutes.
  * `fee` — Consultation fee.
* **Throws:**
  * `ValidationException` — If `specialty` or `departmentId` is null/empty, `slotDuration` is not a positive integer, or `fee` is negative.

---

## Public Methods

| Method | Returns | Description |
| :--- | :--- | :--- |
| `getDepartmentId()` | `String` | Returns the assigned department ID. |
| `setDepartmentId(String id)` | `void` | Updates `departmentId`; throws `ValidationException` if null or empty. |
| `getSpecialty()` | `String` | Returns the doctor's clinical specialty. |
| `setSpecialty(String spec)` | `void` | Updates `specialty`; throws `ValidationException` if null or empty. |
| `getSlotDurationMinutes()` | `int` | Returns the appointment slot length in minutes. |
| `setSlotDurationMinutes(int minutes)` | `void` | Updates slot duration; throws `ValidationException` if not a positive integer. |
| `getConsultationFee()` | `double` | Returns the doctor's consultation fee. |
| `setConsultationFee(double fee)` | `void` | Updates consultation fee; throws `ValidationException` if negative. |
| `setWorkingHours(DayOfWeek day, WorkingHours hours)` | `void` | Adds or updates working hours for `day`; throws `ValidationException` if either argument is `null`. |
| `setWorkingHours(DayOfWeek day, LocalTime start, LocalTime end)` | `void` | Convenience overload that constructs a `WorkingHours(start, end)` range and assigns it to `day`. |
| `getWorkingSchedule()` | `Map<DayOfWeek, WorkingHours>` | Returns a defensive copy (`EnumMap`) of the weekly schedule. |
| `isWorkingOn(DayOfWeek day)` | `boolean` | Returns `true` if `day` has scheduled hours in `workingSchedule`. |
| `getWorkingHours(DayOfWeek day)` | `WorkingHours` | Returns the `WorkingHours` for `day`, or `null` if the doctor does not work that day. |
| `removeWorkingDay(DayOfWeek day)` | `void` | Removes `day` from `workingSchedule`; throws `ValidationException` if `day` is not present in the schedule. |

---
---
---

# `Department` (model.Department)

Domain model representing a hospital medical department (e.g., Cardiology, Pediatrics, Dermatology). Implements `Identifiable<String>` and `Serializable` for generic repository persistence, supporting runtime department additions without code modification (Open/Closed Principle).

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `serialVersionUID` | `long` | `private static final` | Serialization version identifier (`1L`). |
| `id` | `String` | `private final` | Unique immutable department identifier (e.g., `"DEPT-001"`). |
| `name` | `String` | `private` | Department name. |
| `description` | `String` | `private` | Summary of the department's clinical scope. |
| `active` | `boolean` | `private` | Active status flag; defaults to `true` upon creation. |

---

## Constructors

### `Department(String id, String name, String description)`
Creates an active `Department` instance and validates all fields.

* **Parameters:**
  * `id` — Unique department identifier.
  * `name` — Department name.
  * `description` — Department description (cannot be `null`; may be empty).
* **Throws:**
  * `ValidationException` — If `id` or `name` is `null`/blank, or if `description` is `null`.

### `Department(String id, String name)`
Convenience overload that initializes `description` to an empty string (`""`).

* **Parameters:**
  * `id` — Unique department identifier.
  * `name` — Department name.
* **Throws:**
  * `ValidationException` — If `id` or `name` is `null` or blank.

---

## Public Methods

| Method | Returns | Description |
| :--- | :--- | :--- |
| `getId()` | `String` | Returns the unique department ID (`Identifiable<String>`). |
| `getName()` | `String` | Returns the department name. |
| `setName(String name)` | `void` | Updates the department name; throws `ValidationException` if `null` or blank. |
| `getDescription()` | `String` | Returns the department description. |
| `setDescription(String desc)` | `void` | Updates the department description; throws `ValidationException` if `null`. |
| `getActiveStatus()` | `boolean` | Returns `true` if the department is currently active. |
| `setActive()` | `void` | Marks the department as active (`active = true`). |
| `setInactive()` | `void` | Marks the department as inactive (`active = false`). |
| `setActiveStatus(boolean active)` | `void` | Explicitly sets the department's active status. |
| `toString()` | `String` | Returns `name` for clean rendering in GUI dropdown menus. |

---
---
---

# `DepartmentService` (service.DepartmentService)

Service layer responsible for managing hospital medical departments, enforcing role-based access control (`Role.ADMIN`) on mutating operations, validating department uniqueness, and providing active/all department queries and startup seeding.

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `departmentRepository` | `Repository<Department, String>` | `private final` | Persistence repository for `Department` entities. |

---

## Constructor

### `DepartmentService(Repository<Department, String> repo)`
Constructs a `DepartmentService` backed by the provided repository (Dependency Inversion Principle).

* **Parameters:**
  * `repo` — Repository implementation for storing and retrieving `Department` objects.

---

## Public Methods Summary

| Method | Returns | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `createDepartment(String name, String description)` | `Department` | `Role.ADMIN` | Validates unique name (case-insensitive), generates a `"DEPT"` ID, creates an active department, and saves. |
| `updateDepartment(String id, String name, String description)` | `Department` | `Role.ADMIN` | Updates an existing department's name and description after checking for duplicate names on other departments. |
| `setDepartmentActiveStatus(String id, boolean active)` | `Department` | `Role.ADMIN` | Activates or deactivates an existing department and persists the change. |
| `getDepartmentById(String id)` | `Department` | Any | Retrieves a single department by its unique ID. |
| `getAllDepartments()` | `List<Department>` | Any | Returns a copy of all departments (active and inactive) from the repository. |
| `getActiveDepartments()` | `List<Department>` | Any | Returns only departments whose active status is `true`. |
| `seedDefaultDepartments()` | `void` | Startup | Populates seven default departments if the repository is empty (runs before user login). |

---
---
---

# `DoctorService` (`service.DoctorService`)

Service layer responsible for managing `Doctor` profiles, department assignments, weekly working schedules, and appointment slot generation. Depends on the shared polymorphic `User` repository and `DepartmentService` to enforce active department validation, while restricting mutating operations to `Role.ADMIN`.

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `userRepository` | `Repository<User, String>` | `private final` | Shared persistence repository storing `Doctor` instances alongside other `User` roles. |
| `departmentService` | `DepartmentService` | `private final` | Service used to verify department existence and active status during profile updates. |

---

## Constructor

### `DoctorService(Repository<User, String> userRepository, DepartmentService departmentService)`
Constructs a `DoctorService` wired to the user repository and department service (Dependency Inversion Principle).

* **Parameters:**
  * `userRepository` — Repository implementation for storing and retrieving `User`/`Doctor` objects.
  * `departmentService` — Service used to validate department assignments.

---

## Public Methods Summary

| Method | Returns | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `getDoctorById(String id)` | `Doctor` | Any | Retrieves a single `Doctor` by ID and verifies the `User` is an instance of `Doctor`. |
| `getAllDoctors()` | `List<Doctor>` | Any | Returns all `Doctor` instances (active and inactive) from the shared `User` repository. |
| `getActiveDoctors()` | `List<Doctor>` | Any | Returns only doctors whose active status is `true`. |
| `getDoctorsByDepartment(String depId)` | `List<Doctor>` | Any | Returns all active doctors assigned to the specified department ID. |
| `getSchedule(String id, LocalDate date)` | `WorkingHours` | Any | Returns the doctor's `WorkingHours` for the day of week of `date`, or `null` if off. |
| `getAvailableTimeSlots(String id, LocalDate date)` | `List<LocalTime>` | Any | Slices the doctor's working hours into slot start times spaced by `slotDurationMinutes` (empty if off/inactive). |
| `updateDoctorProfile(String id, String specialty, String deptId, int slotMins, double fee)` | `Doctor` | `Role.ADMIN` | Verifies the target department exists and is active, updates the doctor's clinical profile, and saves. |
| `setDoctorWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end)` | `Doctor` | `Role.ADMIN` | Assigns or updates a doctor's working hours for a specific `DayOfWeek` and saves. |
| `removeDoctorWorkingDay(String id, DayOfWeek day)` | `Doctor` | `Role.ADMIN` | Removes a scheduled working day from the doctor's weekly schedule and saves. |

---
---
---
