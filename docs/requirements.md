# EventCheckIn — Software Requirements Specification

| Document Information | Details |
| --- | --- |
| Author | Daniel Bake |
| Version | 1.0 |
| Status | Draft |

## Requirement Identifiers

| Prefix | Meaning |
| --- | --- |
| FR | Functional Requirement |
| NFR | Nonfunctional Requirement |
| BR | Business Rule |
| US | User Story |

---

## 1. Project Overview

EventCheckIn helps event staff find registrations and record material pickups across multiple check-in stations. Managers can monitor progress in real time. The goal is to reduce wait times and prevent duplicate pickups.

## 2. Problem Statement

Event managers use printed registration spreadsheets. When one station marks a pickup, other stations still see their original copies. Staff spend time finding records and may hand out materials twice. Managers struggle to track how many participants are still waiting.

### Current Challenges

- Inconsistent record keeping between stations
- Long wait times
- Difficulty monitoring event progress
- Duplicate pickups

## 3. Project Scope

### 3.1 In Scope

- CSV file imports
- Participant search
- Event check-in management
- Managing employee accounts
- CSV report exports
- Statistics dashboard
- Record keeping for event statistics
- Record keeping for employee actions
- Duplicate pickup prevention
- Duplicate registration prevention within each event
- Employee authentication and role-based permissions
- Event creation and management
- Pickup reversals
- Manual participant registration
- Event cancellation
- Multi-event support

### 3.2 Out of Scope

- Offline check-in functionality
- Payment processing
- Public-facing participant registration

## 4. User Roles

### 4.1 Staff

Staff sign in, search the selected event’s roster, verify participant details, record pickups, and view event statistics. They may change their own passwords and contact information. All administrative actions listed below are restricted to managers.

### 4.2 Manager

Managers have all staff permissions. They can also perform the following actions.

- Create, edit, open, close, and cancel events.
- Import rosters, manually register participants, and correct participant details.
- Reverse pickups and export reports.
- Create, deactivate, and reactivate accounts, reset passwords, and assign roles.

Managers cannot demote or deactivate the last active manager.

## 5. Functional Requirements

### 5.1 Authentication

| ID | Requirement |
| --- | --- |
| FR-001 | The system shall require an individual username and password for each employee. |
| FR-002 | The system shall require employees to replace temporary passwords before accessing other features. |
| FR-003 | The system shall reject sign-in attempts by deactivated employees until a manager reactivates their accounts. |
| FR-004 | The system shall end all active sessions immediately when an account is deactivated. |
| FR-005 | The system shall revoke access to newly restricted pages and actions when an employee’s role changes during a session. |
| FR-006 | The system shall enforce the employee’s current role permissions on every protected action. |
| FR-007 | The system shall sign in active employees who provide valid credentials. |
| FR-008 | The system shall keep employees signed out when authentication fails. |
| FR-009 | The system shall display “Sign-in failed. Check your username and password and try again.” for both invalid usernames and invalid passwords. |
| FR-010 | The system shall end the session on logout and require a new sign-in for protected access. |
| FR-011 | The system shall temporarily delay repeated failed sign-in attempts and allow employees to retry after the delay. |

### 5.2 Employee Account Management

| ID | Requirement |
| --- | --- |
| FR-012 | The system shall allow managers to create employee accounts. |
| FR-013 | The system shall allow managers to activate new accounts and reactivate disabled accounts. |
| FR-014 | The system shall allow managers to deactivate accounts while preserving the employees’ activity histories. |
| FR-015 | The system shall allow managers to reset employee passwords by issuing temporary passwords. |
| FR-016 | The system shall allow managers to assign or change employee roles. |
| FR-017 | The system shall allow employees to change their own passwords. |
| FR-018 | The system shall allow employees to update their own contact information. |
| FR-019 | The system shall require a first name, last name, unique username, email address, temporary password, role, and account status for each new account. |
| FR-020 | The system shall prevent deactivation of the last active manager. |
| FR-021 | The system shall prevent demotion of the last active manager. |
| FR-022 | The system shall deny deactivated accounts access to protected data and actions, including requests from previously opened pages. |

