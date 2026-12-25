-- Requirements are supplied from outside; the system never calculates them.
CREATE TABLE margin_requirement (
    id           UUID PRIMARY KEY,
    portfolio_id UUID           NOT NULL REFERENCES portfolio (id),
    margin_type  TEXT           NOT NULL CHECK (margin_type IN ('INITIAL', 'VARIATION')),
    amount       NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    currency     TEXT           NOT NULL CHECK (currency = 'GBP'),
    source       TEXT           NOT NULL,
    received_at  TIMESTAMPTZ    NOT NULL,
    due_at       TIMESTAMPTZ    NOT NULL,
    CHECK (due_at > received_at)
);
