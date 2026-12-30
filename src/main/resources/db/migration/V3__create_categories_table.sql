
CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_categories_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

-- Category names must be unique for each user,
-- regardless of uppercase/lowercase differences.
CREATE UNIQUE INDEX uk_categories_user_name
    ON categories (user_id, LOWER(name));

CREATE INDEX idx_categories_user_id
    ON categories(user_id);

-- Each snippet can belong to one category.
-- Deleting a category leaves its snippets intact.
ALTER TABLE snippets
ADD COLUMN category_id UUID;

ALTER TABLE snippets
ADD CONSTRAINT fk_snippets_category
    FOREIGN KEY (category_id)
    REFERENCES categories(id)
    ON DELETE SET NULL;

CREATE INDEX idx_snippets_category_id
    ON snippets(category_id);
