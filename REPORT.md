# CareFlow Smart Hospital Management System

**Team members:** `Mariam Amr 10265` · `Farah Hassan 11275` · `Reem Ahmed 10466` · `Malak Awny 10324`

---

## 1. Project Overview and Problem Description

### 1.1 Overview
CareFlow is a desktop application written in Java 21 with a Swing graphical interface. It digitises the daily workflow of a small hospital: staff accounts, departments and doctor schedules, patient registration, appointment booking, a live waiting-room queue, consultations with medical records and prescriptions, pharmacy stock, and billing with payments. Every module hands its result to the next one automatically, so a single patient visit flows from the front desk to the doctor, the pharmacy, and finally the cashier without re-entering data.

Data is stored locally using Java serialization (`data/*.ser`), so no database server is required.

### 1.2 Problem Description
In a paper-based or loosely connected clinic, the same problems appear again and again:
- Double-booked doctors and appointments outside working hours.
- No fair or flexible way to decide who is seen next (emergencies, elderly patients, arrival order).
- Prescriptions that never reach the pharmacy, or stock that goes negative.
- Invoices that do not match what was actually consulted and dispensed, and payments that exceed the balance.
- Staff who can see or change data they should not (for example, a receptionist editing doctor schedules).

CareFlow addresses each of these with validated business rules in a service layer, role-based access control, and object-oriented design patterns that keep the modules loosely coupled.

---

## 2. System Requirements, Actors and Functionalities

### 2.1 Actors

| Actor | Responsibility |
| :--- | :--- |
| **Admin** | Creates and deactivates staff accounts, manages departments, doctor profiles and weekly working hours, views reports. Can access every module. |
| **Receptionist** | Registers and searches patients, books, reschedules and cancels appointments, checks patients in. |
| **Doctor** | Views own schedule, calls patients from the queue, records vitals and diagnosis, issues prescriptions. |
| **Pharmacist** | Maintains the medication catalogue and stock, dispenses or rejects prescriptions. |
| **Accountant** | Creates invoices, applies discounts and extra services, records payments. |

### 2.2 Functional Requirements

| ID | Requirement |
| :--- | :--- |
| **FR-1** | Authenticate users by username, password and role; passwords are stored only as SHA-256 hashes. |
| **FR-2** | Admin manages users, departments, doctor profile (specialty, department, slot length, fee) and per-weekday working hours. |
| **FR-3** | Register, update and search patients by ID, name or phone. |
| **FR-4** | Book, reschedule and cancel appointments only in free slots inside the doctor's working hours and not in the past. |
| **FR-5** | Check a patient in on the day of the appointment and place them in the waiting queue with a priority level. |
| **FR-6** | Order the queue with a selectable policy (FIFO, priority first, oldest first) and call the next patient. |
| **FR-7** | Record a consultation (vitals, diagnosis, notes, requested tests) and an optional prescription. |
| **FR-8** | Send prescriptions to the pharmacy; dispense fully or partially depending on stock; reject if nothing was dispensed. |
| **FR-9** | Automatically create an invoice when a consultation completes and add dispensed medication to it. |
| **FR-10** | Apply discounts and extra services; record payments; derive the status `UNPAID` / `PARTIALLY_PAID` / `PAID`. |
| **FR-11** | Enforce role-based access on every sensitive operation. |
| **FR-12** | Persist all data between runs and show dashboards and reports. |

### 2.3 Non-Functional Requirements
- **Data integrity:** atomic file writes, no negative stock, no overpayment.
- **Security:** hashed passwords, protection proxies.
- **Maintainability:** interfaces, patterns, SOLID.
- **Usability:** role-specific navigation, clear error dialogs instead of crashes.

---

## 3. Architecture and Package Organisation

The application uses a layered architecture. The GUI depends only on service interfaces; services depend on the generic `Repository` interface; and a single composition root (`AppContext`) builds and connects everything once at start-up.

| Package | Files | Lines | Responsibility |
| :--- | :---: | :---: | :--- |
| `app` | 3 | 197 | Entry points (`AppLauncher`, `Main`) and the composition root `AppContext`. |
| `gui` | 15 | 5,160 | Swing screens: login, dashboard shell, users, departments, doctors, patients, appointments, clinical flow, pharmacy and billing, reports. |
| `service` | 24 | 2,337 | Business rules: `AuthService`, `DoctorService`, `AppointmentService`, `QueueService`, `ConsultationService`, `PharmacyService`, `BillingService`, plus interfaces, proxies and hand-off interfaces. |
| `model` | 36 | 1,850 | Entities, enums, state classes and charge decorators. |
| `repository` | 2 | 147 | `Repository<T, ID>` and the file-backed `FileRepository`. |
| `strategy` | 4 | 65 | Queue ordering policies. |
| `observer` | 2 | 16 | `QueueListener`, `ConsultationListener`. |
| `factory` | 6 | 88 | `UserFactory` and five concrete factories. |
| `utility` | 4 | 293 | `Validator`, `IdGenerator`, `PasswordHasher`, `SessionManager`. |
| `exception` | 5 | 62 | Unchecked exception hierarchy. |

