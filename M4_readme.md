# Member 4 — Pharmacy and Billing

This document describes the Pharmacy and Billing code currently in this repository. It follows the Java packages, classes, methods, and runtime call paths. It is separate from the team work division.

## 1. Where this module fits

The module starts with a prescription already saved by `ConsultationService`. It then:

1. Reads the prescription and the medication catalog.
2. Records a dispense request and updates medication stock.
3. Adds the cost of medication actually dispensed to the patient's invoice.
4. Records payments against the invoice and calculates the remaining balance.

The main call path is:

```text
PharmacyBillingPanel
        │ calls role-checking proxy
        ├── ProxyPharmacyService → PharmacyService → repositories
        └── ProxyBillingService  → BillingService  → invoice repository
                                                ↑
ConsultationService ── completion event ────────┘
PharmacyService ── medication charge callback ──┘
```

`AppContext` creates the repositories and services, then connects the consultation completion and prescription hand-off callbacks. The `FileRepository` instances store data in `data/medications.ser`, `data/dispenses.ser`, and `data/invoices.ser`; prescriptions and medical records use the existing `data/prescriptions.ser` and `data/medical_records.ser` files.

## 2. `model` package

These classes hold domain data and enforce rules that belong to the data itself. Persistent entities implement `Identifiable<String>` and `Serializable`, matching the existing repository contract.

### `Medication`

Represents one catalog item: ID, name, unit price, stock quantity, and low-stock reorder threshold.

- The constructor validates the name, nonnegative price, stock, and threshold.
- `getId()` returns the ID expected by `Repository`.
- The getters expose the catalog values.
- `isLowStock()` is true when stock is at or below the reorder threshold.
- `addStock(quantity)` rejects zero or negative quantities and increases stock.
- `dispense(quantity)` rejects zero or negative quantities and quantities greater than current stock, then subtracts the quantity.
- `copy()` creates a separate instance with the same values. Services update a copy and save it, so they do not mutate the repository's current object before saving succeeds.

The stock methods are synchronized on the object. `PharmacyService` also locks by medication ID so operations on the same medication are serialized even when they start from separate requests.

### `DispenseRecord` and `DispenseStatus`

`DispenseRecord` represents one fulfillment request for one prescription and medication. It records requested quantity, total dispensed quantity, creation time, and status.

- `getRemainingQuantity()` returns requested quantity minus dispensed quantity.
- `recordDispensing(quantity)` adds a positive quantity no greater than the remaining quantity. The status becomes `PARTIALLY_FULFILLED` or `FULFILLED` as appropriate.
- `reject()` changes a request with no dispensed quantity to `REJECTED`. A partially or fully dispensed request cannot be rejected.
- `copy()` creates an independent record while preserving its progress and state.

`DispenseStatus` has four values:

| Status | Meaning |
| --- | --- |
| `PENDING` | No quantity has been dispensed yet. |
| `PARTIALLY_FULFILLED` | Some, but not all, of the requested quantity was dispensed. |
| `FULFILLED` | The requested quantity was dispensed. |
| `REJECTED` | The request was refused before any quantity was dispensed. |

### `Charge`, `BaseCharge`, and decorators

`Charge` defines `getDescription()` and `getAmount()`. `Invoice` can store any `Charge` implementation, so it does not need to know how each price was calculated.

- `BaseCharge` is a normal billable amount, such as a consultation fee. It rejects an empty description or negative amount.
- `ChargeDecorator` wraps another `Charge` and delegates its description and amount by default.
- `DiscountDecorator` wraps a charge and subtracts a fixed discount. It rejects negative discounts and discounts greater than the wrapped charge.
- `ExtraServiceDecorator` wraps a charge and adds a named service amount.

The decorators can be stacked. For example:

```java
Charge charge = new BaseCharge("Consultation fee", new BigDecimal("250.00"));
charge = new DiscountDecorator(charge, "Discount", new BigDecimal("25.00"));
charge = new ExtraServiceDecorator(charge, "Laboratory service", new BigDecimal("40.00"));
// getAmount() returns 265.00
```

This is the **Decorator pattern**: each wrapper adds or adjusts a charge while keeping the same `Charge` interface.

### `Payment`, `PaymentStatus`, and `Invoice`

`Payment` is an immutable payment entry with ID, amount, timestamp, and method. Its constructor rejects an empty ID or method, a missing time, and an amount that is zero or negative.

`PaymentStatus` is an existing enum reused by `Invoice`: `UNPAID`, `PARTIALLY_PAID`, and `PAID`.

