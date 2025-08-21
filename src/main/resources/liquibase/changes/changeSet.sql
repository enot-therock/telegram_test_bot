-- liquibase formatted sql

-- changeSet enot:21.08.2025_01

CREATE TABLE notification_task (
  id SERIAL PRIMARY KEY,
  date TIMESTAMP,
  message TEXT NOT NULL,
  chat_id SERIAL
  );