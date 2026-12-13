-- 1. Enable pgcrypto for BCrypt password hashing
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 2. Create the accounts table
CREATE TABLE IF NOT EXISTS accounts (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    company_id VARCHAR(50) NOT NULL UNIQUE,
    working_position VARCHAR(50) NOT NULL, -- SUPPLY_STAFF, STORAGE_STAFF, INSPECTOR, GENERAL_STAFF
    email VARCHAR(150) NOT NULL UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Insert 2 fake accounts per role (password for all = '123456')
INSERT INTO accounts (full_name, company_id, working_position, email, username, password_hash) VALUES
('Nguyen Minh Anh', 'EMP-SUP-001', 'SUPPLY_STAFF',  'anh.supply@pharmacy.vn',    'supply1',    crypt('123456', gen_salt('bf', 10))),
('Tran Quoc Bao',   'EMP-SUP-002', 'SUPPLY_STAFF',  'bao.supply@pharmacy.vn',    'supply2',    crypt('123456', gen_salt('bf', 10))),
('Le Thi Cam',      'EMP-STO-001', 'STORAGE_STAFF', 'cam.storage@pharmacy.vn',   'storage1',   crypt('123456', gen_salt('bf', 10))),
('Pham Van Dung',   'EMP-STO-002', 'STORAGE_STAFF', 'dung.storage@pharmacy.vn',  'storage2',   crypt('123456', gen_salt('bf', 10))),
('Hoang Thu Ha',    'EMP-INS-001', 'INSPECTOR',     'ha.inspector@pharmacy.vn',  'inspector1', crypt('123456', gen_salt('bf', 10))),
('Vu Quang Huy',    'EMP-INS-002', 'INSPECTOR',     'huy.inspector@pharmacy.vn', 'inspector2', crypt('123456', gen_salt('bf', 10))),
('Do Thanh Lan',    'EMP-GEN-001', 'GENERAL_STAFF', 'lan.staff@pharmacy.vn',     'staff1',     crypt('123456', gen_salt('bf', 10))),
('Bui Ngoc Nam',    'EMP-GEN-002', 'GENERAL_STAFF', 'nam.staff@pharmacy.vn',     'staff2',     crypt('123456', gen_salt('bf', 10)))
ON CONFLICT (username) DO NOTHING;