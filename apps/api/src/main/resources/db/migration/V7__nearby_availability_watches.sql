-- P04: Nearby availability notifications (email / Telegram / in-app — no SMS)

CREATE TABLE nearby_availability_watches (
    id UUID NOT NULL PRIMARY KEY,
    seeker_id UUID NOT NULL,
    lat DOUBLE PRECISION NOT NULL,
    lng DOUBLE PRECISION NOT NULL,
    activity VARCHAR(64),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    last_notified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_nearby_watches_seeker ON nearby_availability_watches (seeker_id, enabled);
