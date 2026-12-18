# `AppContext` (`app.AppContext`)

`AppContext` is the **composition root** of the Hospital Management System. It has no business logic of its own—its sole responsibility is to instantiate all repositories and services once at startup, wire their dependencies together, run initial data seeding, and expose read-only getters so the GUI and entry point share the exact same live instances.

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `userRepository` | `Repository<User, String>` | `private final` | File-backed repository storing all `User` accounts (`data/users.ser`). |
| `departmentRepository` | `Repository<Department, String>` | `private final` | File-backed repository storing all `Department` records (`data/departments.ser`). |
| `authService` | `AuthService` | `private final` | Handles login, logout, user registration, password changes, and active status toggling. |
| `departmentService` | `DepartmentService` | `private final` | Manages department CRUD, active status, and lookup queries. |
| `doctorService` | `DoctorService` | `private final` | Manages doctor profiles, department assignments, schedules, and slot generation. |

---

## Constructor

### `AppContext()`
Initializes the application's persistence layer and core services in dependency order:
1. Instantiates `FileRepository` instances pointing to `"data/users.ser"` and `"data/departments.ser"`.
2. Instantiates `AuthService`, `DepartmentService`, and `DoctorService` (passing the shared repositories and services into their constructors).
3. Calls `authService.seedDefaultAdmin()` and `departmentService.seedDefaultDepartments()` so the system starts with a working admin account and default medical departments on first launch.

---

## Public Methods (Getters)

| Method | Returns | Description |
| :--- | :--- | :--- |
| `getAuthService()` | `AuthService` | Returns the shared `AuthService` instance. |
| `getDepartmentService()` | `DepartmentService` | Returns the shared `DepartmentService` instance. |
| `getDoctorService()` | `DoctorService` | Returns the shared `DoctorService` instance. |

---

## How It Is Used

Instantiate `AppContext` **once** inside `Main` at application startup, then pass it to your GUI windows/frames:

```java
AppContext context = new AppContext();
// Pass context to LoginFrame / Dashboard frames:
// context.getAuthService().login(...);
// context.getDepartmentService().getActiveDepartments();
// context.getDoctorService().getAvailableTimeSlots(...);
```

This prevents different screens from accidentally creating separate `FileRepository` or service instances with out-of-sync data.

---

## What Teammates Need to Add

As each team member finishes their module, they will plug it into `AppContext` in three places:

1. **Fields:** Declare their `private final` repository and service fields (e.g., `PatientRepository`, `AppointmentService`, `PrescriptionService`, `BillingService`).
2. **Constructor (`AppContext()`):**
   * Instantiate their `FileRepository` with its own `.ser` file under `data/` (e.g., `"data/patients.ser"`, `"data/appointments.ser"`).
   * Instantiate their service, reusing existing instances where needed (e.g., passing `doctorService` or `departmentService` into `AppointmentService`).
   * Call any startup seeding method their service requires.
3. **Getters:** Add public getter methods (e.g., `getAppointmentService()`) so their GUI panels can access their services through the shared `AppContext`.

> **Tip:** Group fields, constructor lines, and getters with brief section comments (e.g., `// --- Admin & Auth ---`, `// --- Front Desk ---`) to minimize Git merge conflicts when combining branches.