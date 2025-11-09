-- ============================================
-- DiDi Print - Database schema initialization
-- MySQL Version: 8.x
-- Charset: utf8mb4
-- Collation: utf8mb4_general_ci
-- ============================================

DROP DATABASE IF EXISTS didi_print;
CREATE DATABASE didi_print CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE didi_print;

-- ============================================
-- Administrative accounts
-- ============================================
CREATE TABLE admin (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT 'Administrator ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Login username',
    password VARCHAR(100) NOT NULL COMMENT 'Password (store a hash in production)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp'
) ENGINE=InnoDB COMMENT='Platform administrators';

INSERT INTO admin (username, password)
VALUES ('admin', '123456');

-- ============================================
-- Campus & dormitory hierarchy definitions
-- ============================================
CREATE TABLE campus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Campus identifier',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT 'Campus display name',
    locked BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Whether the campus is locked for non-admin clients',
    display_order INT NOT NULL DEFAULT 0 COMMENT 'Ordering hint for UI',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp'
) ENGINE=InnoDB COMMENT='School campuses';

CREATE TABLE dormitory_section (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Dormitory section identifier',
    campus_id BIGINT NOT NULL COMMENT 'Associated campus ID',
    name VARCHAR(50) NOT NULL COMMENT 'Section display name',
    locked BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Whether the section is locked for non-admin clients',
    display_order INT NOT NULL DEFAULT 0 COMMENT 'Ordering hint within the campus',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    CONSTRAINT fk_section_campus FOREIGN KEY (campus_id) REFERENCES campus(id) ON DELETE CASCADE,
    CONSTRAINT uk_section_unique UNIQUE (campus_id, name)
) ENGINE=InnoDB COMMENT='Dormitory sections grouped by campus';

