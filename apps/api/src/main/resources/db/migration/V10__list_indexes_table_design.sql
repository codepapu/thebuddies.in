-- Table-design pass: indexes for list/filter hot paths (no unbounded table scans)
-- See docs/TABLE-DESIGN.md · .cursor/rules/thebuddies-table-design.mdc

-- Admin verify + companion discovery / Nearby candidates
CREATE INDEX idx_user_accounts_status ON user_accounts (status);
CREATE INDEX idx_user_accounts_companion_discovery ON user_accounts (
    status,
    companion_enabled,
    ghost_mode,
    suspended,
    shadow_banned
);
CREATE INDEX idx_user_accounts_suspended ON user_accounts (suspended);
CREATE INDEX idx_user_accounts_deleted_at ON user_accounts (deleted_at);

-- Bookings listed newest-first per participant
CREATE INDEX idx_bookings_seeker_created ON bookings (seeker_id, created_at DESC);
CREATE INDEX idx_bookings_companion_created ON bookings (companion_id, created_at DESC);

-- Moderation / trust admin queues
CREATE INDEX idx_moderation_reports_status ON moderation_reports (status, created_at DESC);
CREATE INDEX idx_support_tickets_status ON support_tickets (status, created_at DESC);
CREATE INDEX idx_support_tickets_user ON support_tickets (user_id, created_at DESC);
CREATE INDEX idx_ban_appeals_user ON ban_appeals (user_id, created_at DESC);
CREATE INDEX idx_feedback_created ON feedback_items (created_at DESC);
CREATE INDEX idx_help_articles_published ON help_articles (published, category, title);
CREATE INDEX idx_disputes_booking ON disputes (booking_id, status);