### 5.3 Event Management

| ID | Requirement |
| --- | --- |
| FR-023 | The system shall stop accepting pickups when check-in closes. |
| FR-024 | The system shall allow managers to correct discrepancies and reverse pickups during the seven days following event completion. |
| FR-025 | The system shall allow managers to create events up to 12 months in advance and edit them immediately. |
| FR-026 | The system shall assign each event exactly one status from Upcoming, Active, Completed, Archived, or Cancelled. |
| FR-027 | The system shall set a newly created event to Upcoming. |
| FR-028 | The system shall change an Upcoming event to Active when a manager opens check-in. |
| FR-029 | The system shall change an Active event to Completed when a manager confirms closure of check-in. |
| FR-030 | The system shall request confirmation from the manager before completing an event. |
| FR-031 | The system shall automatically archive a Completed event seven days after completion. |
| FR-032 | The system shall allow managers to cancel only Upcoming or Active events and set the status to Cancelled upon confirmation. |
| FR-033 | The system shall require a cancellation reason and record it with the manager’s identity and cancellation time. |
| FR-034 | The system shall request confirmation before cancelling an event. |
| FR-035 | The system shall prevent further pickups for cancelled events. |
| FR-036 | The system shall block registration imports for cancelled events. |
| FR-037 | The system shall preserve existing registrations and pickup history when an event is cancelled. |
| FR-038 | The system shall allow managers to export reports for cancelled events. |
| FR-039 | The system shall keep cancelled events read-only from the moment of cancellation. |
| FR-040 | The system shall keep archived events read-only. |
| FR-041 | The system shall allow managers to edit an Upcoming event’s name, location, description, start date and time, and end date and time. |
| FR-042 | The system shall allow managers to edit only the name, location, description, and end date and time of an Active event. |

### 5.4 Participant Registration

| ID | Requirement |
| --- | --- |
| FR-043 | The system shall allow managers to manually add participants after verifying their registration with the provider or confirmation email. |
| FR-044 | The system shall allow managers to correct participant details during permitted editing periods while keeping registration IDs unchanged. |
| FR-045 | The system shall validate manually entered registrations against the field rules in Section 5.5.1. |
| FR-046 | The system shall make a valid new registration eligible for pickup only while the event is Active. |

### 5.5 CSV Importing

| ID | Requirement |
| --- | --- |
| FR-047 | The system shall import registration data for the selected event using the CSV fields in Section 5.5.1. |
| FR-048 | The system shall reject a file missing any required column and identify the missing columns. |
| FR-049 | The system shall skip rows missing required values and continue processing valid rows, subject to FR-055. |
| FR-050 | The system shall report successful and failed row counts and identify the row number and reason for each failure. |
| FR-051 | The system shall skip duplicate registration IDs within the same event and notify the manager. |
| FR-052 | The system shall preserve existing pickup statuses during reimport. |
| FR-053 | The system shall flag conflicting registration details for manager review. |
| FR-054 | The system shall restrict CSV imports to managers. |
| FR-055 | The system shall reject the entire file before saving any rows if any nonblank event name differs from the selected event name. |
| FR-056 | The system shall report the selected event, conflicting event name, and affected row number and confirm that no registrations were imported. |
| FR-057 | The system shall ignore capitalization and leading or trailing spaces when comparing event names. |

#### 5.5.1 CSV Field Requirements

| Field | Required | Accepted values or restrictions |
| --- | --- | --- |
| Registration ID | Yes | Unique within an event |
| First Name | Yes |  |
| Last Name | Yes |  |
| Email Address | Yes |  |
| Phone Number | No |  |
| Event Name | Yes |  |
| Registration Date | Yes |  |
| Ticket Type | Yes | General Admission, VIP, or Staff |

### 5.6 Participant Search

| ID | Requirement |
| --- | --- |
| FR-058 | The system shall allow employees to search by first and last name. |
| FR-059 | The system shall allow employees to search by registration ID. |
| FR-060 | The system shall display the registrations matching the search. |
| FR-061 | The system shall display email addresses and available phone numbers to distinguish participants with matching names. |
| FR-062 | The system shall inform employees when no registrations match. |
| FR-063 | The system shall limit participant searches to the event selected by the employee. |

