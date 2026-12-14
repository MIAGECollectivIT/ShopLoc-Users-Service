CREATE TABLE IF NOT EXISTS promotional_campaigns (
    id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    html_content TEXT NOT NULL,
    category VARCHAR(40) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    segment_type VARCHAR(40) NOT NULL,
    target_store_uid UUID,
    inactive_days INTEGER,
    near_vfp_min_purchases INTEGER,
    recurrence_type VARCHAR(20) NOT NULL DEFAULT 'NONE',
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    scheduled_at TIMESTAMP WITH TIME ZONE,
    next_run_at TIMESTAMP WITH TIME ZONE,
    last_run_at TIMESTAMP WITH TIME ZONE,
    last_recipient_count INTEGER NOT NULL DEFAULT 0,
    total_recipients_reached INTEGER NOT NULL DEFAULT 0,
    last_error TEXT,
    created_by VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_promotional_campaigns_status_next_run
    ON promotional_campaigns (status, next_run_at);

CREATE TABLE IF NOT EXISTS campaign_executions (
    id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    campaign_id BIGINT NOT NULL REFERENCES promotional_campaigns(id) ON DELETE CASCADE,
    executed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    status VARCHAR(20) NOT NULL,
    recipient_count INTEGER NOT NULL DEFAULT 0,
    emails_sent INTEGER NOT NULL DEFAULT 0,
    in_app_sent INTEGER NOT NULL DEFAULT 0,
    failure_count INTEGER NOT NULL DEFAULT 0,
    error_message TEXT
);

CREATE INDEX IF NOT EXISTS idx_campaign_executions_campaign_id
    ON campaign_executions (campaign_id, executed_at DESC);

CREATE TABLE IF NOT EXISTS user_campaign_notifications (
    id BIGSERIAL PRIMARY KEY,
    uid UUID NOT NULL UNIQUE,
    user_public_id UUID NOT NULL,
    campaign_public_id UUID NOT NULL,
    category VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    message VARCHAR(500) NOT NULL,
    html_content TEXT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    read_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_user_campaign_notifications_user
    ON user_campaign_notifications (user_public_id, created_at DESC);
