ALTER TABLE savings_goals ADD COLUMN description VARCHAR(1000);
ALTER TABLE savings_goals ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE savings_goals DROP CONSTRAINT chk_savings_status;
ALTER TABLE savings_goals ADD CONSTRAINT chk_savings_status
    CHECK (status IN ('ACTIVE', 'PAUSED', 'COMPLETED', 'ARCHIVED'));

CREATE TABLE savings_contributions (
    id UUID PRIMARY KEY,
    savings_goal_id UUID NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    note VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_savings_contributions_goal
        FOREIGN KEY (savings_goal_id) REFERENCES savings_goals(id) ON DELETE RESTRICT,
    CONSTRAINT chk_savings_contribution_type CHECK (type IN ('ADD', 'WITHDRAW')),
    CONSTRAINT chk_savings_contribution_amount_positive CHECK (amount > 0)
);
CREATE INDEX idx_savings_contributions_goal_created
    ON savings_contributions(savings_goal_id, created_at DESC);

CREATE TABLE recurring_transactions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    category_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    amount NUMERIC(19,2) NOT NULL,
    type VARCHAR(20) NOT NULL,
    frequency VARCHAR(20) NOT NULL,
    recurrence_interval INTEGER NOT NULL,
    start_date DATE NOT NULL,
    next_execution_date DATE NOT NULL,
    end_date DATE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    month_end_anchor BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recurring_transactions_user FOREIGN KEY (user_id) REFERENCES app_users(id),
    CONSTRAINT fk_recurring_transactions_owned_category
        FOREIGN KEY (category_id, user_id) REFERENCES categories(id, user_id),
    CONSTRAINT chk_recurring_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_recurring_type CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_recurring_frequency CHECK (frequency IN ('DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY')),
    CONSTRAINT chk_recurring_interval_positive CHECK (recurrence_interval > 0),
    CONSTRAINT chk_recurring_dates CHECK (end_date IS NULL OR end_date >= start_date)
);
CREATE INDEX idx_recurring_transactions_due
    ON recurring_transactions(active, next_execution_date);
CREATE INDEX idx_recurring_transactions_user
    ON recurring_transactions(user_id);

CREATE TABLE recurring_transaction_occurrences (
    id UUID PRIMARY KEY,
    recurring_transaction_id UUID NOT NULL,
    scheduled_date DATE NOT NULL,
    transaction_id UUID,
    skipped BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recurring_occurrences_definition
        FOREIGN KEY (recurring_transaction_id) REFERENCES recurring_transactions(id) ON DELETE CASCADE,
    CONSTRAINT fk_recurring_occurrences_transaction
        FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT uk_recurring_occurrence_date UNIQUE (recurring_transaction_id, scheduled_date)
);
CREATE INDEX idx_recurring_occurrences_definition_date
    ON recurring_transaction_occurrences(recurring_transaction_id, scheduled_date DESC);

CREATE TRIGGER trg_recurring_transactions_updated_at
BEFORE UPDATE ON recurring_transactions
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
