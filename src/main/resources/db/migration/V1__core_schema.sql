CREATE TABLE institution (
    id   UUID PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE portfolio (
    id                 UUID PRIMARY KEY,
    institution_id     UUID NOT NULL REFERENCES institution (id),
    name               TEXT NOT NULL,
    reporting_currency TEXT NOT NULL CHECK (reporting_currency = 'GBP'), -- MVP is GBP-only
    UNIQUE (institution_id, name)
);

-- The instrument itself, independent of who holds it.
CREATE TABLE asset (
    id          UUID PRIMARY KEY,
    identifier  TEXT NOT NULL UNIQUE,
    name        TEXT NOT NULL,
    asset_class TEXT NOT NULL CHECK (asset_class IN ('CASH', 'GOVERNMENT_BOND')),
    issuer      TEXT NOT NULL
);

CREATE TABLE custody_account (
    id             UUID PRIMARY KEY,
    institution_id UUID NOT NULL REFERENCES institution (id),
    name           TEXT NOT NULL,
    location       TEXT NOT NULL,
    UNIQUE (institution_id, name)
);

-- One portfolio's holding of an asset in one custody account.
CREATE TABLE asset_holding (
    id                 UUID PRIMARY KEY,
    portfolio_id       UUID NOT NULL REFERENCES portfolio (id),
    asset_id           UUID NOT NULL REFERENCES asset (id),
    custody_account_id UUID NOT NULL REFERENCES custody_account (id),
    UNIQUE (portfolio_id, asset_id, custody_account_id)
);

-- Append a row for each new valuation; never overwrite an old one.
CREATE TABLE holding_valuation (
    holding_id   UUID           NOT NULL REFERENCES asset_holding (id),
    valued_at    TIMESTAMPTZ    NOT NULL,
    market_value NUMERIC(19, 2) NOT NULL CHECK (market_value >= 0),
    currency     TEXT           NOT NULL CHECK (currency = 'GBP'),
    PRIMARY KEY (holding_id, valued_at)
);

-- A published version is not edited: a change means a new version.
CREATE TABLE haircut_schedule (
    id             UUID PRIMARY KEY,
    version        INTEGER     NOT NULL UNIQUE CHECK (version > 0),
    effective_from TIMESTAMPTZ NOT NULL
);

-- Haircuts are fractions: 0.02 means 2%.
CREATE TABLE haircut_rate (
    schedule_id UUID          NOT NULL REFERENCES haircut_schedule (id),
    asset_id    UUID          NOT NULL REFERENCES asset (id),
    haircut     NUMERIC(7, 6) NOT NULL CHECK (haircut BETWEEN 0 AND 1),
    PRIMARY KEY (schedule_id, asset_id)
);
