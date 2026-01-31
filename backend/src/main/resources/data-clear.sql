-- Clear all data while keeping schema
DELETE FROM budgets;
DELETE FROM expenses;
DELETE FROM chat_messages;
DELETE FROM savings_goals;
DELETE FROM categories;

-- Optional: Add sample categories for reference
INSERT INTO categories (id, name, created_at) VALUES (1, 'Food', CURRENT_TIMESTAMP);
INSERT INTO categories (id, name, created_at) VALUES (2, 'Travel', CURRENT_TIMESTAMP);
INSERT INTO categories (id, name, created_at) VALUES (3, 'Entertainment', CURRENT_TIMESTAMP);
INSERT INTO categories (id, name, created_at) VALUES (4, 'Utilities', CURRENT_TIMESTAMP);
INSERT INTO categories (id, name, created_at) VALUES (5, 'Clothes', CURRENT_TIMESTAMP);
INSERT INTO categories (id, name, created_at) VALUES (6, 'Groceries', CURRENT_TIMESTAMP);
INSERT INTO categories (id, name, created_at) VALUES (7, 'Miscellaneous', CURRENT_TIMESTAMP);