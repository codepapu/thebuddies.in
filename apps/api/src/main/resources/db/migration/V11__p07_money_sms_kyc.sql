-- P07 money / escrow / payout KYC (Razorpay env-gated; SMS optional)

ALTER TABLE user_accounts ADD COLUMN pan_last4 VARCHAR(4);
ALTER TABLE user_accounts ADD COLUMN payout_upi VARCHAR(120);
ALTER TABLE user_accounts ADD COLUMN payout_account_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN payout_schedule VARCHAR(16) NOT NULL DEFAULT 'WEEKLY';
ALTER TABLE user_accounts ADD COLUMN strong_kyc_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN digilocker_ref VARCHAR(128);
ALTER TABLE user_accounts ADD COLUMN phone_e164 VARCHAR(20);
ALTER TABLE user_accounts ADD COLUMN phone_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN inr_spend_today INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN inr_spend_week INTEGER NOT NULL DEFAULT 0;
ALTER TABLE user_accounts ADD COLUMN inr_spend_day_key VARCHAR(16);
ALTER TABLE user_accounts ADD COLUMN inr_spend_week_key VARCHAR(16);
ALTER TABLE user_accounts ADD COLUMN daily_inr_cap INTEGER;
ALTER TABLE user_accounts ADD COLUMN weekly_inr_cap INTEGER;
ALTER TABLE user_accounts ADD COLUMN payout_balance_paise BIGINT NOT NULL DEFAULT 0;

ALTER TABLE bookings ADD COLUMN seeker_checkout_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE bookings ADD COLUMN companion_checkout_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE bookings ADD COLUMN amount_paise INTEGER;
ALTER TABLE bookings ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'INR';
ALTER TABLE bookings ADD COLUMN payment_required BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE payment_intents (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID,
    user_id UUID NOT NULL,
    purpose VARCHAR(32) NOT NULL,
    amount_paise INTEGER NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    status VARCHAR(32) NOT NULL,
    idempotency_key VARCHAR(64) NOT NULL,
    razorpay_order_id VARCHAR(64),
    razorpay_payment_id VARCHAR(64),
    failure_reason VARCHAR(500),
    pending_until TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    UNIQUE (idempotency_key)
);

CREATE INDEX idx_payment_intents_user ON payment_intents (user_id, created_at DESC);
CREATE INDEX idx_payment_intents_status ON payment_intents (status, pending_until);
CREATE INDEX idx_payment_intents_booking ON payment_intents (booking_id, status);

CREATE TABLE escrow_holds (
    id UUID NOT NULL PRIMARY KEY,
    booking_id UUID NOT NULL UNIQUE,
    payment_intent_id UUID NOT NULL,
    amount_paise INTEGER NOT NULL,
    commission_paise INTEGER NOT NULL,
    companion_paise INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    frozen_by_dispute BOOLEAN NOT NULL DEFAULT FALSE,
    release_after TIMESTAMP WITH TIME ZONE,
    released_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_escrow_status ON escrow_holds (status, release_after);

CREATE TABLE payout_accounts (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    pan_hash VARCHAR(128),
    pan_last4 VARCHAR(4),
    upi_vpa VARCHAR(120),
    bank_account_last4 VARCHAR(4),
    ifsc VARCHAR(16),
    penny_drop_status VARCHAR(32) NOT NULL DEFAULT 'NONE',
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    schedule VARCHAR(16) NOT NULL DEFAULT 'WEEKLY',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE payout_ledger (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    escrow_id UUID,
    amount_paise INTEGER NOT NULL,
    entry_type VARCHAR(32) NOT NULL,
    note VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_payout_ledger_user ON payout_ledger (user_id, created_at DESC);

CREATE TABLE invoices (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    booking_id UUID,
    payment_intent_id UUID,
    invoice_number VARCHAR(32) NOT NULL UNIQUE,
    amount_paise INTEGER NOT NULL,
    gst_note VARCHAR(500),
    tds_note VARCHAR(500),
    body_text VARCHAR(8000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_invoices_user ON invoices (user_id, created_at DESC);

CREATE TABLE chargeback_cases (
    id UUID NOT NULL PRIMARY KEY,
    payment_intent_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    detail VARCHAR(1000),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    resolved_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_chargebacks_status ON chargeback_cases (status, created_at DESC);
