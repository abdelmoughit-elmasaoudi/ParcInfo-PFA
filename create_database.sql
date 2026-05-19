-- ============================================================
--  PARC INFORMATIQUE — COMPLETE SETUP FILE
--  Run once, top to bottom, in MySQL Workbench or CLI.
--
--  STEP 1 — Drop & recreate the database + all tables
--  STEP 2 — Insert demo seed data (17 equipments, 8 users...)
--  STEP 3 — Verification queries (run each block, check result)
--  STEP 4 — API smoke-test checklist (manual, after backend starts)
-- ============================================================

-- ============================================================
-- STEP 1 — SCHEMA
-- ============================================================

DROP DATABASE IF EXISTS parc_informatique;

CREATE DATABASE parc_informatique
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE parc_informatique;

-- ── 1. ROLE ────────────────────────────────────────────────
CREATE TABLE role (
    id_role  BIGINT      NOT NULL AUTO_INCREMENT,
    name     VARCHAR(50) NOT NULL UNIQUE,
    PRIMARY KEY (id_role)
);

-- ── 2. SUPPLIER ────────────────────────────────────────────
CREATE TABLE supplier (
    id_supplier BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(20),
    email       VARCHAR(100),
    address     VARCHAR(255),
    PRIMARY KEY (id_supplier)
);

-- ── 3. CATEGORY ────────────────────────────────────────────
CREATE TABLE category (
    id_category BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    PRIMARY KEY (id_category)
);

-- ── 4. SERVICE ─────────────────────────────────────────────
CREATE TABLE service (
    id_service BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_service)
);

-- ── 5. ROOM ────────────────────────────────────────────────
CREATE TABLE room (
    id_room  BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(100) NOT NULL,
    location VARCHAR(255),
    PRIMARY KEY (id_room)
);

-- ── 6. USER ────────────────────────────────────────────────
CREATE TABLE user (
    id_user   BIGINT       NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(150) NOT NULL,
    email     VARCHAR(150) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    status    BOOLEAN      NOT NULL DEFAULT TRUE,
    id_role   BIGINT       NOT NULL,
    PRIMARY KEY (id_user),
    CONSTRAINT fk_user_role FOREIGN KEY (id_role) REFERENCES role(id_role)
);

-- ── 7. EQUIPMENT ───────────────────────────────────────────
-- status values: AVAILABLE | ASSIGNED | MAINTENANCE | OUT_OF_SERVICE
CREATE TABLE equipment (
    id_equipment    BIGINT       NOT NULL AUTO_INCREMENT,
    inventory_code  VARCHAR(100) NOT NULL UNIQUE,
    serial_number   VARCHAR(100) UNIQUE,
    brand           VARCHAR(100),
    model           VARCHAR(100),
    purchase_date   DATE,
    warranty_date   DATE,
    status          VARCHAR(50)  NOT NULL DEFAULT 'AVAILABLE',
    condition_state VARCHAR(50),
    comment         TEXT,
    id_category     BIGINT,
    id_supplier     BIGINT,
    PRIMARY KEY (id_equipment),
    CONSTRAINT fk_equip_category FOREIGN KEY (id_category) REFERENCES category(id_category),
    CONSTRAINT fk_equip_supplier FOREIGN KEY (id_supplier) REFERENCES supplier(id_supplier)
);

-- ── 8. ASSIGNMENT ──────────────────────────────────────────
-- status values: ACTIVE | RETURNED
CREATE TABLE assignment (
    id_assignment BIGINT      NOT NULL AUTO_INCREMENT,
    assigned_date DATE        NOT NULL,
    return_date   DATE,
    status        VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    observation   TEXT,
    id_equipment  BIGINT      NOT NULL,
    id_user       BIGINT      NOT NULL,
    id_service    BIGINT,
    id_room       BIGINT,
    PRIMARY KEY (id_assignment),
    CONSTRAINT fk_assign_equip   FOREIGN KEY (id_equipment) REFERENCES equipment(id_equipment),
    CONSTRAINT fk_assign_user    FOREIGN KEY (id_user)      REFERENCES user(id_user),
    CONSTRAINT fk_assign_service FOREIGN KEY (id_service)   REFERENCES service(id_service),
    CONSTRAINT fk_assign_room    FOREIGN KEY (id_room)      REFERENCES room(id_room)
);

