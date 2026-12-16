ALTER TABLE member
    ADD COLUMN login_id VARCHAR(20) NOT NULL AFTER id,
    ADD CONSTRAINT uk_member_login_id UNIQUE (login_id);
