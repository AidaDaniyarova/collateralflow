ALTER TABLE asset ADD COLUMN maturity_date DATE;

ALTER TABLE asset DROP CONSTRAINT asset_asset_class_check;
ALTER TABLE asset ADD CONSTRAINT asset_asset_class_check
    CHECK (asset_class IN ('CASH', 'GOVERNMENT_BOND', 'CORPORATE_BOND'));

-- A published version is not edited: a change means a new version.
CREATE TABLE eligibility_policy (
    id                    UUID PRIMARY KEY,
    version               INTEGER     NOT NULL UNIQUE CHECK (version > 0),
    effective_from        TIMESTAMPTZ NOT NULL,
    allowed_asset_classes TEXT[]      NOT NULL,
    allowed_issuers       TEXT[]      NOT NULL,
    allowed_currencies    TEXT[]      NOT NULL,
    min_days_to_maturity  INTEGER     NOT NULL CHECK (min_days_to_maturity >= 0)
);
