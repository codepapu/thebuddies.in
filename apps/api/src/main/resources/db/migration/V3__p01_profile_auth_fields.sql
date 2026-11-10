-- P01 profile, age, roles, media keys, verification extras
ALTER TABLE user_accounts ADD COLUMN date_of_birth DATE;
ALTER TABLE user_accounts ADD COLUMN age_attested BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN seeker_enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE user_accounts ADD COLUMN companion_enabled BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN bio VARCHAR(500);
ALTER TABLE user_accounts ADD COLUMN gender_self VARCHAR(64);
ALTER TABLE user_accounts ADD COLUMN city VARCHAR(120);
ALTER TABLE user_accounts ADD COLUMN service_localities VARCHAR(500);
ALTER TABLE user_accounts ADD COLUMN activities VARCHAR(500);
ALTER TABLE user_accounts ADD COLUMN skills_tags VARCHAR(500);
ALTER TABLE user_accounts ADD COLUMN modes_offered VARCHAR(64) DEFAULT 'CHAT';
ALTER TABLE user_accounts ADD COLUMN avatar_key VARCHAR(512);
ALTER TABLE user_accounts ADD COLUMN photo_keys VARCHAR(2000);
ALTER TABLE user_accounts ADD COLUMN id_document_key VARCHAR(512);
ALTER TABLE user_accounts ADD COLUMN liveness_selfie_key VARCHAR(512);
ALTER TABLE user_accounts ADD COLUMN intro_media_key VARCHAR(512);
ALTER TABLE user_accounts ADD COLUMN portfolio_url VARCHAR(512);
ALTER TABLE user_accounts ADD COLUMN photo_visibility VARCHAR(32) NOT NULL DEFAULT 'PUBLIC';
ALTER TABLE user_accounts ADD COLUMN ghost_mode BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN display_name_privacy BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE user_accounts ADD COLUMN prefer_women_companions BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN terms_version_accepted VARCHAR(32);
ALTER TABLE user_accounts ADD COLUMN reject_reason VARCHAR(1000);
ALTER TABLE user_accounts ADD COLUMN delete_extended_once BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN reminder_6h_sent BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN reminder_20h_sent BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN telegram_id VARCHAR(64);
ALTER TABLE user_accounts ADD COLUMN training_quiz_passed BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN background_self_declared BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN vibe_answers_json VARCHAR(4000);
ALTER TABLE user_accounts ADD COLUMN vibe_taken_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE user_accounts ADD COLUMN safety_hold BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN companion_fitness_ok BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE user_accounts ADD COLUMN romance_intent_flag BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN consent_age BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN consent_marketing BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN consent_vibe BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN badge_email BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN badge_google BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN badge_id BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN badge_training BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE user_accounts ADD COLUMN badge_face BOOLEAN NOT NULL DEFAULT FALSE;

CREATE UNIQUE INDEX uk_user_accounts_telegram_id ON user_accounts (telegram_id);

CREATE TABLE auth_sessions (
    id UUID NOT NULL PRIMARY KEY,
    user_id UUID NOT NULL,
    token_jti VARCHAR(64) NOT NULL,
    user_agent VARCHAR(512),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_auth_sessions_user ON auth_sessions (user_id);
CREATE UNIQUE INDEX uk_auth_sessions_jti ON auth_sessions (token_jti);
