-- =====================================================
-- CRÉATION DES 3 BASES DE DONNÉES MANQUANTES
-- =====================================================
-- Instructions:
-- 1. Ouvrir pgAdmin
-- 2. Se connecter au serveur PostgreSQL
-- 3. Clic droit sur "Databases" > Query Tool
-- 4. Copier-coller ce script
-- 5. Exécuter (F5)
-- =====================================================

-- Base de données pour Payment Service
CREATE DATABASE payment_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'French_France.1252'
    LC_CTYPE = 'French_France.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE payment_db IS 'Base de données pour le service de paiement';

-- Base de données pour Ticket Service
CREATE DATABASE ticket_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'French_France.1252'
    LC_CTYPE = 'French_France.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE ticket_db IS 'Base de données pour le service de tickets';

-- Base de données pour Notification Service
CREATE DATABASE notification_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'French_France.1252'
    LC_CTYPE = 'French_France.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE notification_db IS 'Base de données pour le service de notifications';
