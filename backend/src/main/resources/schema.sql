-- ===========================================================
-- DiDi Print Platform - normalized schema (no dormitory tables)
-- MySQL 8.x / utf8mb4
-- ===========================================================

DROP DATABASE IF EXISTS didi_print;
CREATE DATABASE didi_print CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE didi_print;

-- ===========================================================
-- Administrator accounts
-- ===========================================================
CREATE TABLE admin (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT 'Administrator ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Login username',
    password VARCHAR(100) NOT NULL COMMENT 'Password hash',
    role VARCHAR(20) NOT NULL DEFAULT 'SUPER' COMMENT 'Role label',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation timestamp'
) ENGINE=InnoDB COMMENT='Platform administrators';

INSERT INTO admin (username, password, role)
VALUES ('admin', '123456', 'SUPER');

-- ===========================================================
-- End users (students/customers)
-- ===========================================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'User ID',
    nickname VARCHAR(50) DEFAULT NULL COMMENT 'Display nickname',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT 'Login / contact phone',
    address_line VARCHAR(255) NOT NULL COMMENT 'Free-form address',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Registration timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp'
) ENGINE=InnoDB COMMENT='End users submitting print jobs';

INSERT INTO users (nickname, phone, address_line) VALUES
('Alice', '13911112222', '上海市松江大学城文汇路800号5栋502'),
('Bob', '13911113333', '杭州市余杭区良睦路128号西门305');

-- ===========================================================
-- Printer owners (vendors)
-- ===========================================================
CREATE TABLE owners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Owner ID',
    name VARCHAR(50) NOT NULL COMMENT 'Store/owner name',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT 'Login phone',
    password VARCHAR(100) NOT NULL COMMENT 'Password hash',
    contact VARCHAR(20) NOT NULL COMMENT 'Contact channel (WECHAT/QQ/PHONE)',
    contact_value VARCHAR(50) NOT NULL COMMENT 'Contact handle',
    address_line VARCHAR(255) NOT NULL COMMENT 'Store location',
    service_radius_km DECIMAL(5,2) DEFAULT 0.00 COMMENT 'Delivery radius in KM',
    support_delivery BOOLEAN DEFAULT FALSE COMMENT 'Whether delivery is supported',
    delivery_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Delivery fee',
    delivery_threshold DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Free delivery threshold',
    rating DECIMAL(3,2) DEFAULT NULL COMMENT 'Average rating',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated at'
) ENGINE=InnoDB COMMENT='Printing service owners';

INSERT INTO owners (name, phone, password, contact, contact_value, address_line,
                    service_radius_km, support_delivery, delivery_fee, delivery_threshold, status)
VALUES
('Print Hub', '13911114444', 'owner123', 'WECHAT', 'print_hub', '上海闵行区乐业路88号1层',
 3.00, TRUE, 2.00, 8.00, 'APPROVED'),
('Copy Corner', '13911115555', 'owner123', 'QQ', 'copy_corner', '上海浦东新区创新路18号105室',
 0.00, FALSE, 0.00, 0.00, 'APPROVED'),
('Studio Print', '13911116666', 'owner123', 'WECHAT', 'studio_print', '上海杨浦区大学路66号T1-L1',
 5.00, TRUE, 3.00, 10.00, 'PENDING');