### Module Integration
Modules never call each other's concrete classes. Instead, small interfaces connect them: `ConsultationService` receives an `AppointmentCompletionHandler` (implemented by `AppointmentService`) and a `PrescriptionHandOffHandler` (implemented by `PharmacyService`); `BillingService` listens as a `ConsultationListener`; and `PharmacyService` reports dispensed quantities through a `MedicationChargeHandler` (implemented by `BillingService`). `AppContext` performs the wiring:

```java
this.authService = new ProxyAuthService(new AuthService(userRepository));
this.pharmacyService = new ProxyPharmacyService(
    new PharmacyService(medRepo, rxRepo, dispRepo, billing)
);
this.consultationService = new ConsultationService(
    recordRepo, rxRepo, appointmentService, pharmacy
);
consultationService.addListener(billing); // invoice is created when a consultation completes
```

### Persistence
`FileRepository<T extends Identifiable<ID> & Serializable, ID>` keeps a `LinkedHashMap` in memory for $O(1)$ look-ups and writes the whole map to a temporary file, then atomically moves it over the real file, so a crash in the middle of a save cannot corrupt existing data.

---

## 4. OOP Concepts Demonstrated

| Concept | Where it is used |
| :--- | :--- |
| **Encapsulation** | `Medication` keeps stock private and only changes it through `addStock` / `dispense`, which validate input. `Invoice` exposes read-only snapshots of its charges and payments and derives its status instead of storing it. |
| **Inheritance** | `Admin`, `Doctor`, `Receptionist`, `Pharmacist`, `Accountant` extend the abstract `User`; `UserFactory` has five subclasses; `HospitalException` has four subclasses. |
| **Polymorphism** | `QueueOrderingStrategy`, `AppointmentState`, `Charge` and `UserFactory` are used through their abstract type, and the concrete behaviour is chosen at run time. |
| **Abstraction / interfaces** | `IAuthService`, `IDoctorService`, `IPharmacyService`, `IBillingService`, `Repository`, `Identifiable`, and the listener and hand-off interfaces. |
| **Generics** | `Repository<T, ID>` and `FileRepository<T extends Identifiable<ID> & Serializable, ID>`; `IdGenerator.generateNextIDFromEntities` works for any `Identifiable<String>`. |
| **Composition** | `Invoice` owns its `Charge` list and `Payment` history; `Appointment` owns its current `AppointmentState`. |
| **Immutability** | `Payment`, `WorkingHours` and the builders' products cannot be changed after creation. |
| **Collections / streams** | Sorted inventory, filtered pending prescriptions, weekly schedule as `Map<LocalDate, List<Appointment>>`. |
| **Concurrency** | Per-medication, per-prescription and per-invoice locks in the pharmacy and billing services. |

---

## 5. Design Patterns: Implementation and Justification

### 5.1 Factory Method — creating staff accounts
`UserFactory` (abstract creator) declares `createUser(...)` and `getIdPrefix()`. `AdminFactory`, `DoctorFactory`, `ReceptionistFactory`, `PharmacistFactory` and `AccountantFactory` each create their own `User` subtype and ID prefix (`ADM`, `DOC`, `REC`, `PH`, `ACC`). `AuthService` keeps a `Role -> UserFactory` map.

**Justification:** a new role needs only a new `User` subclass and a new factory; the registration code in `AuthService` is untouched (Open/Closed Principle), and it never calls a concrete constructor (Dependency Inversion).

### 5.2 Proxy (protection proxy) — role-based security
Five interface / real service / proxy triples exist: `IAuthService`, `IDepartmentService`, `IDoctorService`, `IPharmacyService`, `IBillingService`. Each `Proxy*Service` calls `SessionManager.requireRole(...)` and throws `UnauthorizedAccessException` before delegating to the real service. Examples: only `ADMIN` can register users or create departments; only `ADMIN` or `PHARMACIST` can dispense; only `ADMIN` or `ACCOUNTANT` can record payments.

**Justification:** security checks at the service boundary cannot be bypassed by a GUI screen, and the real services stay focused on business rules (Single Responsibility), which also makes them easy to test without a logged-in user.

