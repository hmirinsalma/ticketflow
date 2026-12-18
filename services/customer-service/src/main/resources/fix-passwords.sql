-- Script pour hasher tous les mots de passe existants
-- Mot de passe par défaut: "password123"
-- Hash BCrypt: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhCa

UPDATE customers 
SET password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhCa'
WHERE password = 'CHANGE_ME' OR LENGTH(password) < 50;

-- Vérifier les mises à jour
SELECT id, email, LEFT(password, 20) as password_hash, role FROM customers;
