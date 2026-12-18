# Member 3 — Clinical Flow Module

Single-threaded implementation of patient check-in, queue ordering, real-time queue/consultation notifications, medical record logging, prescription issuance, and downstream service hand-offs for the CareFlow Smart Hospital Management System.

---

## Package & File Layout

* **`model`**
  * `QueueStatus.java` — Queue lifecycle states (`WAITING`, `CALLED`, `IN_CONSULTATION`, `NO_SHOW`, `COMPLETED`).
  * `PriorityLevel.java` — Triage urgency levels with numeric priority weights (`EMERGENCY`, `URGENT`, `ELDERLY`, `NORMAL`).
  * `QueueEntry.java` — Represents a checked-in patient token (`A-001`, etc.), patient/appointment/doctor references, age, arrival time, priority, and status. Implements `Identifiable<String>` and `Serializable` (`serialVersionUID = 1L`).
  * `MedicalRecord.java` — Stores clinical visit details, vitals, diagnosis, notes, and requested tests tied to patient, appointment, and doctor IDs. Implements `Identifiable<String>` and `Serializable` (`serialVersionUID = 1L`).
  * `Prescription.java` — Stores prescribed medication, dosage, frequency, duration, instructions, and timestamp package service;
import strategy.* ;
import observer.*;
import model.*;
import repository.*;
import exception.*;
import utility.*;
public class QueueService {
    
}
tied to patient, record, and doctor IDs. Implements `Identifiable<String>` and `Serializable` (`serialVersionUID = 1L`).
* **`stratgy`**
  * `QueueOrderingStrategy.java` — Strategy interface (`Comparator<QueueEntry>` plus `getName()`) for pluggable queue ordering.
  * `FifoStrategy.java` — Orders waiting entries by earliest arrival time.
  * `PriorityFirstStrategy.java` — Orders by priority weight first (lower weight = higher urgency), breaking ties by arrival time.
  * `AgeBasedStrategy.java` — Orders older patients ahead of younger ones, breaking ties by arrival time.
* **`observer`**
  * `QueueListener.java` — Callback interface (`onQueueUpdated(List<QueueEntry> currentQueue)`) for live queue updates.
  * `ConsultationListener.java` — Callback interface (`onConsultationCompleted(MedicalRecord record, Prescription prescription)`) for completed consultations.
* **`service`**
  * `QueueService.java` — Manages sequential tokens, check-in, strategy switching, `callNext()`, `markNoShow()`, queue snapshots, and `QueueListener` notifications.
  * `ConsultationService.java` — Handles starting consultations, looking up patient medical history, saving `MedicalRecord` and optional `Prescription` entities, notifying `ConsultationListener`s, and invoking completion/prescription hand-off interfaces.
  * `AppointmentCompletionHandler.java` — Interface for marking appointments completed upon visit finish.
  * `PrescriptionHandOffHandler.java` — Interface for handing off newly issued prescriptions downstream.

---

## Design Patterns & SOLID Alignment

* **Strategy Pattern & Open/Closed Principle (OCP):** `QueueOrderingStrategy` lets `QueueService` switch ordering rules at runtime (`FifoStrategy`, `PriorityFirstStrategy`, `AgeBasedStrategy`) and add new strategies as separate classes without modifying `QueueService`.
* **Observer Pattern & Interface Segregation Principle (ISP):** `QueueListener` and `ConsultationListener` are separated by event type so subscribers only implement the notifications they care about without tight coupling to UI classes.
* **Dependency Inversion Principle (DIP):** `QueueService` and `ConsultationService` depend on `Repository<..., String>`, `QueueOrderingStrategy`, listener interfaces, and hand-off interfaces rather than concrete storage or external service classes.
* **Single Responsibility Principle (SRP):** Queue ordering, clinical record/prescription creation, input validation (`Validator`), ID generation (`IdGenerator`), and domain errors (`ValidationException`, `EntityNotFoundException`) remain separated across focused classes.

---

## Shared Utilities & Integration Notes

* **Single-Threaded Execution:** No background threads or locks are used; all state transitions and listener callbacks run on the caller's thread.
* **Persistence & IDs:** `MedicalRecord` and `Prescription` (and `QueueEntry` when persisted) implement `Identifiable<String>` and `Serializable` (`serialVersionUID = 1L`) for use with `Repository` / `FileRepository` and `IdGenerator.generateNextIDFromEntities(...)`.
* **Validation & Exceptions:** Inputs are validated via `utility.Validator`, throwing `exception.ValidationException` on invalid data/state transitions and `exception.EntityNotFoundException` when a requested record ID does not exist.
* **Downstream Hand-Offs:** `ConsultationService` accepts `AppointmentCompletionHandler` and `PrescriptionHandOffHandler` implementations so appointment completion and prescription processing can be wired in without altering consultation logic.