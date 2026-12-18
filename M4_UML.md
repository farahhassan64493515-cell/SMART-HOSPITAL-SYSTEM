# Member 4 UML diagrams

These diagrams reflect the implemented pharmacy and billing path and can be copied into the project report or rendered by a Mermaid-compatible editor.

## Sequence: dispense medication

```mermaid
sequenceDiagram
    actor Pharmacist
    participant UI as PharmacyBillingPanel
    participant Proxy as ProxyPharmacyService
    participant Pharmacy as PharmacyService
    participant Inventory as Medication Repository
    participant Dispenses as Dispense Repository
    participant Billing as BillingService
    participant Invoices as Invoice Repository

    Pharmacist->>UI: Select prescription and requested quantity
    UI->>Proxy: dispensePrescription(rxId, quantity)
    Proxy->>Proxy: require ADMIN or PHARMACIST
    Proxy->>Pharmacy: dispensePrescription(rxId, quantity)
    Pharmacy->>Pharmacy: lock prescription then medication
    Pharmacy->>Inventory: Load medication and check stock
    Pharmacy->>Inventory: Save reduced stock
    Pharmacy->>Dispenses: Save fulfillment record
    Pharmacy->>Billing: updateMedicationCharge(record, medication)
    Billing->>Invoices: Replace medication charge line
    Billing-->>UI: Updated dispense status
    UI-->>Pharmacist: Refresh stock and pending list
```

## Sequence: record payment

```mermaid
sequenceDiagram
    actor Accountant
    participant UI as PharmacyBillingPanel
    participant Proxy as ProxyBillingService
    participant Billing as BillingService
    participant Invoice as Invoice
    participant Store as Invoice Repository

    Accountant->>UI: Enter amount and payment method
    UI->>Proxy: recordPayment(invoiceId, paymentId, amount, method)
    Proxy->>Proxy: require ADMIN or ACCOUNTANT
    Proxy->>Billing: recordPayment(...)
    Billing->>Billing: lock invoice and check globally unique payment ID
    Billing->>Invoice: copy and validate amount <= balance
    Invoice->>Invoice: Add payment and derive status
    Billing->>Store: Save updated invoice
    Billing-->>UI: Recorded payment
    UI-->>Accountant: Refresh balance and history
```

## State: invoice lifecycle

```mermaid
stateDiagram-v2
    [*] --> UNPAID: Invoice created
    UNPAID --> PARTIALLY_PAID: Valid payment below balance
    UNPAID --> PAID: Valid payment equals balance
    PARTIALLY_PAID --> PARTIALLY_PAID: Further valid partial payment
    PARTIALLY_PAID --> PAID: Valid payment settles balance
    PAID --> PAID: Duplicate/overpayment rejected; state unchanged
```

The payment status is derived from persisted charges and payments, rather than stored as independently mutable state. This keeps the status consistent after discounts, extra charges, medication updates, and payments.
