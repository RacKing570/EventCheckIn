# EventCheckIn client interview

**Engineer** — Daniel Bake  
**Client** — Event manager (role-play)

This record covers five rounds of questions from the engineer. The questions and answers have been lightly edited for readability. Instructor feedback and implementation advice are omitted. The interview records what the client requested. Release priorities are still open.

## Opening brief

**Client** — I manage events where hundreds of registered participants arrive to collect event materials. My staff uses printed spreadsheets to find participants and mark completed pickups. Lines get long, staff work from outdated copies, and we sometimes hand out materials twice. It's also hard to tell how many people have checked in.

Before each event, I receive a CSV file from our registration provider. I need a web application that lets staff import the roster, find participants, record pickups, and monitor progress. Several employees may work from different computers at once. It's especially important that two employees can't authorize the same pickup.

## Round 1 — People, data, and daily work

### 1. Registration data

**Engineer** — What information is provided in the CSV file?

**Client** — Our provider exports registration ID, first name, last name, email address, phone number, event name, registration date, and ticket type. Ticket types are General Admission, VIP, and Staff. Each registration has a unique ID. Families sometimes register together and share an email address.

### 2. Password protection

**Engineer** — Do users need password protection?

**Client** — Yes. Each employee should have an individual username and password. I want to keep participant information private and be able to identify who completed a pickup if there's a dispute.

### 3. Participant interaction

**Engineer** — Will customers use the application or need to provide information? If so, what?

**Client** — Participants won't use the application themselves. They'll tell staff their first and last name or registration ID. If two people have the same name, staff can verify their identity using an email address or phone number.

### 4. Additional functions

**Engineer** — Are there any other functions you need the software to perform?

**Client** — I want to see how many people registered, how many completed pickup, and how many remain. Record the date and time of each pickup and let managers reverse mistakes. After an event, we need an updated CSV report. We run multiple events throughout the year and want to keep historical records.

### 5. User roles

**Engineer** — Who else will use the site?

**Client** — We'll have staff and managers. Here's how I'd divide their responsibilities.

| Action | Staff | Manager |
| --- | :---: | :---: |
| Log in | Yes | Yes |
| Search for participants and view their information | Yes | Yes |
| Complete pickups | Yes | Yes |
| View event statistics | Yes | Yes |
| Reverse pickups | No | Yes |
| Import CSV files | No | Yes |
| Export reports | No | Yes |
| Create events | No | Yes |
| Manage staff accounts | No | Yes |

## Round 2 — Business rules and exceptions

### 6. Missing CSV data

**Engineer** — What should happen if a CSV file is missing data in some columns?

**Client** — Phone number is optional. The other seven fields are required. If an entire required column is missing, reject the file and explain why. If an individual row lacks a required value, skip that row and keep importing valid rows. Show the successful and failed counts, plus the row number and reason for each failure.

### 7. Duplicate registrations

**Engineer** — What happens if a participant has duplicate registrations?

**Client** — If the same registration ID appears again for the same event, skip the duplicate and notify the manager. Allow different IDs even if the names or email addresses match. The same person can attend multiple events. Reimporting a roster must never reset a pickup status.

### 8. Performance

**Engineer** — How fast does data retrieval need to be?

**Client** — Our largest events have about 10,000 participants. Up to 20 employees may work simultaneously. These are the longest acceptable wait times.

| Operation | Maximum time |
| --- | ---: |
| Find a participant | 2 seconds |
| Complete a pickup | 2 seconds |
| Load event statistics | 3 seconds |
| Import 10,000 registrations | 60 seconds |
| Export an event report | 30 seconds |

### 9. Reversing a mistake

**Engineer** — What happens if an employee makes a mistake and needs a reversal? What does that process look like?

**Client** — The employee tells a manager. Only a manager can reverse a pickup. The manager finds the participant, selects the reversal option, enters a reason, and confirms. The participant becomes eligible for pickup again and the event counts update.

Keep both actions on record for as long as we retain the event records. Include the original pickup time and employee, the authorizing manager, the reversal time, and the reason. Both timestamps should include the date.

### 10. Retention

**Engineer** — How long should data be stored?

**Client** — Keep event and participant records for three years after the event. Then remove personally identifiable participant information. Retain anonymous event statistics so we can compare attendance across years.

### 11. Editing after an event

**Engineer** — How long after an event should records be available to edit?

**Client** — Staff should lose pickup access when the event ends. Give managers seven days to correct discrepancies and reverse mistakes. After that, records are read-only and available for reporting. After three years, only anonymous historical statistics should remain.

### 12. Planning ahead

**Engineer** — How far in advance should events be available to edit?

**Client** — Managers should be able to create events up to 12 months ahead and edit them immediately. Pickups can begin only when a manager opens check-in. I initially envision four statuses.

| Status | What it means |
| --- | --- |
| Upcoming | Managers can prepare the event and import registrations. |
| Active | Staff can complete pickups. |
| Completed | The event has ended and managers can resolve discrepancies. |
| Archived | Event records are read-only. |

## Round 3 — Simultaneous requests, account management, and outages

### 13. Two employees attempting the same pickup

**Engineer** — If two employees attempt the same pickup, how should we decide whose request succeeds? How should we notify both employees?

