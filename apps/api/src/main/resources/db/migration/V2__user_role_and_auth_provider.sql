ALTER TABLE user_accounts ADD COLUMN role VARCHAR(32) NOT NULL DEFAULT 'USER';
ALTER TABLE user_accounts ADD COLUMN auth_provider VARCHAR(32) NOT NULL DEFAULT 'EMAIL';
ALTER TABLE user_accounts ADD COLUMN google_sub VARCHAR(128);

CREATE UNIQUE INDEX uk_user_accounts_google_sub ON user_accounts (google_sub);
