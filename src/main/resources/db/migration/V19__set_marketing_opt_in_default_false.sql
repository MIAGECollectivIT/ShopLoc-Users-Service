ALTER TABLE users
    ALTER COLUMN marketing_emails_enabled SET DEFAULT FALSE,
    ALTER COLUMN in_app_promotions_enabled SET DEFAULT FALSE;
