
CREATE TABLE tags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_tags_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE UNIQUE INDEX uk_tags_user_name
    ON tags (user_id, LOWER(name));

CREATE INDEX idx_tags_user_id
    ON tags(user_id);


CREATE TABLE snippet_tags (
    snippet_id UUID NOT NULL,
    tag_id UUID NOT NULL,

    PRIMARY KEY (snippet_id, tag_id),

    CONSTRAINT fk_snippet_tags_snippet
        FOREIGN KEY (snippet_id)
        REFERENCES snippets(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_snippet_tags_tag
        FOREIGN KEY (tag_id)
        REFERENCES tags(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_snippet_tags_tag_id
    ON snippet_tags(tag_id);