### 5.7 Check-In and Pickup Management

| ID | Requirement |
| --- | --- |
| FR-064 | The system shall enable pickups only while the event is Active. |
| FR-065 | The system shall accept only the first successfully processed request for an eligible registration and reject duplicate attempts, including simultaneous requests and double-clicks, until an authorized reversal. |
| FR-066 | The system shall block electronic pickups while the connection is lost. |
| FR-067 | The system shall disable database-dependent operations while the database is unavailable. |
| FR-068 | The system shall attempt to reconnect when the database becomes unavailable. |
| FR-069 | The system shall warn the employee that the outcome is unknown if the connection drops during a pickup. |
| FR-070 | The system shall verify the interrupted pickup’s status after reconnection before allowing another attempt. |
| FR-071 | The system shall allow staff and managers to complete a pickup only for an eligible registration in an Active event with no outstanding completed pickup. |
| FR-072 | The system shall immediately confirm a successful pickup to the employee. |
| FR-073 | The system shall inform the employee who completed the original pickup when rejecting a duplicate attempt. |
| FR-074 | The system shall display the original pickup time when rejecting a duplicate attempt. |
| FR-075 | The system shall explain outages in plain language without exposing technical details. |

### 5.8 Pickup Reversals

| ID | Requirement |
| --- | --- |
| FR-076 | The system shall allow only managers to reverse pickups during the permitted correction period or while check-in is open. |
| FR-077 | The system shall require a reason for each reversal. |
| FR-078 | The system shall require manager confirmation before completing a reversal. |
| FR-079 | The system shall clear the completed pickup status after reversal, allowing another pickup only while the event is Active. |
| FR-080 | The system shall update event statistics after a reversal. |
| FR-081 | The system shall preserve the original pickup time and employee alongside the reversal time, authorizing manager, and reason. |

### 5.9 Statistics and Reporting

| ID | Requirement |
| --- | --- |
| FR-082 | The system shall show employees the total number of registrations for the selected event. |
| FR-083 | The system shall show employees the number of registrations with completed pickups for the selected event. |
| FR-084 | The system shall show employees the number of remaining pickups for the selected event. |
| FR-085 | The system shall allow managers to export an updated CSV report after the event. |

### 5.10 Activity Logging

#### 5.10.1 Audit Logging
| ID | Requirement |
| --- | --- |
| FR-086 | The system shall log the event ID, name, location, description, scheduled start and end, creator, and creation time. |
| FR-087 | The system shall record the event ID, editor, and timestamp for each event change. |
| FR-088 | The system shall record the event ID, manager, timestamp, and reason for each cancellation. |
| FR-089 | The system shall record the event ID, registration ID, employee, and timestamp for each pickup. |
| FR-090 | The system shall record the event ID, registration ID, manager, timestamp, and reason for each reversal. |
| FR-091 | The system shall record the affected username, responsible manager or employee, and timestamp for account changes. |
| FR-092 | The system shall record the event ID, registration ID, manager, and timestamp for each manual registration. |
| FR-093 | The system shall record the outcome of each CSV import in the audit history. |

#### 5.10.2 Technical Error Logging
| ID | Requirement |
| --- | --- |
| FR-094 | The system shall log technical errors when the database is unavailable. |
| FR-095 | The system shall log technical details of failed CSV file or row imports for troubleshooting. |

### 5.11 Data Retention and Privacy

| ID | Requirement |
| --- | --- |
| FR-096 | The system shall retain event and registration records for three years after the event. |
| FR-097 | The system shall preserve anonymous event statistics for historical reporting after the three-year retention period. |
| FR-098 | The system shall remove personally identifiable participant information from retained records three years after the event. |
| FR-099 | The system shall prevent user edits seven days after completion or immediately upon cancellation. |

**Open questions**

- FR-011 — How many failed attempts trigger a delay, and how long should it last?
- FR-097 — How long should anonymous event statistics remain available?

## 6. Nonfunctional Requirements

