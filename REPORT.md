# Hostel Accommodation Allocation System: Project Report

## 1. Overview
Hostel rooms are currently allotted from paper applications, disputes over fairness are common, and maintenance and
visitor records live in notebooks. This Java Swing application replaces those with one system in which:

* students apply online (details, preferences, supporting document);
* the hostel office defines eligibility criteria and a merit rule; the system produces a **ranked draft**;
* the **warden reviews and approves** the draft before anything is published;
* allotted students see their room and **pay dues**;
* residents **report and track maintenance** problems;
* guards **log visitors and late entries**;
* wardens see **occupancy and outstanding-dues reports**.

## 2. Main features and where the CRUD operations are
| Tab | Create | Read | Update | Delete |
|---|---|---|---|---|
| Applications (main entity) | Submit application | Table of applicants | Edit selected applicant | Delete (frees the bed) |
| Allocation | Generate draft ranking | Ranked table with score, room, remark | Approve and publish (changes status/rooms) | n/a |
| Dues & Payment | n/a | Dues table | Pay online | n/a |
| Maintenance | Report problem | Track list | Change category/description/status | Delete request |
| Visitors | Log entry | Visitor/late-entry list | Mark exit | Delete record |
| Reports | n/a | Occupancy and dues reports | n/a | n/a |

## 3. Architecture and design decisions (SOLID)
Four layers; the design follows the five SOLID principles from the course (Lectures 11-12).

| Package | Responsibility |
|---|---|
| `hostel.model` | Data classes: `Applicant`, `Room`, `MaintenanceRequest`, `VisitorEntry` |
| `hostel.repo` | `ReadOnlyRepository<T>` and `Repository<T>` interfaces, `InMemoryRepository<T>` implementation |
| `hostel.service` | Rules: `AllocationService`, `PaymentService`, `AllocationRule`, `EligibilityRule`, `Validator` |
| `hostel.ui` | Swing screens; contain no business rules |
| `hostel.AppContext` | Composition root: creates the concrete objects and injects them |

| Principle | Where it is visible in the code |
|---|---|
| **S**ingle Responsibility | `AllocationService` only ranks and assigns beds; dues moved to `PaymentService`; eligibility to `CgpaDistanceRule`; input checks to `Validator`; storage to the repository. Each class has one reason to change. |
| **O**pen/Closed | New merit formula = new class implementing `AllocationRule`; new eligibility policy = new class implementing `EligibilityRule`. `AllocationService` is not edited. |
| **L**iskov Substitution | `InMemoryRepository` can be replaced by any other `Repository` (e.g. a database one), and any `AllocationRule`/`EligibilityRule` can replace the defaults, without breaking the services or screens. |
| **I**nterface Segregation | `ReadOnlyRepository` holds only the read methods. `ReportPanel`, `PaymentPanel` and the applicant lookup in `VisitorPanel` receive only that, so they cannot modify data. Writing screens get `Repository`. |
| **D**ependency Inversion / Injection | Services and panels depend on interfaces and receive them through their constructors (`new AllocationService(applicants, rooms, meritRule, eligibility)`). Only `AppContext` names concrete classes. Panels receive only what they need, not the whole context. |

Other decisions tied to the problem statement:
* **Consistent, fair allocation:** everyone is ranked by the same score; ties go to the earlier application. The draft changes nothing until the warden approves, so disputes can be answered from the ranked list.
* **Privacy:** `Session.protect()` masks CNIC and phone for all roles except the warden; tabs are enabled by role.
* **Many applicants at once:** repository methods are `synchronized`.
* **Less duplicated UI code:** `UiUtil` builds forms, buttons and table selection, and shows validation errors in one place, so panels contain no repeated try/catch or layout code.

## 4. Input validation (all in `Validator`)
| Field | Rule |
|---|---|
| Name | 3-50 letters, no digits |
| CNIC | exactly 13 digits (dashes allowed) |
| Email | valid format |
| Phone | `03XXXXXXXXX` |
| Date of birth | **strict real date**, so `45/02/2000` and `30/02/2000` are rejected; age 16-40 |
| CGPA | number 0-4 |
| Distance | number 0-2000 |
| Document | required; must be PDF/JPG/PNG |
| Payment | > 0 and not above outstanding dues |
| Maintenance | room must have a resident; description at least 10 characters |
| Visitor entry | real date/time, not in the future; resident must be selected |

