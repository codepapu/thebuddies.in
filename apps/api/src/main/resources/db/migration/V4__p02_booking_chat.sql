-- P02 booking + chat + moderation + notifications
ALTER TABLE user_accounts ADD COLUMN languages VARCHAR(250) DEFAULT 'en,hi';
ALTER TABLE user_accounts ADD COLUMN online_now BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN last_seen_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN last_seen_visible BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE user_accounts ADD COLUMN auto_reply_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN auto_reply_message VARCHAR(250);
ALTER TABLE user_accounts ADD COLUMN credit_balance INTEGER NOT NULL DEFAULT 100;
ALTER TABLE user_accounts ADD COLUMN seeker_strikes INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN companion_strikes INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN bookings_completed INTEGER NOT NULL DEFAULT 0;

CREATE TABLE bookings (
    id UUID NOT NULL PRIMARY KEY,
    seeker_id UUID NOT NULL,
    companion_id UUID NOT NULL,
    activity VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    mode VARCHAR(32) NOT NULL DEFAULT 'ONLINE',
    duration_hours INTEGER NOT NULL,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    notes VARCHAR(1000),
    dress_code VARCHAR(250),
    dietary_notes VARCHAR(250),
    fitness_notes VARCHAR(250),
    who_pays VARCHAR(32) NOT NULL DEFAULT 'EACH_OWN',
    waive_fee BOOLEAN NOT NULL DEFAULT FALSE,
    same_day_honest BOOLEAN NOT NULL DEFAULT FALSE,
    platonic_ack BOOLEAN NOT NULL DEFAULT FALSE,
    reschedule_proposed_at TIMESTAMP WITH TIME ZONE,
    reschedule_starts_at TIMESTAMP WITH TIME ZONE,
    reschedule_by UUID,
    reschedule_used BOOLEAN NOT NULL DEFAULT FALSE,
    rain_check_used BOOLEAN NOT NULL DEFAULT FALSE,
    overtime_minutes INTEGER,
    overtime_accepted BOOLEAN NOT NULL DEFAULT FALSE,
    accept_deadline TIMESTAMP WITH TIME ZONE,
    cancel_reason VARCHAR(500),
    cancel_credit_percent INTEGER,
    end_early_reason VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_bookings_seeker ON bookings (seeker_id, status);
CREATE INDEX idx_bookings_companion ON bookings (companion_id, status);
CREATE INDEX idx_bookings_accept_deadline ON bookings (status, accept_deadline);

CREATE TABLE chat_messages (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID NOT NULL,
    sender_id UUID NOT NULL,
    body VARCHAR(2000) NOT NULL,
    leak_warned BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_chat_messages_booking ON chat_messages (booking_id, created_at);

CREATE TABLE user_blocks (
    id UUID NOT NULL PRIMARY KEY,
    blocker_id UUID NOT NULL,
    blocked_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_user_blocks UNIQUE (blocker_id, blocked_id)
);

CREATE TABLE moderation_reports (
    id UUID NOT NULL PRIMARY KEY,
    reporter_id UUID NOT NULL,
    target_user_id UUID,
    booking_id UUID,
    message_id UUID,
    reason VARCHAR(64) NOT NULL,
    details VARCHAR(1000),
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE favorites (
    id UUID NOT NULL PRIMARY KEY,
    seeker_id UUID NOT NULL,
    companion_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_favorites UNIQUE (seeker_id, companion_id)
);

CREATE TABLE recently_viewed (
    id UUID NOT NULL PRIMARY KEY,
    viewer_id UUID NOT NULL,
    companion_id UUID NOT NULL,
    viewed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_recently_viewed_viewer ON recently_viewed (viewer_id, viewed_at);

CREATE TABLE booking_waitlist (
    id UUID NOT NULL PRIMARY KEY,
    seeker_id UUID NOT NULL,
    companion_id UUID NOT NULL,
    activity VARCHAR(64) NOT NULL,
    desired_start TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE app_notifications (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    type VARCHAR(64) NOT NULL,
    title VARCHAR(200) NOT NULL,
    body VARCHAR(1000) NOT NULL,
    booking_id UUID,
    read_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_app_notifications_user ON app_notifications (user_id, created_at);
