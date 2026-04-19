ALTER TABLE orders
    ADD COLUMN paypal_approval_link VARCHAR(255);

UPDATE orders
SET paypal_approval_link = '';

ALTER TABLE orders
    ALTER COLUMN paypal_approval_link SET NOT NULL;

ALTER TABLE orders
    ADD CONSTRAINT uk_orders_idempotency_key UNIQUE (idempotency_key);