Invalid input is never saved. Every bad field is **outlined in magenta** at once, the first problem is explained in a magenta bar at the bottom of the window, and the outline disappears as soon as the user starts correcting the field.

## 4b. Usability (UI/UX) features
* **Colourful layout:** dark sidebar with coloured icon badges (drawn in code), a gradient banner whose colour changes for each page, and white rounded "cards" for every form and table.
* **Clear feedback:** every bad field is outlined in magenta at once; messages appear in a green/magenta status bar instead of pop-ups. Delete and Approve still ask for confirmation.
* Hint text inside fields shows the expected format (e.g. `dd/MM/yyyy`).
* Colour-coded status pills in tables (ALLOCATED green, PENDING violet, WAITLISTED blue, REJECTED/LATE magenta), striped rows, and friendly text for empty tables.
* Live search box on the applicants, maintenance and visitor tables; sortable columns.
* Rounded gradient buttons: solid in the page colour for the main action, magenta for delete, outlined for secondary actions. Approve is disabled until a draft exists and for non-wardens.
* Allocation page shows the three steps and a draft summary; the dues page pre-fills the full outstanding amount.
* Reports page has gradient summary tiles (applicants, allotted, waitlisted, free beds, outstanding dues) and an occupancy bar.
* Role selector in the banner; sidebar pages a role may not use are greyed out with a tooltip.

## 5. How to run
Requires JDK 17+. `./run.sh` (Linux/Mac) or `run.bat` (Windows). Console tests of the logic: see `test/SmokeTest.java`
(compile against `out/` and run `java -cp out:testout SmokeTest`); 19 checks pass.

## 6. Limitations and future work
Data is in memory (resets on restart); a database (JDBC) would be added behind `Repository`. Login is simulated with a role selector; a real
system needs authentication, file upload storage, and a real payment gateway. Room/merit-rule editing is limited to criteria thresholds.

---

# Demo video script (3 minutes)
| Time | Show |
|---|---|
| 0:00-0:15 | Introduce the system and the problem; show the six tabs. |
| 0:15-1:00 | **Applications:** Create a student (show **Read** in table). Try DOB `45/02/2000` → error shown. Fix, submit. Select a row, **Update** CGPA. **Delete** a test row. |
| 1:00-1:35 | **Allocation:** change minimum CGPA, Apply criteria, *Generate ranking* (point at rank, score, ineligible reasons). Click *Approve & publish*. |
| 1:35-2:00 | **Dues:** pay part of a student's dues; try overpaying → error. |
| 2:00-2:25 | **Maintenance:** report a problem, then change status to IN_PROGRESS (update), delete one. |
| 2:25-2:45 | Switch role to **Guard**: only Visitors available, phone numbers masked. Log a visitor at 23:30 → flagged LATE; mark exit. |
| 2:45-3:00 | Role back to **Warden → Reports**: occupancy and dues. Close with the design decisions (Strategy, Repository, privacy). |

---

# Viva cheat-sheet
* **Why interfaces for rules?** `AllocationService` depends on `AllocationRule` and `EligibilityRule`, so rules can be added without editing it (OCP, DIP).
* **Why split `ReadOnlyRepository` from `Repository`?** ISP: report and lookup code should not depend on create/update/delete methods it never uses.
* **Where is dependency injection?** Constructors of the services and panels; `AppContext` is the only place with `new InMemoryRepository`.
* **Why a separate `PaymentService`?** Dues change for different reasons than allocation does (SRP).
* **Why a draft before approval?** The warden remains accountable; nothing changes until approval, and the same ranked list is what students can be shown during a dispute.
* **How is a strict date enforced?** `DateTimeFormatter` with `ResolverStyle.STRICT` and pattern `uuuu`, so invalid days are an exception and are shown as a message.
* **Tie-break?** Higher score first, then lower id (earlier submission).
* **What if beds change between draft and approval?** `approve()` re-checks `freeBeds()` and waitlists the applicant if the room is full.
