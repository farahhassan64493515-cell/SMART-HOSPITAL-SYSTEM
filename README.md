# CareFlow Smart Hospital Management System

CareFlow is a Java 21 + Swing desktop application that simulates the daily operations of a hospital, including staff and department management, patient registration, appointment booking, waiting-room queues, consultations, prescriptions, pharmacy inventory, billing, and reports. All data is persisted locally using Java serialization (`data/*.ser`).

---

## Requirements

- **JDK 21 or newer** (JDK 21 requires `--enable-preview`; JDK 22+ does not)
- A desktop environment (required for Java Swing)

---

## Setup and Run Instructions

1. **Clone or extract** the project folder (`SMART-HOSPITAL-SYSTEM-main`) and open a terminal inside it.

2. **Compile** all source files (including the root-level `Main.java`):

   ```bash
   mkdir out
   javac --enable-preview --release 21 -d out $(find -name "*.java")
   ```

3. **Run** the application from the project root so the `data/` directory is created in the right place:

   ```bash
   java --enable-preview -cp out Main
   ```

   `Main` sits outside all packages and invokes `app.AppLauncher` to start the application.

   > **Note:** On JDK 22 or newer, you can omit `--enable-preview --release 21` and `--enable-preview`.
   >
   > You can also open the folder in IntelliJ IDEA, NetBeans, or Eclipse and run `Main`.

---

## Default Login & Demo Data

On first launch, CareFlow automatically seeds one administrator account and default departments:

- **Username:** `admin`
- **Password:** `admin123`
- **Role:** `Admin`

### Optional Demo Setup
To pre-create a receptionist and two doctors (with Monday–Sunday 09:00–17:00 working hours), run:
```bash
java --enable-preview -cp out gui.TestFrontDeskSetup
```
- **Receptionist:** `reception` / `reception123`
- **Doctors:** `doctor1`, `doctor2` / `doctor123`

---

## Suggested Walkthrough

1. Log in as **Admin** to manage users, departments, and doctor profiles/schedules.
2. Log in as **Receptionist** to register a patient, book an appointment, and check them in on the appointment day.
3. Log in as **Doctor** to call the next patient from the queue and complete the consultation with a prescription.
4. Log in as **Pharmacist** to add medication stock and dispense the prescription.
5. Log in as **Accountant** to open the auto-generated invoice and record full or partial payments.

---

## Running System Tests

After compiling the project, run the headless test suite from an empty working folder:
```bash
javac --enable-preview --release 21 -cp out -d out SystemTests.java
java --enable-preview -cp out SystemTests
```

---

## Resetting Data

Close the application and delete the `data/` folder to reset all stored records.

---

## Additional Documentation

- `REPORT.md` — Full project report (requirements, architecture, OOP, design patterns, SOLID, testing, and contributions).
- Module notes: `M1_readme.md`, `M3_readme.md`, `M4_readme.md`, `proxy_service.md`, `factory.md`, `AppContext.md`.