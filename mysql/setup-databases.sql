-- =============================================================================
-- E-Commerce Microservices - MySQL database setup
-- Run this script in MySQL Workbench (connected as root or admin user)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS auth_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS order_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS payment_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS notification_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Application user (matches application.properties in each service)
CREATE USER IF NOT EXISTS 'ecommerce'@'localhost' IDENTIFIED BY 'ecommerce';

GRANT ALL PRIVILEGES ON auth_db.* TO 'ecommerce'@'localhost';
GRANT ALL PRIVILEGES ON order_db.* TO 'ecommerce'@'localhost';
GRANT ALL PRIVILEGES ON payment_db.* TO 'ecommerce'@'localhost';
GRANT ALL PRIVILEGES ON notification_db.* TO 'ecommerce'@'localhost';

FLUSH PRIVILEGES;

-- Verify
SHOW DATABASES LIKE '%_db';
SELECT user, host FROM mysql.user WHERE user = 'ecommerce';
