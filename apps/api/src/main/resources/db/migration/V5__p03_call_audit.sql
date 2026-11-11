-- P03 LiveKit call audit (join/leave only — no media content)
CREATE TABLE call_audit_events (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID NOT NULL,
    user_id UUID NOT NULL,
    event_type VARCHAR(32) NOT NULL,
    call_mode VARCHAR(16) NOT NULL,
    detail VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_call_audit_booking ON call_audit_events (booking_id, created_at);
CREATE INDEX idx_call_audit_user ON call_audit_events (user_id, created_at);
