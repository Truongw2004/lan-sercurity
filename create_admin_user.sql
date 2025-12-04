USE intrusion_alert_system;
INSERT INTO users (username, password, role)
VALUES ('admin', 'admin', 'admin')
ON DUPLICATE KEY UPDATE password = VALUES(password);




