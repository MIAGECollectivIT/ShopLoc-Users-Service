ALTER TABLE users
    ADD COLUMN IF NOT EXISTS revoked_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS revoked_by VARCHAR(255) NULL,
    ADD COLUMN IF NOT EXISTS revocation_reason VARCHAR(500) NULL;

CREATE TABLE IF NOT EXISTS admin_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    action VARCHAR(64) NOT NULL,
    target_user_id UUID NOT NULL,
    actor_email VARCHAR(255) NOT NULL,
    reason VARCHAR(500),
    details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_admin_audit_logs_target_user_id ON admin_audit_logs(target_user_id);

