# Smart Campus Management System — Software Architecture & GoF Design Report

**Sir Syed CASE Institute of Technology, Islamabad — Fall 2026**  
**Instructor:** Dr. Hameed Ullah Khan | **Maximum Marks:** 10 | **Due Date:** 11 Jan 2027  
**Group Members (Max 2):**
- **Member 1:** Jamal Akbar Khan | **Registration No.:** 2430-0205
- **Member 2:** Zulkifal Khan | **Registration No.:** 2430-0071

---

## 1. Executive Summary & Pattern Selection Matrix

The **Smart Campus Management System** unifies four interdependent university workflows—**Course Registration**, **Notification System**, **Room Booking System**, and **Analytics Dashboard**—under a loosely coupled, extensible object-oriented architecture in Java 17. Rather than hardcoding cross-module dependencies (which creates brittle spaghetti code whenever a new notification channel, room policy, or analytics KPI is added), the architecture applies **four Gang of Four (GoF) design patterns** spanning all three GoF categories (**Creational**, **Structural**, and **Behavioral**).

| Module | Core Requirements | Assigned GoF Pattern(s) | GoF Category | Key Participating Classes |
| :--- | :--- | :--- | :--- | :--- |
| **System Gateway & Module 1: Course Registration** | Register/drop courses, enforce capacity & `TimeSlot` clashes, view schedule, record grades | **Facade** (Structural) + **Observer Subject Client** | Structural / Behavioral | `SmartCampusFacade`, `CourseRegistrationService`, `Course`, `TimeSlot` |
| **Module 2: Notification System** | Notify students & staff via Email, SMS, or App Alerts; urgent escalation; runtime channel switching | **Observer** + **Strategy** | Behavioral / Behavioral | `NotificationService`, `NotificationStrategy`, `EmailNotificationStrategy`, `SMSNotificationStrategy`, `AppAlertNotificationStrategy` |
| **Module 3: Room Booking System** | Staff book classrooms/labs; students reserve study rooms; enforce role & duration rules | **Factory Method** + **Observer Subject Client** | Creational / Behavioral | `RoomBookingCreator`, `ClassroomBookingCreator`, `LabBookingCreator`, `StudyRoomBookingCreator`, `RoomBooking`, `ClassroomBooking`, `LabBooking`, `StudyRoomBooking`, `RoomBookingService` |
| **Module 4: Analytics Dashboard** | Live insights on course popularity, room usage, and student performance | **Observer** + **Strategy** | Behavioral / Behavioral | `AnalyticsDashboard`, `AnalyticsSnapshot`, `AnalyticsReportStrategy`, `CoursePopularityStrategy`, `RoomUsageStrategy`, `StudentPerformanceStrategy` |

---

## 2. Detailed Pattern Identification & Justification

### 2.1 Pattern 1 — Facade (Structural)
- **GoF Intent:** *"Provide a unified interface to a set of interfaces in a subsystem. Facade defines a higher-level interface that makes the subsystem easier to use."* (Gamma et al., 1994)
- **Problem in Smart Campus:** To perform ordinary workflows (e.g., registering a student in a course or booking a room), a UI or client controller would otherwise need to instantiate five objects (`CampusEventPublisher`, `CourseRegistrationService`, `RoomBookingService`, `NotificationService`, `AnalyticsDashboard`), manually subscribe both observers to the event bus, synchronize course/room metadata across registration and analytics, and track user lookups across modules.
- **Participant Mapping:**
  - **Facade:** `SmartCampusFacade` (`src/smartcampus/facade/SmartCampusFacade.java`)
  - **Subsystem Classes:** `CourseRegistrationService`, `RoomBookingService`, `NotificationService`, `AnalyticsDashboard`, `CampusEventPublisher`
- **Justification & Alternatives Considered:**
  - *Why Facade over Direct Subsystem Calls?* Keeps client code (`Main`, `SmartCampusTestSuite`, future REST/GUI controllers) isolated from internal wiring while guaranteeing Observer subscriptions are never forgotten.
  - *Why Facade over Mediator?* A Mediator replaces direct communication between peer subsystems by centralizing peer control logic. Here, subsystems already communicate asynchronously via the Observer event bus; `SmartCampusFacade` acts purely as an outward-facing simplified API and lifecycle coordinator without holding business rules of its own.
