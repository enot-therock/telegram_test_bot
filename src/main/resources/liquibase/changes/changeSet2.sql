-- liquibase formatted sql

-- changeSet enot:21.08.2025_02

ALTER TABLE notification_task ADD COLUMN created_at TIMESTAMP;