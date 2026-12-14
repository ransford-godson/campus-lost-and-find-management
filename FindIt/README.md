# FindIt — University Lost and Found Management System

FindIt is a Java 21 desktop application for university lost-and-found reports. It uses a JavaFX client, a Spring Boot REST API, Spring Data JPA and MySQL. The desktop client communicates with the API; it never connects directly to the database.

## Project layout

- `findit-client/` — JavaFX desktop application.
- `findit-server/` — Spring Boot API, authentication, persistence and tests.
- `database/schema.sql` — creates the MySQL database. Flyway creates the tables.
- `docs/` — architecture, ERD, API outline, implementation status and testing guide.
- `run-server.bat`, `run-client.bat` — Windows launch helpers.
- `.env.example` — environment-variable reference; it is not loaded automatically.

## Requirements

- JDK 21
- Maven 3.9 or later
- MySQL 8 or later for normal local use
- IntelliJ IDEA Community Edition or another Java IDE

## 1. Create the database

Start MySQL and run `database/schema.sql`. This creates the `findit` database. Flyway creates and versions the tables automatically when the server starts. Do not manually create duplicate tables.

Default local database settings are `root` with a blank password. Set these environment variables if your setup differs:

- `DB_URL` — for example `jdbc:mysql://localhost:3306/findit?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- `DB_USER`
- `DB_PASSWORD`
- `JWT_SECRET` — use a random secret of at least 32 bytes
- `UPLOAD_DIR` — folder for uploaded images (default `uploads`)

## 2. Create the first administrator

Before the first server startup, set `FINDIT_ADMIN_EMAIL` and `FINDIT_ADMIN_PASSWORD`. The password must be at least 12 characters. The server creates this administrator only if the email does not already exist. Public student registration does not accept a role field. The bootstrap variables must be set before the first startup; an existing student account is not automatically promoted.

## 3. Start the backend

From the project root:

```bash
mvn -pl findit-server spring-boot:run
```

The API listens at `http://localhost:8080`.

## 4. Start the desktop client

In another terminal:

```bash
mvn -pl findit-client javafx:run
```

For a server on another computer, set `FINDIT_API`, for example `http://192.168.1.10:8080/api`, or pass `-Dfindit.api=http://192.168.1.10:8080/api`. Use HTTPS for deployment outside a trusted development network.

## Implemented workflows

### Student
- Register, sign in and update profile details.
- Change password using the current password.
- Create LOST and FOUND reports, browse/search reports, view report details and photos.
- Attach PNG, JPEG or WEBP photos (maximum 5 MB; server checks file signatures).
- View, edit and close own open reports.
- Submit claims and track their statuses.
- View notification history, mark notifications read and configure in-app/email preferences.
- The desktop client polls notification counts every 30 seconds while signed in.

### Administrator
- View dashboard statistics, all reports and all claims.
- Review claims. Approval marks the item recovered and closes other pending claims for that item.
- List users, change roles, enable/disable accounts and review the latest 100 recorded report/claim/account events. The API prevents disabling or demoting the last active administrator.

### Backend
- BCrypt password hashing and signed JWT authentication.
- Role checks and ownership checks on protected operations.
- MySQL schema managed through Flyway migrations; Hibernate validates the migrated schema. H2 is used for tests.
- Central JSON error responses and basic MockMvc workflow tests.
- Optional SMTP email delivery when SMTP environment variables are configured. In-app notifications work without SMTP.

## Email configuration

Email delivery is optional. Set `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_AUTH`, `SMTP_STARTTLS` and `SMTP_FROM`. Email is sent only when the user has enabled email notifications. If SMTP is not configured, only in-app notifications are delivered.

## Build and tests

From the project root run:

```bash
mvn clean verify
```

The server tests use an H2 in-memory database and vendor-specific Flyway migration. Manual acceptance steps are in `docs/TESTING.md`.

## Known limitations

- This is an academic desktop project, not a production-hardened public service.
- Password change is implemented; self-service password reset and email verification are not implemented.
- Notification polling works only while the desktop application is open; there are no OS push notifications.
- Email delivery depends on a working SMTP account and has not been exercised here.
- Automated tests are included but have not been executed in this environment because Maven is unavailable.
- The source has not been compiled or runtime-tested here. Do not treat the ZIP integrity check as proof of a successful software build.
- Before deployment, configure HTTPS, strong secrets, backups, rate limiting, audit logging, monitoring and an operational upload-storage policy.

See `docs/IMPLEMENTATION-STATUS.md` for the verification boundary and `docs/TESTING.md` for test instructions.

## Source-repair notes (2026-11-25)
The latest repair pass adds report event-date handling to create/edit/detail workflows, a dedicated unread-notification-count endpoint for the 30-second polling loop, database count queries for dashboard/administrator safeguards, HTTP timeouts, and additional MockMvc test cases. These source changes have not yet passed `mvn clean verify`; run that command in a Maven 3.9+ environment before relying on the build.