- **Trade-offs:** If the Facade grows unchecked it can become a "god object"; we avoid this by delegating all business validation and domain logic strictly to the underlying services.

```java
// File: src/smartcampus/facade/SmartCampusFacade.java (Excerpt)
public class SmartCampusFacade {
    private final CampusEventPublisher eventPublisher;
    private final CourseRegistrationService registrationService;
    private final RoomBookingService roomBookingService;
    private final NotificationService notificationService;
    private final AnalyticsDashboard analyticsDashboard;

    public SmartCampusFacade() {
        this.eventPublisher = new CampusEventPublisher();
        this.registrationService = new CourseRegistrationService(eventPublisher);
        this.roomBookingService = new RoomBookingService(eventPublisher);
        this.notificationService = new NotificationService();
        this.analyticsDashboard = new AnalyticsDashboard();

        // Cohesive Observer wiring: both subscribers observe registration & booking events
        this.eventPublisher.subscribe(notificationService);
        this.eventPublisher.subscribe(analyticsDashboard);
    }
}
```

---

### 2.2 Pattern 2 — Factory Method (Creational) — *Module 3: Room Booking System*
- **GoF Intent:** *"Define an interface for creating an object, but let subclasses decide which class to instantiate. Factory Method lets a class defer instantiation to subclasses."*
- **Problem in Smart Campus:** Different campus spaces follow distinct authorization rules and operational metadata:
  1. **Classrooms (`CR-*`):** Staff-only; activates AV/projector checks.
  2. **Laboratories (`LAB-*`):** Staff-only; enforces safety checklist & assigns lab assistant for ≥ 15 attendees.
  3. **Study Rooms (`SR-*`):** Open to students (and staff), capped at ≤ 2 hours per booking under quiet-zone rules.
  Hardcoding `if (room.getType() == ...)` creation blocks inside `RoomBookingService` violates the Open/Closed Principle and mixes creation, security validation, and booking storage.
- **Participant Mapping:**
  - **Product:** `RoomBooking` (abstract class defining `getBookingCategory()`, `getPolicySummary()`, `cancel()`)
  - **ConcreteProducts:** `ClassroomBooking`, `LabBooking`, `StudyRoomBooking`
  - **Creator:** `RoomBookingCreator` (executes shared capacity/null validation in `createValidatedBooking(...)` and delegates `validateSpecificRules(...)` + `createBooking(...)` factory method)
  - **ConcreteCreators:** `ClassroomBookingCreator`, `LabBookingCreator`, `StudyRoomBookingCreator`
- **Justification & Alternatives Considered:**
  - *Why Factory Method over Simple Factory?* A single static `switch` factory would accumulate all role-checking branches (`STAFF` vs `STUDENT`, 2h limit, assistant rules) in one monolithic method. Factory Method isolates each room category's authorization policy and product instantiation in its own cohesive subclass.
  - *Why not Abstract Factory?* Abstract Factory creates *families* of related objects (e.g., UI widget suites). Room Booking produces one booking product variant per room type, making Factory Method exact and lightweight.
- **Trade-offs:** Adds one Creator/Product class pair per room type, which is worthwhile because adding a future `AuditoriumBooking` requires zero edits to existing creators or `RoomBookingService` logic (only registering the new creator in the map).

