
CREATE TABLE snippet_shares (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    snippet_id UUID NOT NULL,
    owner_id UUID NOT NULL,
    recipient_id UUID NOT NULL,

    permission VARCHAR(20) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_shares_snippet
        FOREIGN KEY (snippet_id)
        REFERENCES snippets(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_shares_owner
        FOREIGN KEY (owner_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_shares_recipient
        FOREIGN KEY (recipient_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_share_permission
        CHECK (permission IN ('VIEW', 'EDIT')),

    CONSTRAINT uk_snippet_share_recipient
        UNIQUE (snippet_id, recipient_id),

    CONSTRAINT chk_share_different_users
        CHECK (owner_id <> recipient_id)
);

CREATE INDEX idx_snippet_shares_owner
    ON snippet_shares(owner_id);

CREATE INDEX idx_snippet_shares_recipient
    ON snippet_shares(recipient_id);

CREATE INDEX idx_snippet_shares_snippet
    ON snippet_shares(snippet_id);
