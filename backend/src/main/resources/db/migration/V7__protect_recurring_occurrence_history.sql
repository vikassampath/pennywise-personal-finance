ALTER TABLE recurring_transaction_occurrences
    DROP CONSTRAINT fk_recurring_occurrences_definition;

ALTER TABLE recurring_transaction_occurrences
    ADD CONSTRAINT fk_recurring_occurrences_definition
    FOREIGN KEY (recurring_transaction_id)
    REFERENCES recurring_transactions(id)
    ON DELETE RESTRICT;
