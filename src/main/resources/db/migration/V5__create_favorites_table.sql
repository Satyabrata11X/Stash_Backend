
CREATE TABLE favorites (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,
    snippet_id UUID NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_favorites_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_favorites_snippet
        FOREIGN KEY (snippet_id)
        REFERENCES snippets(id)
        ON DELETE CASCADE,

    CONSTRAINT uk_favorites_user_snippet
        UNIQUE (user_id, snippet_id)
);

CREATE INDEX idx_favorites_user_id
    ON favorites(user_id);

CREATE INDEX idx_favorites_snippet_id
    ON favorites(snippet_id);

CREATE INDEX idx_favorites_user_created_at
    ON favorites(user_id, created_at DESC);
