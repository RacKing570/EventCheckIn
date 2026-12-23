# EventCheckIn — Database Design

## 1. Entity Identification

| Entity | Purpose | Requirement IDs |
| --- | --- | --- |
| Event | Manage a roster, schedule, check-in status, and attendance totals. | FR-023–FR-042, FR-082–FR-085 |
| Registration | Keep participant details specific to each event and its retention period. | FR-043–FR-046, FR-096–FR-098 |
| Employee | Manage individual sign-ins, permissions, and contact details. | FR-001–FR-022 |
| Audit Log | Preserve employee activity for manager review. | FR-086–FR-093 |
| Pickup Log | Record who processed each pickup and when, including pickups later reversed. | FR-064–FR-075 |
| Reversal Log | Link each correction to the original pickup and authorizing manager. | FR-076–FR-081 |

Technical errors go to application log files so they remain available during database outages (FR-094, FR-095).

## 2. Entity Attributes

### 2.1 Attribute Dictionary

| Entity | Attribute | Description | PostgreSQL Data Type | Required? | Default |
| --- | --- | --- | --- | --- | --- |
| Event | `event_id` | Unique ID of event | `BIGINT` | Yes | Generated |
| Event | `name` | Name of event | `VARCHAR(255)` | Yes | None |
| Event | `description` | Description of the event | `VARCHAR(255)` | Yes | None |
| Event | `location` | Location of the event | `VARCHAR(255)` | Yes | None |
| Event | `creation_at` | Creation date of the event | `TIMESTAMPTZ` | Yes | None |
| Event | `start_at` | Start date of the event | `TIMESTAMPTZ` | Yes | None |
| Event | `end_at` | End date of the event | `TIMESTAMPTZ` | Yes | None |
| Event | `opened_at` | Opened date of the event | `TIMESTAMPTZ` | No | None |
| Event | `cancelled_at` | Cancelation date of the event | `TIMESTAMPTZ` | No | None |
| Event | `completion_at` | Completion date of the event | `TIMESTAMPTZ` | No | None |
| Event | `employee_id` | ID of employee that created the event | `BIGINT` | Yes | None |
| Event | `status` | Current status of the event | `VARCHAR(31)` | Yes | `'Upcoming'` |
| Registration | `registration_id` | Unique ID of the registrant | `BIGINT` | Yes | Generated |
| Registration | `imported_id` | ID imported from CSV | `VARCHAR(255)` | Yes | None |
| Registration | `first_name` | Participant first name | `VARCHAR(255)` | Yes | None |
| Registration | `last_name` | Participant last name | `VARCHAR(255)` | Yes | None |
| Registration | `phone` | Participant phone number | `VARCHAR(31)` | No | None |
| Registration | `email` | Participant email | `VARCHAR(255)` | Yes | None |
| Registration | `event_id` | ID of the associated event | `BIGINT` | Yes | None |
| Registration | `registration_at` | Registration's creation date | `DATE` | Yes | None |
| Registration | `ticket_type` | Registration's admission type | `VARCHAR(31)` | Yes | None |
| Registration | `created_at` | Date of registration creation in database | `TIMESTAMPTZ` | Yes | None |
| Employee | `employee_id` | Unique ID of the employee | `BIGINT` | Yes | Generated |
| Employee | `first_name` | Employee first name | `VARCHAR(255)` | Yes | None |
| Employee | `last_name` | Employee last name | `VARCHAR(255)` | Yes | None |
| Employee | `username` | Employee user name | `VARCHAR(255)` | Yes | None |
| Employee | `password_hash` | Employee password | `VARCHAR(255)` | Yes | None |
| Employee | `phone` | Employee phone number | `VARCHAR(31)` | No | None |
| Employee | `email` | Employee email | `VARCHAR(255)` | Yes | None |
| Employee | `role` | Employee role | `VARCHAR(15)` | Yes | `'Staff'` |
| Employee | `created_at` | Date of employee account creation | `TIMESTAMPTZ` | Yes | None |
| Employee | `deactivated_at` | Date of employee account deactivated | `TIMESTAMPTZ` | No | None |
| Employee | `account_status` | Status of employee account | `VARCHAR(31)` | Yes | `'Active'` |
| Employee | `must_change_password` | Whether the employee must change their password | `BOOLEAN` | Yes | `TRUE` |
| Audit Log | `audit_id` | Unique ID of log entry | `BIGINT` | Yes | Generated |
| Audit Log | `recorded_at` | Date of log entry | `TIMESTAMPTZ` | Yes | None |
| Audit Log | `reference_table` | Name of the referenced table | `VARCHAR(255)` | Yes | None |
| Audit Log | `reference_id` | ID of the referenced record | `BIGINT` | Yes | None |
| Audit Log | `employee_id` | ID of the employee who performed the action | `BIGINT` | Yes | None |
| Audit Log | `action` | Name of the action | `VARCHAR(255)` | Yes | None |
| Audit Log | `reason` | Reason for the action, if applicable | `VARCHAR(255)` | No | None |
| Audit Log | `approval_id` | Approving manager’s ID, if applicable | `BIGINT` | No | None |
| Pickup Log | `pickup_id` | Unique ID of pickup entry | `BIGINT` | Yes | Generated |
| Pickup Log | `picked_up_at` | Date of pickup | `TIMESTAMPTZ` | Yes | None |
| Pickup Log | `employee_id` | ID of the employee who completed the pickup | `BIGINT` | Yes | None |
| Pickup Log | `registration_id` | ID of correlated registration | `BIGINT` | Yes | None |
| Reversal Log | `reversal_id` | Unique ID of reversal entry | `BIGINT` | Yes | Generated |
| Reversal Log | `reversed_at` | Date and time the reversal was completed | `TIMESTAMPTZ` | Yes | None |
| Reversal Log | `manager_id` | ID of the manager who authorized the reversal | `BIGINT` | Yes | None |
| Reversal Log | `pickup_id` | ID of pickup | `BIGINT` | Yes | None |
| Reversal Log | `reason` | Reason for reversal | `VARCHAR(255)` | Yes | None |

