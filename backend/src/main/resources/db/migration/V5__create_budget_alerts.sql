CREATE TABLE budget_alerts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    budget_id UUID NOT NULL,
    alert_type VARCHAR(20) NOT NULL,
    message VARCHAR(500) NOT NULL,
    read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_budget_alerts_user FOREIGN KEY (user_id) REFERENCES app_users(id),
    CONSTRAINT fk_budget_alerts_budget FOREIGN KEY (budget_id) REFERENCES budgets(id) ON DELETE CASCADE,
    CONSTRAINT chk_budget_alert_type CHECK (alert_type IN ('WARNING_80','EXCEEDED_100')),
    CONSTRAINT uk_budget_alert_budget_type UNIQUE (budget_id, alert_type)
);

CREATE INDEX idx_budget_alerts_user_created
    ON budget_alerts(user_id, created_at DESC);
CREATE INDEX idx_budget_alerts_user_unread
    ON budget_alerts(user_id, read) WHERE read = FALSE;

CREATE TRIGGER trg_budget_alerts_updated_at
BEFORE UPDATE ON budget_alerts
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
