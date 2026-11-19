-- This migration runs after V1 on new DBs and after an explicit V1 baseline on existing DBs.
-- Verify older schemas first, including duplicate case-insensitive email addresses.
ALTER TABLE tb_user
    ADD COLUMN IF NOT EXISTS token_version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE tb_user
    ALTER COLUMN token_version SET NOT NULL;

ALTER TABLE tb_orders
    ADD COLUMN IF NOT EXISTS request_id UUID;

-- Historical orders get distinct stable IDs; new orders always supply the request UUID.
UPDATE tb_orders SET request_id = gen_random_uuid() WHERE request_id IS NULL;
ALTER TABLE tb_orders ALTER COLUMN request_id SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_orders_user_request'
    ) THEN
        ALTER TABLE tb_orders
            ADD CONSTRAINT uk_orders_user_request UNIQUE (user_id, request_id);
    END IF;
END
$$;

CREATE UNIQUE INDEX IF NOT EXISTS uk_user_email_lower ON tb_user (lower(email));