CREATE TABLE dormitory_building (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Dormitory building identifier',
    section_id BIGINT NOT NULL COMMENT 'Associated section ID',
    name VARCHAR(50) DEFAULT NULL COMMENT 'Building name; NULL represents no building differentiation',
    locked BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Whether the building is locked for non-admin clients',
    display_order INT NOT NULL DEFAULT 0 COMMENT 'Ordering hint within the section',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    CONSTRAINT fk_building_section FOREIGN KEY (section_id) REFERENCES dormitory_section(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Dormitory buildings inside sections';

ALTER TABLE dormitory_building
    ADD COLUMN name_key VARCHAR(50) GENERATED ALWAYS AS (COALESCE(name, '')) STORED,
    ADD CONSTRAINT uk_building_unique UNIQUE (section_id, name_key);

-- ============================================
-- Dormitory definitions
-- ============================================
CREATE TABLE dormitory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Dormitory room identifier',
    campus_id BIGINT NOT NULL COMMENT 'Parent campus ID',
    section_id BIGINT NOT NULL COMMENT 'Parent section ID',
    building_id BIGINT DEFAULT NULL COMMENT 'Parent building ID',
    area VARCHAR(50) NOT NULL COMMENT 'Campus display name snapshot',
    section VARCHAR(50) NOT NULL COMMENT 'Section display name snapshot',
    building VARCHAR(50) DEFAULT NULL COMMENT 'Building display name snapshot',
    room_number CHAR(3) NOT NULL COMMENT 'Three-digit dormitory room number (no leading zero)',
    building_key BIGINT GENERATED ALWAYS AS (COALESCE(building_id, 0)) STORED,
    CONSTRAINT chk_dormitory_room_number CHECK (room_number REGEXP '^[1-9][0-9]{2}$'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp'
) ENGINE=InnoDB COMMENT='Dormitory room definitions';

ALTER TABLE dormitory
    ADD CONSTRAINT fk_dormitory_campus FOREIGN KEY (campus_id) REFERENCES campus(id) ON DELETE CASCADE;

ALTER TABLE dormitory
    ADD CONSTRAINT fk_dormitory_section FOREIGN KEY (section_id) REFERENCES dormitory_section(id) ON DELETE CASCADE;

ALTER TABLE dormitory
    ADD CONSTRAINT uk_dormitory_location UNIQUE (campus_id, section_id, building_key, room_number);

CREATE INDEX idx_dormitory_area ON dormitory (area);
CREATE INDEX idx_dormitory_section ON dormitory (section);
CREATE INDEX idx_dormitory_building ON dormitory (building);

INSERT INTO campus (id, name, locked, display_order) VALUES
(1, '南通校区', FALSE, 1),
(2, '海安校区', TRUE, 2);

INSERT INTO dormitory_section (id, campus_id, name, locked, display_order) VALUES
(1, 1, '男生宿舍', FALSE, 1),
(2, 1, '女生宿舍', FALSE, 2),
(3, 1, '专家楼-男', FALSE, 3),
(4, 1, '专家楼-女', FALSE, 4),
(5, 1, '健康1号公寓-男(东)', FALSE, 5),
(6, 1, '健康1号公寓-女(西)', FALSE, 6);

INSERT INTO dormitory_building (id, section_id, name, locked, display_order) VALUES
(1, 1, '1号楼', FALSE, 1),
(2, 1, '2号楼', FALSE, 2),
(3, 1, '3号楼', FALSE, 3),
(4, 1, '4号楼', FALSE, 4),
(5, 1, '5号楼', FALSE, 5),
(6, 1, '6号楼', FALSE, 6),
(7, 1, '7号楼', FALSE, 7),
(8, 1, '8号楼', FALSE, 8),
(9, 1, '9号楼', FALSE, 9),
(10, 1, '10号楼', FALSE, 10),
(11, 2, '1号楼', FALSE, 1),
(12, 2, '2号楼', FALSE, 2),
(13, 2, '3号楼', FALSE, 3),
(14, 2, '4号楼', FALSE, 4),
(15, 2, '5号楼', FALSE, 5),
(16, 2, '6号楼', FALSE, 6),
(17, 2, '7号楼', FALSE, 7),
(18, 2, '8号楼', FALSE, 8);

INSERT INTO dormitory (id, campus_id, section_id, building_id, area, section, building, room_number) VALUES
(1, 1, 1, 4, '南通校区', '男生宿舍', '4号楼', '944'),
(2, 1, 2, 13, '南通校区', '女生宿舍', '3号楼', '213'),
(3, 1, 3, NULL, '南通校区', '专家楼-男', NULL, '601'),
(4, 1, 4, NULL, '南通校区', '专家楼-女', NULL, '602'),
(5, 1, 5, NULL, '南通校区', '健康1号公寓-男(东)', NULL, '701'),
(6, 1, 6, NULL, '南通校区', '健康1号公寓-女(西)', NULL, '702');

-- ============================================
-- End-user accounts
-- ============================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'User ID',
    nickname VARCHAR(50) DEFAULT NULL COMMENT 'Display nickname',
    phone VARCHAR(20) DEFAULT NULL COMMENT 'Contact phone number',
    dormitory_id BIGINT DEFAULT NULL COMMENT 'Linked dormitory ID',
    dormitory_room VARCHAR(20) DEFAULT NULL COMMENT 'Dormitory room label',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Registration timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    CONSTRAINT fk_users_dormitory FOREIGN KEY (dormitory_id) REFERENCES dormitory(id) ON DELETE SET NULL
) ENGINE=InnoDB COMMENT='End users submitting print jobs';

INSERT INTO users (nickname, phone, dormitory_id, dormitory_room) VALUES
('Alice', '13911112222', 1, '1-301'),
('Bob', '13911113333', 2, '2-213');

-- ============================================
-- Printer owners
-- ============================================
CREATE TABLE owners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Owner ID',
    name VARCHAR(50) NOT NULL COMMENT 'Owner name',
    phone VARCHAR(20) NOT NULL COMMENT 'Owner phone number',
    password VARCHAR(100) NOT NULL COMMENT 'Login password (stores hashed value)',
    contact VARCHAR(20) NOT NULL COMMENT 'Preferred contact channel (e.g. wechat, qq)',
    contact_value VARCHAR(50) NOT NULL COMMENT 'Contact handle',
    dormitory_id BIGINT NOT NULL COMMENT 'Dormitory location ID',
    dormitory_room VARCHAR(20) NOT NULL COMMENT 'Room or shop location',
    support_delivery BOOLEAN DEFAULT FALSE COMMENT 'Whether delivery is supported',
    delivery_fee DECIMAL(7,2) DEFAULT 0.00 COMMENT 'Delivery fee amount',
    delivery_threshold DECIMAL(8,2) DEFAULT 0.00 COMMENT 'Order amount required before delivery is available',
    status VARCHAR(20) NOT NULL DEFAULT 'APPROVED' COMMENT 'Registration status: PENDING / APPROVED / REJECTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Registration timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    CONSTRAINT fk_owners_dormitory FOREIGN KEY (dormitory_id) REFERENCES dormitory(id) ON DELETE CASCADE,
    CONSTRAINT uk_owners_phone UNIQUE (phone)
) ENGINE=InnoDB COMMENT='Printing service owners';

