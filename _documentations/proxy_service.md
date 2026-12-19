# Authorization Proxy Pattern — Service Layer Update

## 1. Overview & Motivation
Previously, authorization checks (`SessionManager.requireRole(Role.ADMIN)`) were mixed directly inside the service classes (`DepartmentService`, `AuthService`, and `DoctorService`).

By introducing the **Proxy Pattern (Structural)**:
* **Separation of Concerns (SRP):** Real service classes focus purely on business logic, validation, and persistence.
* **Centralized Security:** Proxy classes intercept calls, verify the current user's role/session via `SessionManager`, and throw `UnauthorizedAccessException` before the real service is ever invoked.
* **Dependency Inversion (DIP):** Higher layers (such as the GUI, `DashboardFacade`, and `DoctorService`) depend on service **interfaces** rather than concrete classes.

---

## 2. Structure (3 Service Pairs)

| Interface (Subject) | Real Service (Real Subject) | Proxy (Protection Proxy) |
| :--- | :--- | :--- |
| `IDepartmentService` | `DepartmentService` | `ProxyDepartmentService` |
| `IAuthService` | `AuthService` | `ProxyAuthService` |
| `IDoctorService` | `DoctorService` | `ProxyDoctorService` |

*Note: `DoctorService` now depends on `IDepartmentService` instead of the concrete `DepartmentService` class so it can seamlessly accept `ProxyDepartmentService`.*

---

## 3. Access Control Matrix

### `ProxyDepartmentService` (`IDepartmentService`)
| Method | Access Rule | Notes |
| :--- | :--- | :--- |
| `createDepartment(name, description)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `updateDepartment(id, name, description)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `setDepartmentActiveStatus(id, active)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `getDepartmentById(id)` | Open (all roles) | Read-only lookup |
| `getAllDepartments()` | Open (all roles) | Read-only listing |
| `getActiveDepartments()` | Open (all roles) | Needed by Receptionist/Doctor |
| `seedDefaultDepartments()` | Open (startup) | Called before login during app boot |

### `ProxyAuthService` (`IAuthService`)
| Method | Access Rule | Notes |
| :--- | :--- | :--- |
| `login(username, password, selectedRole)` | Open | Authenticates user and starts session |
| `logout()` | Open | Clears current session |
| `seedDefaultAdmin()` | Open (startup) | Called before login during app boot |
| `registerNewUser(name, username, password, role)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `changePassword(userId, newPassword)` | Logged-in **Self** or `ADMIN` | Throws `ValidationException` if no user is logged in; throws `UnauthorizedAccessException` otherwise |
| `setUserActiveStatus(id, active)` | `ADMIN` only | Self-deactivation check remains in `AuthService` as a business rule |
| `getAllUsers()` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `getActiveUsersByRole(role)` | Open (all roles) | Read-only filtered list |

### `ProxyDoctorService` (`IDoctorService`)
| Method | Access Rule | Notes |
| :--- | :--- | :--- |
| `getDoctorById(id)` | Open (all roles) | Read-only lookup |
| `getAllDoctors()` | Open (all roles) | Read-only listing |
| `getActiveDoctors()` | Open (all roles) | Read-only listing |
| `getDoctorsByDepartment(depId)` | Open (all roles) | Read-only listing |
| `getSchedule(id, date)` | Open (all roles) | Used by Front Desk / Appointment booking |
| `getAvailableTimeSlots(id, date)` | Open (all roles) | Used by Front Desk / Appointment booking |
| `updateDoctorProfile(...)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `setDoctorWorkingHours(...)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |
| `removeDoctorWorkingDay(...)` | `ADMIN` only | Calls `SessionManager.requireRole(Role.ADMIN)` |

---

## 4. How to Wire and Use the Proxies

In your `AppContext` (or application startup), construct the **real service** first, wrap it inside its **proxy**, and expose the **interface** type to the rest of the application:

```java
// 1. Repositories
Repository<User, String> userRepo = new FileRepository<>("data/users.dat");
Repository<Department, String> deptRepo = new FileRepository<>("data/departments.dat");

// 2. Wrap real services inside Authorization Proxies
IAuthService authService = new ProxyAuthService(new AuthService(userRepo));
IDepartmentService departmentService = new ProxyDepartmentService(new DepartmentService(deptRepo));
IDoctorService doctorService = new ProxyDoctorService(new DoctorService(userRepo, departmentService));

// 3. Seed defaults on startup (allowed before login)
authService.seedDefaultAdmin();
departmentService.seedDefaultDepartments();
```

### Usage Rules
1. **Always type fields and parameters as the interface** (`IDepartmentService`, `IAuthService`, `IDoctorService`), never the concrete class.
2. **Never bypass the proxy** in GUI screens or other modules. Always call the proxied instance stored in `AppContext`.
3. **Handle `UnauthorizedAccessException` in the GUI** by displaying a clear error dialog/message to the user.

```java
try {
    departmentService.createDepartment("Oncology", "Cancer diagnosis and treatment");
} catch (UnauthorizedAccessException e) {
    JOptionPane.showMessageDialog(null, e.getMessage(), "Access Denied", JOptionPane.ERROR_MESSAGE);
}
```

---

## 5. Summary of Changes Made to Existing Files
* **`DepartmentService.java`:** Implemented `IDepartmentService`, added `@Override`, removed `SessionManager.requireRole(Role.ADMIN)` and unused security imports.
* **`AuthService.java`:** Implemented `IAuthService`, added `@Override`, moved role/self authorization checks to `ProxyAuthService` (kept `login`, `logout`, and the self-deactivation business rule).
* **`DoctorService.java`:** Implemented `IDoctorService`, added `@Override`, changed `DepartmentService` dependency to `IDepartmentService`, removed `SessionManager.requireRole(Role.ADMIN)` and unused security imports.
* **New Files Added:** `IDepartmentService.java`, `ProxyDepartmentService.java`, `IAuthService.java`, `ProxyAuthService.java`, `IDoctorService.java`, `ProxyDoctorService.java`.

---

## 6. Key Points for Report & Discussion
* **Why Proxy instead of putting `if` checks in the GUI?** GUI checks can be bypassed if another module calls the service directly. A protection proxy guarantees authorization at the service boundary.
* **Why Proxy instead of keeping checks inside the real service?** It keeps business logic clean (SRP), makes unit testing business rules easier without mocking a logged-in admin session, and allows authorization rules to change without modifying core service code (OCP).
* **Trade-off:** Adds an extra interface and wrapper class per service (slightly more boilerplate), which is worth it for clear security boundaries and maintainability.