CREATE TABLE users (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 email VARCHAR(254) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 full_name VARCHAR(120) NOT NULL,
 role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
 active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP(6) NOT NULL
);
CREATE TABLE lost_item (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 title VARCHAR(180) NOT NULL,
 description VARCHAR(3000),
 category VARCHAR(100) NOT NULL,
 report_type VARCHAR(20) NOT NULL,
 status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
 location VARCHAR(240),
 event_date TIMESTAMP(6),
 photo_name VARCHAR(255),
 owner_id BIGINT NOT NULL,
 created_at TIMESTAMP(6) NOT NULL,
 CONSTRAINT fk_lost_item_owner FOREIGN KEY (owner_id) REFERENCES users(id)
);
CREATE INDEX idx_lost_item_created_at ON lost_item(created_at);
CREATE INDEX idx_lost_item_status ON lost_item(status);
CREATE TABLE item_claims (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 item_id BIGINT NOT NULL,
 claimant_id BIGINT NOT NULL,
 message VARCHAR(2000),
 status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
 created_at TIMESTAMP(6) NOT NULL,
 CONSTRAINT fk_claim_item FOREIGN KEY (item_id) REFERENCES lost_item(id),
 CONSTRAINT fk_claim_claimant FOREIGN KEY (claimant_id) REFERENCES users(id),
 CONSTRAINT uq_claim_item_claimant UNIQUE (item_id, claimant_id)
);
CREATE TABLE app_notification (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 recipient_id BIGINT NOT NULL,
 message VARCHAR(1000) NOT NULL,
 is_read BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMP(6) NOT NULL,
 CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_id) REFERENCES users(id)
);
CREATE INDEX idx_notification_recipient_created ON app_notification(recipient_id, created_at);
CREATE TABLE notification_preference (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 user_id BIGINT NOT NULL UNIQUE,
 email_enabled BOOLEAN NOT NULL DEFAULT FALSE,
 in_app_enabled BOOLEAN NOT NULL DEFAULT TRUE,
 CONSTRAINT fk_preference_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE audit_event (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 actor_email VARCHAR(254) NOT NULL,
 action VARCHAR(80) NOT NULL,
 target_type VARCHAR(40) NOT NULL,
 target_id BIGINT,
 details VARCHAR(1000),
 created_at TIMESTAMP(6) NOT NULL
);
CREATE INDEX idx_audit_created_at ON audit_event(created_at);
