CREATE DATABASE IF NOT EXISTS findit CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- Select this database before starting the server. Flyway automatically creates
-- all tables and indexes from findit-server/src/main/resources/db/migration/mysql.
-- Do not manually create a second copy of the tables. Hibernate validates the
-- migrated schema at startup (spring.jpa.hibernate.ddl-auto=validate).
