ALTER TABLE care_order ADD COLUMN idempotency_key VARCHAR(80);
CREATE UNIQUE INDEX uk_order_idempotency ON care_order(idempotency_key);