`Invoice` is the aggregate root for a patient's consultation billing. It owns its charges and payment history and stores patient, consultation, and creation IDs.

- `getCharges()` and `getPayments()` return read-only snapshots.
- `getTotal()` sums the charges.
- `getAmountPaid()` sums the payments.
- `getBalance()` subtracts paid amount from total.
- `getPaymentStatus()` derives the status from total and payments; the status is not separately mutable.
- `addCharge(chargeId, charge)` adds a charge once under its ID. Repeating the same ID does not add a second charge.
- `setCharge(chargeId, charge)` inserts or replaces a charge with that ID. Pharmacy uses this to keep one medication charge synchronized with the dispense record as partial fulfillment progresses.
- `applyDiscount(discountId, description, amount)` applies the discount to the invoice's first charge and rejects a repeated discount ID.
- `recordPayment(payment)` rejects null payments, duplicate IDs on this invoice, and amounts greater than the current balance.
- `copy()` makes an independent invoice version for services to modify and save.

The invoice and its payments are stored together in one repository entry. That keeps the balance and payment history in the same persisted aggregate.

## 3. `service` package

### `IPharmacyService`

Defines the operations the pharmacy GUI can request:

- `addMedication(...)` creates a catalog item.
- `getInventory()` and `getLowStockMedication()` read catalog views.
- `addStock(...)` increases stock.
- `getPendingPrescriptions()` finds prescriptions without a final dispense state.
- `dispensePrescription(...)` dispenses stock and updates fulfillment.
- `rejectPrescription(...)` records a rejection.
- `getDispenseHistory()` returns recent dispense records.

The interface lets the GUI depend on an abstraction instead of the concrete service class.

### `PharmacyService`

Implements `IPharmacyService` and the existing `PrescriptionHandOffHandler` callback. It depends on repositories for `Medication`, `Prescription`, and `DispenseRecord`, plus a `MedicationChargeHandler` for billing integration.

#### Inventory methods

- `addMedication(name, unitPrice, initialStock, reorderThreshold)` validates the fields, prevents duplicate medication names (case-insensitive), generates a `MED-...` ID with `IdGenerator`, then saves the new medication.
- `getInventory()` returns medications sorted by name.
- `getLowStockMedication()` filters the inventory using each medication's `isLowStock()` rule.
- `addStock(medicationId, quantity)` locks that medication ID, loads the current object, copies it, adds stock to the copy, and saves the replacement.

#### Prescription and dispense methods

- `getPendingPrescriptions()` reads saved prescriptions and checks for a matching `DispenseRecord`. A prescription is pending when it has no record or its record is `PENDING` or `PARTIALLY_FULFILLED`. Rejected and fulfilled prescriptions are left out.
- `dispensePrescription(prescriptionId, requestedQuantity)` validates the request, finds the saved prescription, and matches its medication name to the catalog case-insensitively. It takes a per-prescription lock and then a per-medication lock.
  1. If a dispense record exists, the entered requested quantity must match the original quantity.
  2. The quantity to dispense is the smaller of the remaining request and available stock.
  3. The service updates copies of the medication and dispense record, then saves them. If saving the record fails after stock was saved, it restores the previous medication value.
  4. After a successful dispense, the service calls `MedicationChargeHandler.updateMedicationCharge(...)` so the invoice reflects the total quantity dispensed so far.
  5. If the record is already fulfilled, the method re-sends the billing update and returns it. This makes a retry able to repair a failed billing callback without dispensing the same quantity again.
- `rejectPrescription(prescriptionId, requestedQuantity)` records a rejection if nothing has been dispensed yet. It can record a rejection even when the medication is absent from the inventory; the record uses an `UNLISTED-...` medication ID in that case.
- `getDispenseHistory()` returns records newest first.
- `onPrescriptionIssued(prescription)` confirms the prescription was saved before accepting the hand-off. The saved prescription repository remains the durable source used by `getPendingPrescriptions()`.

Dispense IDs use UUIDs to avoid collisions when different medicines are dispensed simultaneously. Medication stock is updated under a per-medication lock, and requests for one prescription are serialized under a per-prescription lock.

### `IBillingService`

Defines invoice and payment operations for the GUI and other callers:

- `createInvoice(consultationId)` creates a standard consultation invoice.
- The overload `createInvoice(consultationId, discount, extraServices)` allows adjustments while creating the invoice.
- `recordPayment(...)` records a payment using a caller-supplied payment ID.
- `addExtraServiceCharge(...)` and `applyDiscount(...)` adjust an existing invoice.
- `findById(...)`, `findByPatient(...)`, and `getAllInvoices()` read invoices.

### `BillingService`

