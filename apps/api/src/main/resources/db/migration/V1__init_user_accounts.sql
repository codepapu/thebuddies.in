CREATE TABLE user_accounts (
    id UUID NOT NULL PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    display_name VARCHAR(120),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    verified_at TIMESTAMP WITH TIME ZONE,
    delete_after TIMESTAMP WITH TIME ZONE
);

CREATE UNIQUE INDEX uk_user_accounts_email ON user_accounts (email);
CREATE INDEX idx_user_accounts_status_delete_after ON user_accounts (status, delete_after);
