-- Migration V16: Preserve client_code on users across CLIENT -> MERCHANT -> CLIENT role transitions (SLE-304 / SLE-319)

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS preserved_client_code VARCHAR(7);

UPDATE users u
SET preserved_client_code = c.client_code
FROM clients c
WHERE c.id = u.id
  AND u.preserved_client_code IS NULL;
