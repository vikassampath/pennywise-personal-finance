CREATE UNIQUE INDEX uk_app_users_email_normalized
    ON app_users (lower(email));