### 5.3 State — appointment lifecycle
`AppointmentState` declares `checkIn()`, `startConsultation()`, `complete()`, `cancel()` and `markNoShow()`. By default every transition throws a `ValidationException`; each concrete state (`BookedState`, `CheckedInState`, `InProgressState`, `CompletedState`, `CancelledState`, `NoShowState`) overrides only the transitions that are legal from it.

**Justification:** it replaces a large `if/else` on a status field with one small class per state; adding a state does not modify the others (OCP), and illegal moves such as completing a booked appointment are impossible by construction.

### 5.4 Builder — entities with many fields
`Appointment.Builder` and `Patient.Builder` create fully validated, effectively immutable objects with a fluent API; `toBuilder()` supports editing by copy (for example, rescheduling).

### 5.5 Strategy — queue ordering
`QueueOrderingStrategy` (a `Comparator<QueueEntry>` with a name) has three implementations: `FifoStrategy` (arrival time), `PriorityFirstStrategy` (`EMERGENCY`, `URGENT`, `ELDERLY`, `NORMAL`, ties by arrival) and `AgeBasedStrategy` (oldest first). `QueueService.setStrategy(...)` swaps the policy at run time from a combo box in the GUI.

**Justification:** hospitals change triage policy; new rules are new classes, and `QueueService` is never edited.

### 5.6 Observer — live updates
`QueueListener.onQueueUpdated(...)` and `ConsultationListener.onConsultationCompleted(...)` let the dashboard and clinical-flow screens refresh when the queue changes, and let `BillingService` create the invoice the moment a consultation finishes, without `ConsultationService` knowing anything about billing.

### 5.7 Decorator — flexible charges
`Charge` is implemented by `BaseCharge` and wrapped by `DiscountDecorator` and `ExtraServiceDecorator`, which can be stacked in any order:

```java
Charge c = new BaseCharge("Consultation fee", new BigDecimal("250.00"));
c = new DiscountDecorator(c, "Discount", new BigDecimal("25.00"));
c = new ExtraServiceDecorator(c, "Laboratory service", new BigDecimal("40.00"));
// c.getAmount() == 265.00
```

**Justification:** the invoice stores `Charge` objects and never needs to know how a price was computed.

### 5.8 Supporting Patterns
- **Repository:** `Repository` / `FileRepository` hide the storage technology from services.
- **Dependency injection / composition root:** `AppContext` creates every object once and injects it.
- **Callback (hand-off) interfaces:** `AppointmentCompletionHandler`, `PrescriptionHandOffHandler` and `MedicationChargeHandler` connect the four modules and break the circular dependency between pharmacy and billing.

---

## 6. SOLID Examples

| Principle | Example in the code |
| :--- | :--- |
| **S — Single Responsibility** | Proxies only authorise; services only apply business rules; `FileRepository` only persists; `Validator`, `IdGenerator` and `PasswordHasher` each do one job. |
| **O — Open/Closed** | New queue policy = new `QueueOrderingStrategy`; new appointment state = new state class; new staff role = new `User` + `UserFactory`; new charge type = new `ChargeDecorator`. |
| **L — Liskov Substitution** | Any `Charge` decorator can replace a `BaseCharge` inside an `Invoice`; any `ProxyXService` can replace the real service wherever `IXService` is expected; any `User` subtype can be stored in `Repository<User, String>`. |
| **I — Interface Segregation** | Small, focused interfaces: `QueueListener` and `ConsultationListener` are separate, and the three hand-off interfaces each have one method. |
| **D — Dependency Inversion** | Services receive `Repository<T, String>` and other service interfaces through their constructors; the GUI is typed to `I...Service`; `DoctorService` depends on `IDepartmentService`, so it accepts the proxy. |

---

## 7. Exception Handling

All application errors extend the unchecked `HospitalException`, so service signatures stay clean while the GUI can catch one base type:

- `RuntimeException`
  - `HospitalException`
    - `ValidationException` — business-rule or input violation
    - `EntityNotFoundException` — missing patient / doctor / invoice
    - `UnauthorizedAccessException` — wrong role or bad credentials
    - `DataPersistenceException` — file I/O problems

Key practices:
- **Validation first.** Services validate with `Validator` before changing anything (empty names, age 0–135, positive amounts, valid time ranges, password of at least 8 characters).
- **Exception translation.** `FileRepository` wraps `IOException` and `ClassNotFoundException` in `DataPersistenceException`.
- **Safe writes.** Save goes to a `.tmp` file first, then replaces the real file.
- **Rollback on failure.** `PharmacyService` restores the old stock value if saving the dispense record fails after stock was already saved.
- **UI boundary handling.** Swing event handlers catch `HospitalException` and show a dialog with the message instead of crashing (for example, *"Payment cannot exceed the invoice balance."*).

