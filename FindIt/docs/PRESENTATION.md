# Academic presentation guide

## Problem
Students may lose personal belongings on campus and have no central, searchable process for reporting or recovering them.

## Proposed solution
FindIt centralizes lost/found reports, claim submission and review, and in-app notifications.

## Main users
- Student: create reports, search, submit claims, track updates.
- Administrator: monitor users, reports, claims, activity history and platform statistics.

## Technical design
JavaFX desktop UI → Spring Boot REST API → Spring Data JPA → MySQL. JWT bearer authentication protects API requests; BCrypt stores password hashes.

## Suggested demonstration
1. Register two student accounts.
2. Account A creates a FOUND report.
3. Account B searches and submits a claim.
4. Account A reviews and approves the claim.
5. Account B sees the decision notification.
6. Sign in as admin and demonstrate statistics/user/report/claim views.

## Limitations to disclose
SMTP email delivery must be configured separately. Password reset, email verification, operating-system push notifications and production hardening remain future work. The 30-second in-app notification polling, item photo picker/preview and basic administrator activity log are included. Use the test checklist to record verified behavior.
