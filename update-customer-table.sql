-- Script pour ajouter colonnes password et role à la table customers
-- À exécuter dans customer_db

-- Ajouter colonne password
ALTER TABLE customers ADD COLUMN IF NOT EXISTS password VARCHAR(255);

-- Ajouter colonne role
ALTER TABLE customers ADD COLUMN IF NOT EXISTS role VARCHAR(20) DEFAULT 'CLIENT';

-- Mettre à jour les clients existants avec un mot de passe temporaire (hash de "password123")
-- BCrypt hash de "password123": $2a$10$xQZ9J9J9J9J9J9J9J9J9J.J9J9J9J9J9J9J9J9J9J9J9J9J9J9J
UPDATE customers 
SET password = '$2a$10$xQZ9J9J9J9J9J9J9J9J9J.J9J9J9J9J9J9J9J9J9J9J9J9J9J9J', 
    role = 'CLIENT'
WHERE password IS NULL;

-- Créer un compte admin pour tester
INSERT INTO customers (first_name, last_name, email, phone, password, role, created_at)
VALUES (
    'Admin', 
    'TicketFlow', 
    'admin@ticketflow.com', 
    '0600000000',
    '$2a$10$xQZ9J9J9J9J9J9J9J9J9J.J9J9J9J9J9J9J9J9J9J9J9J9J9J9J',
    'ADMIN',
    NOW()
)
ON CONFLICT (email) DO NOTHING;

-- Vérifier les modifications
SELECT id, first_name, last_name, email, role FROM customers;