### 2.2 Validation Rules

“Derived” marks a design choice inferred from the [requirements](requirements.md).

#### 2.2.1 Event

| Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- |
| `event_id` | `PRIMARY KEY` | FR-086, BR-010 |
| `name` | `NOT NULL`, NOT BLANK | FR-041, FR-042, FR-055, FR-086 |
| `description` | `NOT NULL`, NOT BLANK | FR-041, FR-042, FR-086 |
| `location` | `NOT NULL`, NOT BLANK | FR-041, FR-042, FR-086 |
| `creation_at` | `NOT NULL` | FR-086 |
| `start_at` | `NOT NULL`, later than creation date | FR-041, FR-086, BR-006 |
| `end_at` | `NOT NULL`, later than start date | FR-041, FR-042, FR-086 |
| `opened_at` | later than creation date | Derived — FR-028, FR-064 |
| `cancelled_at` | later than creation date | FR-033, FR-088 |
| `completion_at` | later than creation date | FR-029, FR-031, BR-007 |
| `employee_id` | `NOT NULL`, `FOREIGN KEY` | FR-086 |
| `status` | `NOT NULL`, `CHECK` [Upcoming, Active, Completed, Archived, Cancelled] | FR-026, FR-027, FR-028, FR-029, FR-031, FR-032, BR-011 |

#### 2.2.2 Registration

| Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- |
| `registration_id` | `PRIMARY KEY` | Derived — FR-089, FR-090, FR-092 |
| `imported_id` | `NOT NULL` | FR-047, FR-051, FR-059, BR-001, BR-009 |
| `first_name` | `NOT NULL`, NOT BLANK | FR-045, FR-047, FR-058, BR-002, NFR-013 |
| `last_name` | `NOT NULL`, NOT BLANK | FR-045, FR-047, FR-058, BR-002, NFR-013 |
| `phone` |  | FR-047, FR-061 |
| `email` | `NOT NULL`, must be an email | FR-047, FR-061, BR-002, NFR-013 |
| `event_id` | `NOT NULL`, `FOREIGN KEY` | FR-051, FR-063, FR-089, BR-001 |
| `registration_at` | `NOT NULL` | FR-045, FR-047, NFR-013 |
| `ticket_type` | `NOT NULL`, `CHECK` [General Admission, VIP, Staff] | FR-045, FR-047, NFR-013 |
| `created_at` | `NOT NULL` | Derived — FR-043, FR-092 |

#### 2.2.3 Employee

| Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- |
| `employee_id` | `PRIMARY KEY` | Derived — FR-012, FR-089, FR-091 |
| `first_name` | `NOT NULL`, NOT BLANK | FR-019 |
| `last_name` | `NOT NULL`, NOT BLANK | FR-019 |
| `username` | `NOT NULL`, `UNIQUE`, NOT BLANK | FR-001, FR-007, FR-019 |
| `password_hash` | `NOT NULL`, NOT BLANK | FR-001, FR-007, FR-017, FR-019 |
| `phone` |  | Derived — FR-018 |
| `email` | `NOT NULL`, must be an email | FR-018, FR-019 |
| `role` | `NOT NULL`, `CHECK` [Staff, Manager] | FR-006, FR-016, FR-019, BR-008 |
| `created_at` | `NOT NULL` | Derived — FR-012, FR-091 |
| `deactivated_at` | must be after created date | Derived — FR-014, FR-091 |
| `account_status` | `NOT NULL`, `CHECK` [Active, Deactivated] | FR-003, FR-013, FR-014, FR-019, BR-008 |
| `must_change_password` | `NOT NULL` | FR-002, FR-015 |

#### 2.2.4 Audit Log

| Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- |
| `audit_id` | `PRIMARY KEY` | Derived — FR-086, FR-091, FR-093 |
| `recorded_at` | `NOT NULL` | FR-086, FR-087, FR-088, FR-089, FR-090, FR-091, FR-092 |
| `reference_table` | `NOT NULL`, `CHECK` [Event, Registration, Employee] | Derived — FR-087, FR-089, FR-091 |
| `reference_id` | `NOT NULL`, pending design | Derived — FR-087, FR-089, FR-091, FR-092 |
| `employee_id` | `NOT NULL`, `FOREIGN KEY` | FR-087, FR-089, FR-090, FR-091, FR-092 |
| `action` | `NOT NULL` | Derived — FR-087, FR-091, FR-093 |
| `reason` |  | FR-033, FR-077, FR-088, FR-090 |
| `approval_id` | `FOREIGN KEY` | Derived — FR-076, FR-081, FR-090 |

