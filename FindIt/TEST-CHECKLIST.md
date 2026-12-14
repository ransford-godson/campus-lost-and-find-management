# FindIt Test Checklist

Record actual results on your machine; no test is marked passed by default.

## Environment
- [ ] JDK 21 installed (`java -version`)
- [ ] Maven 3.9+ installed (`mvn -version`)
- [ ] MySQL running and `findit` database created
- [ ] Server starts on port 8080
- [ ] JavaFX client launches

## Authentication
- [ ] Register a student account
- [ ] Reject duplicate email
- [ ] Reject invalid login
- [ ] Confirm stored password is BCrypt hash, not plaintext
- [ ] Confirm student cannot call `/api/admin/**`
- [ ] Confirm admin can call `/api/admin/**`
- [ ] Change password with correct current password
- [ ] Reject password change with incorrect current password
- [ ] Disable a student account and confirm login/token access is rejected

## Reports
- [ ] Create LOST report
- [ ] Create FOUND report
- [ ] Search by title/category/location/description
- [ ] Filter LOST and FOUND reports
- [ ] Sort reports newest-first and oldest-first
- [ ] Update own report
- [ ] Reject editing another user's report
- [ ] Close own report
- [ ] Choose an image in the client and verify preview
- [ ] Upload PNG/JPEG/WEBP image via client/API
- [ ] Reject unsupported MIME type and file >5 MB

## Claims and notifications
- [ ] Submit claim against another user's report
- [ ] Prevent claiming own report
- [ ] Owner sees received claim
- [ ] Owner approves claim; item becomes RECOVERED
- [ ] Owner rejects claim
- [ ] Claimant receives decision notification
- [ ] Mark notification as read
- [ ] Save/reload notification preferences

## Administration
- [ ] View stats
- [ ] View users and change a role
- [ ] View all reports
- [ ] View all claims
- [ ] Review administrator activity log
- [ ] Verify account enable/disable and last-admin protections
- [ ] Configure SMTP and verify email delivery (optional)

## Client interface
- [ ] Register and sign in
- [ ] Navigate all student sections
- [ ] Create report
- [ ] Search reports
- [ ] Submit and view claims
- [ ] View notifications and mark read
- [ ] Update preferences/profile/password
- [ ] Confirm unread notification count refreshes every 30 seconds
- [ ] Sign in as admin and inspect admin sections


## Pagination checks
- [ ] Browse reports shows no more than 20 records per page.
- [ ] Previous/Next controls reflect `hasPrevious` and `hasNext`.
- [ ] Search and LOST/FOUND filters apply across the server-side result set.
- [ ] My Reports pagination includes the current user's closed reports.
- [ ] Administrator report pagination includes closed reports.
- [ ] API rejects negative page numbers and page sizes outside 1–100.
- [ ] Login and report publishing do not freeze the JavaFX interface while the server responds.