INSERT INTO owners (name, phone, password, contact, contact_value, dormitory_id, dormitory_room, support_delivery, delivery_fee, delivery_threshold, status) VALUES
('Print Hub', '13911114444', 'owner123', 'wechat', 'print_hub', 1, '1-001', TRUE, 2.00, 5.00, 'APPROVED'),
('Copy Corner', '13911115555', 'owner123', 'qq', 'copy_corner', 2, '2-105', FALSE, 0.00, 0.00, 'APPROVED'),
('Studio Print', '13911116666', 'owner123', 'wechat', 'studio_print', 3, 'T1-L1', TRUE, 3.00, 10.00, 'APPROVED');

-- ============================================
-- Printer inventory
-- ============================================
CREATE TABLE printers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Printer ID',
    owner_id BIGINT NOT NULL COMMENT 'Owner ID',
    brand VARCHAR(50) NOT NULL COMMENT 'Printer brand',
    model VARCHAR(50) NOT NULL COMMENT 'Printer model',
    color_support VARCHAR(20) NOT NULL COMMENT 'Supported color mode (e.g. color, mono)',
    duplex_support BOOLEAN DEFAULT FALSE COMMENT 'Duplex support',
    paper_support VARCHAR(100) NOT NULL COMMENT 'Supported paper types (comma separated)',
    type VARCHAR(20) NOT NULL COMMENT 'Printer technology (e.g. laser, inkjet)',
    photo_print BOOLEAN DEFAULT FALSE COMMENT 'Supports photo printing',
    bulk_print BOOLEAN DEFAULT FALSE COMMENT 'Supports bulk printing',
    black_price DECIMAL(6,2) NOT NULL COMMENT 'Black & white price per page',
    color_price DECIMAL(6,2) DEFAULT NULL COMMENT 'Color price per page',
    printer_photo VARCHAR(255) DEFAULT NULL COMMENT 'Stored printer photo path',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    CONSTRAINT fk_printers_owner FOREIGN KEY (owner_id) REFERENCES owners(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Printer catalogue';

INSERT INTO printers (owner_id, brand, model, color_support, duplex_support, paper_support, type, photo_print, bulk_print, black_price, color_price, printer_photo) VALUES
(1, 'HP', 'LaserJet 1020', 'mono', TRUE, 'A4,A3', 'laser', FALSE, TRUE, 0.10, NULL, '/uploads/printer_hp1020.jpg'),
(2, 'Canon', 'Pixma G3010', 'color', TRUE, 'A4,Photo', 'inkjet', TRUE, TRUE, 0.15, 0.30, '/uploads/printer_pixma.jpg'),
(3, 'Brother', 'HL-L2321D', 'mono', FALSE, 'A4', 'laser', FALSE, FALSE, 0.08, NULL, '/uploads/printer_brother.jpg');

-- ============================================
-- Order records
-- ============================================
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Order ID',
    user_id BIGINT NOT NULL COMMENT 'Submitting user ID',
    printer_id BIGINT NOT NULL COMMENT 'Printer ID',
    owner_id BIGINT NOT NULL COMMENT 'Owner ID',
    paper_type VARCHAR(20) NOT NULL COMMENT 'Requested paper type',
    color VARCHAR(20) NOT NULL COMMENT 'Requested color mode',
    duplex BOOLEAN DEFAULT FALSE COMMENT 'Duplex printing required',
    copies INT NOT NULL CHECK (copies > 0) COMMENT 'Number of copies',
    subtotal_pages INT DEFAULT NULL CHECK (subtotal_pages IS NULL OR subtotal_pages > 0) COMMENT 'Pages counted for billing',
    subtotal_price DECIMAL(10,2) DEFAULT NULL COMMENT 'Subtotal before delivery fee',
    delivery VARCHAR(20) NOT NULL COMMENT 'Delivery method (e.g. self_pickup, delivery)',
    delivery_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Delivery fee',
    remark VARCHAR(255) DEFAULT NULL COMMENT 'User remark',
    file_original_name VARCHAR(255) DEFAULT NULL COMMENT 'Original uploaded filename',
    file_stored_name VARCHAR(255) DEFAULT NULL COMMENT 'Stored filename on server',
    file_content_type VARCHAR(100) DEFAULT NULL COMMENT 'File MIME type',
    file_size BIGINT DEFAULT NULL COMMENT 'File size in bytes',
    file_path VARCHAR(500) NOT NULL COMMENT 'Stored file path',
    total_price DECIMAL(10,2) NOT NULL COMMENT 'Total price including delivery',
    status VARCHAR(20) DEFAULT 'pending' COMMENT 'Processing status',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Order creation timestamp',
    accepted_at TIMESTAMP NULL DEFAULT NULL COMMENT 'Timestamp when the order was accepted',
    accepted_by BIGINT DEFAULT NULL COMMENT 'Operator who accepted the order',
    accept_note VARCHAR(255) DEFAULT NULL COMMENT 'Note recorded upon acceptance',
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_orders_printer FOREIGN KEY (printer_id) REFERENCES printers(id) ON DELETE CASCADE,
    CONSTRAINT fk_orders_owner FOREIGN KEY (owner_id) REFERENCES owners(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Printing orders';

INSERT INTO orders (
    user_id, printer_id, owner_id, paper_type, color, duplex, copies, subtotal_pages,
    subtotal_price, delivery, delivery_fee, remark, file_original_name, file_stored_name,
    file_content_type, file_size, file_path, total_price, status, created_at, accepted_at,
    accepted_by, accept_note
) VALUES
(1, 1, 1, 'A4', 'mono', TRUE, 2, 12, 2.00, 'self_pickup', 0.00, 'Course material',
 'intro_to_algorithms.pdf', 'order_20250930_001.pdf', 'application/pdf', 204800,
 '/uploads/order_20250930_001.pdf', 2.00, 'completed', NOW(), NOW(), 1, 'Completed on schedule'),
(2, 2, 2, 'Photo', 'color', FALSE, 1, 6, 5.30, 'delivery', 2.00, 'Lab report',
 'lab_report.pdf', 'order_20250930_002.pdf', 'application/pdf', 102400,
 '/uploads/order_20250930_002.pdf', 7.30, 'pending', NOW(), NULL, NULL, NULL);

-- ============================================
-- Supporting indexes
-- ============================================
CREATE INDEX idx_users_dormitory ON users (dormitory_id);
CREATE INDEX idx_owners_dormitory ON owners (dormitory_id);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_user ON orders (user_id);
CREATE INDEX idx_orders_owner ON orders (owner_id);
CREATE INDEX idx_orders_printer ON orders (printer_id);