#### 2.2.5 Pickup Log

| Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- |
| `pickup_id` | `PRIMARY KEY` | Derived — FR-081, FR-089 |
| `picked_up_at` | `NOT NULL` | FR-074, FR-081, FR-089 |
| `employee_id` | `NOT NULL`, `FOREIGN KEY` | FR-073, FR-081, FR-089 |
| `registration_id` | `NOT NULL`, `FOREIGN KEY` | FR-065, FR-071, FR-089, BR-003 |

#### 2.2.6 Reversal Log

| Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- |
| `reversal_id` | `PRIMARY KEY` | FR-081, FR-090 |
| `reversed_at` | `NOT NULL` | FR-081, FR-090 |
| `manager_id` | `NOT NULL`, `FOREIGN KEY` | FR-076, FR-081, FR-090 |
| `pickup_id` | `NOT NULL`, `UNIQUE`, `FOREIGN KEY` | Derived — FR-076, FR-081, BR-003 |
| `reason` | `NOT NULL`, NOT BLANK | FR-077, FR-081, FR-090 |

#### 2.2.7 Rules Involving Multiple Attributes

| Entity | Attribute(s) | Allowed Values or Constraint | Requirement IDs |
| --- | --- | --- | --- |
| Registration | `event_id`, `imported_id` | The pair must be unique. Different events may reuse the same imported ID. | BR-001, FR-051 |
| Event | `creation_at`, `start_at` | The scheduled start must follow creation. Under the full scheduling policy, the start may be at most 12 months after creation. The 12-month limit is deferred beyond the MVP. | Derived — FR-025, BR-006 |
| Event | `start_at`, `end_at` | The scheduled end must be later than the scheduled start. | Derived — FR-041, FR-042, FR-086 |
| Event | `creation_at`, `opened_at` | If recorded, check-in must open after event creation. | Derived — FR-027, FR-028 |
| Event | `opened_at`, `completion_at` | Completion requires a recorded opening time and must occur after check-in opens. | Derived — FR-028, FR-029 |
| Event | `creation_at`, `opened_at`, `cancelled_at` | Cancellation must occur after creation. If check-in opened, cancellation must also occur after opening. | Derived — FR-032, FR-033 |
| Event | `completion_at`, `cancelled_at` | At most one timestamp may be present. Both may be null. | Derived — FR-029, FR-032 |
| Employee | `created_at`, `deactivated_at` | If recorded, deactivation must occur after account creation. | Derived — FR-012, FR-014 |
| Employee | `account_status`, `deactivated_at` | Deactivated accounts require a deactivation timestamp. Active accounts require a null timestamp. Reactivation clears the timestamp while the audit log preserves the history. | Derived — FR-013, FR-014, FR-091 |

##### Event status and timestamp consistency

Cancelled events retain `opened_at` only if check-in had begun.

| `status` | `opened_at` | `completion_at` | `cancelled_at` | Requirement IDs |
| --- | --- | --- | --- | --- |
| Upcoming | NULL | NULL | NULL | FR-027 |
| Active | Required | NULL | NULL | FR-028, FR-064 |
| Completed | Required | Required | NULL | FR-029, FR-030 |
| Archived | Required | Required | NULL | FR-031, FR-040 |
| Cancelled | Optional | NULL | Required | FR-032, FR-033, FR-039 |

Archive events seven days after `completion_at`, regardless of the scheduled `end_at`. Preserve the original timestamps (FR-031, FR-099, BR-007).

#### 2.2.8 Application-Level Validation

