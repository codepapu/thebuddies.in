-- P05 subscriptions + closed-loop coin ledger (no Razorpay / no SMS)

ALTER TABLE user_accounts ADD COLUMN pending_subscription_tier VARCHAR(32);
ALTER TABLE user_accounts ADD COLUMN subscription_period_end TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN subscription_cancel_at_period_end BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN subscription_grace_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN coin_spend_today INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN coin_spend_week INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN coin_spend_day_key VARCHAR(16);
ALTER TABLE user_accounts ADD COLUMN coin_spend_week_key VARCHAR(16);
ALTER TABLE user_accounts ADD COLUMN daily_coin_cap INTEGER;
ALTER TABLE user_accounts ADD COLUMN weekly_coin_cap INTEGER;
ALTER TABLE user_accounts ADD COLUMN referred_by_user_id UUID;
ALTER TABLE user_accounts ADD COLUMN referral_code VARCHAR(32);
ALTER TABLE user_accounts ADD COLUMN referral_rewarded BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN featured_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN new_companion_boost_until TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN s5_elite_flag BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN companion_rating_avg DOUBLE PRECISION;
ALTER TABLE user_accounts ADD COLUMN business_seats INTEGER;
ALTER TABLE user_accounts ADD COLUMN business_contract_start TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN business_contract_end TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN business_sla_notes VARCHAR(2000);

CREATE UNIQUE INDEX uk_user_referral_code ON user_accounts (referral_code);

CREATE TABLE coin_ledger (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    entry_type VARCHAR(32) NOT NULL,
    amount INTEGER NOT NULL,
    balance_after INTEGER NOT NULL,
    reason VARCHAR(250) NOT NULL,
    booking_id UUID,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_coin_ledger_user ON coin_ledger (user_id, created_at DESC);

CREATE TABLE business_leads (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID,
    company_name VARCHAR(200) NOT NULL,
    contact_email VARCHAR(320) NOT NULL,
    cities VARCHAR(500),
    monthly_hours INTEGER,
    notes VARCHAR(2000),
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_business_leads_status ON business_leads (status, created_at DESC);

CREATE TABLE subscription_events (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    from_tier VARCHAR(32),
    to_tier VARCHAR(32) NOT NULL,
    event_type VARCHAR(32) NOT NULL,
    note VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_sub_events_user ON subscription_events (user_id, created_at DESC);
