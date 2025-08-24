-- == BUDGET PLANNING (PostgreSQL) ==

-- 1) Main table for monthly budget plans
CREATE TABLE IF NOT EXISTS budget_plan (
                                           id           BIGSERIAL PRIMARY KEY,
                                           user_id      BIGINT       NOT NULL,
                                           year_month   VARCHAR(7)      NOT NULL,              -- format 'YYYY-MM'
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    locked       BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_budget_plan_user_month UNIQUE (user_id, year_month),
    CONSTRAINT ck_year_month_format CHECK (year_month ~ '^\d{4}-(0[1-9]|1[0-2])$')
    );

-- 2) Items for each budget plan
CREATE TABLE IF NOT EXISTS budget_item (
                                           id              BIGSERIAL PRIMARY KEY,
                                           plan_id         BIGINT      NOT NULL,
                                           category_id     VARCHAR(64) NOT NULL,            -- e.g. FOOD, TRANSPORT, ...
    amount_planned  NUMERIC(14,2) NOT NULL,
    note            VARCHAR(255),

    CONSTRAINT fk_item_plan
    FOREIGN KEY (plan_id) REFERENCES budget_plan(id) ON DELETE CASCADE,

    CONSTRAINT uk_item_plan_category UNIQUE (plan_id, category_id)
    );

-- 3) Indexes for performance
CREATE INDEX IF NOT EXISTS ix_budget_plan_user_month ON budget_plan (user_id, year_month);
CREATE INDEX IF NOT EXISTS ix_budget_item_plan_id     ON budget_item (plan_id);

-- 4) Trigger to auto-update updated_at
CREATE OR REPLACE FUNCTION set_updated_at() RETURNS trigger AS $$
BEGIN
  NEW.updated_at := now();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_budget_plan_updated_at ON budget_plan;
CREATE TRIGGER trg_budget_plan_updated_at
    BEFORE UPDATE ON budget_plan
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
