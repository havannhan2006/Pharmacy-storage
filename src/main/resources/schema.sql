-- PostgreSQL Schema for Pharmacy Storage Management System
-- Drop existing tables in reverse dependency order for clean re-runs
DROP TABLE IF EXISTS good_receipts_items CASCADE;
DROP TABLE IF EXISTS good_receipts CASCADE;
DROP TABLE IF EXISTS inspection_items CASCADE;
DROP TABLE IF EXISTS inspection_reports CASCADE;
DROP TABLE IF EXISTS purchase_request_items CASCADE;
DROP TABLE IF EXISTS purchase_requests CASCADE;
DROP TABLE IF EXISTS purchase_plan_items CASCADE;
DROP TABLE IF EXISTS purchase_plans CASCADE;
DROP TABLE IF EXISTS medicine_batches CASCADE;
DROP TABLE IF EXISTS medicines CASCADE;
DROP TABLE IF EXISTS suppliers CASCADE;
DROP TABLE IF EXISTS warehouses CASCADE;

-- 1. Warehouses
CREATE TABLE warehouses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    location VARCHAR(255),
    storage_type VARCHAR(50) NOT NULL
);

-- 2. Suppliers
CREATE TABLE suppliers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    address VARCHAR(255),
    tax_code VARCHAR(50) UNIQUE
);

-- 3. Medicines (Main Catalog)
CREATE TABLE medicines (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    active_ingredient VARCHAR(255),
    concentration VARCHAR(100),
    unit VARCHAR(50) NOT NULL,
    packaging VARCHAR(150),
    control_type VARCHAR(50) NOT NULL DEFAULT 'NORMAL',
    preservation_temp VARCHAR(50)
);

-- 4. Medicine Batches
CREATE TABLE medicine_batches (
    id BIGSERIAL PRIMARY KEY,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    warehouse_id BIGINT NOT NULL REFERENCES warehouses(id),
    supplier_id BIGINT REFERENCES suppliers(id),
    lot_number VARCHAR(100) NOT NULL,
    expiration_date DATE NOT NULL,
    import_date DATE NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    import_price NUMERIC(15, 2) NOT NULL,
    selling_price NUMERIC(15, 2) NOT NULL
);

-- 5. Purchase Plans
CREATE TABLE purchase_plans (
    id BIGSERIAL PRIMARY KEY,
    plan_code VARCHAR(50) NOT NULL UNIQUE,
    warehouse_id BIGINT NOT NULL REFERENCES warehouses(id),
    plan_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT'
);

-- 6. Purchase Plan Items
CREATE TABLE purchase_plan_items (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL REFERENCES purchase_plans(id) ON DELETE CASCADE,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    quantity INT NOT NULL,
    supplier_id BIGINT REFERENCES suppliers(id),
    reason VARCHAR(255),
    note VARCHAR(255)
);

-- 7. Purchase Requests
CREATE TABLE purchase_requests (
    id BIGSERIAL PRIMARY KEY,
    request_code VARCHAR(50) NOT NULL UNIQUE,
    plan_id BIGINT REFERENCES purchase_plans(id),
    warehouse_id BIGINT NOT NULL REFERENCES warehouses(id),
    request_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    approver_comment VARCHAR(255)
);

-- 8. Purchase Request Items
CREATE TABLE purchase_request_items (
    id BIGSERIAL PRIMARY KEY,
    request_id BIGINT NOT NULL REFERENCES purchase_requests(id) ON DELETE CASCADE,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    quantity INT NOT NULL,
    supplier_id BIGINT REFERENCES suppliers(id)
);

-- 9. Inspection Reports
CREATE TABLE inspection_reports (
    id BIGSERIAL PRIMARY KEY,
    report_code VARCHAR(50) NOT NULL UNIQUE,
    request_id BIGINT NOT NULL REFERENCES purchase_requests(id),
    warehouse_id BIGINT NOT NULL REFERENCES warehouses(id),
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    inspector VARCHAR(150)
);

-- 10. Inspection Items
CREATE TABLE inspection_items (
    id BIGSERIAL PRIMARY KEY,
    report_id BIGINT NOT NULL REFERENCES inspection_reports(id) ON DELETE CASCADE,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    lot_number VARCHAR(100) NOT NULL,
    expiration_date DATE NOT NULL,
    import_date DATE NOT NULL,
    received_qty INT NOT NULL,
    missing_qty INT NOT NULL DEFAULT 0,
    returned_qty INT NOT NULL DEFAULT 0,
    return_reason VARCHAR(255),
    vat_price NUMERIC(15, 2),
    sensory_check VARCHAR(100),
    storage_temp VARCHAR(50)
);

-- 11. Good Receipts
CREATE TABLE good_receipts (
    id BIGSERIAL PRIMARY KEY,
    receipt_no VARCHAR(50) NOT NULL UNIQUE,
    inspection_id BIGINT NOT NULL REFERENCES inspection_reports(id),
    warehouse_id BIGINT NOT NULL REFERENCES warehouses(id),
    supplier_id BIGINT NOT NULL REFERENCES suppliers(id),
    receipt_date DATE NOT NULL,
    invoice_no VARCHAR(100),
    invoice_date DATE,
    accounting_code VARCHAR(50),
    vat_rate NUMERIC(5, 2),
    total_amount NUMERIC(15, 2),
    signatories VARCHAR(255)
);

-- 12. Good Receipts Items
CREATE TABLE good_receipts_items (
    id BIGSERIAL PRIMARY KEY,
    receipt_id BIGINT NOT NULL REFERENCES good_receipts(id) ON DELETE CASCADE,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    lot_number VARCHAR(100) NOT NULL,
    actual_qty INT NOT NULL,
    import_price NUMERIC(15, 2),
    vat_price NUMERIC(15, 2),
    line_total NUMERIC(15, 2),
    bhyt_price NUMERIC(15, 2),
    profit_margin_percent NUMERIC(5, 2),
    selling_price NUMERIC(15, 2)
);
