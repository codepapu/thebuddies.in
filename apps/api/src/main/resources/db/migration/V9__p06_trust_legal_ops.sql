-- P06 trust, disputes, DPDP, admin ops

ALTER TABLE user_accounts ADD COLUMN suspended BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN shadow_banned BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN suspend_reason VARCHAR(500);
ALTER TABLE user_accounts ADD COLUMN demo_profile BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN device_fingerprint_hint VARCHAR(128);
ALTER TABLE user_accounts ADD COLUMN pwd_friendly_meetup BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN deleted_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN ban_appeal_used BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE booking_ratings (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID NOT NULL,
    rater_id UUID NOT NULL,
    ratee_id UUID NOT NULL,
    stars INTEGER NOT NULL,
    review_text VARCHAR(1000),
    moderated BOOLEAN NOT NULL DEFAULT FALSE,
    hidden BOOLEAN NOT NULL DEFAULT FALSE,
    felt_safe BOOLEAN,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE (booking_id, rater_id)
);

CREATE INDEX idx_ratings_ratee ON booking_ratings (ratee_id, created_at DESC);

CREATE TABLE disputes (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID NOT NULL,
    opener_id UUID NOT NULL,
    reason_code VARCHAR(64) NOT NULL,
    details VARCHAR(2000),
    evidence_key VARCHAR(512),
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    peer_resolve_deadline TIMESTAMP WITH TIME ZONE NOT NULL,
    admin_decision VARCHAR(32),
    admin_note VARCHAR(1000),
    credits_frozen BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    resolved_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_disputes_status ON disputes (status, created_at DESC);

CREATE TABLE support_tickets (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID,
    email VARCHAR(320) NOT NULL,
    category VARCHAR(64) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    body VARCHAR(4000) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE ban_appeals (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    reason VARCHAR(2000) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE admin_audit_log (
    id UUID NOT NULL PRIMARY KEY,
    admin_id UUID NOT NULL,
    action VARCHAR(64) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(64),
    detail VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_admin_audit ON admin_audit_log (created_at DESC);

CREATE TABLE feature_flags (
    id UUID NOT NULL PRIMARY KEY,
    flag_key VARCHAR(64) NOT NULL UNIQUE,
    city_code VARCHAR(64),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    note VARCHAR(250)
);

CREATE TABLE city_waitlist (
    id UUID NOT NULL PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    city VARCHAR(120) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE (email, city)
);

CREATE TABLE promo_codes (
    id UUID NOT NULL PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    coin_amount INTEGER NOT NULL,
    max_redemptions INTEGER NOT NULL DEFAULT 100,
    redemptions INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE promo_redemptions (
    id UUID NOT NULL PRIMARY KEY,
    promo_id UUID NOT NULL,
    user_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE (promo_id, user_id)
);

CREATE TABLE feedback_items (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID,
    kind VARCHAR(32) NOT NULL,
    body VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE help_articles (
    id UUID NOT NULL PRIMARY KEY,
    slug VARCHAR(120) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    body VARCHAR(8000) NOT NULL,
    category VARCHAR(64) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT TRUE
);

-- Seed flags/help articles via TrustBootstrap (H2 + Postgres safe).