Implements `IBillingService`, the existing `ConsultationListener`, and `MedicationChargeHandler`.

- `createInvoice(...)` finds the `MedicalRecord`, gets the doctor's consultation fee through `IDoctorService`, builds a decorated consultation charge, and saves an invoice. A lock by consultation ID prevents two invoices being created for the same consultation. Repeating the call returns the existing invoice.
- `recordPayment(...)` locks the invoice, copies it, rejects payment IDs already used by any invoice, adds the payment to the copy, and saves the updated invoice. The model checks that the amount is positive and does not exceed the balance.
- `addExtraServiceCharge(...)` adds an `ExtraServiceDecorator` charge with a unique charge ID.
- `applyDiscount(...)` applies a `DiscountDecorator` to the invoice's first charge. A repeated discount ID is rejected.
- `findById(...)` returns one invoice or raises `EntityNotFoundException`.
- `findByPatient(...)` filters by patient ID and returns newest invoices first.
- `getAllInvoices()` returns invoices newest first.
- `onConsultationCompleted(record, prescription)` creates the consultation invoice when the existing clinical service publishes its completion event. The invoice is created even if the consultation has no prescription.
- `updateMedicationCharge(record, medication)` finds the invoice through the prescription's medical-record ID and updates a charge keyed by the dispense-record ID. The charge is based on `unitPrice × total dispensed quantity`, so partial fulfillment changes the same line rather than adding a duplicate line.

Payment operations use a lock per invoice. Payment ID checking and invoice ID generation use an additional service-wide lock. Each updated invoice is copied and saved as a replacement.

### Billing and pharmacy callbacks

- `PrescriptionHandOffHandler` is an existing interface. `ConsultationService` calls `PharmacyService.onPrescriptionIssued(...)` after it saves a prescription.
- `ConsultationListener` is an existing observer interface. `BillingService.onConsultationCompleted(...)` receives the completed record and creates its invoice.
- `MedicationChargeHandler` is the Member 4 callback interface between pharmacy and billing. `PharmacyService` does not depend on `BillingService` by concrete class; it calls this small interface after a dispense update.

### `ProxyPharmacyService` and `ProxyBillingService`

These classes wrap the service interfaces and check roles before exposing operations to GUI callers.

- `ProxyPharmacyService` permits `ADMIN` and `PHARMACIST` for pharmacy operations.
- `ProxyBillingService` permits `ADMIN` and `ACCOUNTANT` for billing operations.
- Both use `SessionManager.requireRole(...)`; their delegates contain the actual business logic.

This is the **Proxy pattern** used by the project for access control. `AppContext` gives the GUI the proxies. Internal callbacks are wired to the concrete services so automatic consultation and dispense updates do not require a user-facing role check.

## 4. Persistence and `AppContext`

`Repository<T, ID>` is the project's storage interface. `FileRepository<T, ID>` implements it using serialized files, and its public methods are synchronized so concurrent calls through the same repository instance do not race while reading or writing its map and file.

In `AppContext`:

1. The medication, dispense, and invoice repositories are created.
2. A concrete `BillingService` is created with invoice, medical-record, prescription, medication, and dispense repositories plus `IDoctorService`.
3. The billing service is wrapped in `ProxyBillingService` for GUI access.
4. `PharmacyService` is created with the medication, prescription, and dispense repositories and the billing callback.
5. The pharmacy service is wrapped in `ProxyPharmacyService` for GUI access.
6. `ConsultationService` receives the pharmacy service as its `PrescriptionHandOffHandler`.
7. The billing service is registered as a consultation completion listener.

## 5. GUI package

### `PharmacyBillingPanel`

This Swing panel builds tabs based on the logged-in user's role:

- Pharmacists and administrators see **Pending Prescriptions** and **Inventory**.
- Accountants and administrators see **Invoices & Payments**.

Operations run through `SwingWorker` in `runTask(...)`, keeping repository file work off Swing's event thread. `done()` displays errors or applies the result on the UI thread.

Important handlers:

- `addMedication()` collects catalog fields and calls `IPharmacyService.addMedication(...)`.
- `addStock()` finds the selected medication and calls `addStock(...)`.
- `dispenseSelected()` asks for the total requested quantity, then calls `dispensePrescription(...)` and displays the new status and quantities.
- `rejectSelected()` collects a requested quantity for the dispense record, then calls `rejectPrescription(...)`.
- `recordPayment()` collects amount and method, generates a payment ID, and calls `recordPayment(...)`.
- `addExtraServiceCharge()` collects a description and amount and adds a uniquely identified charge.
- `applyDiscount()` collects a discount amount and applies it with a unique discount ID.
- `showPaymentHistory()` displays the selected invoice's saved payments.
- `refreshAll()` reads the inventory, pending prescriptions, invoices, and low-stock count permitted for the current role, then repopulates the tables.