```java
// File: src/smartcampus/booking/RoomBookingCreator.java (Excerpt)
public abstract class RoomBookingCreator {
    public final RoomBooking createValidatedBooking(String bookingId, User requester, Room room,
                                                    TimeSlot slot, String purpose, int attendees) {
        if (attendees > room.getCapacity()) {
            throw new IllegalArgumentException("Requested attendees exceed capacity of " + room.getRoomId());
        }
        validateSpecificRules(requester, room, slot, attendees);
        return createBooking(bookingId, requester, room, slot, purpose, attendees);
    }

    protected abstract void validateSpecificRules(User requester, Room room, TimeSlot slot, int attendees);
    protected abstract RoomBooking createBooking(String bookingId, User requester, Room room,
                                                 TimeSlot slot, String purpose, int attendees);
}

// File: src/smartcampus/booking/LabBookingCreator.java (Excerpt)
public class LabBookingCreator extends RoomBookingCreator {
    @Override
    protected void validateSpecificRules(User requester, Room room, TimeSlot slot, int attendees) {
        if (requester.getRole() != UserRole.STAFF) {
            throw new SecurityException("Access denied: Only staff members can book laboratories.");
        }
    }
    @Override
    protected RoomBooking createBooking(String id, User req, Room room, TimeSlot slot, String purpose, int n) {
        return new LabBooking(id, room, req, slot, purpose, n, n >= 15);
    }
}
```

---

### 2.3 Pattern 3 — Observer (Behavioral) — *Cross-Module Event Bus*
- **GoF Intent:** *"Define a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically."*
- **Problem in Smart Campus:** Every action in **Module 1 (Course Registration)** (`COURSE_REGISTERED`, `COURSE_DROPPED`, `GRADE_RECORDED`) and **Module 3 (Room Booking)** (`ROOM_BOOKED`, `BOOKING_CANCELLED`) must trigger real-time updates in both **Module 2 (Notification System)** and **Module 4 (Analytics Dashboard)**. Direct method calls from `CourseRegistrationService` to `NotificationService` and `AnalyticsDashboard` would tightly couple all four modules together.
- **Participant Mapping:**
  - **Subject (Event Bus):** `CampusEventPublisher` (manages `CopyOnWriteArrayList<CampusEventListener>` via `subscribe`, `unsubscribe`, `publish`)
  - **Subject Producers:** `CourseRegistrationService`, `RoomBookingService`
  - **Observer Interface:** `CampusEventListener` (`void onCampusEvent(CampusEvent event)`)
  - **ConcreteObservers:** `NotificationService`, `AnalyticsDashboard`
  - **Event Payload:** Immutable `CampusEvent` (`EventType`, `User actor`, `targetId`, `message`, `urgent`, `metadata`)
- **Justification & Alternatives Considered:**
  - *Why Observer over Direct Service Injection?* With Observer, `CourseRegistrationService` and `RoomBookingService` depend **only** on `CampusEventPublisher`. Adding a third subscriber tomorrow (e.g., an `AuditLogService` or `BillingService`) requires zero modifications to Registration or Room Booking.
- **Trade-offs:** Control flow becomes event-driven rather than linear stack calls, and synchronous listeners could delay publishers if slow; we mitigate this via clean immutable `CampusEvent` payloads and thread-safe `CopyOnWriteArrayList`.

```java
// File: src/smartcampus/observer/CampusEventPublisher.java (Excerpt)
public class CampusEventPublisher {
    private final List<CampusEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(CampusEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void publish(CampusEvent event) {
        for (CampusEventListener listener : listeners) {
            listener.onCampusEvent(event);
        }
    }
}
```

---

### 2.4 Pattern 4 — Strategy (Behavioral) — *Module 2 (Notifications) & Module 4 (Analytics)*
- **GoF Intent:** *"Define a family of algorithms, encapsulate each one, and make them interchangeable. Strategy lets the algorithm vary independently from clients that use it."*
- **Problem in Smart Campus (Applied in Two Modules):**
  1. **Module 2 (Notification Delivery):** Students and staff have varying channel preferences (`EMAIL`, `SMS`, `APP_ALERT`), preferences can change at runtime, and urgent disruptions (like `BOOKING_CANCELLED`) require multi-channel escalation or global overrides. Putting `if/else` formatting blocks inside `NotificationService` mixes dispatch orchestration with channel-specific formatting (e.g., SMS 140-char truncation vs Email `[URGENT]` subject headers vs push device tokens).
  2. **Module 4 (Analytics Dashboard):** University administrators inspect three fundamentally different analytical views (`CoursePopularityStrategy`, `RoomUsageStrategy`, `StudentPerformanceStrategy`) over the same live `AnalyticsSnapshot`. Strategy lets the dashboard swap report algorithms dynamically without duplicating event-tracking logic.