**Client** — Accept the first request the system successfully processes, even if the other employee clicked first. Give both employees immediate feedback. Here's an example.

**Successful employee**

> Pickup successful. John Smith, registration ID 10482. Pickup time 10:32 AM.

**Other employee**

> Pickup already completed for John Smith by Sarah Johnson at 10:32 AM. Please contact a manager if you believe this is an error.

Never record two successful pickups for one registration without an authorized reversal between them. This also applies when an employee double-clicks the pickup button.

### 14. Account creation, maintenance, and deletion

**Engineer** — How should account creation, maintenance, and deletion work?

**Client** — Managers create employee accounts with a first and last name, unique username, email address, temporary password, role, and account status. Employees must change their temporary password at first login.

Both roles can change their own password and contact information. Only managers can create accounts, reset employee passwords, change roles, or disable and reactivate accounts.

Deactivate former employees immediately and preserve their accounts for pickup history. A manager cannot deactivate or demote the last active manager.

### 15. Cancellations and incorrect information

**Engineer** — What should happen if an event is cancelled or information is incorrect?

**Client** — Only managers can cancel an event. Require a reason and confirmation, record who cancelled it and when, and add a fifth status, **Cancelled**. Stop pickups and registration imports. Preserve existing records and allow managers to export registrations.

Managers can correct event details before the event begins. Once it's active, restrict certain changes. Record who made each change and when.

| Field | Editable while upcoming | Editable while active |
| --- | :---: | :---: |
| Event name, location, and description | Yes | Yes |
| Start date and time | Yes | No |
| End date and time | Yes | Yes |
| Event ID | No | No |

Managers may correct participant details during the permitted editing period. Registration IDs cannot be changed.

### 16. Late or missing registrations

**Engineer** — What if someone registers after the CSV import or arrives with a registration ID but is missing from the roster?

**Client** — Registration sometimes stays open until shortly before the event. We need two ways to handle this.

- **Updated CSV** — Managers can import another file. Add new registrations, skip existing IDs for that event, preserve pickup statuses, and flag conflicting information for manager review.
- **Manual entry** — If staff can't find a registration, they contact a manager. The manager checks the registration provider or confirmation email before entering the participant's details. Record which manager added the registration. The participant can then collect their materials.

Staff cannot bypass verification.

### 17. Internet and database outages

**Engineer** — What should happen if the internet fails or the database doesn't connect?

**Client** — Preventing duplicate pickups takes priority. If staff lose their connection to the application, stop electronic pickups until connectivity returns. Show a message like this one.

> Connection lost. Check-in services are temporarily unavailable. Please contact your event manager.

If the database is unavailable, disable operations that depend on it, try to reconnect, and log technical errors for troubleshooting. Give employees a plain-language explanation without exposing database details.

If the connection drops during a pickup, tell the employee the outcome is unknown. Once the connection returns, verify the current pickup status before allowing another attempt.

We don't need offline functionality for the initial release. We'll establish a separate emergency procedure for extended outages.

## Round 4 — Event status changes and CSV validation

### 18. Event status changes

**Engineer** — What triggers each event status?

**Client** — Sometimes our events run behind schedule, so managers need to control when check-in begins and ends. Ask the manager to confirm before completing or cancelling an event because both actions affect employee access.

| Current status | Trigger | New status |
| --- | --- | --- |
| No event yet | A manager creates the event. | Upcoming |
| Upcoming | A manager opens check-in. | Active |
| Active | A manager closes check-in and confirms completion. | Completed |
| Completed | Seven days have elapsed since completion. | Archived |
| Upcoming | A manager confirms cancellation. | Cancelled |
| Active | A manager confirms cancellation. | Cancelled |

Archived and cancelled events should remain read-only. If we cancel an event after participants have collected materials, preserve those pickup records.

### 19. CSV event name mismatch

**Engineer** — What should happen if the event name in an imported CSV doesn't match the selected event?

**Client** — I want to prevent employees from accidentally importing participants into the wrong event. Ignore capitalization and leading or trailing spaces when comparing event names. If even one registration names a different event, reject the entire file before saving any registrations.

Show the manager the selected event name, the conflicting name from the file, and the affected row number. Make it clear that no registrations were imported. The manager should correct the file or select the appropriate event before trying again.

## Round 5 — Login failures and capacity

The engineer raised these questions in the requirements draft. The client responses below are new role-play decisions from the review.

### 20. Unsuccessful login attempts

**Engineer** — What should happen after a failed login? Should we lock the account after three attempts?

**Client** — Keep the employee signed out and show a message such as “Sign-in failed. Check your username and password and try again.” Don't say which field was wrong. I don't want a third typo during a busy shift to require a manager to unlock the account. Temporarily slow down repeated attempts and let employees retry automatically. We still need to agree on the timing.

### 21. Event and import capacity

**Engineer** — What is the maximum event size? What is the maximum import size?

**Client** — We need to support at least 10,000 registrations in one event and at least 10,000 registration rows in one CSV file, excluding the header. An event can grow through several imports. I don't want the system to reject a valid registration just because it's number 10,001. We haven't set a hard event limit, a maximum row count per file, or a file size limit in megabytes.