### `MainShell` and `AppLauncher`

`MainShell` displays the application header and opens `PharmacyBillingPanel` for administrators, pharmacists, and accountants. It also exposes the existing clinical flow frame to administrators, doctors, and receptionists. The logout button clears the session and returns to `LoginScreen`.

`AppLauncher.main(...)` starts Swing on the Event Dispatch Thread, applies the platform look and feel when available, creates `AppContext`, and displays `LoginScreen`.

## 6. End-to-end operations

### A. Completing a consultation and creating the invoice

1. The clinical GUI calls `ConsultationService.completeConsultation(...)`.
2. `ConsultationService` saves the `MedicalRecord`; if a medication was supplied, it saves the `Prescription` too.
3. The service calls `PrescriptionHandOffHandler` for the saved prescription. The concrete handler is `PharmacyService`.
4. `ConsultationService` notifies its `ConsultationListener`s with the completed record and prescription.
5. `BillingService.onConsultationCompleted(...)` calls `createInvoice(record.getId())`.
6. Billing reads the doctor fee, creates a `BaseCharge`, and saves the invoice. The consultation ID makes invoice creation idempotent.

### B. Dispensing a prescription

1. A pharmacist selects a pending prescription and enters its total requested quantity.
2. The GUI calls `ProxyPharmacyService`; the proxy checks that the current role is `PHARMACIST` or `ADMIN`.
3. `PharmacyService` loads the prescription and finds its medication by name.
4. The service locks the prescription and medication, then calculates how much stock can be dispensed.
5. It saves a new medication value with reduced stock and a copied dispense record with updated progress.
6. If stock covers only part of the request, status is `PARTIALLY_FULFILLED`; the same total quantity must be entered to continue later. If no stock is available, the record remains `PENDING`.
7. The billing callback updates the medication charge using the quantity actually dispensed.
8. The GUI shows the dispense status and refreshes inventory and pending prescriptions.

### C. Recording a payment

1. An accountant selects an invoice and enters amount and payment method.
2. The GUI calls `ProxyBillingService`; the proxy checks that the user is an `ACCOUNTANT` or `ADMIN`.
3. `BillingService` locks that invoice and checks the payment ID against all saved invoices.
4. It copies the invoice and asks `Invoice.recordPayment(...)` to validate the amount against the current balance.
5. The updated invoice, including payment history, is saved to the invoice repository.
6. `getPaymentStatus()` derives `UNPAID`, `PARTIALLY_PAID`, or `PAID`; the GUI refreshes the balance and history.

### D. Applying a discount or adding a service

1. An accountant selects an invoice and chooses **Apply Discount** or **Add Service Charge**.
2. The billing proxy checks the user's role.
3. `BillingService` locks and copies the invoice.
4. A discount wraps the invoice's first charge in `DiscountDecorator`; an extra service is represented with `ExtraServiceDecorator`.
5. The new invoice copy is saved and its total and balance are recalculated from charges and payments.

## 7. Important current contract and limitation

The existing `Prescription` model contains medication name, dosage, frequency, and duration, but it does **not** contain a prescribed quantity. For that reason the pharmacy workflow asks the pharmacist to enter a total requested quantity. To continue a partial dispense, the same total must be entered again. The service validates each dispense against this recorded total and available stock; it cannot compare the amount with a quantity from the prescription until that quantity is added to the clinical prescription contract.

Medication lookup currently matches the prescription's medication name to the inventory name, case-insensitively. The catalog prevents duplicate names, but a future integration can replace this name match with a medication ID on `Prescription` once the clinical model contract is updated.

## 8. Running the application

The project uses Java 21 preview syntax in the existing `Validator`, so compile with preview enabled from the project root:

```bash
mkdir -p out
rg --files -g '*.java' -0 | xargs -0 javac --enable-preview --release 21 -d out
java --enable-preview -cp out app.AppLauncher
```

On first launch, `AuthService.seedDefaultAdmin()` creates the default account if no administrator exists:

```text
Username: admin
Password: admin123
Role: Admin
```

The pharmacy inventory starts empty; add medication from the Inventory tab before dispensing a matching prescription.

## 9. Compilation status

The Java sources compiled successfully with Java 21 and preview enabled. This confirms the source and integration compile; it does not replace behavior tests for dispense limits, duplicate payments, persistence failures, or concurrent requests.
