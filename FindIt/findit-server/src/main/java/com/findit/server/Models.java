package com.findit.server;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="users")
class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=254) public String email;
 @Column(nullable=false) public String passwordHash;
 @Column(nullable=false,length=120) public String fullName;
 @Column(nullable=false,length=20) public String role="STUDENT";
 @Column(nullable=false) public boolean active=true;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
@Entity @Table(name="lost_item")
class LostItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=180) public String title;
 @Column(length=3000) public String description;
 @Column(nullable=false,length=100) public String category;
 @Column(nullable=false,length=20) public String reportType;
 @Column(nullable=false,length=20) public String status="OPEN";
 @Column(length=240) public String location;
 public Instant eventDate;
 public String photoName;
 @ManyToOne(optional=false) public AppUser owner;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
@Entity @Table(name="item_claims", uniqueConstraints=@UniqueConstraint(columnNames={"item_id","claimant_id"}))
class ItemClaim {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public LostItem item;
 @ManyToOne(optional=false) public AppUser claimant;
 @Column(length=2000) public String message;
 @Column(nullable=false,length=20) public String status="PENDING";
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
@Entity @Table(name="app_notification")
class AppNotification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public AppUser recipient;
 @Column(nullable=false,length=1000) public String message;
 @Column(nullable=false) public boolean isRead=false;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
@Entity @Table(name="notification_preference")
class NotificationPreference {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @OneToOne(optional=false) public AppUser user;
 @Column(nullable=false) public boolean emailEnabled=false;
 @Column(nullable=false) public boolean inAppEnabled=true;
}

@Entity @Table(name="audit_event")
class AuditEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=254) public String actorEmail;
 @Column(nullable=false,length=80) public String action;
 @Column(nullable=false,length=40) public String targetType;
 public Long targetId;
 @Column(length=1000) public String details;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
