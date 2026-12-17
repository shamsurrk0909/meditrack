# Design Decisions
- **Package `interfaces`:** `interface` is a reserved word and cannot be a package name.
- **Search overloads:** `searchPatient(int id)`, `searchPatient(String name)`, `searchPatient(int min, int max)`. ID and age are both `int`, so age uses a range to get a distinct signature.
- **Deep copy:** `Appointment.clone()` copies the patient and history. The doctor is a shared reference entity; date-time and enum values are immutable.
- **Immutability:** `BillSummary` is final with final fields and no setters.
- **Polymorphism:** `EmergencyBill` overrides `baseAmount()`, which changes the result of `generateBill()` through dynamic dispatch.
- **Patterns:** eager Singleton (`IdGenerator`), Strategy (`BillingStrategy`).
- **Concurrency:** `AtomicInteger` ids, synchronized store and booking, daemon `TimerTask` reminders. Entity setters are not synchronized.
- **CSV:** commas and semicolons are rejected on input because parsing uses `split`.
- **Additions:** `PersistenceService`, `EmergencyBill`, `BillingStrategy`, enums and `MedicalEntity`.

## Limitations
Bills are not saved. Appointments are booked at exact times, with no duration or overlap check. Records with appointments, including cancelled ones, cannot be deleted.

## Class diagram
```mermaid
classDiagram
  MedicalEntity <|-- Person
  Person <|-- Doctor
  Person <|-- Patient
  MedicalEntity <|-- Appointment
  MedicalEntity <|-- Bill
  Bill <|-- EmergencyBill
  Payable <|.. Bill
  Searchable <|.. Person
  Appointment --> Patient
  Appointment --> Doctor
  Bill --> Appointment
  Bill ..> BillSummary
```
