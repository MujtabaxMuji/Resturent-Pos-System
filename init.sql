CREATE DATABASE IF NOT EXISTS customerservice;
CREATE DATABASE IF NOT EXISTS orderservices;
CREATE DATABASE IF NOT EXISTS payment_service;

-- Existing user ko direct privileges dein
GRANT ALL PRIVILEGES ON customerservice.* TO 'Muji'@'%';
GRANT ALL PRIVILEGES ON orderservices.* TO 'Muji'@'%';
GRANT ALL PRIVILEGES ON payment_service.* TO 'Muji'@'%';

FLUSH PRIVILEGES;
