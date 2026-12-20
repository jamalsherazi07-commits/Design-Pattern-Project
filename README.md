<div align="center">

# Smart Campus Management System
### Software Architecture & Gang of Four (GoF) Design Patterns Implementation

[![Java](https://img.shields.io/badge/Java-17%20(OpenJDK%2017.0.18)-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](src/smartcampus/Main.java)
[![GoF Patterns](https://img.shields.io/badge/GoF%20Patterns-4%20(Creational%2C%20Structural%2C%20Behavioral)-1D4ED8?style=for-the-badge)](docs/DESIGN_REPORT.md)
[![Tests](https://img.shields.io/badge/Automated%20Tests-25%2F25%20Passing-0F766E?style=for-the-badge)](test/smartcampus/SmartCampusTestSuite.java)
[![SS-CASE-IT](https://img.shields.io/badge/SS--CASE--IT%20Islamabad-Fall%202026-0F172A?style=for-the-badge)](#team--collaboration)

**Sir Syed CASE Institute of Technology, Islamabad — Fall 2026**  
**Instructor:** Dr. Hameed Ullah Khan · **Maximum Marks:** 10 · **Due Date:** 11 January 2027

| Group Member | Roll / Registration No. | Assigned Architecture Scope |
| :--- | :--- | :--- |
| **Jamal Akbar Khan** | `2430-0205` | **Facade** (Integration) + **Factory Method** (Room Booking) + **Course Registration** |
| **Zulkifal Khan** | `2430-0071` | **Observer** (Event Bus) + **Strategy** (Notifications & Analytics) + **Automated Test Suite** |

</div>

---

## Table of Contents
- [Overview & Problem Scenario](#overview--problem-scenario)
- [GoF Design Patterns Architecture](#gof-design-patterns-architecture)
- [How the Patterns Interact](#how-the-patterns-interact)
- [UML Diagrams](#uml-diagrams)
- [Project Deliverables](#deliverables)
- [Repository Structure](#repository-structure)
- [Build, Test & Run](#build-test--run)
- [Verification Summary](#verification-summary)
- [Team & Collaboration](#team--collaboration)

---

## Overview & Problem Scenario

The **Smart Campus Management System** integrates four interdependent university operations into a cohesive, extensible Java 17 object-oriented architecture:

1. **Course Registration** — Students register for courses, drop courses, view sorted weekly schedules, and receive grades, with automatic seat-capacity limits and `TimeSlot` overlap detection.
2. **Notification System** — Students and staff receive alerts across **Email**, **SMS**, and **App Alerts**, supporting per-user channel preferences, runtime strategy overrides, and urgent multi-channel escalation.
3. **Room Booking System** — **Staff** book classrooms and laboratories with role-specific equipment/safety rules, while **Students** (and staff) reserve study rooms with a 2-hour cap and double-booking protection.
4. **Analytics Dashboard** — Maintains live operational snapshots to produce on-demand insights on **Course Popularity**, **Room Usage & Utilization**, and **Student Performance (GPA & Pass Rate)**.

---

## GoF Design Patterns Architecture

To avoid tight coupling and rigid conditional logic, the architecture employs **four Gang of Four (GoF) design patterns** across all three GoF classifications:

| Module | Functional Responsibilities | GoF Pattern(s) | Category | Core Classes |
| :--- | :--- | :--- | :--- | :--- |
| **System Gateway & 1. Course Registration** | Unified API, enrollment/drop, schedule conflict guard, grade recording | **Facade** + **Observer Subject** | Structural + Behavioral | [`SmartCampusFacade`](src/smartcampus/facade/SmartCampusFacade.java), [`CourseRegistrationService`](src/smartcampus/registration/CourseRegistrationService.java) |
| **2. Notification System** | Multi-channel alerts (`EMAIL`, `SMS`, `APP_ALERT`), runtime channel swap & urgent escalation | **Observer** + **Strategy** | Behavioral + Behavioral | [`NotificationService`](src/smartcampus/notification/NotificationService.java), [`NotificationStrategy`](src/smartcampus/notification/NotificationStrategy.java), `Email`/`SMS`/`AppAlertNotificationStrategy` |
| **3. Room Booking System** | Role-validated booking creation (`STAFF` vs `STUDENT`), clash prevention, cancellation | **Factory Method** + **Observer Subject** | Creational + Behavioral | [`RoomBookingCreator`](src/smartcampus/booking/RoomBookingCreator.java), [`RoomBooking`](src/smartcampus/booking/RoomBooking.java), [`RoomBookingService`](src/smartcampus/booking/RoomBookingService.java) |
| **4. Analytics Dashboard** | Live event tracking & swappable KPI report generation | **Observer** + **Strategy** | Behavioral + Behavioral | [`AnalyticsDashboard`](src/smartcampus/analytics/AnalyticsDashboard.java), [`AnalyticsReportStrategy`](src/smartcampus/analytics/AnalyticsReportStrategy.java), `CoursePopularity`/`RoomUsage`/`StudentPerformanceStrategy` |

---

## How the Patterns Interact

```text
Client (Main / TestSuite)
   │
   ▼  [1. FACADE] Unified entry point wires subsystems & listeners
SmartCampusFacade
   ├──► CourseRegistrationService ──┐
   │                                ├──► [3. OBSERVER] CampusEventPublisher.publish(CampusEvent)
   └──► RoomBookingService          │         │
           │                        │         ├──► NotificationService ──► [4A. STRATEGY] Email / SMS / AppAlert
           ▼  [2. FACTORY METHOD]   │         │
     RoomBookingCreator ────────────┘         └──► AnalyticsDashboard  ──► [4B. STRATEGY] Popularity / Usage / GPA
     (Classroom | Lab | StudyRoom)
```

1. **Top-Down Orchestration (Facade):** Callers interact solely with `SmartCampusFacade`, which instantiates subsystems, guarantees Observer registration, and keeps course/room metadata synchronized.
2. **Role-Enforced Instantiation (Factory Method):** `RoomBookingService` delegates creation to the concrete `RoomBookingCreator` matching `RoomType` (`ClassroomBookingCreator`, `LabBookingCreator`, `StudyRoomBookingCreator`), rejecting unauthorized requests (`SecurityException`) before instantiating specialized `RoomBooking` products.
3. **Reactive Decoupling (Observer):** Committed registrations, drops, grade updates, bookings, and cancellations broadcast immutable `CampusEvent` objects via `CampusEventPublisher` to all subscribed `CampusEventListener` instances.
4. **Runtime Algorithm Interchangeability (Strategy):** `NotificationService` selects channel strategies dynamically (and escalates urgent cancellations across primary + `APP_ALERT`), while `AnalyticsDashboard` switches reporting strategies cleanly over its live `AnalyticsSnapshot`.

---

## UML Diagrams

### Integrated UML Class Diagram
![Integrated UML Class Diagram](docs/diagrams/01_integrated_class_diagram.png)

<details>
<summary>View Sequence Diagrams & Architecture Ownership Diagram</summary>

#### Sequence Diagram 1 — Course Registration, Observer Broadcast & Analytics Update
![Course Registration Sequence Diagram](docs/diagrams/02_course_registration_sequence.png)

#### Sequence Diagram 2 — Room Booking (Factory Method), Role Security & Urgent Cancellation
![Room Booking Sequence Diagram](docs/diagrams/03_room_booking_sequence.png)

#### System Architecture & Two-Member Ownership Split
![Architecture and Team Ownership Diagram](docs/diagrams/04_architecture_and_team_ownership.png)

</details>

---

## Deliverables

| Deliverable | Description | File |
| :--- | :--- | :--- |
| **Formal Design Report (Word)** | Formatted academic report with cover page, justifications, UMLs, code & collaboration | [`docs/SmartCampus_Design_Report.docx`](docs/SmartCampus_Design_Report.docx) |
| **Technical Design Report (Markdown)** | Full Markdown architecture report with inline diagrams & Java excerpts | [`docs/DESIGN_REPORT.md`](docs/DESIGN_REPORT.md) |
| **Presentation Deck (PowerPoint)** | 12-slide presentation explaining rationale, integration, UMLs & speaker notes | [`docs/SmartCampus_Presentation.pptx`](docs/SmartCampus_Presentation.pptx) |
| **UML Diagrams** | 4 high-DPI PNG UML 2.5 diagrams (Class, 2 Sequence, Architecture/Team) | [`docs/diagrams/`](docs/diagrams/) |
| **Java Source & Tests** | 37 Java source & test files implementing all 4 modules and 4 GoF patterns | [`src/smartcampus/`](src/smartcampus/) & [`test/smartcampus/`](test/smartcampus/) |

---

## Repository Structure

```text
.
├── .gitignore
├── README.md
├── docs/
│   ├── DESIGN_REPORT.md
│   ├── SmartCampus_Design_Report.docx
│   ├── SmartCampus_Presentation.pptx
│   └── diagrams/
│       ├── 01_integrated_class_diagram.png
│       ├── 02_course_registration_sequence.png
│       ├── 03_room_booking_sequence.png
│       └── 04_architecture_and_team_ownership.png
├── src/smartcampus/
│   ├── Main.java
│   ├── model/          # User, UserRole, Course, Room, RoomType, TimeSlot
│   ├── observer/       # EventType, CampusEvent, CampusEventListener, CampusEventPublisher
│   ├── registration/   # CourseRegistrationService
│   ├── booking/        # RoomBooking & RoomBookingCreator hierarchies, RoomBookingService
│   ├── notification/   # NotificationService, NotificationStrategy & 3 ConcreteStrategies
│   ├── analytics/      # AnalyticsDashboard, AnalyticsSnapshot, AnalyticsReportStrategy & 3 ConcreteStrategies
│   └── facade/         # SmartCampusFacade
└── test/smartcampus/
    └── SmartCampusTestSuite.java
```

---

## Build, Test & Run

### Prerequisites
- **Java JDK 17+** (`javac` and `java` available on `PATH`)

### Windows (PowerShell)
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$srcFiles = Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -Xlint:all -d out $srcFiles
java -cp out smartcampus.SmartCampusTestSuite
java -cp out smartcampus.Main
```

### macOS / Linux (Bash)
```bash
mkdir -p out
javac -Xlint:all -d out $(find src test -name "*.java")
java -cp out smartcampus.SmartCampusTestSuite
java -cp out smartcampus.Main
```

---

## Verification Summary

Verified on **OpenJDK 17.0.18**:
- **Compilation:** All **37** `.java` source and test files compile cleanly with `javac -Xlint:all` (0 errors, 0 warnings).
- **Automated Test Suite (`SmartCampusTestSuite`):** **25 / 25 assertions passed** (`0 failed`), covering schedule clash detection, course capacity limits, Factory Method role enforcement (`SecurityException`), 2-hour study room cap, room double-booking protection, Observer broadcast delivery, runtime Notification Strategy overrides, urgent dual-channel escalation, and exact analytics metrics.
- **End-to-End Demo (`Main`):** Processed **13** `CampusEvent` broadcasts and dispatched **14** multi-channel notifications, producing live `CoursePopularityStrategy` (`SE-301` ranked #1 at 100.0% fill), `RoomUsageStrategy` (100.0% facility utilization across 3/3 rooms), and `StudentPerformanceStrategy` (overall GPA `3.78`, `100.0%` pass rate).

---

## Team & Collaboration

- **Jamal Akbar Khan (`2430-0205`)** — Owned **Creational & Structural Patterns** (`Factory Method` in `smartcampus.booking`, `Facade` in `smartcampus.facade`), `CourseRegistrationService`, `model.*`, and `Main`.
- **Zulkifal Khan (`2430-0071`)** — Owned **Behavioral Patterns** (`Observer` in `smartcampus.observer`, `Strategy` in `smartcampus.notification` and `smartcampus.analytics`) and `SmartCampusTestSuite`.
- **Coordination Workflow:** Jointly froze domain models and `CampusEventListener` interfaces upfront, worked on isolated parallel feature branches with stubbed dependencies, conducted cross-pattern peer reviews (role security vs. Observer decoupling), and validated 1-to-1 alignment between UML diagrams and compiled Java code.
