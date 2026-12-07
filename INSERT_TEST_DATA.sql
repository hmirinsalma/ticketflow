-- ========================================
-- SCRIPT DE REMPLISSAGE BASE DE DONNÉES TICKETFLOW (PostgreSQL)
-- Données de test pour My Bookings et My Tickets
-- ========================================
-- IMPORTANT: Exécuter ce script APRÈS le démarrage des services Spring Boot
-- Les services créent automatiquement les tables via JPA/Hibernate
-- ========================================

-- Nettoyer les anciennes données (optionnel)
-- DELETE FROM tickets;
-- DELETE FROM bookings;
-- DELETE FROM events;
-- DELETE FROM customers;

-- ========================================
-- 1. CUSTOMERS (Utilisateurs)
-- ========================================
-- Base: customer_db (Port 5432)
INSERT INTO customers (id, email, first_name, last_name, phone, password, role, created_at) VALUES
(1, 'salma.hmirin@ticketflow.com', 'Salma', 'Hmirin', '+212600000001', '$2a$10$example', 'CLIENT', CURRENT_TIMESTAMP),
(2, 'john.doe@ticketflow.com', 'John', 'Doe', '+212600000002', '$2a$10$example', 'CLIENT', CURRENT_TIMESTAMP),
(3, 'alice.martin@ticketflow.com', 'Alice', 'Martin', '+212600000003', '$2a$10$example', 'CLIENT', CURRENT_TIMESTAMP),
(4, 'bob.wilson@ticketflow.com', 'Bob', 'Wilson', '+212600000004', '$2a$10$example', 'CLIENT', CURRENT_TIMESTAMP),
(5, 'emma.brown@ticketflow.com', 'Emma', 'Brown', '+212600000005', '$2a$10$example', 'CLIENT', CURRENT_TIMESTAMP);

-- ========================================
-- 2. EVENTS (Événements)
-- ========================================
-- Base: event_db (Port 5433)
INSERT INTO events (id, name, description, event_date, location, category, ticket_price, available_tickets, total_tickets, status, image_url, created_at) VALUES
(1, 'Concert Rock - Metallica', 'Concert exceptionnel de Metallica à Casablanca', '2027-02-15 20:00:00', 'Stade Mohammed V, Casablanca', 'CONCERT', 500.00, 1500, 2000, 'AVAILABLE', 'https://picsum.photos/400/300?random=1', CURRENT_TIMESTAMP),
(2, 'Festival Mawazine 2027', 'Le plus grand festival de musique au Maroc', '2027-05-20 18:00:00', 'OLM Souissi, Rabat', 'FESTIVAL', 350.00, 2500, 3000, 'AVAILABLE', 'https://picsum.photos/400/300?random=2', NOW()),
(3, 'Conférence Tech Summit', 'Conférence sur les nouvelles technologies et IA', '2027-03-10 09:00:00', 'Sofitel Casablanca', 'CONFERENCE', 800.00, 450, 500, 'AVAILABLE', 'https://picsum.photos/400/300?random=3', NOW()),
(4, 'Match Raja vs Wydad', 'Derby casablancais - Finale Coupe du Trône', '2027-06-25 19:30:00', 'Stade Mohammed V, Casablanca', 'SPORT', 200.00, 5000, 10000, 'AVAILABLE', 'https://picsum.photos/400/300?random=4', NOW()),
(5, 'Pièce Théâtre - Molière', 'Le Malade Imaginaire par la troupe nationale', '2027-04-05 20:30:00', 'Théâtre Mohammed V, Rabat', 'THEATRE', 150.00, 280, 300, 'AVAILABLE', 'https://picsum.photos/400/300?random=5', NOW()),
(6, 'Festival Gnaoua 2027', 'Festival de musique Gnaoua à Essaouira', '2027-07-12 17:00:00', 'Place Moulay Hassan, Essaouira', 'FESTIVAL', 250.00, 3500, 4000, 'AVAILABLE', 'https://picsum.photos/400/300?random=6', NOW()),
(7, 'Expo Art Contemporain', 'Exhibition d''art contemporain marocain', '2027-03-01 10:00:00', 'Musée Mohammed VI, Rabat', 'EXPOSITION', 50.00, 850, 1000, 'AVAILABLE', 'https://picsum.photos/400/300?random=7', NOW()),
(8, 'Concert Jazz - Ibrahim Maalouf', 'Soirée jazz avec Ibrahim Maalouf', '2027-08-18 21:00:00', 'Théâtre Royal, Marrakech', 'CONCERT', 600.00, 450, 500, 'AVAILABLE', 'https://picsum.photos/400/300?random=8', NOW()),
(9, 'Hackathon IA 2027', 'Compétition de développement IA - 48h', '2027-04-22 08:00:00', 'EMSI Casablanca', 'CONFERENCE', 100.00, 180, 200, 'AVAILABLE', 'https://picsum.photos/400/300?random=9', NOW()),
(10, 'Comité Stand-Up', 'Soirée humour avec les meilleurs comiques', '2027-05-30 20:00:00', 'Comedy Club, Casablanca', 'SPECTACLE', 180.00, 180, 200, 'AVAILABLE', 'https://picsum.photos/400/300?random=10', NOW());

-- ========================================
-- 3. BOOKINGS (Réservations)
-- ========================================

