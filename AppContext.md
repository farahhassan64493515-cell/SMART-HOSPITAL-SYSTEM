# `AppContext` (`app.AppContext`)

`AppContext` is the **composition root** of the Hospital Management System. It has no business logic of its own—its sole responsibility is to instantiate all repositories and services once at startup, wrap services in their authorization proxies, wire their dependencies together, run initial data seeding, and expose read-only interface getters so the GUI and entry point share the exact same live instances.

---

## Fields

| Field | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `userRepository` | `Repository<User, String>` | `private final` | File-backed repository storing all `User` accounts (`data/users.ser`). |
| `departmentRepository` | `Repository<Department, String>` | `private final` | File-backed repository storing all `Department` records (`data/departments.ser`). |
| `authService` | `IAuthService` | `private final` | `ProxyAuthService` wrapping `AuthService`; enforces role-based access before login, logout, user registration, password changes, and active status toggling. |
| `departmentService` | `IDepartmentService` | `private final` | `ProxyDepartmentService` wrapping `DepartmentService`; enforces role-based access for department CRUD, active status, and lookup queries. |
| `doctorService` | `IDoctorService` | `private final` | `ProxyDoctorService` wrapping `DoctorService`; enforces role-based access for doctor profiles, department assignments, schedules, and slot generation. |

---

## Constructor

### `AppContext()`
Initializes the application's persistence layer and core services in dependency order:
1. Instantiates `FileRepository` instances pointing to `"data/users.ser"` and `"data/departments.ser"`.
2. Instantiates the concrete services (`AuthService`, `DepartmentService`, `DoctorService`), passing the shared repositories and interface dependencies into their constructors, and wraps each one in its corresponding authorization proxy (`ProxyAuthService`, `ProxyDepartmentService`, `ProxyDoctorService`).
   * `this.authService = new ProxyAuthService(new AuthService(userRepository));`
   * `this.departmentService = new ProxyDepartmentService(new DepartmentService(departmentRepository));`
   * `this.doctorService = new ProxyDoctorService(new DoctorService(userRepository, departmentService));`
3. Calls `authService.seedDefaultAdmin()` and `departmentService.seedDefaultDepartments()` so the system starts with a working admin account and default medical departments on first launch.

---

## Public Methods (Getters)

| Method | Returns | Description |
| :--- | :--- | :--- |
| `getAuthService()` | `IAuthService` | Returns the shared `IAuthService` instance (backed by `ProxyAuthService`). |
| `getDepartmentService()` | `IDepartmentService` | Returns the shared `IDepartmentService` instance (backed by `ProxyDepartmentService`). |
| `getDoctorService()` | `IDoctorService` | Returns the shared `IDoctorService` instance (backed by `ProxyDoctorService`). |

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

Because AppContext exposes the service interfaces backed by their proxies, callers automatically go through role-based authorization checks without depending on concrete service implementations. This also prevents different screens from accidentally creating separate FileRepository or service instances with out-of-sync data.

---

## What Teammates Need to Add

As each team member finishes their module, they will plug it into `AppContext` in three places:

1. **Fields:** Declare their `private final` repository and service interface fields (e.g., `Repository<Patient, String>`, `IAppointmentService`, `IPrescriptionService`, `IBillingService`).
2. **Constructor (`AppContext()`):**
   * Instantiate their `FileRepository` with its own `.ser` file under `data/` (e.g., `"data/patients.ser"`, `"data/appointments.ser"`).
   * Instantiate their concrete service, reusing existing instances via interfaces where needed (e.g., passing `doctorService` or `departmentService` into `AppointmentService`), and wrap it in an authorization proxy if role restrictions apply.
   * Call any startup seeding method their service requires.
3. **Getters:** Add public getter methods returning the interface type (e.g., `getAppointmentService()`) so their GUI panels can access their services through the shared `AppContext`.

> **Tip:** Group fields, constructor lines, and getters with brief section comments (e.g., `// --- Admin & Auth ---`, `// --- Front Desk ---`) to minimize Git merge conflicts when combining branches.