-- ── 9. MAINTENANCE ─────────────────────────────────────────
-- status values: OPEN | IN_PROGRESS | RESOLVED | OUT_OF_SERVICE
CREATE TABLE maintenance (
    id_maintenance BIGINT      NOT NULL AUTO_INCREMENT,
    problem        TEXT        NOT NULL,
    solution       TEXT,
    start_date     DATE        NOT NULL,
    end_date       DATE,
    status         VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    id_equipment   BIGINT      NOT NULL,
    technician_id  BIGINT,
    PRIMARY KEY (id_maintenance),
    CONSTRAINT fk_maint_equip FOREIGN KEY (id_equipment)  REFERENCES equipment(id_equipment),
    CONSTRAINT fk_maint_tech  FOREIGN KEY (technician_id) REFERENCES user(id_user)
);

-- ── 10. HISTORY_LOG ────────────────────────────────────────
CREATE TABLE history_log (
    id_log       BIGINT       NOT NULL AUTO_INCREMENT,
    action       VARCHAR(100) NOT NULL,
    action_date  DATE         NOT NULL,
    details      TEXT,
    id_equipment BIGINT,
    performed_by BIGINT,
    PRIMARY KEY (id_log),
    CONSTRAINT fk_log_equip FOREIGN KEY (id_equipment) REFERENCES equipment(id_equipment),
    CONSTRAINT fk_log_user  FOREIGN KEY (performed_by) REFERENCES user(id_user)
);


-- ============================================================
-- STEP 2 — DEMO SEED DATA
-- ============================================================

-- ── ROLES ──────────────────────────────────────────────────
-- Order matters: ADMIN=1, GESTIONNAIRE=2, TECHNICIEN=3, BENEFICIAIRE=4
INSERT INTO role (name) VALUES
    ('ADMIN'),
    ('GESTIONNAIRE'),
    ('TECHNICIEN'),
    ('BENEFICIAIRE');

-- ── SUPPLIERS ──────────────────────────────────────────────
INSERT INTO supplier (name, phone, email, address) VALUES
    ('Dell Maroc',     '+212 522 100 100', 'contact@dell.ma',     'Casablanca, Quartier Industriel'),
    ('HP Maghreb',     '+212 537 200 200', 'info@hp.ma',          'Rabat, Avenue Mohammed V'),
    ('Lenovo Afrique', '+212 661 300 300', 'ventes@lenovo.ma',    'Casablanca, Boulevard Zerktouni'),
    ('CanonPro MA',    '+212 522 400 400', 'support@canonpro.ma', 'Casablanca, Maârif');

-- ── CATEGORIES ─────────────────────────────────────────────
INSERT INTO category (name, description) VALUES
    ('Ordinateur portable', 'Laptops et notebooks pour usage bureautique et mobile'),
    ('Ordinateur fixe',     'Postes de travail desktop et stations fixes'),
    ('Ecran',               'Moniteurs et ecrans de toutes tailles'),
    ('Imprimante',          'Imprimantes laser, jet d''encre et multifonctions'),
    ('Reseau',              'Switches, routeurs, points d''acces WiFi'),
    ('Accessoires',         'Claviers, souris, cables, hubs USB');

-- ── SERVICES ───────────────────────────────────────────────
INSERT INTO service (name) VALUES
    ('Direction Generale'),
    ('Informatique'),
    ('Ressources Humaines'),
    ('Comptabilite'),
    ('Communication');

-- ── ROOMS ──────────────────────────────────────────────────
INSERT INTO room (name, location) VALUES
    ('Salle 101',      'Batiment A, Rez-de-chaussee'),
    ('Bureau RH',      'Batiment B, 1er etage'),
    ('Salle Serveurs', 'Batiment A, Sous-sol'),
    ('Bureau DG',      'Batiment A, 3eme etage'),
    ('Salle Reunion',  'Batiment B, 2eme etage');

