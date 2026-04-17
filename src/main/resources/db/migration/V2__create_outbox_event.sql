CREATE SEQUENCE IF NOT EXISTS outbox_event_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS outbox_event (
  id BIGINT PRIMARY KEY DEFAULT nextval('outbox_event_seq'),
  aggregate_type VARCHAR(255),
  aggregate_id VARCHAR(255),
  payload_type VARCHAR(255) NOT NULL,
  exchange VARCHAR(255) NOT NULL,
  routing_key VARCHAR(255) NOT NULL,
  payload_json TEXT NOT NULL,
  status VARCHAR(32) NOT NULL,
  attempts INTEGER NOT NULL DEFAULT 0,
  next_attempt_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
  sent_at TIMESTAMP WITH TIME ZONE,
  last_error TEXT
);

CREATE INDEX IF NOT EXISTS idx_outbox_event_status_next_attempt
  ON outbox_event (status, next_attempt_at);
