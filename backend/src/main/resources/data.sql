-- Idempotent seed catalog (runs on every startup; guarded by NOT EXISTS).
-- Rebrand the shop by editing these rows — the bot needs no code changes.

INSERT INTO categories (name, icon, sort_order, is_active, is_deleted, created_at, updated_at)
SELECT 'Coffee', '☕', 1, true, 0, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Coffee');

INSERT INTO categories (name, icon, sort_order, is_active, is_deleted, created_at, updated_at)
SELECT 'Tea', '🍵', 2, true, 0, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Tea');

INSERT INTO categories (name, icon, sort_order, is_active, is_deleted, created_at, updated_at)
SELECT 'Pastries', '🥐', 3, true, 0, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Pastries');

INSERT INTO products (category_id, name, description, image_url, price, stock_qty, is_active, is_deleted, created_at, updated_at)
SELECT c.id, 'Espresso', 'Rich single-origin espresso shot.', NULL, 1.80, 100, true, 0, now(), now()
FROM categories c WHERE c.name = 'Coffee'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Espresso');

INSERT INTO products (category_id, name, description, image_url, price, stock_qty, is_active, is_deleted, created_at, updated_at)
SELECT c.id, 'Cappuccino', 'Espresso with steamed milk and foam.', NULL, 2.50, 100, true, 0, now(), now()
FROM categories c WHERE c.name = 'Coffee'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Cappuccino');

INSERT INTO products (category_id, name, description, image_url, price, stock_qty, is_active, is_deleted, created_at, updated_at)
SELECT c.id, 'Iced Latte', 'Chilled espresso with milk over ice.', NULL, 3.00, 100, true, 0, now(), now()
FROM categories c WHERE c.name = 'Coffee'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Iced Latte');

INSERT INTO products (category_id, name, description, image_url, price, stock_qty, is_active, is_deleted, created_at, updated_at)
SELECT c.id, 'Green Tea', 'Japanese sencha, lightly grassy.', NULL, 2.00, 80, true, 0, now(), now()
FROM categories c WHERE c.name = 'Tea'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Green Tea');

INSERT INTO products (category_id, name, description, image_url, price, stock_qty, is_active, is_deleted, created_at, updated_at)
SELECT c.id, 'Croissant', 'Buttery, flaky, baked fresh daily.', NULL, 2.20, 40, true, 0, now(), now()
FROM categories c WHERE c.name = 'Pastries'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Croissant');