| ID | Category | Requirement |
| --- | --- | --- |
| NFR-001 | Performance | The system shall return participant search results within two seconds. |
| NFR-002 | Performance | The system shall import a CSV file containing 10,000 registrations within 60 seconds. |
| NFR-003 | Performance | The system shall complete a pickup within two seconds. |
| NFR-004 | Performance | The system shall load event statistics within three seconds. |
| NFR-005 | Performance | The system shall export an event report within 30 seconds. |
| NFR-006 | Scalability | The system shall support 20 employees working simultaneously. |
| NFR-007 | Scalability | The system shall support at least 10,000 registration rows per CSV file, excluding the header. |
| NFR-008 | Security | The system shall require authentication before granting access to participant data. |
| NFR-009 | Security | The system shall restrict event report exports to authenticated managers. |
| NFR-010 | Security | The system shall restrict event editing to authenticated managers. |
| NFR-011 | Reliability | The system shall prevent pickup completion during a database outage and verify interrupted pickups before retry (FR-070). |
| NFR-012 | Data integrity | The system shall leave all registration records unchanged when a required CSV column is missing (FR-048). |
| NFR-013 | Data integrity | The system shall prevent storage of registrations missing mandatory field values (FR-045, FR-049). |
| NFR-014 | Privacy | The system shall remove personally identifiable participant data three years after the event (FR-096, FR-098). |
| NFR-015 | Scalability | The system shall support at least 10,000 registrations per event across multiple imports and manual entries. |

The 10,000-registration benchmarks specify required capacity. The client has not set hard limits for event size, file size, or row count.

## 7. Business Rules

| ID | Business Rule |
| --- | --- |
| BR-001 | Registration IDs must be unique within each event. |
| BR-002 | Multiple registrations may share a name or email address. |
| BR-003 | Each registration may have only one completed pickup unless a manager reverses it. |
| BR-004 | Event and registration records must be retained for three years after the event. |
| BR-005 | Anonymous event statistics must remain available after participant information is removed. The retention duration is open. |
| BR-006 | Managers may create events no more than 12 months in advance. |
| BR-007 | Managers may correct records for seven days after event completion. Cancelled events are read-only immediately. |
| BR-008 | The last active manager cannot be deactivated or demoted. |
| BR-009 | Registration IDs cannot be edited. |
| BR-010 | Event IDs cannot be edited. |
| BR-011 | Managers may edit event details only as permitted by the event status (FR-039 through FR-042). |

## 8. User Stories

| ID | User Story | Related Requirements |
| --- | --- | --- |
| US-001 | As a staff member, I want to search for participants by name so that I can quickly locate their records. | FR-058, FR-060, NFR-001 |
| US-002 | As a staff member, I want to search by registration ID so that I can locate the correct registration without relying on a name. | FR-059, FR-060, NFR-001 |
| US-003 | As a staff member, I want to verify participants by email or phone so that I can distinguish people who share a name. | FR-060, FR-061 |
| US-004 | As a staff member, I want to complete a pickup and receive immediate confirmation so that I can hand out materials once and keep the line moving. | FR-065, FR-071, FR-072, NFR-003 |
| US-005 | As a staff member, I want to update my password and contact details so that I can maintain my account without waiting for a manager. | FR-017, FR-018 |
| US-006 | As a manager, I want to activate a new employee account so that a new staff member can sign in for their first shift. | FR-012, FR-013, FR-019 |
| US-007 | As a manager, I want to create an event in advance so that I can prepare its roster before check-in opens. | FR-025, FR-027, BR-006 |
| US-008 | As a manager, I want to assign the manager role to an employee so that another authorized person can supervise check-in. | FR-016 |
| US-009 | As a manager, I want to export an event report to CSV so that I can reconcile registrations with completed pickups. | FR-085, NFR-005, NFR-009 |
| US-010 | As a manager, I want to reverse an incorrect pickup so that I can correct the event counts and preserve a record of the mistake. | FR-076, FR-077, FR-078, FR-079, FR-080, FR-081, BR-007 |

## 9. Requirements Prioritization

### 9.1 Minimum Viable Product (MVP)

