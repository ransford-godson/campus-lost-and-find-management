# Entity relationship overview

```mermaid
erDiagram
  APP_USER ||--o{ LOST_ITEM : reports
  APP_USER ||--o{ ITEM_CLAIM : submits
  LOST_ITEM ||--o{ ITEM_CLAIM : receives
  APP_USER ||--o{ APP_NOTIFICATION : receives
  APP_USER ||--o| NOTIFICATION_PREFERENCE : configures
  AUDIT_EVENT }o..|| APP_USER : actor_email
```

Core entities: AppUser, LostItem, ItemClaim, AppNotification, NotificationPreference and AuditEvent. AuditEvent stores an actor email and event metadata without a foreign key so historical events remain after account status changes.
