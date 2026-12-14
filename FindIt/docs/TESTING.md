# Testing plan

## Build
Run from the project root:
```bash
mvn clean verify
```

## Start MySQL
Create a database named `findit` (Flyway creates the tables automatically), then set:
- `DB_URL=jdbc:mysql://localhost:3306/findit`
- `DB_USER=your_mysql_user`
- `DB_PASSWORD=your_mysql_password`
- `JWT_SECRET` to a random secret of at least 32 bytes
- For email delivery, configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, and `SMTP_FROM`

Run the server:
```bash
cd findit-server
mvn spring-boot:run
```

Run the JavaFX client in another terminal:
```bash
cd findit-client
mvn javafx:run
```

## Manual acceptance tests
1. Register two student accounts; verify duplicate email is rejected.
2. Sign in and create LOST and FOUND reports.
3. Attach PNG/JPEG/WEBP photo below 5 MB; verify unsupported files and oversized files are rejected.
4. Search public reports and open item details/photo.
5. Sign in as the report owner; edit and close own report.
6. Sign in as another student; submit a claim; verify self-claim is rejected.
7. Sign in as the owner; approve/reject a pending claim; verify claimant notification is generated.
8. Mark notification read and verify unread count decreases on the next poll.
9. Save notification preferences and verify persistence after relaunch.
10. Sign in as admin; verify admin dashboard, all reports, all claims, users, role/account status management and activity history.
11. Verify a student cannot access `/api/admin/**` or change another user's report.
12. Verify closed/recovered items are not listed in the public browse feed.
13. Change a student password; verify the new password works for the next login.
14. Disable a test student account as admin; verify the account can no longer authenticate.
15. Configure SMTP in a test environment; enable email preferences and verify email delivery.
16. Verify report creation/closure, claim decisions and admin account changes appear in the activity log.

## Automated tests
The project includes a Spring context test and MockMvc workflow tests for registration/token use, student/admin authorization, report creation, and prevention of self-claims. Run `mvn clean verify` to execute them. Additional automated tests are still needed for photo validation, claim decisions, password changes, SMTP delivery, and notification ownership. The manual checklist covers the broader acceptance flows.
