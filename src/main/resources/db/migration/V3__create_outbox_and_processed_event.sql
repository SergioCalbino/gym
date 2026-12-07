CREATE TABLE outbox_event (
      id           UUID        PRIMARY KEY,
      aggregate_id UUID        NOT NULL ,
      event_type   VARCHAR(50) NOT NULL ,
      payload      JSONB       NOT NULL,
      created_at   TIMESTAMPTZ NOT NULL,
      published_at TIMESTAMPTZ          -- sin NOT NULL: null significa "pendiente"
);

CREATE INDEX outbox_event_pending
    ON outbox_event (created_at)
    WHERE published_at IS NULL;

CREATE TABLE processed_event (
    event_id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL
);