-- ===========================================================
-- Printer catalogue
-- ===========================================================
CREATE TABLE printers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Printer ID',
    owner_id BIGINT NOT NULL COMMENT 'Owning owner ID',
    brand VARCHAR(50) NOT NULL COMMENT 'Printer brand',
    model VARCHAR(50) NOT NULL COMMENT 'Printer model',
    color_support VARCHAR(20) NOT NULL COMMENT 'color / mono',
    duplex_support BOOLEAN DEFAULT FALSE COMMENT 'Duplex support',
    paper_support VARCHAR(100) NOT NULL COMMENT 'Supported paper options',
    type VARCHAR(20) NOT NULL COMMENT 'Technology: laser / inkjet',
    photo_print BOOLEAN DEFAULT FALSE COMMENT 'Photo printing',
    bulk_print BOOLEAN DEFAULT FALSE COMMENT 'Bulk jobs',
    black_price DECIMAL(6,2) NOT NULL COMMENT 'B&W price per page',
    color_price DECIMAL(6,2) DEFAULT NULL COMMENT 'Color price per page',
    printer_photo VARCHAR(255) DEFAULT NULL COMMENT 'Photo path',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated at',
    CONSTRAINT fk_printers_owner FOREIGN KEY (owner_id) REFERENCES owners(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Printer catalogue';

INSERT INTO printers (owner_id, brand, model, color_support, duplex_support, paper_support,
                      type, photo_print, bulk_print, black_price, color_price, printer_photo)
VALUES
(1, 'HP', 'LaserJet 1020', 'mono', TRUE, 'A4,A3', 'laser', FALSE, TRUE, 0.10, NULL, '/uploads/printer_hp1020.jpg'),
(2, 'Canon', 'Pixma G3010', 'color', TRUE, 'A4,Photo', 'inkjet', TRUE, TRUE, 0.15, 0.30, '/uploads/printer_pixma.jpg'),
(1, 'Brother', 'HL-L2321D', 'mono', FALSE, 'A4', 'laser', FALSE, FALSE, 0.08, NULL, '/uploads/printer_brother.jpg');

-- ===========================================================
-- Orders & lifecycle
-- ===========================================================
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Order ID',
    user_id BIGINT NOT NULL COMMENT 'Submitting user ID',
    owner_id BIGINT NOT NULL COMMENT 'Assigned owner ID',
    printer_id BIGINT NOT NULL COMMENT 'Selected printer ID',
    paper_type VARCHAR(20) NOT NULL COMMENT 'Paper size/type',
    color VARCHAR(20) NOT NULL COMMENT 'Color mode',
    duplex BOOLEAN DEFAULT FALSE COMMENT 'Duplex printing',
    copies INT NOT NULL CHECK (copies > 0) COMMENT 'Copies',
    subtotal_pages INT DEFAULT NULL COMMENT 'Pages counted for billing',
    subtotal_price DECIMAL(10,2) DEFAULT NULL COMMENT 'Subtotal before delivery',
    delivery_method VARCHAR(20) NOT NULL COMMENT 'self_pickup / delivery',
    delivery_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Delivery fee',
    total_price DECIMAL(10,2) NOT NULL COMMENT 'Total price',
    note VARCHAR(255) DEFAULT NULL COMMENT 'User remark',
    contact_name VARCHAR(50) NOT NULL COMMENT 'Fulfillment contact',
    contact_phone VARCHAR(20) NOT NULL COMMENT 'Fulfillment phone',
    contact_address VARCHAR(255) NOT NULL COMMENT 'Fulfillment address',
    preview_snapshot VARCHAR(255) DEFAULT NULL COMMENT 'Cached preview result path',
    file_original_name VARCHAR(255) DEFAULT NULL COMMENT 'Original filename',
    file_stored_name VARCHAR(255) DEFAULT NULL COMMENT 'Stored filename',
    file_content_type VARCHAR(100) DEFAULT NULL COMMENT 'MIME type',
    file_size BIGINT DEFAULT NULL COMMENT 'File size',
    file_path VARCHAR(500) NOT NULL COMMENT 'Storage path',
    assignment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ASSIGNED/FAILED',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/PAID/REFUNDED',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT 'Lifecycle status',
    after_sales_note VARCHAR(255) DEFAULT NULL COMMENT 'After-sales note',
    accept_note VARCHAR(255) DEFAULT NULL COMMENT 'Acceptance note',
    accepted_at TIMESTAMP NULL DEFAULT NULL COMMENT 'Accepted timestamp',
    accepted_by BIGINT DEFAULT NULL COMMENT 'Operator who accepted',
    paid_at TIMESTAMP NULL DEFAULT NULL COMMENT 'Payment timestamp',
    completed_at TIMESTAMP NULL DEFAULT NULL COMMENT 'Completion timestamp',
    cancelled_at TIMESTAMP NULL DEFAULT NULL COMMENT 'Cancellation timestamp',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated at',
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_orders_owner FOREIGN KEY (owner_id) REFERENCES owners(id) ON DELETE CASCADE,
    CONSTRAINT fk_orders_printer FOREIGN KEY (printer_id) REFERENCES printers(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Print orders';

INSERT INTO orders (
    user_id, owner_id, printer_id, paper_type, color, duplex, copies, subtotal_pages,
    subtotal_price, delivery_method, delivery_fee, total_price, note,
    contact_name, contact_phone, contact_address,
    file_original_name, file_stored_name, file_content_type, file_size, file_path,
    assignment_status, payment_status, status, accepted_at, paid_at
) VALUES
(1, 1, 1, 'A4', 'mono', TRUE, 2, 12, 2.00, 'self_pickup', 0.00, 2.00, '课程讲义',
 '陈同学', '13800138000', '上海市松江区大学路1号宿舍502',
 'intro_to_algorithms.pdf', 'order_20250930_001.pdf', 'application/pdf', 204800, '/uploads/order_20250930_001.pdf',
 'ASSIGNED', 'PAID', 'COMPLETED', NOW(), NOW()),
(2, 2, 2, 'Photo', 'color', FALSE, 1, 6, 5.30, 'delivery', 2.00, 7.30, '实验报告',
 '李同学', '13800138001', '杭州市余杭区良睦路128号',
 'lab_report.pdf', 'order_20250930_002.pdf', 'application/pdf', 102400, '/uploads/order_20250930_002.pdf',
 'PENDING', 'UNPAID', 'AWAITING_PAYMENT', NULL, NULL);

-- ===========================================================
-- Payment records
-- ===========================================================
CREATE TABLE payment_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Payment record ID',
    order_id BIGINT NOT NULL COMMENT 'Related order',
    provider VARCHAR(30) NOT NULL COMMENT 'Payment provider (ALIPAY/WECHAT/... )',
    provider_ref VARCHAR(100) DEFAULT NULL COMMENT 'Provider reference/intent id',
    amount DECIMAL(10,2) NOT NULL COMMENT 'Amount paid',
    status VARCHAR(20) NOT NULL COMMENT 'CREATED/SUCCESS/FAILED/REFUNDED',
    payload TEXT DEFAULT NULL COMMENT 'Raw callback payload',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Created at',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Updated at',
    CONSTRAINT fk_payments_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Payment transaction history';

-- ===========================================================
-- Order assignment history
-- ===========================================================
CREATE TABLE order_assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Assignment ID',
    order_id BIGINT NOT NULL COMMENT 'Order ID',
    owner_id BIGINT NOT NULL COMMENT 'Owner evaluated',
    status VARCHAR(20) NOT NULL COMMENT 'ASSIGNED/REJECTED/FAILED',
    reason VARCHAR(255) DEFAULT NULL COMMENT 'Notes',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Created at',
    CONSTRAINT fk_assignment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_assignment_owner FOREIGN KEY (owner_id) REFERENCES owners(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='Matching log between orders and owners';

-- ===========================================================
-- Helpful indexes
-- ===========================================================
CREATE INDEX idx_users_phone ON users (phone);
CREATE INDEX idx_owners_phone ON owners (phone);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_orders_owner ON orders (owner_id);
CREATE INDEX idx_orders_user ON orders (user_id);
CREATE INDEX idx_orders_printer ON orders (printer_id);
CREATE INDEX idx_orders_payment_status ON orders (payment_status);
CREATE INDEX idx_payments_order ON payment_records (order_id);
CREATE INDEX idx_assignments_order ON order_assignments (order_id);