-- Réservations pour Customer ID 1 (Salma)
INSERT INTO bookings (id, customer_id, event_id, quantity, total_price, booking_date, status, created_at) VALUES
(1, 1, 1, 2, 1000.00, '2026-12-01 10:30:00', 'CONFIRMED', '2026-12-01 10:30:00'),
(2, 1, 3, 1, 800.00, '2026-12-05 14:20:00', 'CONFIRMED', '2026-12-05 14:20:00'),
(3, 1, 5, 3, 450.00, '2026-12-07 09:15:00', 'PENDING', '2026-12-07 09:15:00'),
(4, 1, 8, 2, 1200.00, '2026-11-28 16:45:00', 'CONFIRMED', '2026-11-28 16:45:00'),
(5, 1, 6, 4, 1000.00, '2026-12-03 11:00:00', 'CONFIRMED', '2026-12-03 11:00:00');

-- Réservations pour Customer ID 2 (John)
INSERT INTO bookings (id, customer_id, event_id, quantity, total_price, booking_date, status, created_at) VALUES
(6, 2, 2, 2, 700.00, '2026-11-25 13:30:00', 'CONFIRMED', '2026-11-25 13:30:00'),
(7, 2, 4, 5, 1000.00, '2026-12-02 15:20:00', 'CONFIRMED', '2026-12-02 15:20:00'),
(8, 2, 7, 2, 100.00, '2026-11-30 10:10:00', 'CONFIRMED', '2026-11-30 10:10:00');

-- Réservations pour Customer ID 3 (Alice)
INSERT INTO bookings (id, customer_id, event_id, quantity, total_price, booking_date, status, created_at) VALUES
(9, 3, 1, 1, 500.00, '2026-12-04 12:00:00', 'CONFIRMED', '2026-12-04 12:00:00'),
(10, 3, 9, 1, 100.00, '2026-11-29 09:45:00', 'PENDING', '2026-11-29 09:45:00');

-- ========================================
-- 4. TICKETS (Tickets individuels)
-- ========================================

-- Tickets pour Booking 1 (Salma - Concert Metallica - 2 tickets)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(1, 1, 1, 1, 'TKT-METAL-001-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-METAL-001-A', '2026-12-01 10:30:05'),
(2, 1, 1, 1, 'TKT-METAL-001-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-METAL-001-B', '2026-12-01 10:30:05');

-- Tickets pour Booking 2 (Salma - Tech Summit - 1 ticket)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(3, 2, 1, 3, 'TKT-TECH-002-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-TECH-002-A', '2026-12-05 14:20:10');

-- Tickets pour Booking 3 (Salma - Théâtre - 3 tickets)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(4, 3, 1, 5, 'TKT-THEA-003-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-THEA-003-A', '2026-12-07 09:15:12'),
(5, 3, 1, 5, 'TKT-THEA-003-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-THEA-003-B', '2026-12-07 09:15:12'),
(6, 3, 1, 5, 'TKT-THEA-003-C', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-THEA-003-C', '2026-12-07 09:15:12');

-- Tickets pour Booking 4 (Salma - Jazz Ibrahim - 2 tickets)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(7, 4, 1, 8, 'TKT-JAZZ-004-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-JAZZ-004-A', '2026-11-28 16:45:08'),
(8, 4, 1, 8, 'TKT-JAZZ-004-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-JAZZ-004-B', '2026-11-28 16:45:08');

-- Tickets pour Booking 5 (Salma - Gnaoua - 4 tickets)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(9, 5, 1, 6, 'TKT-GNAO-005-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-GNAO-005-A', '2026-12-03 11:00:15'),
(10, 5, 1, 6, 'TKT-GNAO-005-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-GNAO-005-B', '2026-12-03 11:00:15'),
(11, 5, 1, 6, 'TKT-GNAO-005-C', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-GNAO-005-C', '2026-12-03 11:00:15'),
(12, 5, 1, 6, 'TKT-GNAO-005-D', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-GNAO-005-D', '2026-12-03 11:00:15');

-- Tickets pour John (Customer 2)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(13, 6, 2, 2, 'TKT-MAWA-006-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-MAWA-006-A', '2026-11-25 13:30:20'),
(14, 6, 2, 2, 'TKT-MAWA-006-B', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-MAWA-006-B', '2026-11-25 13:30:20'),
(15, 7, 2, 4, 'TKT-RAJA-007-A', 'USED', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-RAJA-007-A', '2026-12-02 15:20:25'),
(16, 7, 2, 4, 'TKT-RAJA-007-B', 'USED', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-RAJA-007-B', '2026-12-02 15:20:25');

-- Tickets pour Alice (Customer 3)
INSERT INTO tickets (id, booking_id, customer_id, event_id, ticket_code, status, qr_code_url, created_at) VALUES
(17, 9, 3, 1, 'TKT-METAL-009-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-METAL-009-A', '2026-12-04 12:00:30'),
(18, 10, 3, 9, 'TKT-HACK-010-A', 'ACTIVE', 'https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=TKT-HACK-010-A', '2026-11-29 09:45:40');

-- ========================================
-- RÉSUMÉ DES DONNÉES INSÉRÉES
-- ========================================
-- ✅ 5 Customers
-- ✅ 10 Events (différentes catégories)
-- ✅ 10 Bookings (5 pour Salma, 3 pour John, 2 pour Alice)
-- ✅ 18 Tickets (12 pour Salma, 4 pour John, 2 pour Alice)

SELECT 'Base de données remplie avec succès!' as message;
SELECT COUNT(*) as total_customers FROM customers;
SELECT COUNT(*) as total_events FROM events;
SELECT COUNT(*) as total_bookings FROM bookings;
SELECT COUNT(*) as total_tickets FROM tickets;