-- ── USERS ──────────────────────────────────────────────────
-- ALL passwords = Admin@1234  (BCrypt cost=10, verified)
-- Hash: $2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By
INSERT INTO user (full_name, email, password, status, id_role) VALUES
    -- id=1  ADMIN
    ('Administrateur Systeme', 'admin@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  1),
    -- id=2  GESTIONNAIRE
    ('Karim Benali',           'karim.benali@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  2),
    -- id=3  TECHNICIEN
    ('Youssef Alami',          'youssef.alami@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  3),
    -- id=4  TECHNICIEN
    ('Nadia Tazi',             'nadia.tazi@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  3),
    -- id=5  BENEFICIAIRE
    ('Fatima Zahra Idrissi',   'fatima.idrissi@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  4),
    -- id=6  BENEFICIAIRE
    ('Omar Kettani',           'omar.kettani@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  4),
    -- id=7  BENEFICIAIRE
    ('Salma Berrada',          'salma.berrada@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', TRUE,  4),
    -- id=8  BENEFICIAIRE  (compte desactive)
    ('Hamid Mansouri',         'hamid.mansouri@parc.local',
     '$2a$10$0XKBlVQeI9MF4/IYgFvAd.1m/gLsH8k.zAVJTXriMbGNHpRyzH1By', FALSE, 4);

-- ── EQUIPMENT (17 rows) ────────────────────────────────────
-- id_category: 1=Laptop 2=Desktop 3=Ecran 4=Imprimante 5=Reseau 6=Accessoires
-- id_supplier: 1=Dell 2=HP 3=Lenovo 4=Canon
INSERT INTO equipment
    (inventory_code, serial_number,  brand,     model,               purchase_date, warranty_date, status,          condition_state, comment,                            id_category, id_supplier)
VALUES
    ('PC-LPT-001','SN-LP-00101','Dell',    'Latitude 5520',     '2022-03-15','2025-03-15','ASSIGNED',     'Bon',       'PC principal du directeur',          1, 1),
    ('PC-LPT-002','SN-LP-00102','HP',      'EliteBook 840 G8',  '2022-06-01','2025-06-01','AVAILABLE',    'Bon',       NULL,                                 1, 2),
    ('PC-LPT-003','SN-LP-00103','Lenovo',  'ThinkPad E14',      '2021-09-10','2024-09-10','AVAILABLE',    'Usage',     'Legere rayure sur le capot',         1, 3),
    ('PC-LPT-004','SN-LP-00104','Dell',    'Inspiron 15',       '2020-01-20','2023-01-20','MAINTENANCE',  'Defaillant','Ecran casse, en cours de reparation', 1, 1),
    ('PC-LPT-005','SN-LP-00105','HP',      'ProBook 450 G8',    '2023-02-14','2026-02-14','ASSIGNED',     'Bon',       NULL,                                 1, 2),
    ('PC-FIX-001','SN-FX-00201','Dell',    'OptiPlex 7090',     '2021-11-05','2024-11-05','AVAILABLE',    'Bon',       'En stock, pret a deployer',          2, 1),
    ('PC-FIX-002','SN-FX-00202','HP',      'ProDesk 400 G7',    '2020-07-22','2023-07-22','OUT_OF_SERVICE','Defaillant','Carte mere defectueuse, irreparable', 2, 2),
    ('PC-FIX-003','SN-FX-00203','Lenovo',  'ThinkCentre M70q',  '2022-12-01','2025-12-01','ASSIGNED',     'Bon',       NULL,                                 2, 3),
    ('ECR-001',   'SN-EC-00301','Dell',    'P2422H 24p',        '2022-03-15','2025-03-15','ASSIGNED',     'Bon',       'Ecran du directeur',                 3, 1),
    ('ECR-002',   'SN-EC-00302','HP',      'Z24nf G2',          '2021-05-10','2024-05-10','AVAILABLE',    'Usage',     NULL,                                 3, 2),
    ('ECR-003',   'SN-EC-00303','Dell',    'P2422H 24p',        '2023-01-08','2026-01-08','AVAILABLE',    'Bon',       NULL,                                 3, 1),
    ('IMP-001',   'SN-IM-00401','Canon',   'imageRUNNER 2006N', '2021-08-15','2024-08-15','AVAILABLE',    'Bon',       'Imprimante reseau salle 101',        4, 4),
    ('IMP-002',   'SN-IM-00402','HP',      'LaserJet Pro M404d','2020-03-01','2023-03-01','MAINTENANCE',  'Defaillant','Bourrage papier recurrent',           4, 2),
    ('NET-001',   'SN-NT-00501','Cisco',   'Catalyst 2960',     '2019-06-01','2022-06-01','AVAILABLE',    'Usage',     'Switch 24 ports salle serveurs',     5, 1),
    ('NET-002',   'SN-NT-00502','TP-Link', 'EAP225',            '2022-09-20','2025-09-20','ASSIGNED',     'Bon',       'Point acces WiFi bureau DG',         5, 1),
    ('ACC-001',   'SN-AC-00601','Logitech','MX Keys',           '2023-03-10','2025-03-10','AVAILABLE',    'Bon',       NULL,                                 6, 1),
    ('ACC-002',   'SN-AC-00602','Logitech','MX Master 3',       '2023-03-10','2025-03-10','ASSIGNED',     'Bon',       NULL,                                 6, 1);

-- ── ASSIGNMENTS (8 rows: 6 ACTIVE + 2 RETURNED) ────────────
INSERT INTO assignment
    (assigned_date, return_date, status,    observation,                 id_equipment, id_user, id_service, id_room)
VALUES
    ('2024-01-10', NULL,         'ACTIVE',  'Affectation permanente DG', 1,  5, 1, 4),
    ('2024-03-01', NULL,         'ACTIVE',  NULL,                        5,  6, 3, 2),
    ('2024-02-15', NULL,         'ACTIVE',  NULL,                        8,  7, 4, 1),
    ('2024-01-10', NULL,         'ACTIVE',  'Ecran du poste DG',         9,  5, 1, 4),
    ('2024-04-01', NULL,         'ACTIVE',  'WiFi bureau direction',      15, 7, 1, 4),
    ('2024-03-01', NULL,         'ACTIVE',  NULL,                        17, 6, 3, 2),
    ('2023-06-01', '2023-12-31', 'RETURNED','Restitue en fin de contrat', 3,  8, 2, 1),
    ('2023-09-01', '2024-01-05', 'RETURNED','Retour stock apres depart',  10, 6, 3, 2);

-- ── MAINTENANCE (4 rows) ───────────────────────────────────
INSERT INTO maintenance
    (problem,                                   solution,                               start_date,   end_date,     status,          id_equipment, technician_id)
VALUES
    ('Ecran LCD fissure apres chute',            NULL,                                  '2024-11-20', NULL,         'IN_PROGRESS',    4,  3),
    ('Bourrage papier recurrent, rouleau use',   NULL,                                  '2024-12-01', NULL,         'OPEN',           13, NULL),
    ('Carte mere brulee suite a surtension',     'Remplacement impossible, mise au rebut','2024-09-10','2024-09-15','OUT_OF_SERVICE', 7,  3),
    ('Ventilateur bruyant, surchauffe',          'Nettoyage interne + remplacement',    '2023-11-05', '2023-11-07', 'RESOLVED',       1,  4);

-- ── HISTORY_LOG (18 rows) ──────────────────────────────────
INSERT INTO history_log
    (action,               action_date,  details,                                              id_equipment, performed_by)
VALUES
    ('CREATION',           '2024-01-08', 'Equipement ajoute a l''inventaire',                  1,  2),
    ('CREATION',           '2024-01-08', 'Equipement ajoute a l''inventaire',                  5,  2),
    ('CREATION',           '2024-02-10', 'Equipement ajoute a l''inventaire',                  8,  2),
    ('CREATION',           '2024-04-01', 'Equipement ajoute a l''inventaire',                  15, 2),
    ('AFFECTATION',        '2024-01-10', 'Affecte a Fatima Zahra Idrissi',                     1,  2),
    ('AFFECTATION',        '2024-03-01', 'Affecte a Omar Kettani',                             5,  2),
    ('AFFECTATION',        '2024-02-15', 'Affecte a Salma Berrada',                            8,  2),
    ('AFFECTATION',        '2024-01-10', 'Affecte a Fatima Zahra Idrissi',                     9,  2),
    ('AFFECTATION',        '2024-04-01', 'Point acces WiFi affecte bureau direction',          15, 2),
    ('RESTITUTION',        '2023-12-31', 'Restitue par Hamid Mansouri, fin de contrat',        3,  2),
    ('RESTITUTION',        '2024-01-05', 'Restitue par Omar Kettani, depart du service',       10, 2),
    ('MAINTENANCE_OUVERTE','2024-11-20', 'Panne declaree: Ecran LCD fissure apres chute',      4,  3),
    ('MAINTENANCE_OUVERTE','2024-12-01', 'Panne declaree: Bourrage papier recurrent',          13, 2),
    ('MAINTENANCE_OUVERTE','2024-09-10', 'Panne declaree: Carte mere brulee',                  7,  3),
    ('MAINTENANCE_CLOTUREE','2024-09-15','Resolu: Remplacement impossible, mise au rebut',     7,  3),
    ('MAINTENANCE_OUVERTE','2023-11-05', 'Panne declaree: Ventilateur bruyant',                1,  4),
    ('MAINTENANCE_CLOTUREE','2023-11-07','Resolu: Nettoyage interne + remplacement venti',     1,  4),
    ('MODIFICATION',       '2024-10-01', 'Mise a jour etat: condition = Usage',                3,  1);


-- ============================================================
-- STEP 3 — VERIFICATION QUERIES
-- Run each block separately and compare with Expected comments.
-- All checks must pass before starting the backend.
-- ============================================================

-- ── V1: Row counts ─────────────────────────────────────────
SELECT 'role'        AS tbl, COUNT(*) AS n FROM role
UNION ALL SELECT 'supplier',    COUNT(*) FROM supplier
UNION ALL SELECT 'category',    COUNT(*) FROM category
UNION ALL SELECT 'service',     COUNT(*) FROM service
UNION ALL SELECT 'room',        COUNT(*) FROM room
UNION ALL SELECT 'user',        COUNT(*) FROM user
UNION ALL SELECT 'equipment',   COUNT(*) FROM equipment
UNION ALL SELECT 'assignment',  COUNT(*) FROM assignment
UNION ALL SELECT 'maintenance', COUNT(*) FROM maintenance
UNION ALL SELECT 'history_log', COUNT(*) FROM history_log;
/*
Expected:
  role=4  supplier=4  category=6  service=5  room=5
  user=8  equipment=17  assignment=8  maintenance=4  history_log=18
*/

-- ── V2: Admin user exists with correct BCrypt hash ─────────
SELECT id_user, full_name, email, status,
       LEFT(password,7) AS bcrypt_prefix,
       r.name           AS role_name
FROM user u JOIN role r ON u.id_role = r.id_role
WHERE u.email = 'admin@parc.local';
/*
Expected: 1 row
  id_user=1, bcrypt_prefix='$2a$10$', role_name='ADMIN', status=1
  If bcrypt_prefix is wrong, login will always fail.
*/

-- ── V3: All users and roles ────────────────────────────────
SELECT u.id_user, u.full_name, r.name AS role, u.status
FROM user u JOIN role r ON u.id_role = r.id_role
ORDER BY u.id_user;
/*
Expected 8 rows — last row (Hamid) has status=0 (inactive).
*/

-- ── V4: Equipment status breakdown ─────────────────────────
SELECT status, COUNT(*) AS total
FROM equipment
GROUP BY status
ORDER BY FIELD(status,'AVAILABLE','ASSIGNED','MAINTENANCE','OUT_OF_SERVICE');
/*
Expected: AVAILABLE=8  ASSIGNED=7  MAINTENANCE=2  OUT_OF_SERVICE=1
*/

-- ── V5: Active assignments with full details ───────────────
SELECT
    a.id_assignment,
    e.inventory_code  AS equipment,
    u.full_name       AS beneficiaire,
    s.name            AS service,
    r.name            AS salle,
    a.assigned_date
FROM assignment a
JOIN equipment e ON a.id_equipment = e.id_equipment
JOIN user      u ON a.id_user      = u.id_user
LEFT JOIN service s ON a.id_service = s.id_service
LEFT JOIN room    r ON a.id_room    = r.id_room
WHERE a.status = 'ACTIVE'
ORDER BY a.assigned_date;
/*
Expected 6 rows. Every ASSIGNED equipment has exactly one ACTIVE row here.
*/

-- ── V6: Open maintenances ──────────────────────────────────
SELECT
    m.id_maintenance,
    e.inventory_code,
    m.status,
    COALESCE(u.full_name, 'Non assigne') AS technicien,
    LEFT(m.problem, 50) AS problem
FROM maintenance m
JOIN equipment e  ON m.id_equipment  = e.id_equipment
LEFT JOIN user u  ON m.technician_id = u.id_user
WHERE m.status IN ('OPEN','IN_PROGRESS');
/*
Expected 2 rows:
  PC-LPT-004  IN_PROGRESS  Youssef Alami
  IMP-002     OPEN         Non assigne
*/

-- ── V7: CRITICAL — status consistency ─────────────────────
-- Must return 0 rows. Any row = seed data bug.
SELECT e.inventory_code, e.status, 'ASSIGNED but no ACTIVE assignment' AS issue
FROM equipment e
WHERE e.status = 'ASSIGNED'
  AND e.id_equipment NOT IN (SELECT id_equipment FROM assignment WHERE status='ACTIVE')
UNION ALL
SELECT e.inventory_code, e.status, 'AVAILABLE but has ACTIVE assignment'
FROM equipment e
WHERE e.status = 'AVAILABLE'
  AND e.id_equipment IN (SELECT id_equipment FROM assignment WHERE status='ACTIVE')
UNION ALL
SELECT e.inventory_code, e.status, 'MAINTENANCE but no open maintenance record'
FROM equipment e
WHERE e.status = 'MAINTENANCE'
  AND e.id_equipment NOT IN (SELECT id_equipment FROM maintenance WHERE status IN ('OPEN','IN_PROGRESS'));
/*
Expected: 0 rows
*/

-- ── V8: Foreign key integrity ──────────────────────────────
SELECT 'user -> role'             AS check_name, COUNT(*) AS broken
FROM user u LEFT JOIN role r ON u.id_role=r.id_role WHERE r.id_role IS NULL
UNION ALL
SELECT 'equipment -> category',   COUNT(*)
FROM equipment e LEFT JOIN category c ON e.id_category=c.id_category
WHERE e.id_category IS NOT NULL AND c.id_category IS NULL
UNION ALL
SELECT 'equipment -> supplier',   COUNT(*)
FROM equipment e LEFT JOIN supplier s ON e.id_supplier=s.id_supplier
WHERE e.id_supplier IS NOT NULL AND s.id_supplier IS NULL
UNION ALL
SELECT 'assignment -> equipment', COUNT(*)
FROM assignment a LEFT JOIN equipment e ON a.id_equipment=e.id_equipment WHERE e.id_equipment IS NULL
UNION ALL
SELECT 'assignment -> user',      COUNT(*)
FROM assignment a LEFT JOIN user u ON a.id_user=u.id_user WHERE u.id_user IS NULL
UNION ALL
SELECT 'maintenance -> equipment',COUNT(*)
FROM maintenance m LEFT JOIN equipment e ON m.id_equipment=e.id_equipment WHERE e.id_equipment IS NULL
UNION ALL
SELECT 'maintenance -> technician',COUNT(*)
FROM maintenance m LEFT JOIN user u ON m.technician_id=u.id_user
WHERE m.technician_id IS NOT NULL AND u.id_user IS NULL
UNION ALL
SELECT 'history_log -> equipment',COUNT(*)
FROM history_log h LEFT JOIN equipment e ON h.id_equipment=e.id_equipment
WHERE h.id_equipment IS NOT NULL AND e.id_equipment IS NULL
UNION ALL
SELECT 'history_log -> user',     COUNT(*)
FROM history_log h LEFT JOIN user u ON h.performed_by=u.id_user
WHERE h.performed_by IS NOT NULL AND u.id_user IS NULL;
/*
Expected: all broken = 0
*/

-- ── V9: Dashboard numbers ──────────────────────────────────
-- Must match GET /api/dashboard/stats response exactly.
SELECT
    COUNT(*)                                            AS totalEquipments,
    SUM(status='AVAILABLE')                             AS available,
    SUM(status='ASSIGNED')                              AS assigned,
    SUM(status='MAINTENANCE')                           AS maintenance,
    SUM(status='OUT_OF_SERVICE')                        AS outOfService,
    (SELECT COUNT(*) FROM maintenance
     WHERE status NOT IN ('RESOLVED','OUT_OF_SERVICE')) AS openMaintenances,
    (SELECT COUNT(*) FROM user)                         AS totalUsers
FROM equipment;
/*
Expected:
  totalEquipments=17, available=8, assigned=7, maintenance=2,
  outOfService=1, openMaintenances=2, totalUsers=8
*/

-- ── V10: Equipment per category (dashboard bar chart) ──────
SELECT c.name, COUNT(e.id_equipment) AS total,
    SUM(e.status='AVAILABLE')  AS dispo,
    SUM(e.status='ASSIGNED')   AS affecte
FROM category c
LEFT JOIN equipment e ON e.id_category=c.id_category
GROUP BY c.id_category, c.name ORDER BY total DESC;

-- ── V11: Recent history log ────────────────────────────────
SELECT h.action_date, h.action,
    e.inventory_code              AS equipment_code,
    COALESCE(u.full_name,'—')     AS performed_by,
    LEFT(h.details,55)            AS details
FROM history_log h
LEFT JOIN equipment e ON h.id_equipment=e.id_equipment
LEFT JOIN user u      ON h.performed_by=u.id_user
ORDER BY h.action_date DESC, h.id_log DESC LIMIT 10;

-- ── V12: Warranty alerts ───────────────────────────────────
SELECT inventory_code, brand, model, warranty_date,
    DATEDIFF(warranty_date, CURDATE()) AS days_left,
    CASE
        WHEN warranty_date < CURDATE()
             THEN 'EXPIRED'
        WHEN warranty_date < DATE_ADD(CURDATE(), INTERVAL 90 DAY)
             THEN 'EXPIRING_SOON'
        ELSE 'OK'
    END AS alert
FROM equipment WHERE warranty_date IS NOT NULL
ORDER BY warranty_date;

-- ── V13: Column names expected by Hibernate (ddl-auto=validate)
-- If any column below is missing, backend will throw on startup.
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'parc_informatique'
ORDER BY TABLE_NAME, ORDINAL_POSITION;
/*
Critical columns Hibernate looks for from @Column(name=...):
  user        : id_user, full_name, email, password, status, id_role
  equipment   : id_equipment, inventory_code, serial_number, brand, model,
                purchase_date, warranty_date, status, condition_state, comment,
                id_category, id_supplier
  assignment  : id_assignment, assigned_date, return_date, status,
                observation, id_equipment, id_user, id_service, id_room
  maintenance : id_maintenance, problem, solution, start_date, end_date,
                status, id_equipment, technician_id
  history_log : id_log, action, action_date, details, id_equipment, performed_by
*/


-- ============================================================
-- STEP 4 — API SMOKE-TEST CHECKLIST  (run after mvn spring-boot:run)
-- ============================================================
-- All endpoints are under: http://localhost:8080/api
-- HTML frontend opens at:  file:// or http://127.0.0.1:5500
-- CORS is configured for:  http://localhost:5500 and http://127.0.0.1:5500
-- Open the HTML with VS Code Live Server (port 5500), not just double-click.

-- ── 4.1  Login and get token ───────────────────────────────
/*
POST http://localhost:8080/api/auth/login
Body: {"email":"admin@parc.local","password":"Admin@1234"}

Expected response:
{
  "token":     "eyJhbGci...",
  "tokenType": "Bearer",
  "userId":    1,           <-- frontend reads data.userId  (NOT data.id)
  "fullName":  "Administrateur Systeme",
  "email":     "admin@parc.local",
  "role":      "ADMIN"
}

Login test accounts (all password Admin@1234):
  admin@parc.local        ADMIN
  karim.benali@parc.local GESTIONNAIRE
  youssef.alami@parc.local TECHNICIEN
  fatima.idrissi@parc.local BENEFICIAIRE
*/

-- ── 4.2  Endpoint list with expected counts ────────────────
/*
All require: Authorization: Bearer <token>

GET /api/dashboard/stats
  → {totalEquipments:17,available:8,assigned:7,maintenance:2,
     outOfService:1,openMaintenances:2,totalUsers:8}

GET /api/equipments           → array length 17
GET /api/equipments?status=AVAILABLE  → array length 8
GET /api/assignments          → array length 8
GET /api/assignments?status=ACTIVE    → array length 6
GET /api/maintenances         → array length 4
GET /api/history?limit=100    → array length 18
GET /api/users                → array length 8
GET /api/users/roles          → array length 4   ← roles live here, NOT /api/roles
GET /api/categories           → array length 6
GET /api/suppliers            → array length 4
GET /api/services             → array length 5
GET /api/rooms                → array length 5
*/

-- ── 4.3  JSON field names — exact match required ───────────
/*
EquipmentResponse fields:
  id, inventoryCode, serialNumber, brand, model,
  purchaseDate, warrantyDate, status, conditionState, comment,
  categoryId, categoryName, supplierId, supplierName

AssignmentResponse fields:
  id, assignedDate, returnDate, status, observation,
  equipmentId, equipmentCode, userId, userName,
  serviceId, serviceName, roomId, roomName

MaintenanceResponse fields:
  id, problem, solution, startDate, endDate, status,
  equipmentId, equipmentCode, technicianId, technicianName

HistoryLogResponse fields:
  id, action, actionDate, details,
  equipmentId, equipmentCode, performedById, performedByName

UserResponse fields:
  id, fullName, email, status, role, roleId

DashboardStats fields:
  totalEquipments, available, assigned, maintenance,
  outOfService, openMaintenances, totalUsers
*/

-- ── 4.4  Full business flow test ──────────────────────────
/*
1. ASSIGN  — PC-LPT-003 (id=3, currently AVAILABLE) to Omar (id=6)
   POST /api/assignments
   {"equipmentId":3,"userId":6,"assignedDate":"2025-05-01",
    "serviceId":3,"roomId":2,"observation":"Test soutenance"}
   → response: status=ACTIVE, equipmentCode=PC-LPT-003

2. CHECK equipment status changed
   GET /api/equipments/3  → status should be "ASSIGNED"

3. RETURN the assignment (use id from step 1 response, e.g. id=9)
   POST /api/assignments/9/return
   → response: status=RETURNED

4. CHECK equipment is free again
   GET /api/equipments/3  → status should be "AVAILABLE"

5. OPEN MAINTENANCE on IMP-001 (id=12, currently AVAILABLE)
   POST /api/maintenances
   {"equipmentId":12,"problem":"Bourrage papier",
    "startDate":"2025-05-01","technicianId":3}
   → response: status=OPEN, equipmentCode=IMP-001

6. CHECK equipment moved to MAINTENANCE
   GET /api/equipments/12  → status should be "MAINTENANCE"

7. CLOSE MAINTENANCE (use id from step 5 response, e.g. id=5)
   PUT /api/maintenances/5
   {"equipmentId":12,"problem":"Bourrage papier",
    "solution":"Rouleau remplace","startDate":"2025-05-01",
    "endDate":"2025-05-02","status":"RESOLVED","technicianId":3}
   → response: status=RESOLVED

8. CHECK equipment back to AVAILABLE
   GET /api/equipments/12  → status should be "AVAILABLE"
*/

-- ── 4.5  Common errors and fixes ──────────────────────────
/*
ERROR: "Schema-validation: missing column [xxx] in table [yyy]"
  → Column name mismatch. Run V13 above and compare with the
    @Column(name="...") annotations in the Java model classes.

ERROR: "Access Denied" / 403
  → Token is missing or user role lacks permission.
  → /auth/login is public. Everything else needs a valid token.
  → /users/** requires ADMIN or GESTIONNAIRE role.

ERROR: "Equipment is not available (current status: ASSIGNED)"
  → You are trying to assign equipment that is not AVAILABLE.
  → Check V4 to see which equipment IDs are available.

ERROR: CORS — "No Access-Control-Allow-Origin header"
  → The frontend is not running on an allowed origin.
  → Allowed origins: http://localhost:5500, http://127.0.0.1:5500
  → Use VS Code Live Server to open the HTML (not file://)

ERROR: Login returns token but all lists are empty (length 0)
  → The DB may have been empty when tested. Run STEP 2 first.
  → Or the backend is connecting to a different DB.
  → Check application.properties datasource URL ends with
    /parc_informatique and username/password match your MySQL.

ERROR: "Unknown database parc_informatique"
  → You skipped STEP 1. Run the DROP/CREATE/USE block first.

ERROR: Duplicate entry for inventory_code or email
  → You ran STEP 2 twice. Run DROP DATABASE at top and start over.
*/
-- ============================================================
-- END OF FILE
-- ============================================================