-- PostgreSQL does not index foreign keys automatically; used when loading a customer's orders
CREATE INDEX idx_order_customer_id ON "order" (customer_id);

-- Trigram index so that the customer name substring search (LIKE '%fragment%') does not need a full table scan
CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE INDEX idx_customer_name_trgm ON customer USING gin (lower(name) gin_trgm_ops);
