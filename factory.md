### `UserFactory` Hierarchy Documentation (`factory` Package)

#### 1. Overview & Purpose
The `factory` package implements the **GoF Factory Method** creational design pattern for the CareFlow Smart Hospital Management System. It decouples `User` subclass instantiation (`Admin`, `Doctor`, `Receptionist`, `Pharmacist`, `Accountant`) and role-specific ID prefix selection from `AuthService`, ensuring new staff roles can be introduced without modifying authentication or registration logic.

#### 2. Design Decisions & SOLID Alignment
* **Open/Closed Principle (OCP):** Adding a new staff role requires only creating a new `User` subclass and its corresponding `UserFactory` subclass, leaving `AuthService` untouched.
* **Dependency Inversion Principle (DIP):** `AuthService` depends on the abstract `UserFactory` contract rather than concrete `new Admin(...)` or `new Doctor(...)` constructors.
* **Single Responsibility Principle (SRP):** Each concrete factory encapsulates both the construction of its specific `User` subclass and the standardized entity ID prefix (`ADM`, `DOC`, `REC`, `PH`, `ACC`) required by `IdGenerator`.

---

#### 3. Class Hierarchy & Specifications

| Class | Role / Pattern Participant | Instantiated Product | Standard ID Prefix (`getIdPrefix()`) |
| :--- | :--- | :--- | :--- |
| **`UserFactory`** (`abstract`) | Abstract Creator | `User` (Abstract Product) | Abstract (`String`) |
| **`AdminFactory`** | Concrete Creator | `Admin` | `"ADM"` |
| **`DoctorFactory`** | Concrete Creator | `Doctor` | `"DOC"` |
| **`ReceptionistFactory`** | Concrete Creator | `Receptionist` | `"REC"` |
| **`PharmacistFactory`** | Concrete Creator | `Pharmacist` | `"PH"` |
| **`AccountantFactory`** | Concrete Creator | `Accountant` | `"ACC"` |

---

#### 4. Abstract Creator Methods Reference (`UserFactory`)

| Method | Return Type | Visibility & Modifiers | Responsibility |
| :--- | :--- | :--- | :--- |
| **`createUser(String id, String name, String username, String password)`** | `User` | `public abstract` | Factory method overridden by each concrete subclass to instantiate and return its corresponding `User` subtype with a pre-validated ID and hashed password. |
| **`getIdPrefix()`** | `String` | `public abstract` | Returns the standardized role prefix (without trailing hyphen) passed to `IdGenerator` to produce sequential entity IDs (e.g., `ADM-101`, `DOC-101`). |

--> doctor factory has an extra `createDoctor` method for the other extra fields Doctor includes

---

#### 5. Integration Flow with `AuthService`
1. `AuthService` maintains a registry mapping each `Role` enum value to its corresponding concrete `UserFactory` instance.
2. During staff registration, `AuthService` resolves the `UserFactory` for the requested `Role`.
3. `AuthService` calls `factory.getIdPrefix()` to generate the next sequential ID via `IdGenerator`, hashes the raw password via `PasswordHasher`, and invokes `factory.createUser(id, name, username, hashedPassword)` before persisting the resulting `User` in `Repository<User, String>`.