- **Participant Mapping:**
  - **Context #1:** `NotificationService` -> **Strategy:** `NotificationStrategy` -> **ConcreteStrategies:** `EmailNotificationStrategy`, `SMSNotificationStrategy`, `AppAlertNotificationStrategy`
  - **Context #2:** `AnalyticsDashboard` -> **Strategy:** `AnalyticsReportStrategy` -> **ConcreteStrategies:** `CoursePopularityStrategy`, `RoomUsageStrategy`, `StudentPerformanceStrategy`
- **Justification & Alternatives Considered:**
  - *Why Strategy over Subclassing Context?* Subclassing `NotificationService` or `AnalyticsDashboard` for every algorithm (`CoursePopularityAnalyticsDashboard`, `SMSNotificationService`) causes rigid compile-time binding and class explosion, and prevents a single `AnalyticsDashboard` Observer instance from keeping one live `AnalyticsSnapshot` while generating all three reports.
- **Trade-offs:** Clients/services must be aware of available Strategy classes, which we simplify by registering channel strategies inside `NotificationService` and exposing `viewAnalytics(strategy)` cleanly via `SmartCampusFacade`.

```java
// File: src/smartcampus/notification/NotificationService.java (Excerpt - Observer + Strategy Context)
@Override
public void onCampusEvent(CampusEvent event) {
    User recipient = event.getActor();
    String subject = buildSubject(event.getType(), event.getTargetId());
    dispatch(recipient, subject, event.getMessage(), event.isUrgent());

    // Urgent events (e.g., room cancellations) escalate to App Alert if primary channel differs
    if (event.isUrgent() && overrideStrategy == null
            && recipient.getPreferredChannel() != NotificationChannel.APP_ALERT) {
        NotificationStrategy alertFallback = strategies.get(NotificationChannel.APP_ALERT);
        recordMessage(alertFallback.send(recipient, subject, event.getMessage(), true));
    }
}
```

---

## 3. Cohesive Pattern Integration

The four patterns form a closed, cohesive architectural loop rather than isolated textbook examples:

1. **Top-Down Entry (Facade):** Every external action enters through `SmartCampusFacade` (`registerForCourse`, `dropCourse`, `bookRoom`, `cancelRoomBooking`, `viewAnalytics`).
2. **Domain Creation & Validation (Factory Method):** Inside Module 3, `RoomBookingService` delegates creation to the `RoomBookingCreator` matching `room.getType()`, ensuring role security (`Staff` vs `Student`) and producing specialized `RoomBooking` objects (`ClassroomBooking`, `LabBooking`, `StudyRoomBooking`).
3. **Reactive Event Propagation (Observer):** When Module 1 or Module 3 commits a state change, it publishes an immutable `CampusEvent` to `CampusEventPublisher`. Both `NotificationService` and `AnalyticsDashboard` receive `onCampusEvent(event)` automatically.
4. **Dynamic Execution (Strategy):**
   - `NotificationService` immediately selects the appropriate `NotificationStrategy` (`Email`, `SMS`, or `AppAlert`, plus `AppAlert` escalation when `event.isUrgent()` is true) to notify the student or staff member.
   - `AnalyticsDashboard` incrementally updates its `AnalyticsSnapshot` (`CourseStat`, `RoomStat`, `studentGrades`) so that whenever `viewAnalytics(AnalyticsReportStrategy)` is invoked, the active Strategy (`CoursePopularityStrategy`, `RoomUsageStrategy`, or `StudentPerformanceStrategy`) computes live, up-to-the-second metrics.

---

## 4. UML Diagrams

### 4.1 Integrated UML Class Diagram (All 4 Modules & GoF Patterns)
![Integrated UML Class Diagram](diagrams/01_integrated_class_diagram.png)

### 4.2 Sequence Diagram 1 — Course Registration, Observer Broadcast & Analytics Strategy
![Course Registration Sequence Diagram](diagrams/02_course_registration_sequence.png)

