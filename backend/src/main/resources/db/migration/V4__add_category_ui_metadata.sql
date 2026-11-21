ALTER TABLE categories
    ADD COLUMN color VARCHAR(7) NOT NULL DEFAULT '#64748B',
    ADD COLUMN icon VARCHAR(50) NOT NULL DEFAULT 'circle';

CREATE INDEX IF NOT EXISTS idx_categories_user_type ON categories(user_id, type);
