# Implementation status and verification boundary

This source package contains a Java 21 Maven multi-module application:
- JavaFX desktop client (`findit-client`)
- Spring Boot REST API (`findit-server`)
- Spring Data JPA persistence, MySQL runtime driver and H2 test profile
- JWT bearer authentication and BCrypt password hashing
- Student and administrator workflows
- Report search, create, edit, close, claims and claim decisions
- Notification history/read state and a 30-second client polling loop
- Password change endpoint and UI; admin account enable/disable controls
- Optional SMTP email delivery when SMTP settings are configured
- Central JSON API error handling, initial MockMvc workflow tests and an administrator activity log
- Optional item photo upload/download with 5 MB limit and image-signature checks
- SQL schema, API/architecture/ERD/presentation documentation

Important boundaries:
- Email delivery requires valid SMTP environment settings; without them, only in-app notifications are delivered.
- Polling runs while the desktop client is open and authenticated; it is not push notification delivery.
- Automated MockMvc tests are included but have not been executed in this environment because Maven is not installed.
- Before a real deployment, configure HTTPS/reverse proxy, strong environment secrets, database backups,
  retention policy, rate limiting, audit-log retention and production-grade migration review.
- Admin bootstrap credentials and environment variables must be reviewed before deployment.


Known feature gaps: self-service password reset, email verification, operating-system push notifications and automated end-to-end UI tests are not included. Server-side pagination is implemented for report browsing and an admin user page endpoint exists, but the client does not yet expose pagination for users, claims or notifications. Several JavaFX workflows still perform synchronous API calls. SMTP delivery and all Maven tests still require execution in a configured environment.

## Source-repair pass (2026-11-25)
The following source changes were made after inspecting the uploaded archive:
- Added an indexed-style aggregate repository query for unread notification count; the desktop polling loop now calls `/api/notifications/unread-count` instead of downloading the entire notification history every 30 seconds.
- Added event-date selection to the create and edit report screens, persisted event dates during updates, and displayed the date in item details.
- Added server-side date parsing for ISO local dates and ISO-8601 instants.
- Replaced full-user scans used to protect the last active administrator with a database count query.
- Reused a shared HTTP client with connection/request timeouts and rejected client-side photo files larger than 5 MB before reading them into memory.
- Added MockMvc test cases for event-date persistence and the unread-count endpoint.
- Improved the report creation message when photo upload fails after the report itself has been saved.

These changes have been source-inspected and the three Maven POM files parse as XML. They have **not** been compiled or executed: Maven is unavailable in this environment and external package downloads could not resolve. The JavaFX client still performs several API calls synchronously from UI event handlers, and pagination plus end-to-end UI automation remain outstanding.


## Pagination and responsiveness pass (2026-11-25)
- Added server-side report pagination endpoints for student-visible reports, My Reports and administrator reports, with bounded page sizes (1–100), search/type filters, total counts and next/previous metadata.
- Updated the JavaFX report browser to show 20 reports per page with Previous/Next controls and total-page information.
- Added an administrator user pagination API endpoint for the next UI pass.
- Moved login and report creation/photo upload work to background CompletableFuture tasks so those two workflows do not block the JavaFX application thread. Other API-backed screens and actions still need the same treatment.
- Added MockMvc tests for report page metadata, page size and invalid page sizes.

Verification boundary: Java 21 is present. A Maven installation attempt timed out, so Maven compilation and test execution remain unverified. A dependency-free javac syntax scan found no Java syntax diagnostics, but it cannot type-check project code without its Maven dependencies.


## UI styling update (2026-11-28)
- Added a dedicated Midnight Purple JavaFX stylesheet.
- Restyled the login experience as a branded centered card.
- Restyled the desktop shell with a navy sidebar, active navigation state, account block, and top workspace bar.
- Standardized statistic, report, claim, and activity card styles.
- Runtime rendering remains unverified because the JavaFX application was not launched in this environment.
