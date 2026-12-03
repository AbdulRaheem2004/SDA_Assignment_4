# Hospital Appointment System

**Software Design and Analysis (SDA) — Assignment 5**  
**Student:** Abdul Raheem  
**Registration Number:** 23P-0591  
**Program:** BS (CS 9A), FAST NUCES Peshawar, Fall 2026  

## Overview

This project continues the **Hospital Appointment System** from Assignments 1–4. In Assignment 5, the service layer is refactored using **SOLID principles (SRP, OCP, DIP)** and the console menu is replaced with a **5-screen Java Swing desktop GUI** using only standard JDK classes and zero external dependencies.

## Video Demonstration

- **Google Drive Demo Video (1080p, 1m 48s):** [Watch Demo.mp4 on Google Drive](https://drive.google.com/file/d/19SPvtpKD45bzkohAk9H-ZmP4YUFl_54i/view?usp=sharing)

## Key Features

- **UC-02 Search Doctor Availability:** Filter doctors and open slots by specialty, clinic location, and date in a `JTable`.
- **UC-01 Book Appointment & UC-07 Payment Simulation:** Select a slot, enter patient & chief complaint details, simulate deposit authorization (`approve` / `decline`), generate a QR pass token, and dispatch multi-channel notifications.
- **UC-04 Cancel or Reschedule Appointment:** Cancel confirmed bookings under the **24-hour notice policy** (`>= 24h` = 100% refund; `< 24h` = 50% refund) or reschedule to another open slot with the same doctor.
- **UC-05 Receptionist QR Check-In:** Validate QR pass tokens and update appointment status to `CHECKED_IN`.
- **UC-03 Manage Doctor Schedule:** Update doctor weekly consultation hours and blackout dates.
- **UC-08 Utilization Report & Audit Log:** View active/cancelled appointment metrics, doctor workload, and audit trail entries.
- **Input Validation:** Meaningful `JOptionPane` error dialogs for empty fields, invalid numeric inputs, missing selections, and rule violations.

## SOLID Refactoring Summary

1. **SRP (Single Responsibility Principle):** Extracted 24-hour refund math into `CancellationPolicy` and notification routing into `NotificationDispatcher`, keeping `AppointmentMgr` focused on workflow coordination and `hospital.ui` free of business logic.
2. **OCP (Open/Closed Principle):** Added abstract `resolveRecipient(Patient)` to `NotificationChannel`, eliminating `"SMS"` type-branching in `NotificationDispatcher`. Added `InAppNotification` without modifying `NotificationDispatcher` or `AppointmentMgr`.
3. **DIP (Dependency Inversion Principle):** Added six service interfaces for repositories, payment, audit, notifications, and patient lookup. `AppointmentMgr` receives its service abstractions through constructor injection; `ReportService` receives `AppointmentRepository` through its constructor, with implementations assembled in `Main.java`. `HospitalAdministrator` accepts `ReportService` and `AuditLogger` as method parameters.

## Package Structure & Classes

```text
src/
└── hospital/
    ├── main/
    │   └── Main.java                     # Composition root, sample seed data, Swing launcher
    ├── model/
    │   ├── User.java                     # Abstract base user (auth, contact, abstract permissions)
    │   ├── Patient.java                  # Patient domain model
    │   ├── Doctor.java                   # Doctor specialty, location, fee, schedule
    │   ├── ClinicReceptionist.java       # Receptionist QR check-in role
    │   ├── HospitalAdministrator.java    # Admin reporting & audit review role
    │   ├── Appointment.java              # Appointment lifecycle, QR token, deposit state
    │   ├── TimeSlot.java                 # Consultation slot state (OPEN, HELD, BOOKED)
    │   └── PaymentTransaction.java       # Simulated deposit & refund record
    ├── service/
    │   ├── AppointmentRepository.java    # DIP persistence interface
    │   ├── SlotRepository.java           # DIP slot/doctor lookup interface
    │   ├── PaymentProcessor.java         # DIP payment interface
    │   ├── AuditLogger.java              # DIP audit logging interface
    │   ├── NotificationService.java      # DIP notification dispatch interface
    │   ├── PatientRepository.java        # DIP patient directory interface
    │   ├── AppointmentMgr.java           # Core booking/cancel/reschedule/check-in coordinator
    │   ├── CancellationPolicy.java       # SRP 24-hour refund policy calculator
    │   ├── NotificationDispatcher.java   # SRP/OCP polymorphic notification dispatcher
    │   ├── ApptDB.java                   # Array-backed AppointmentRepository
    │   ├── SlotService.java              # Array-backed SlotRepository
    │   ├── PaymentService.java           # Simulated PaymentProcessor
    │   ├── AuditLog.java                 # Array-backed AuditLogger
    │   ├── PatientDirectory.java         # Array-backed PatientRepository
    │   ├── ReportService.java            # Clinic utilization & workload metrics
    │   ├── NotificationChannel.java      # Abstract notification channel
    │   ├── NotificationSender.java       # Send capability interface
    │   ├── SMSNotification.java          # Simulated SMS channel
    │   ├── EmailNotification.java        # Simulated Email channel
    │   └── InAppNotification.java        # Simulated In-App channel (OCP extension)
    └── ui/
        ├── UITheme.java                  # Hospital color palette, fonts & styling helpers
        ├── HospitalAppFrame.java         # Main JFrame hosting the 5-tab JTabbedPane
        ├── DashboardPanel.java           # Screen 1: Home / Dashboard
        ├── DoctorSearchPanel.java        # Screen 2: Doctor Search (UC-02)
        ├── BookAppointmentPanel.java     # Screen 3: Book Appointment (UC-01)
        ├── ManageAppointmentsPanel.java  # Screen 4: Manage Appointments (UC-04)
        └── AdminCheckInPanel.java        # Screen 5: QR Check-In, Schedule & Reports
```

## JDK Requirements & Running the Application

- **JDK:** Standard Java Development Kit **JDK 17 or JDK 21** (verified on OpenJDK 21.0.12.1 LTS). No external libraries required.

### Compile and Run from Command Line

```bash
javac -d build src/hospital/model/*.java src/hospital/service/*.java src/hospital/ui/*.java src/hospital/main/*.java
java -cp build hospital.main.Main
```

### Run Acceptance Tests (GitHub Repository Only)

The automated acceptance suite (`tests/hospital/tests/AcceptanceTest.java`) is maintained in the GitHub repository (excluded from the clean submission ZIP):

```bash
javac -cp build -d build tests/hospital/tests/AcceptanceTest.java
java -cp build hospital.tests.AcceptanceTest
```

### Open and Run in Eclipse IDE

1. Open **Eclipse IDE for Java Developers**.
2. Select **File > Import > General > Existing Projects into Workspace**.
3. Browse to the repository root directory (`SDA_Assignment_4`) and click **Finish**.
4. Right-click `src/hospital/main/Main.java` and choose **Run As > Java Application**.

## GUI Screenshots

### 1. Home / Dashboard
![Dashboard](https://raw.githubusercontent.com/AbdulRaheem2004/SDA_Assignment_4/main/docs/screenshots/01_dashboard.png)

### 2. Doctor Availability Search (UC-02)
![Doctor Search](https://raw.githubusercontent.com/AbdulRaheem2004/SDA_Assignment_4/main/docs/screenshots/02_doctor_search.png)

### 3. Appointment Booking Confirmation (UC-01)
![Booking Confirmation](https://raw.githubusercontent.com/AbdulRaheem2004/SDA_Assignment_4/main/docs/screenshots/04_booking_success.png)

### 4. Appointment Cancellation & 24h Refund Policy (UC-04)
![Cancellation Confirmation](https://raw.githubusercontent.com/AbdulRaheem2004/SDA_Assignment_4/main/docs/screenshots/06_cancel_success.png)