See [release priorities](requirements.md#92-moscow-prioritization) for deferred features.

##### Access and account management

| Action | Condition | Expected Behavior | Requirement IDs |
| --- | --- | --- | --- |
| Sign in | Credentials are invalid | Keep the employee signed out and show the same error for an invalid username or password. | FR-007, FR-008, FR-009 |
| Sign in | Repeated failures trigger a delay | Allow another attempt after the delay. The threshold and duration remain open. | FR-011 |
| Use a temporary password | The employee signs in with a temporary password | Require a password change before granting access to other features. | FR-002, FR-015 |
| Access a protected action | The employee is signed out, has logged out, or lacks the required role | Deny access. Recheck current permissions even for previously opened pages. | FR-005, FR-006, FR-010 |
| Deactivate an account or change a role | The change would remove the last active manager | Reject the change and leave the account unchanged. | FR-020, FR-021, BR-008 |
| Deactivate an account | An authorized manager deactivates an eligible account | End active sessions, block access until reactivation, and retain activity history. | FR-003, FR-004, FR-014, FR-022 |
| Create an employee account | Required fields are missing or the username is taken | Reject creation until all required values are supplied and the username is unique. | FR-012, FR-019 |
| Manage an account | An employee edits their own profile or attempts an administrative change | Allow personal password and contact updates. Restrict account administration, password resets for others, and role changes to managers. | FR-006, FR-012, FR-013, FR-014, FR-015, FR-016, FR-017, FR-018 |

##### Event lifecycle

| Action | Condition | Expected Behavior | Requirement IDs |
| --- | --- | --- | --- |
| Manage an event | A staff member attempts to create, edit, open, close, or cancel an event | Deny the action and preserve the event’s current state. | FR-006, FR-027, FR-028, FR-029, FR-032, FR-041, FR-042 |
| Edit event details | A manager edits an Upcoming or Active event | Allow only the fields listed for that status. Never change the event ID or change the start time after opening. | FR-041, FR-042, BR-010, BR-011 |
| Open check-in | A manager requests opening | Allow only Upcoming events to become Active. | FR-028, FR-064 |
| Close check-in | A manager requests closure | Require an Active event and confirmation. Record completion, stop pickups, and start the seven-day correction window. | FR-023, FR-029, FR-030, BR-007 |
| Cancel an event | A manager requests cancellation | Require Upcoming or Active status, a reason, and confirmation. Record the manager and time, preserve records, and immediately block pickups, imports, and edits. | FR-032, FR-033, FR-034, FR-035, FR-036, FR-037, FR-039, FR-088 |
| Correct event records | The event is Completed | Allow manager corrections and reversals only during the seven days following actual completion. Keep check-in closed. | FR-023, FR-024, BR-007 |
| Enforce read-only access | Seven days have elapsed since completion, or the event is already Archived or Cancelled | Archive eligible Completed events. Reject user edits even if automatic archival is still pending. | FR-031, FR-039, FR-040, FR-099 |

##### Registration and CSV imports

| Action | Condition | Expected Behavior | Requirement IDs |
| --- | --- | --- | --- |
| Manage registrations | A staff member attempts a manual registration, correction, or import | Deny the action. Only managers may perform these operations. | FR-006, FR-043, FR-044, FR-054 |
| Register a participant manually | A manager has verified a missing registration | Validate the fields against Section 5.5.1 of the requirements, enforce event-specific uniqueness, and record the manager and registration details. | FR-043, FR-045, FR-092, BR-001 |
| Correct participant details | A manager edits a registration during an allowed editing period | Allow corrections while preserving the registration ID. | FR-044, BR-009 |
| Validate CSV columns | A required column is missing | Reject the entire file, identify the missing columns, and leave existing records unchanged. | FR-047, FR-048, NFR-012 |
| Validate CSV event names | Any nonblank event name differs from the selected event | Before saving any rows, reject the whole file. Report the selected and conflicting names, row number, and zero imports. | FR-055, FR-056 |
| Compare event names | Flexible matching is enabled | Ignore case and surrounding spaces. The MVP may require an exact match. | FR-057 |
| Validate CSV rows | The file passes whole-file checks but a row lacks a required value | Skip the incomplete row and continue processing valid rows. A missing phone number alone is acceptable. | FR-047, FR-049, NFR-013 |
| Check for duplicates | A registration ID repeats within the selected event | Skip the duplicate, notify the manager, flag conflicting details, and preserve pickup status. Shared names or emails alone do not indicate duplicates. | FR-051, FR-052, FR-053, BR-001, BR-002 |
| Finish an import | Row processing is complete | Report successful and failed counts with row numbers and failure reasons. Record the import outcome. | FR-050, FR-093 |
| Find a participant | An employee searches by name or registration ID | Search only the selected event. Show matching records, include contact details for ambiguous names, and report when no match exists. | FR-058, FR-059, FR-060, FR-061, FR-062, FR-063 |

##### Pickups, reversals, and outages

| Action | Condition | Expected Behavior | Requirement IDs |
| --- | --- | --- | --- |
| Complete a pickup | The registration is missing, belongs to another event, or check-in is closed | Reject the pickup. Creating a registration or reversing a pickup does not reopen check-in. | FR-046, FR-063, FR-064, FR-071, FR-079 |
| Process competing pickups | Two employees or repeated clicks target the same eligible registration | Accept only the first successful request. Check eligibility and record the pickup in one transaction that prevents concurrent duplicates. Confirm success immediately. | FR-065, FR-071, FR-072, FR-089, BR-003 |
| Reject a duplicate pickup | A completed pickup has no authorized reversal | Reject the new attempt and display the original employee and pickup time. | FR-065, FR-073, FR-074, BR-003 |
| Reverse a pickup | The requester lacks manager access, the correction window has closed, or the pickup is missing or already reversed | Reject the reversal. Only an existing, unreversed pickup in an Active event or eligible Completed event may be reversed. | FR-024, FR-076, FR-079, BR-003, BR-007 |
| Confirm a reversal | An authorized manager requests an eligible reversal | Require a reason and confirmation. Record the reversal time in `reversed_at`, preserve the original `picked_up_at`, and update totals. Allow another pickup only if check-in is still open. | FR-077, FR-078, FR-079, FR-080, FR-081, FR-090 |
| Handle an outage | The application loses connectivity or the database becomes unavailable | Block pickups and unavailable operations. Explain the outage without technical details. Attempt database reconnection and log technical errors. | FR-066, FR-067, FR-068, FR-075, FR-094 |
| Recover an interrupted pickup | The connection fails before the outcome is known | Warn the employee that the outcome is unknown. Verify the saved status after reconnection before allowing a retry. | FR-069, FR-070 |

##### Reporting and retention

| Action | Condition | Expected Behavior | Requirement IDs |
| --- | --- | --- | --- |
| Export an event report | CSV exports are available in a later release | Require manager access, including for cancelled events. Retain read-only protections during export. | FR-038, FR-085, NFR-009 |
| Apply the retention policy | Three years have elapsed since the event | Remove personally identifiable participant data and preserve anonymous statistics. The duration of anonymous retention remains open. | FR-096, FR-097, FR-098, NFR-014, BR-004, BR-005 |

## 3. Entity Relationships

### 3.1 Relationship Definitions

| Entity A | Relationship Verb | Entity B | Business Meaning | Requirement IDs |
| --- | --- | --- | --- | --- |
| Employee | Creates | Event | Each event identifies the manager who created it. | FR-027, FR-086 |
| Registration | Belongs to | Event | Each registration belongs to one roster. The same imported ID may appear at another event. | FR-051, FR-063, BR-001 |
| Employee | Processes a pickup recorded in | Pickup Log | Each pickup identifies the employee who distributed the materials. | FR-071, FR-089 |
| Pickup Log | Records a pickup for | Registration | Each pickup applies to one registration. A later pickup requires an authorized reversal of the previous one. | FR-065, FR-089, BR-003 |
| Employee | Authorizes a reversal recorded in | Reversal Log | Each reversal identifies the manager who authorized it. | FR-076, FR-081, FR-090 |
| Reversal Log | Reverses a pickup recorded in | Pickup Log | Each reversal identifies the original pickup so its history survives the correction. | FR-079, FR-081, FR-090 |
| Employee | Performs an action recorded in | Audit Log | The entry identifies the employee who performed the action, such as editing an event or adding a registration. | FR-087, FR-091, FR-092 |
| Employee | Approves an action recorded in | Audit Log | When approval applies, the entry can identify the authorizing manager separately from the employee who performed the action. | Derived — FR-076, FR-081, FR-090 |
| Audit Log | Documents changes to | Event | An entry can identify the event that was created, edited, or cancelled. | FR-086, FR-087, FR-088 |
| Audit Log | Documents account changes to | Employee | An entry distinguishes the affected account from the employee who changed it. | FR-091 |
| Audit Log | Documents activity for | Registration | An entry can identify the registration affected by manual entry, pickup, or reversal. | FR-089, FR-090, FR-092 |

### 3.2 Associative Entities

| Relationship | Associative Entity | Relationship Attributes | Purpose |
| --- | --- | --- | --- |
| Employee ↔ Registration | Pickup Log | `employee_id` identifies who processed the pickup. `registration_id` identifies the registration. `picked_up_at` records when it happened. | Preserve each pickup separately so a later pickup never overwrites the original employee or timestamp. |

## 4. Primary and Foreign Keys

### 4.1 Candidate and Primary Keys

| Entity | Candidate Keys | Selected Primary Key | Reason |
| --- | --- | --- | --- |
| Event | `event_id` | `event_id` | Each event has a unique ID, even when events share a name. |
| Registration | `registration_id`, (`imported_id`, `event_id`) | `registration_id` | The internal ID identifies a registration. Reports use the imported ID together with the event ID. |
| Employee | `employee_id`, `username` | `employee_id` | Each employee has a unique ID. |
| Audit Log | `audit_id` | `audit_id` | Each audit entry has a unique ID. |
| Pickup Log | `pickup_id` | `pickup_id` | Each pickup has a unique ID. |
| Reversal Log | `reversal_id`, `pickup_id` | `reversal_id` | Each reversal has its own ID. |

### 4.2 Foreign Keys

| Entity | Foreign Key Column(s) | Referenced Entity | Referenced Column(s) | Nullable? |
| --- | --- | --- | --- | --- |
| Event | `employee_id` | Employee | `employee_id` | No |
| Registration | `event_id` | Event | `event_id` | No |
| Audit Log | `employee_id` | Employee | `employee_id` | No |
| Audit Log | `approval_id` | Employee | `employee_id` | Yes |
| Pickup Log | `employee_id` | Employee | `employee_id` | No |
| Pickup Log | `registration_id` | Registration | `registration_id` | No |
| Reversal Log | `manager_id` | Employee | `employee_id` | No |
| Reversal Log | `pickup_id` | Pickup Log | `pickup_id` | No |

### 4.3 Unique Constraints

| Entity | Unique Column(s) | Business Rule |
| --- | --- | --- |
| Employee | `username` | Each employee must have a unique username to support individual authentication and accountability. FR-019 |
| Reversal Log | `pickup_id` | Each pickup should have at most one linked reversal |
| Registration | `event_id`, `imported_id` | Each imported ID must be unique within its event (BR-001). |

### 4.4 Referential Actions

| Foreign Key | On Update | On Delete | Reason |
| --- | --- | --- | --- |
| `Event.employee_id` | `RESTRICT` | `RESTRICT` | Preserve the identity of the manager who created the event. |
| `Registration.event_id` | `RESTRICT` | `RESTRICT` | Keep each registration linked to the event that defines its roster and imported ID uniqueness. |
| `Audit Log.employee_id` | `RESTRICT` | `RESTRICT` | Preserve the identity of the employee who performed the recorded action. |
| `Audit Log.approval_id` | `RESTRICT` | `RESTRICT` | Approval is optional. When recorded, preserve the link to the approving manager. |
| `Pickup Log.employee_id` | `RESTRICT` | `RESTRICT` | Keep the employee who distributed the materials identifiable during a pickup dispute. |
| `Pickup Log.registration_id` | `RESTRICT` | `RESTRICT` | Keep each pickup linked to the registration whose pickup history it affects. |
| `Reversal Log.manager_id` | `RESTRICT` | `RESTRICT` | Preserve the identity of the manager who authorized the reversal. |
| `Reversal Log.pickup_id` | `RESTRICT` | `RESTRICT` | Keep each reversal linked to the original pickup so the correction can be verified. |

## 5. Cardinality

### 5.1 Cardinality and Optionality

| Relationship (A → B) | B per A (Min–Max) | A per B (Min–Max) | Relationship Type |
| --- | --- | --- | --- |
| Event → Registration | `0..*` | `1..1` | One-to-many |
| Employee → Event (creator) | `0..*` | `1..1` | One-to-many |
| Employee → Pickup Log (processor) | `0..*` | `1..1` | One-to-many |
| Registration → Pickup Log | `0..*` | `1..1` | One-to-many |
| Pickup Log → Reversal Log | `0..1` | `1..1` | One-to-one |
| Employee → Reversal Log (manager) | `0..*` | `1..1` | One-to-many |
| Employee → Audit Log (actor) | `0..*` | `1..1` | One-to-many |
| Employee → Audit Log (approver) | `0..*` | `0..1` | One-to-many |
| Event → Audit Log (target) | `0..*` | `0..1` | One-to-many |
| Employee → Audit Log (target) | `0..*` | `0..1` | One-to-many |
| Registration → Audit Log (target) | `0..*` | `0..1` | One-to-many |

A registration can have many historical pickups. Only one may remain unreversed, even during simultaneous requests (BR-003, FR-065).

Each audit entry targets exactly one event, employee, or registration. The minimum is zero for each individual target type.

### 5.2 Business Rule Checks

| Relationship | Example Scenario | Expected Outcome | Requirement IDs |
| --- | --- | --- | --- |
| Event → Registration | A manager creates an event before importing its roster. | Allow the event to have zero registrations. | FR-025, FR-027, FR-047 |
| Event → Registration | A registration refers to an event that does not exist. | Reject the registration. Each registration must belong to an existing event. | Derived — FR-047, FR-063, BR-001 |
| Event → Registration | Two events use the same imported registration ID. | Accept both registrations. Skip a repeat of that ID within either event during import. | FR-051, BR-001 |
| Employee → Event (creator) | One manager creates two events. | Allow both events and record the same creator on each. | FR-027, FR-086 |
| Employee → Event (creator) | An event has no creator. | Reject the event because the creator is required. | Derived — FR-086 |
| Employee → Pickup Log (processor) | A new employee has yet to process a pickup. | Allow the account to exist without any pickup records. | Derived — FR-012, FR-089 |
| Employee → Pickup Log (processor) | A pickup has no processing employee. | Reject the pickup because the responsible employee must be recorded. | FR-089 |
| Registration → Pickup Log | Two employees try to complete the first pickup for the same registration simultaneously. | Accept only the first successful request. Show the other employee who completed the pickup and when. | FR-065, FR-073, FR-074, BR-003 |
| Registration → Pickup Log | A manager reverses a pickup during active check-in. Another employee completes a replacement pickup. | Keep both pickup records. Count only the replacement toward completed pickups. | FR-079, FR-080, FR-081, BR-003 |
| Pickup Log → Reversal Log | A completed pickup has no reversal. | Allow the pickup to remain completed. | Derived — FR-071, BR-003 |
| Pickup Log → Reversal Log | A manager attempts a second reversal of the same pickup. | Reject the second reversal and preserve the first. | Derived — FR-081, BR-003 |
| Pickup Log → Reversal Log | A reversal references a nonexistent pickup. | Reject the reversal because it has no original pickup. | Derived — FR-081, FR-090 |
| Employee → Reversal Log (manager) | A manager reverses two different eligible pickups with a reason and confirmation for each. | Allow both reversals and record the manager on each. | FR-076, FR-077, FR-078, FR-090 |
| Employee → Reversal Log (manager) | A staff member without manager privileges requests a reversal. | Reject the request even though the employee ID is valid. | FR-006, FR-076 |
| Employee → Audit Log (actor) | An event edit has no employee identified as the editor. | Reject the incomplete audit entry. An approver cannot substitute for the actor. | FR-087 |
| Employee → Audit Log (approver) | An employee updates their own contact information without separate approval. | Record the actor and leave `approval_id` null. | Derived — FR-018, FR-091 |
| Event → Audit Log (target) | A manager creates an event and later changes its location. | Keep both entries linked to the same event. | FR-086, FR-087 |
| Employee → Audit Log (target) | A manager resets another employee’s password. | Identify the manager as the actor and the affected employee account as the target. | FR-015, FR-091 |
| Registration → Audit Log (target) | A manager manually adds a verified participant. | Link the audit entry to the new registration and record the manager as the actor. | FR-092 |
| Registration → Audit Log (target) | The target type is Registration, but the ID exists only in Event. | Reject the target because the ID must exist in the specified table. | Derived — FR-092 |

## 6. Database Normalization

### 6.1 Functional Dependencies

| Relation | Determinant(s) | Dependent Attributes |
| --- | --- | --- |
| Event | `event_id` | `name`, `description`, `location`, `creation_at`, `start_at`, `end_at`, `opened_at`, `cancelled_at`, `completion_at`, `employee_id`, `status` |
| Registration | `registration_id` | `imported_id`, `first_name`, `last_name`, `phone`, `email`, `event_id`, `registration_at`, `ticket_type`, `created_at` |
| Registration | `event_id`, `imported_id` | `registration_id`, `first_name`, `last_name`, `phone`, `email`, `registration_at`, `ticket_type`, `created_at` |
| Employee | `employee_id` | `first_name`, `last_name`, `username`, `password_hash`, `phone`, `email`, `role`, `created_at`, `deactivated_at`, `account_status`, `must_change_password` |
| Employee | `username` | `employee_id`, `first_name`, `last_name`, `password_hash`, `phone`, `email`, `role`, `created_at`, `deactivated_at`, `account_status`, `must_change_password` |
| Audit Log | `audit_id` | `recorded_at`, `reference_table`, `reference_id`, `employee_id`, `action`, `reason`, `approval_id` |
| Pickup Log | `pickup_id` | `picked_up_at`, `employee_id`, `registration_id` |
| Reversal Log | `reversal_id` | `reversed_at`, `manager_id`, `pickup_id`, `reason` |
| Reversal Log | `pickup_id` | `reversal_id`, `reversed_at`, `manager_id`, `reason` |

### 6.2 First Normal Form (1NF)

| Relation | Repeating Groups or Nonatomic Values | Resolution |
| --- | --- | --- |
| Event | A roster stored as a list of participants | Store each roster entry in Registration and link it by `event_id`. |
| Registration | Several pickup times in one field | Store one Pickup Log row per handoff. |
| Employee | A list of permissions in the employee record | Store one role per employee. The application applies the permissions for that role. |
| Audit Log | A list of changes in one entry | Record each action separately with its actor, time, and target. |
| Pickup Log | Repeated columns for the first, second, and later pickups | Give each pickup its own `pickup_id`, even when the employee and registration repeat. |
| Reversal Log | A list of corrections attached to a registration | Link each reversal to exactly one pickup and store one reason. |

### 6.3 Second Normal Form (2NF)

| Relation | Partial Dependencies | Resolution |
| --- | --- | --- |
| Registration | Event details such as location would depend on `event_id` alone, part of the composite candidate key. | Keep event details in Event. Store the participant details and ticket type supplied for this specific registration. Neither component alone identifies the registration. |
| Event, Employee, Audit Log, Pickup Log, Reversal Log | All candidate keys have one column, so there is no partial-key dependency. | Keep the current keys. Employee’s `username` and Reversal Log’s `pickup_id` are separate alternate keys. |

The pair (`employee_id`, `registration_id`) cannot identify a pickup. The same employee can process a replacement pickup after an authorized reversal. Each transaction needs its own identity.

### 6.4 Third Normal Form (3NF)

| Relation | Potential Transitive Dependency | Resolution |
| --- | --- | --- |
| Event | Event → creator → creator’s username | Store the creator’s `employee_id`. Look up the username in Employee. |
| Registration | Registration → event → scheduled start | Read the schedule from Event. Treat contact information as a snapshot supplied for this registration. |
| Employee | Employee → role → permission list | Keep the role on Employee and maintain the shared permission rules in the application. |
| Audit Log | Audit entry → actor → actor’s current contact details | Reference the actor and optional approver by ID. Keep the affected record separate from those roles. |
| Pickup Log | Pickup → registration → event | Obtain the event through Registration. This also identifies the event for pickup reporting (FR-089). |
| Reversal Log | Reversal → pickup → registration | Follow `pickup_id` to the original pickup for its registration, processor, and timestamp (FR-081). |

**Open decision.** `deactivated_at` determines `account_status` under the current two-state model. Derive the status from the timestamp or enforce the consistency rule in Section 2.2.7 if both fields remain.

### 6.5 Normalized Schema

| Table | Columns | Primary Key | Foreign Keys |
| --- | --- | --- | --- |
| Event | `event_id`, `name`, `description`, `location`, `creation_at`, `start_at`, `end_at`, `opened_at`, `cancelled_at`, `completion_at`, `employee_id`, `status` | `event_id` | `employee_id` → `Employee.employee_id` |
| Registration | `registration_id`, `imported_id`, `first_name`, `last_name`, `phone`, `email`, `event_id`, `registration_at`, `ticket_type`, `created_at` | `registration_id` | `event_id` → `Event.event_id` |
| Employee | `employee_id`, `first_name`, `last_name`, `username`, `password_hash`, `phone`, `email`, `role`, `created_at`, `deactivated_at`, `account_status`, `must_change_password` | `employee_id` | None |
| Audit Log | `audit_id`, `recorded_at`, `reference_table`, `reference_id`, `employee_id`, `action`, `reason`, `approval_id` | `audit_id` | `employee_id` → `Employee.employee_id`, `approval_id` → `Employee.employee_id` |
| Pickup Log | `pickup_id`, `picked_up_at`, `employee_id`, `registration_id` | `pickup_id` | `employee_id` → `Employee.employee_id`, `registration_id` → `Registration.registration_id` |
| Reversal Log | `reversal_id`, `reversed_at`, `manager_id`, `pickup_id`, `reason` | `reversal_id` | `manager_id` → `Employee.employee_id`, `pickup_id` → `Pickup Log.pickup_id` |

**Open decision.** A single foreign key cannot validate `reference_table` and `reference_id` across three target tables. The physical design must specify how to enforce this link.

## 7. Entity Relationship Diagrams

### 7.1 Conceptual ERD

[![Conceptual diagram of the six entities and their relationships](diagrams/conceptual-erd.drawio.png)](diagrams/conceptual-erd.drawio)

### 7.2 Logical ERD

[![Logical diagram showing attributes and keys](diagrams/logical-erd.drawio.png)](diagrams/logical-erd.drawio)

### 7.3 Physical ERD

[![Physical diagram showing PostgreSQL types, nullability, and defaults](diagrams/physical-erd.drawio.png)](diagrams/physical-erd.drawio)

### 7.4 Diagram Review

All three diagrams show six entities and 11 relationships. The logical and physical diagrams each list 51 attributes. The review below compares the design with the [software requirements](requirements.md).

**Pass** means the documented structure supports the stated requirement. **Partial** identifies an additional enforcement step or an unresolved design decision. These are design findings. Runtime behavior still needs testing.

| Requirement IDs | Tables and relationships | Validation result | Open question or next check |
| --- | --- | --- | --- |
| FR-019 | Employee | **Pass.** Required account fields and a unique `username` support individual accounts. The schema stores a password hash. | — |
| FR-003, FR-004, FR-006 | Employee | **Partial.** Role and account status identify permitted access. A status change alone cannot end an active session. | Verify that deactivation immediately blocks an employee already signed in at another station. |
| FR-020, FR-021, BR-008 | Employee | **Partial.** Protecting the last active manager requires checking multiple accounts together. | Test two simultaneous changes that would leave no active manager. |
| FR-031, FR-099, BR-007 | Event | **Partial.** `completion_at` starts the seven-day window. Cancellation requires an immediate editing lock. | Verify that edits stop at the deadline even if archival runs late. |
| BR-001, BR-002 | Event → Registration | **Pass.** The unique pair (`event_id`, `imported_id`) permits reuse across events. Names and email addresses may repeat. | — |
| FR-048, FR-049, FR-055 | Event → Registration | **Partial.** Required fields support row validation. File-wide errors must be detected before any rows are saved. | Test a mismatched event name on the last row and confirm that zero rows are imported. |
| FR-051, FR-052, FR-053 | Registration → Pickup Log | **Partial.** The composite key blocks duplicates. The importer must preserve existing registrations and pickup history while flagging conflicts. | Reimport a changed registration after pickup and verify that the original pickup remains intact. |
| FR-058, FR-059, FR-061, FR-063 | Event → Registration | **Pass.** The roster links names and imported IDs to an event. Email and optional phone details help distinguish matching names. | — |
| FR-089 | Employee → Pickup Log ← Registration | **Pass.** Each pickup records its employee, registration, and time. The registration identifies the event. | — |
| FR-065, BR-003 | Registration → Pickup Log → Reversal Log | **Partial.** Multiple historical pickups are valid. A unique registration key on the pickup table would also block legitimate replacements. | Choose a transaction strategy and verify that two simultaneous requests produce exactly one unreversed pickup. |
| FR-069, FR-070 | Pickup Log → Reversal Log | **Partial.** The saved history can establish whether an interrupted pickup succeeded. | Verify the current status after reconnecting before allowing a retry. |
| FR-081, FR-090 | Pickup Log → Reversal Log ← Employee | **Pass.** The required, unique `pickup_id` links at most one reversal to its original pickup. Both timestamps, the processor, the manager, and the reason remain available. | — |
| FR-080, FR-082, FR-083, FR-084 | Event → Registration → Pickup Log → Reversal Log | **Partial.** Live totals can be derived from registrations with unreversed pickups. | For one registration, verify completed counts of 0, 1, 0, and 1 after registration, pickup, reversal, and replacement pickup. |
| FR-087, FR-091, FR-092 | Employee → Audit Log → target record | **Partial.** Actor and approver have employee foreign keys. A single conventional foreign key cannot enforce all three target types. | Decide how to reject a target ID that exists only in a different table. |
| FR-096, FR-097, FR-098, BR-004, BR-005 | Event → Registration → Pickup Log | **Partial.** Required personal fields and restricted deletion of referenced registrations complicate removal of identifying data after three years. | Choose how to anonymize linked records or preserve aggregate totals before deletion. Verify that retained audit details cannot identify participants. |