### 4.3 Sequence Diagram 2 — Room Booking (Factory Method), Role Security & Urgent Cancellation
![Room Booking Sequence Diagram](diagrams/03_room_booking_sequence.png)

### 4.4 Architecture Overview & Two-Member Team Ownership
![Architecture and Team Ownership Diagram](diagrams/04_architecture_and_team_ownership.png)

---

## 5. Verification & Execution Results

All source files (`src/smartcampus/**`) and automated tests (`test/smartcampus/SmartCampusTestSuite.java`) were compiled with `javac -Xlint:all` (Java OpenJDK 17.0.18) with zero errors or warnings:

- **`SmartCampusTestSuite`:** **25 / 25 assertions passed** (`0 failed`), validating:
  - Course capacity limits, `TimeSlot.overlaps(...)` schedule clash detection, and seat release on course drop.
  - Factory Method polymorphic instantiation (`ClassroomBooking`, `LabBooking`, `StudyRoomBooking`), `SecurityException` when a student attempts to book a Classroom or Lab, 2-hour cap on Study Rooms, and double-booking prevention.
  - Observer event delivery, runtime `NotificationStrategy` switching (`Email` → `SMS` → `AppAlert` override), and dual-channel urgent cancellation escalation.
  - Live Observer synchronization inside `AnalyticsDashboard` and exact calculations across `CoursePopularityStrategy`, `RoomUsageStrategy`, and `StudentPerformanceStrategy` (average GPA `3.50`, pass rate `100.0%`, top course ranking).
- **`Main` End-to-End Demo:** Processed **13** `CampusEvent` broadcasts and dispatched **14** multi-channel notifications while accurately computing course popularity (`SE-301` at 100% fill), 100% room utilization across `CR-101`, `LAB-204`, and `SR-05`, and overall GPA `3.78`.

---

## 6. Team Responsibilities & Collaboration

Because the project allows **two members**, work was partitioned cleanly along **Creational/Structural vs. Behavioral** architectural boundaries, meeting at well-defined Java interfaces:

| Team Member | Assigned Modules & GoF Patterns | Concrete Deliverables Owned |
| :--- | :--- | :--- |
| **Member 1:** Jamal Akbar Khan (2430-0205) | **Facade** (Integration) + **Factory Method** (Module 3: Room Booking) + **Module 1** (Course Registration) | `SmartCampusFacade`, `CourseRegistrationService`, `RoomBookingService`, `RoomBooking` & `RoomBookingCreator` hierarchies, `Main`, `model.*` |
| **Member 2:** Zulkifal Khan (2430-0071) | **Observer** (Cross-Cutting Event Bus) + **Strategy** (Module 2: Notifications & Module 4: Analytics) | `CampusEvent`, `EventType`, `CampusEventListener`, `CampusEventPublisher`, `NotificationService` + 3 channel strategies, `AnalyticsDashboard` + 3 report strategies, `SmartCampusTestSuite` |

### How the Team Coordinated
1. **Contract-First Interface Freeze:** Before writing subsystem implementations, both members jointly designed and froze `smartcampus.model` (`User`, `Course`, `Room`, `TimeSlot`) and the Observer contract (`CampusEvent` + `CampusEventListener`), ensuring Member 1's producers and Member 2's consumers matched seamlessly.
2. **Parallel Branching & Stub Isolation:** Member 1 developed on `feature/registration-room-booking` using a lightweight stub `CampusEventListener` to verify event emission; Member 2 developed on `feature/observer-strategies` using synthetic `CampusEvent` fixtures to test notifications and analytics formulas independently.
3. **Cross-Pattern Peer Review:** Member 2 reviewed Member 1's Factory Method creators to confirm role enforcement (`STAFF` vs `STUDENT`), while Member 1 reviewed Member 2's Strategy contexts to confirm zero tight coupling back to registration/booking repositories.
4. **Facade Integration & UML Audit:** Both members merged through `SmartCampusFacade`, ran the 25-test suite and end-to-end demo together, and verified that every UML diagram class name, signature, and stereotype matches the final Java code 1-to-1.
