-- P04 Nearby + city pricing + offline meetup safety

ALTER TABLE user_accounts ADD COLUMN subscription_tier VARCHAR(32) NOT NULL DEFAULT 'SILVER';
ALTER TABLE user_accounts ADD COLUMN service_area_lat DOUBLE PRECISION;
ALTER TABLE user_accounts ADD COLUMN service_area_lng DOUBLE PRECISION;
ALTER TABLE user_accounts ADD COLUMN hourly_rate_inr INTEGER;
ALTER TABLE user_accounts ADD COLUMN s_band VARCHAR(8);
ALTER TABLE user_accounts ADD COLUMN vacation_pause BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN cities_served VARCHAR(500);
ALTER TABLE user_accounts ADD COLUMN offline_sessions_completed INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN visitor_mode BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE bookings ADD COLUMN meetup_venue_type VARCHAR(32);
ALTER TABLE bookings ADD COLUMN meetup_name VARCHAR(250);
ALTER TABLE bookings ADD COLUMN meetup_lat DOUBLE PRECISION;
ALTER TABLE bookings ADD COLUMN meetup_lng DOUBLE PRECISION;
ALTER TABLE bookings ADD COLUMN meetup_photo_key VARCHAR(512);
ALTER TABLE bookings ADD COLUMN check_in_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE bookings ADD COLUMN check_out_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE bookings ADD COLUMN share_trip_consent BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE bookings ADD COLUMN live_lat DOUBLE PRECISION;
ALTER TABLE bookings ADD COLUMN live_lng DOUBLE PRECISION;
ALTER TABLE bookings ADD COLUMN live_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE bookings ADD COLUMN force_majeure BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE bookings ADD COLUMN illness_cancel BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE bookings ADD COLUMN compassion_cancel BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE bookings ADD COLUMN first_meet BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE bookings ADD COLUMN buffer_minutes INTEGER NOT NULL DEFAULT 30;

CREATE TABLE cities (
    id UUID NOT NULL PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    timezone VARCHAR(64) NOT NULL DEFAULT 'Asia/Kolkata',
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE localities (
    id UUID NOT NULL PRIMARY KEY,
    city_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    premium_boost_percent INTEGER NOT NULL DEFAULT 0,
    approx_lat DOUBLE PRECISION,
    approx_lng DOUBLE PRECISION
);

CREATE INDEX idx_localities_city ON localities (city_id);

CREATE TABLE price_bands (
    id UUID NOT NULL PRIMARY KEY,
    city_id UUID NOT NULL,
    band VARCHAR(8) NOT NULL,
    min_inr INTEGER NOT NULL,
    max_inr INTEGER NOT NULL,
    UNIQUE (city_id, band)
);

CREATE TABLE companion_availability (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    day_of_week INTEGER NOT NULL,
    start_minute INTEGER NOT NULL,
    end_minute INTEGER NOT NULL,
    UNIQUE (user_id, day_of_week, start_minute, end_minute)
);

CREATE INDEX idx_availability_user ON companion_availability (user_id);

CREATE TABLE companion_blackouts (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    start_at TIMESTAMP WITH TIME ZONE NOT NULL,
    end_at TIMESTAMP WITH TIME ZONE NOT NULL,
    reason VARCHAR(250)
);

CREATE INDEX idx_blackouts_user ON companion_blackouts (user_id, start_at);

CREATE TABLE trusted_contacts (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(320) NOT NULL,
    phone_hint VARCHAR(32),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_trusted_contacts_user ON trusted_contacts (user_id);

CREATE TABLE sos_alerts (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID NOT NULL,
    reporter_id UUID NOT NULL,
    message VARCHAR(1000),
    coarse_lat DOUBLE PRECISION,
    coarse_lng DOUBLE PRECISION,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_sos_booking ON sos_alerts (booking_id, created_at);

-- City 1 seed: Bengaluru (draft S1–S5)
INSERT INTO cities (id, code, name, timezone, active) VALUES
  ('11111111-1111-1111-1111-111111111111', 'BLR', 'Bengaluru', 'Asia/Kolkata', TRUE);

INSERT INTO localities (id, city_id, name, premium_boost_percent, approx_lat, approx_lng) VALUES
  ('22222222-2222-2222-2222-222222222201', '11111111-1111-1111-1111-111111111111', 'Indiranagar', 15, 12.9784, 77.6408),
  ('22222222-2222-2222-2222-222222222202', '11111111-1111-1111-1111-111111111111', 'Koramangala', 20, 12.9352, 77.6245),
  ('22222222-2222-2222-2222-222222222203', '11111111-1111-1111-1111-111111111111', 'Whitefield', 10, 12.9698, 77.7500),
  ('22222222-2222-2222-2222-222222222204', '11111111-1111-1111-1111-111111111111', 'Jayanagar', 5, 12.9308, 77.5838);

INSERT INTO price_bands (id, city_id, band, min_inr, max_inr) VALUES
  ('33333333-3333-3333-3333-333333333301', '11111111-1111-1111-1111-111111111111', 'S1', 99, 399),
  ('33333333-3333-3333-3333-333333333302', '11111111-1111-1111-1111-111111111111', 'S2', 400, 999),
  ('33333333-3333-3333-3333-333333333303', '11111111-1111-1111-1111-111111111111', 'S3', 1000, 1999),
  ('33333333-3333-3333-3333-333333333304', '11111111-1111-1111-1111-111111111111', 'S4', 2000, 3999),
  ('33333333-3333-3333-3333-333333333305', '11111111-1111-1111-1111-111111111111', 'S5', 4000, 9999);
