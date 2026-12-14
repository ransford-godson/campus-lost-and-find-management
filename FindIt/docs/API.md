# FindIt API outline

All endpoints are under `/api`. Except registration/login, requests require `Authorization: Bearer <JWT>`. Error responses use `{ "error": "..." }`.

## Authentication and profile

| Method | Path | Purpose |
|---|---|---|
| POST | `/auth/register` | Register a student account |
| POST | `/auth/login` | Authenticate and return JWT |
| GET | `/me` | Current profile |
| PUT | `/me` | Update full name |
| PUT | `/me/password` | Change password using current password |

## Reports

| Method | Path | Purpose |
|---|---|---|
| GET | `/items` | Browse open reports; supports `q`, `type`, `mine`, `includeClosed` |
| GET | `/items/{id}` | View report details |
| POST | `/items` | Create LOST or FOUND report |
| PUT | `/items/{id}` | Edit an open report owned by caller (or admin) |
| DELETE | `/items/{id}` | Close an open report owned by caller (or admin) |
| POST | `/items/{id}/photo` | Upload PNG/JPEG/WEBP photo, maximum 5 MB |
| GET | `/items/{id}/photo` | Retrieve report photo |

## Claims and notifications

| Method | Path | Purpose |
|---|---|---|
| POST | `/items/{id}/claims` | Submit a claim for an open report |
| GET | `/claims` | Claims submitted by current user |
| GET | `/claims/received` | Claims received for current user's reports |
| PUT | `/claims/{id}/decision` | Owner/admin approves or rejects pending claim |
| GET | `/notifications` | Notification history for current user |
| PUT | `/notifications/{id}/read` | Mark own notification as read |
| GET | `/preferences` | Read notification preferences |
| PUT | `/preferences` | Update notification preferences |

## Administrator endpoints

All require the ADMIN role.

| Method | Path | Purpose |
|---|---|---|
| GET | `/admin/stats` | Dashboard counts |
| GET | `/admin/users` | List accounts |
| PUT | `/admin/users/{id}/role` | Change STUDENT/ADMIN role |
| PUT | `/admin/users/{id}/active` | Enable/disable account |
| GET | `/admin/items` | List all reports (supports `q`) |
| GET | `/admin/claims` | List all claims |
| GET | `/admin/activity` | Latest 100 administrative and report/claim events |

## Important authorization rules

- Public registration always creates a STUDENT.
- Students may edit/close only their own open reports.
- A student cannot claim their own report or submit a duplicate claim for the same item.
- Only the report owner or an administrator can decide a claim.
- Users can read/mark read only their own notifications.
- Disabled accounts are rejected during login and JWT authentication.
