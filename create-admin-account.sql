-- Script pour créer un compte admin de test
-- À exécuter dans customer_db

-- Vérifier si les colonnes existent, sinon les créer
DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns 
                   WHERE table_name='customers' AND column_name='password') THEN
        ALTER TABLE customers ADD COLUMN password VARCHAR(255);
    END IF;
    
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns 
                   WHERE table_name='customers' AND column_name='role') THEN
        ALTER TABLE customers ADD COLUMN role VARCHAR(20) DEFAULT 'CLIENT';
    END IF;
END $$;

-- Supprimer l'admin existant s'il existe
DELETE FROM customers WHERE email = 'admin@ticketflow.com';
DELETE FROM customers WHERE email = 'client@ticketflow.com';

-- Créer le compte admin
-- Email: admin@ticketflow.com
-- Password: admin123
INSERT INTO customers (first_name, last_name, email, phone, password, role, created_at)
VALUES (
    'Admin',
    'TicketFlow',
    'admin@ticketflow.com',
    '0600000000',
    '$2a$10$N9qo8uLOickgx2ZoXn/Vu.FXDS0qNjWL0wXL6EqVLdZZ4zVLpSQ1K',
    'ADMIN',
    NOW()
);

-- Créer un compte client de test
-- Email: client@ticketflow.com
-- Password: client123
INSERT INTO customers (first_name, last_name, email, phone, password, role, created_at)
VALUES (
    'Client',
    'Test',
    'client@ticketflow.com',
    '0611111111',
    '$2a$10$XptAR0yPGLMH86KgQZPDyuL0Cx0TEZV5yP8c.YfHBzXR9j1p0hIpe',
    'CLIENT',
    NOW()
);

-- Vérifier les comptes créés
SELECT id, first_name, last_name, email, role, created_at FROM customers WHERE email IN ('admin@ticketflow.com', 'client@ticketflow.com');