---

## 8. Key Implementation Highlights

- **Slot validation.** `AppointmentService` checks that the patient and doctor exist, the doctor is active, the time falls on the doctor's slot grid inside that day's working hours, the date is not in the past, and the slot is not already taken by a non-cancelled appointment.
- **Derived invoice status.** `Invoice.getPaymentStatus()` is computed from charges and payments, so it can never disagree with the data after a discount, extra charge or medication update.
- **Partial fulfilment.** `PharmacyService.dispensePrescription` dispenses `min(remaining request, stock)`, updates the `DispenseRecord` (`PENDING`, `PARTIALLY_FULFILLED`, `FULFILLED`, `REJECTED`) and re-synchronises one medication charge line on the invoice using `Invoice.setCharge`.
- **Thread safety.** Stock changes are done on a copy under a per-medication lock; each prescription and invoice has its own lock; dispense IDs use UUIDs.
- **Security.** Passwords are unsalted SHA-256 hex digests that are never stored in clear text; inactive accounts cannot log in or hold a session.

---

## 9. Testing Strategy, Cases and Results

### 9.1 Strategy
We tested the service layer directly, headless, so business rules are verified independently from Swing. `SystemTests.java` boots the real `AppContext` (real repositories, real proxies, real file persistence) and drives a complete scenario: create staff, configure a doctor, register a patient, book, check in, queue, consult, prescribe, dispense, invoice and pay. Each case checks either that a valid action succeeds with the correct state, or that an invalid one throws the expected exception type. GUI behaviour was tested manually.

**How to run it:** compile the project (Section 13), then from an empty working folder:
```bash
javac --enable-preview --release 21 -cp out -d out SystemTests.java
java --enable-preview -cp out SystemTests
```

### 9.2 Results
**61 cases executed, 61 passed, 0 failed.**

| Group | Cases | Passed | What is verified |
| :--- | :---: | :---: | :--- |
| `AUTH` | 6 | 6 | Wrong password rejected; admin login; short password and duplicate username rejected; factory ID prefixes. |
| `DOC` | 2 | 2 | Doctor profile saved; working hours with end before start rejected. |
| `PROXY` | 4 | 4 | A receptionist is blocked from creating departments, registering users, dispensing and recording payments. |
| `PAT` | 5 | 5 | Registration, empty name, future birth date, partial-name search, unknown ID. |
| `APPT` | 12 | 12 | Booking, double booking, outside hours, past date, cancel frees slot, reschedule, same-day-only check-in, illegal state transitions. |
| `Q` | 7 | 7 | FIFO, priority-first and age-based ordering, observer notifications, call next, empty queue, invalid age. |
| `CONS` | 4 | 4 | Missing diagnosis, missing dosage, record and prescription saved, appointment auto-completed. |
| `PHARM` | 8 | 8 | Duplicate medicine, negative price, pending list, partial dispense, low-stock flag, full dispense, reject-after-dispense, zero stock addition. |
| `BILL` | 8 | 8 | Auto invoice (250), medication charge sync (300, then 330), overpayment, zero payment, duplicate payment ID, `PARTIALLY_PAID`, `PAID`. |
| `DEC` | 2 | 2 | Decorator stack $250 - 25 + 40 = 265$; discount larger than charge rejected. |
| `CONC` | 1 | 1 | 10 threads dispensing against 20 units of stock: exactly 20 dispensed, final stock 0 (no overselling). |
| `PERS` | 2 | 2 | Patients and invoices are reloaded after restarting the application context. |

### Selected Cases with Actual Output

| ID | Case | Actual result |
| :--- | :--- | :--- |
| `APPT-02` | Book an already taken slot | `ValidationException`: This slot is already booked. Please choose another time. |
| `APPT-07` | Complete a `BOOKED` appointment | `ValidationException`: Cannot complete an appointment that is BOOKED. |
| `PROXY-03` | Receptionist dispenses medication | `UnauthorizedAccessException`: User does not have the required role for this task. |
| `PHARM-04` | Request 8 units with 5 in stock | Status `PARTIALLY_FULFILLED`, dispensed $= 5$ |
| `BILL-04` | Pay 500 on a 330 balance | `ValidationException`: Payment cannot exceed the invoice balance. |
| `CONC-01` | 10 concurrent dispenses, stock 20 | dispensed $= 20$, remaining $= 0$ |

---

## 10. Challenges and Solutions

