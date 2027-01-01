-- Apply once before starting this release. Existing accounts remain enabled.
ALTER TABLE `user` ADD COLUMN `account_enabled` tinyint(1) NOT NULL DEFAULT 1;
