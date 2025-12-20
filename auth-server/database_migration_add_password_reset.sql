-- Migration script to add password reset token columns to user table
-- Run this script on your database to enable password reset functionality

ALTER TABLE user 
ADD COLUMN password_reset_token VARCHAR(255) NULL,
ADD COLUMN password_reset_token_expires_at TIMESTAMP NULL;

-- Add index for faster token lookups
CREATE INDEX idx_password_reset_token ON user(password_reset_token);