| Challenge | Solution |
| :--- | :--- |
| Four people developing four modules that must work as one flow. | Agreed shared contracts first (`Identifiable`, `Repository`, ID prefixes, exception hierarchy, `Validator`), then connected modules through small hand-off interfaces wired in `AppContext`. |
| Pharmacy needs billing and billing needs pharmacy data (circular dependency). | `MedicationChargeHandler` interface: pharmacy calls the interface, `BillingService` implements it. |
| Security checks were mixed into services. | Refactored to the Proxy pattern; services now contain business logic only. |
| Two `FileRepository` instances for one file would overwrite each other. | One instance per `.ser` file, created only in `AppContext`. |
| Stock and invoices could be corrupted by simultaneous requests. | Copy-modify-save under per-entity locks, with rollback of stock if the record save fails. |
| Invoice status drifting out of sync with payments. | Status is derived, never stored. |
| Status handling with many `if` statements. | State pattern. |
| `Validator` uses Java's unnamed variable `_`, which is a preview feature in Java 21. | Compile and run with `--enable-preview` (not needed on Java 22+). |

---

## 11. GUI Screenshots

Insert one screenshot under each heading (run the application as described in Section 13).
1. **Login screen** — username, password and role selection. `[screenshot]`
2. **Dashboard** — live queue and recent consultations. `[screenshot]`
3. **Users / Departments / Doctors & Schedules (Admin).** `[screenshot]`
4. **Patients** — registration form and search. `[screenshot]`
5. **Appointments** — doctor, date, free-slot picker, weekly schedule. `[screenshot]`
6. **Clinical flow** — check-in, strategy selector, call next, consultation form. `[screenshot]`
7. **Pharmacy** — inventory, pending prescriptions, dispense. `[screenshot]`
8. **Billing** — invoice, discount, extra service, payment history. `[screenshot]`
9. **Reports** — consultations summary. `[screenshot]`
10. **Access denied dialog** — a receptionist attempting an admin action. `[screenshot]`

---

## 12. Team-Member Contribution Summary

| Member | Module | Main deliverables |
| :--- | :--- | :--- |
| `Mariam Amr 10265` | Foundation and Administration | `Repository`, `FileRepository`, `Validator`, `IdGenerator`, `PasswordHasher`, `SessionManager`, exception hierarchy; `AuthService`, `DepartmentService`, `DoctorService`; `UserFactory` family; authorization proxies; `AppContext`; login, users, departments and doctors screens. |
| `Farah Hassan 11275` | Front Desk | `Patient` and `Appointment` models with Builder; State pattern (six state classes); `PatientService`, `AppointmentService`; patient, appointment and weekly-schedule panels. |
| `Reem Ahmed 10466` | Clinical Flow | `QueueEntry`, `MedicalRecord`, `Prescription`; Strategy (three policies); Observer listeners; `QueueService`, `ConsultationService`; clinical flow, dashboard and reports screens. |
| `Malak Awny 10324` | Pharmacy and Billing | `Medication`, `DispenseRecord`, `Invoice`, `Payment`; Decorator charges; `PharmacyService`, `BillingService` and their proxies; thread-safe stock and invoice updates; pharmacy and billing panels. |

---

## 13. Instructions to Run the Application

**Requirements:** JDK 21 or newer (a desktop environment is needed for Swing).

1. Get the project folder `SMART-HOSPITAL-SYSTEM-main` and open a terminal inside it.
2. Compile (the root-level `Main.java` is a duplicate launcher and is not needed):
   ```bash
   mkdir out
   javac --enable-preview --release 21 -d out $(find -name "*.java" -not -path "./Main.java")
   ```
3. Run from the project root, so that the `data/` folder is created there:
   ```bash
   java --enable-preview -cp out app.AppLauncher
   ```
   With JDK 22 or newer the `--enable-preview` / `--release 21` flags can be dropped. Alternatively, open the folder in IntelliJ IDEA or Eclipse and run `app.AppLauncher`.
4. On first start the system seeds one administrator and default departments. Log in as:
   - **Username:** `admin`
   - **Password:** `admin123`
   - **Role:** `Admin`
   
   Then create staff accounts under **Users**.
5. **Optional demo data:** run `gui.TestFrontDeskSetup`, which creates a receptionist (`reception` / `reception123`) and two doctors (`doctor1`, `doctor2` / `doctor123`) with Monday–Sunday 09:00–17:00 hours.
6. **Suggested walkthrough:** Receptionist registers a patient and books an appointment, then checks them in on the appointment day. A Doctor calls the patient and completes the consultation with a prescription. The Pharmacist adds the medicine to stock and dispenses it. The Accountant opens the generated invoice and records payments.
7. **To reset all data:** close the program and delete the `data/` folder.