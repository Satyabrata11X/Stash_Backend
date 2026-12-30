
CREATE TABLE snippets (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    title VARCHAR(150) NOT NULL,
    description TEXT,

    language VARCHAR(50) NOT NULL,
    code_content TEXT NOT NULL,

    notes TEXT,

    visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_snippets_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_snippets_visibility
        CHECK (visibility IN ('PRIVATE', 'PUBLIC'))
);

-- Index for retrieving snippets belonging to a user.
CREATE INDEX idx_snippets_user_id
    ON snippets(user_id);

-- Index for retrieving a user's snippets by creation date.
CREATE INDEX idx_snippets_user_created_at
    ON snippets(user_id, created_at DESC);
