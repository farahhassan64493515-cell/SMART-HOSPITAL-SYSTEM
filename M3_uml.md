# UML Documentation — Clinical Flow Module

UML diagrams and architecture notes for the Clinical Flow module in the CareFlow Smart Hospital Management System, covering patient check-in, queue ordering, consultation execution, persistence, and reporting.

---

## Contents

- **`class_diagram.drawio`** — Static class and relationship diagram across `model`, `strategy`, `observer`, `service`, `repository`, and `gui`:
  - Core entities and enums: `QueueEntry`, `MedicalRecord`, `Prescription`, `QueueStatus`, `PriorityLevel`
  - Behavioral interfaces and implementations: `QueueOrderingStrategy` (`FifoStrategy`, `PriorityFirstStrategy`, `AgeBasedStrategy`), `QueueListener`, `ConsultationListener`, `AppointmentCompletionHandler`, `PrescriptionHandOffHandler`
  - Application, service, and UI components: `QueueService`, `ConsultationService`, `ClinicalFlowFrame`, `ReportsScreen`
- **Sequence Diagram (Clinical Flow)** — Runtime interactions across UI, services, observers, and repositories:
  - Check-in and ordering: `ClinicalFlowFrame` -> `QueueService` -> `QueueOrderingStrategy` -> `QueueListener.onQueueUpdated(...)`
  - Consultation and reporting: `ClinicalFlowFrame` -> `ConsultationService` (`startConsultation`, `completeConsultation`) -> `ConsultationListener.onConsultationCompleted(...)` -> `ReportsScreen` (`getAllRecords()`)
- **Activity Diagram (Clinical Flow)** — End-to-end flow and decision points:
  - Queue transitions (`WAITING`, `CALLED`, `IN_CONSULTATION`, `NO_SHOW`, `COMPLETED`)
  - Validation gate before persisting `MedicalRecord` and optional `Prescription`

---

## Sequence Diagram — Clinical Flow

```mermaid
sequenceDiagram
    autonumber
    actor Staff as Receptionist / Doctor
    participant UI as ClinicalFlowFrame
    participant QS as QueueService
    participant Strat as QueueOrderingStrategy
    participant QObs as QueueListener (UI)
    participant CS as ConsultationService
    participant Repo as Repository / FileRepository
    participant CObs as ConsultationListener (UI)
    participant Appt as AppointmentCompletionHandler
    participant Rx as PrescriptionHandOffHandler
    participant Rep as ReportsScreen

    Staff->>UI: Enter check-in details & click Check In
    UI->>QS: checkIn(...)
    QS->>Strat: order / compare waiting QueueEntry items
    QS-->>QObs: onQueueUpdated(currentQueue)
    QObs-->>UI: Refresh queueTableModel on EDT

    Staff->>UI: Switch ordering strategy
    UI->>QS: setStrategy(selectedStrategy)
    QS-->>QObs: onQueueUpdated(currentQueue)

    Staff->>UI: Click Call Next
    UI->>QS: callNext()
    QS-->>UI: QueueEntry (CALLED)
    QS-->>QObs: onQueueUpdated(currentQueue)

    Staff->>UI: Click Start Consultation
    UI->>CS: startConsultation(entry)
    CS-->>UI: Active visit loaded + patient history

    Staff->>UI: Fill vitals, diagnosis, optional Rx & complete
    UI->>CS: completeConsultation(...)
    CS->>CS: Validate diagnosis & prescription fields
    CS->>Repo: Save MedicalRecord (and optional Prescription)
    CS->>Appt: Mark appointment completed
    CS->>Rx: Hand off prescription (if present)
    CS-->>CObs: onConsultationCompleted(record, prescription)
    CObs-->>UI: Refresh history & log event

    Staff->>UI: Open Consultations Summary report
    UI->>Rep: generateReport()
    Rep->>CS: getAllRecords()
    CS-->>Rep: List<MedicalRecord>