The first release replaces printed spreadsheets with a shared event roster. Employees at multiple stations can search by name or registration ID, verify a participant’s identity, and record a pickup. This should shorten lines and prevent duplicate distribution. If two employees try to complete the same pickup, only the first successful request counts. Both employees receive immediate feedback.

Employees sign in with individual accounts. Staff and managers can view live event totals and complete pickups during active events. Only managers can administer employee accounts, create events, import rosters, add verified late registrations, open or close check-in, cancel events, and reverse mistakes. Each reversal requires a reason and confirmation. The system preserves the pickup history and updates the totals.

Managers can create events in the first release. Support for planning a full 12 months ahead can wait. The first release checks required CSV fields, rejects files for the wrong event, and prevents duplicate registrations within an event. More forgiving event-name matching can wait. Managers will use the dashboard for event totals until CSV reports are available.

### 9.2 MoSCoW Prioritization

These priorities apply to the first release. Where a requirement combines a core function with a later enhancement, the justification identifies the boundary.

| Letter | Priority | Release decision |
| --- | --- | --- |
| M | Must Have | Required before release. |
| S | Should Have | Important, with a temporary workaround. |
| C | Could Have | Include if time permits. |
| W | Won't Have | Deferred beyond this release. |

| ID | Requirement Summary | Priority | Justification |
| --- | --- | --- | --- |
| FR-001 | Individual employee sign-in credentials | M | Individual accounts link each pickup to the employee responsible. |
| FR-002 | Mandatory temporary password change | M | A temporary password must stop working once the employee chooses a private password. |
| FR-003 | Block sign-in for deactivated accounts | M | Limits access to approved accounts. |
| FR-004 | End active sessions immediately on deactivation | M | Deactivated employees must lose access even at an open station. |
| FR-005 | Revoke restricted access when roles change | M | A former manager must lose administrative access immediately. |
| FR-006 | Check permissions for every protected action | M | Role checks keep staff from performing manager-only actions. |
| FR-007 | Sign in active employees with valid credentials | M | Allows employees to access the system. |
| FR-008 | Keep employees signed out after authentication failure | M | Failed sign-ins must leave participant records inaccessible. |
| FR-009 | Use one error message for invalid usernames and passwords | M | Avoids revealing valid usernames. |
| FR-010 | Require sign-in again after logout | M | Protects access after logout. |
| FR-011 | Temporarily delay repeated failed sign-in attempts | S | The delay and retry thresholds still need agreement before rollout. |
| FR-012 | Manager creation of employee accounts | M | Allows new employees to use the system. |
| FR-013 | Activate new accounts or reactivate disabled accounts | M | New and returning staff need access before their shifts. |
| FR-014 | Deactivate accounts while preserving activity history | M | Managers need to remove access when an employee leaves. |
| FR-015 | Manager password resets using temporary passwords | M | Helps employees regain access. |
| FR-016 | Assign or change employee roles | M | Managers need to delegate supervision across shifts. |
| FR-017 | Employees can change their own passwords | M | Keeps employee passwords private from managers. |
| FR-018 | Employees can update their own contact details | C | Contact updates can wait because they do not affect check-in. |
| FR-019 | Require all account fields and a unique username | M | Ensures employee accounts are complete and usernames are unique. |
| FR-020 | Prevent deactivation of the last active manager | M | Prevents the loss of all administrative access. |
| FR-021 | Prevent demotion of the last active manager | M | Prevents the loss of all administrative access. |
| FR-022 | Block deactivated users even on previously opened pages | M | Blocks continued use of an open session after deactivation. |
| FR-023 | Stop pickups when check-in closes | M | Closing check-in must stop distribution without blocking reporting. |
| FR-024 | Allow manager corrections and reversals for seven days after completion | M | Allows managers to correct errors after the event. |
| FR-025 | Create events and edit them immediately | M | Managers need to create and edit events. The full 12-month planning window is deferred under BR-006. |
| FR-026 | Assign exactly one of five event statuses | M | Event status determines when staff may distribute materials or correct records. |
| FR-027 | Set new events to Upcoming | M | New events must stay closed while managers prepare the roster. |
| FR-028 | Open check-in to move an Upcoming event to Active | M | Managers need to start distribution when stations are ready. |
| FR-029 | Close check-in to move an Active event to Completed | M | Managers need to stop distribution when the event ends. |
| FR-030 | Require manager confirmation before completion | M | Confirmation helps prevent closing every station by mistake. |
| FR-031 | Archive events seven days after completion | M | Automatic archival enforces the seven-day correction window. |
| FR-032 | Allow cancellation of Upcoming or Active events only | M | Managers must be able to cancel before or during check-in. |
| FR-033 | Require a cancellation reason and record the manager and time | M | A recorded reason explains why distribution stopped. |
| FR-034 | Confirm cancellation before applying it | M | Prevents accidental cancellation. |
| FR-035 | Stop pickups for cancelled events | M | Prevents updates to a cancelled event. |
| FR-036 | Block registration imports for cancelled events | M | Prevents updates to a cancelled event. |
| FR-037 | Preserve registrations and pickup history after cancellation | M | Preserves cancelled event data. |
| FR-038 | Allow managers to export cancelled event reports | W | Cancelled-event reports will ship with CSV exports. |
| FR-039 | Make cancelled events immediately read-only | M | Protects cancelled event data. |
| FR-040 | Keep archived events read-only | M | Protects archived event data. |
| FR-041 | Allow edits to Upcoming event details and both scheduled times | M | Allows corrections when plans change or details were uncertain at creation. |
| FR-042 | Limit Active event edits to name, location, description, and end time | S | Managers can confirm details before opening and communicate later changes directly to staff. |
| FR-043 | Allow managers to add verified registrations manually | M | Allows managers to add registrations missing from an import. |
| FR-044 | Correct participant details without changing registration IDs | C | Managers can verify discrepancies against the original roster during the first release. |
| FR-045 | Validate manual registrations against CSV field rules | M | Prevents incomplete records. |
| FR-046 | Allow pickup for new registrations only during Active events | M | A new registration must not bypass the event’s check-in window. |
| FR-047 | Import roster fields for the selected event | M | Imports event data. |
| FR-048 | Reject files and identify missing required columns | M | Checks that the CSV file contains the required data. |
| FR-049 | Skip incomplete rows and continue processing valid rows | M | Checks that each row contains the required data. |
| FR-050 | Report import totals, failed row numbers, and reasons | M | Reports CSV import failures. |
| FR-051 | Skip duplicate registration IDs within an event and notify the manager | M | Prevents duplicate registrations. |
| FR-052 | Preserve pickup status during reimports | M | Prevents data loss. |
| FR-053 | Flag conflicting registration details for manager review | M | Helps verify the accuracy of CSV imports. |
| FR-054 | Restrict CSV imports to managers | M | Only managers may change the roster through a bulk import. |
| FR-055 | Reject the entire file for any nonblank event name mismatch | M | Checks that the CSV data matches the selected event. |
| FR-056 | Report conflicting event names, row number, and zero imports | M | Helps verify the accuracy of CSV imports. |
| FR-057 | Ignore case and surrounding spaces in event names | C | Managers can match the event name exactly until more flexible matching is available. |
| FR-058 | Search by first and last name | M | Allows registration searches by name. |
| FR-059 | Search by registration ID | M | Allows registration searches by ID. |
| FR-060 | Display matching registrations | M | Helps staff verify matching registrations. |
| FR-061 | Show contact details to distinguish duplicate names | M | Helps staff distinguish participants with the same name. |
| FR-062 | Notify employees when no registrations match | M | Distinguishes an empty result from a search error. |
| FR-063 | Limit searches to the selected event | M | Prevents check-in for the wrong event. |
| FR-064 | Enable pickups only for Active events | M | Staff must not distribute materials before opening or after closure. |
| FR-065 | Accept only the first successful pickup, including simultaneous attempts and double-clicks | M | Prevents duplicate pickups. |
| FR-066 | Block pickups during connection loss | M | Prevents duplicate pickups. |
| FR-067 | Disable database-dependent actions during outages | M | Prevents duplicate pickups and data loss. |
| FR-068 | Attempt database reconnection | M | Restores the connection. |
| FR-069 | Warn of unknown pickup outcome after interruption | M | Clarifies the outcome of an interrupted pickup. |
| FR-070 | Verify interrupted pickups before retrying | M | Prevents duplicate pickups. |
| FR-071 | Allow staff and managers to complete eligible pickups | M | Supports basic check-in operations. |
| FR-072 | Confirm successful pickups immediately | M | Helps prevent duplicate pickups. |
| FR-073 | Identify the original employee on duplicate pickup attempts | M | Staff need to know who handled a disputed pickup. |
| FR-074 | Show the original pickup time on duplicate attempts | M | Identifies a previous pickup to prevent duplicate distribution. |
| FR-075 | Explain outages without exposing technical details | S | Staff can follow an outage procedure if tailored messages are unavailable. |
| FR-076 | Restrict reversals to managers during check-in or the correction period | M | Only managers may authorize a second pickup after a mistake. |
| FR-077 | Require a reversal reason | M | Managers need a documented explanation for restoring eligibility. |
| FR-078 | Confirm reversals before processing | M | Confirmation helps prevent reopening a valid pickup accidentally. |
| FR-079 | Restore pickup eligibility after reversal only during Active events | M | A mistaken pickup must not permanently block the eligible participant. |
| FR-080 | Update event statistics after reversal | M | Counts must reflect corrections immediately. |
| FR-081 | Preserve original pickup and reversal details | M | Managers need both actions on record to resolve disputes. |
| FR-082 | Show total registrations per event | M | A registration total gives staff a baseline for attendance. |
| FR-083 | Show completed pickups per event | M | Staff need an accurate count of materials already distributed. |
| FR-084 | Show remaining pickups per event | M | Staff need to know how many pickups remain. |
| FR-085 | Allow managers to export updated post-event CSV reports | W | Managers can use live totals until post-event CSV reporting is available. |
| FR-086 | Log event creation details, creator, and time | S | Managers can keep a separate event setup record temporarily. |
| FR-087 | Log event edits, editor, and time | S | Managers can maintain a change log manually during the first release. |
| FR-088 | Log cancellations, manager, time, and reason | M | Managers must be able to explain who cancelled an event and why. |
| FR-089 | Log pickups by event, registration, employee, and time | M | Resolving duplicate attempts requires the original employee and pickup time. |
| FR-090 | Log reversals by event, registration, manager, time, and reason | M | Reversals must remain traceable to the authorizing manager. |
| FR-091 | Log account changes, affected user, actor, and time | S | Managers can record account changes separately while automated logging is pending. |
| FR-092 | Log manual registrations by event, registration, manager, and time | M | Late registrations must be traceable to the manager who verified them. |
| FR-093 | Record each CSV import outcome in the audit history | S | Managers can save import summaries manually. |
| FR-094 | Log database outage errors | S | Staff can report outages directly until technical logging is available. |
| FR-095 | Log technical details of failed CSV files and rows | S | Import summaries identify failed rows while detailed diagnostics are pending. |
| FR-096 | Retain event and registration records for three years | M | Managers need access to event records throughout the agreed three years. |
| FR-097 | Preserve anonymous statistics beyond three years | S | Historical comparisons can follow live event reporting. |
| FR-098 | Remove participant identifiers three years after the event | M | Participant information must be removed when the retention period expires. |
| FR-099 | Lock edits seven days after completion or immediately on cancellation | M | The seven-day correction window and immediate cancellation lock must apply at every station. |
| NFR-001 | Return search results within two seconds | M | Quick searches keep check-in lines moving. |
| NFR-002 | Import 10,000 registrations within 60 seconds | M | Managers need to load a full roster before stations open. |
| NFR-003 | Complete a pickup within two seconds | M | Slow confirmations delay distribution and encourage repeat submissions. |
| NFR-004 | Load event statistics within three seconds | M | Staff need current totals during busy periods. |
| NFR-005 | Export an event report within 30 seconds | W | The export speed target applies when CSV reporting ships. |
| NFR-006 | Support 20 concurrent employees | M | Multiple stations must use the roster concurrently. |
| NFR-007 | Support at least 10,000 registration rows per CSV, excluding the header | M | Managers need to load the largest expected roster in one file. |
| NFR-008 | Require authentication to access participant data | M | Participant details must stay private. |
| NFR-009 | Restrict report exports to authenticated managers | W | Exports are deferred. Manager authorization is mandatory when exports ship. |
| NFR-010 | Restrict event editing to authenticated managers | M | Only managers may alter event details. |
| NFR-011 | Block pickups during database outages and verify interrupted attempts before retry | M | Prevents duplicates. |
| NFR-012 | Leave registrations unchanged when required CSV columns are missing | M | Checks the accuracy of CSV data. |
| NFR-013 | Prevent storage of registrations missing mandatory values | M | Checks data accuracy. |
| NFR-014 | Remove personal participant data after three years | M | The privacy deadline applies even when historical statistics are retained. |
| NFR-015 | Support at least 10,000 registrations per event across all entry methods | M | Late registrations and supplemental imports must fit alongside the original roster. |
| BR-001 | Registration IDs must be unique within an event | M | Each pickup must identify one registration within its event. |
| BR-002 | Registrations may share names or email addresses | M | Families may share an email address across valid registrations. |
| BR-003 | One completed pickup per registration unless reversed by a manager | M | Prevents duplicates. |
| BR-004 | Three-year retention of event and registration records | M | The client requires three years of event history. |
| BR-005 | Keep anonymous statistics after personal data removal, duration undecided | S | Long-term comparisons can wait while the retention duration is confirmed. |
| BR-006 | Create events no more than 12 months in advance | W | Managers can prepare near-term events without a full year of advance planning. |
| BR-007 | Seven-day correction window after completion and immediate lock on cancellation | M | Managers need a defined deadline for correcting mistakes. |
| BR-008 | Protect the last active manager from demotion or deactivation | M | Prevent loss of access to the system. |
| BR-009 | Registration IDs cannot change | M | Changing identifiers could break links to pickup history. |
| BR-010 | Event IDs cannot change | M | Stable event IDs keep records associated with the correct event. |
| BR-011 | Event status determines which details managers may edit | M | Status restrictions protect closed records and prevent changes to an active event’s start time. |
| US-001 | Staff find participants quickly by name | M | Staff need a lookup method when participants do not know their IDs. |
| US-002 | Staff locate registrations by ID without relying on names | M | Allows registration searches by ID. |
| US-003 | Staff distinguish matching names using email or phone | M | Helps staff distinguish participants with the same name. |
| US-004 | Staff confirm pickups quickly and avoid duplicate handouts | M | Prevents duplicates. |
| US-005 | Staff maintain their own contact details and passwords | M | Password changes are essential. Contact updates can wait under FR-018. |
| US-006 | Managers activate new accounts for first-shift access | M | Managers need to prepare new staff for their first shift. |
| US-007 | Managers create events early to prepare rosters | M | Managers need an event before they can load its roster. |
| US-008 | Managers assign other managers to supervise check-in | M | Supervisors need to delegate manager duties across shifts. |
| US-009 | Managers export CSV reports to reconcile attendance and pickups | W | Managers can review live totals until CSV reporting ships. |
| US-010 | Managers reverse mistakes while preserving history and correcting counts | M | Managers need to correct errors without losing the original pickup record. |

## 10. Future Enhancements

| Enhancement | Business Benefit |
| --- | --- |
| QR code scanning | Shorten lines by helping staff find registrations faster. |
| Self-service check-in kiosks | Reduce the number of staff needed at check-in stations. |
| Automated email confirmations | Reduce the time staff spend sending confirmations. |
| Integration with external registration providers | Reduce the time spent setting up events and verifying registration data. |
| Mobile applications | Let staff check in participants away from fixed stations. |
| Offline check-in with synchronization | Help staff continue check-in during outages and reconcile records when connectivity returns. |
| CSV report exporting | Enable post-event reconciliation and reporting |
| Advanced event scheduling | Allow managers to prepare events up to 12 months in advance |