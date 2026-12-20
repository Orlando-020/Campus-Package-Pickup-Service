DROP TABLE IF EXISTS contact_message;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS order_track;
DROP TABLE IF EXISTS order_task;
DROP TABLE IF EXISTS task_type;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50) NOT NULL DEFAULT '',
    phone VARCHAR(20),
    avatar VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    cert_status INT NOT NULL DEFAULT 0,
    credit_score INT NOT NULL DEFAULT 100,
    status INT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_user_username UNIQUE (username),
    CONSTRAINT chk_sys_user_role CHECK (role IN ('USER', 'RUNNER', 'ADMIN')),
    CONSTRAINT chk_sys_user_cert_status CHECK (cert_status IN (0, 1, 2, 3)),
    CONSTRAINT chk_sys_user_credit_score CHECK (credit_score BETWEEN 0 AND 100),
    CONSTRAINT chk_sys_user_status CHECK (status IN (0, 1))
);

CREATE TABLE task_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    icon VARCHAR(255) NOT NULL DEFAULT '',
    sort_order INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_task_type_name UNIQUE (name)
);

CREATE TABLE order_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(64) NOT NULL,
    task_type_id BIGINT NOT NULL,
    publisher_id BIGINT NOT NULL,
    runner_id BIGINT,
    reward DECIMAL(10, 2) NOT NULL,
    pickup_addr VARCHAR(255) NOT NULL,
    delivery_addr VARCHAR(255) NOT NULL,
    expect_time DATETIME NOT NULL,
    remark VARCHAR(500),
    contact VARCHAR(50) NOT NULL,
    waybill_photo VARCHAR(255),
    delivery_photo VARCHAR(255),
    publisher_confirm_time DATETIME,
    runner_confirm_time DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    version INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_order_task_order_no UNIQUE (order_no),
    CONSTRAINT fk_order_task_task_type FOREIGN KEY (task_type_id) REFERENCES task_type (id),
    CONSTRAINT fk_order_task_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id),
    CONSTRAINT fk_order_task_runner FOREIGN KEY (runner_id) REFERENCES sys_user (id),
    CONSTRAINT chk_order_task_reward CHECK (reward >= 0),
    CONSTRAINT chk_order_task_status CHECK (status IN ('PENDING', 'ACCEPTED', 'DELIVERING', 'DONE', 'REVIEWED', 'CANCELLED')),
    CONSTRAINT chk_order_task_version CHECK (version >= 0),
    CONSTRAINT chk_order_task_runner_not_publisher CHECK (runner_id IS NULL OR runner_id <> publisher_id)
);

CREATE TABLE order_track (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    from_status VARCHAR(20),
    to_status VARCHAR(20) NOT NULL,
    operator_id BIGINT,
    description VARCHAR(255) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_track_order FOREIGN KEY (order_id) REFERENCES order_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_track_operator FOREIGN KEY (operator_id) REFERENCES sys_user (id) ON DELETE SET NULL,
    CONSTRAINT chk_order_track_from_status CHECK (from_status IS NULL OR from_status IN ('PENDING', 'ACCEPTED', 'DELIVERING', 'DONE', 'REVIEWED', 'CANCELLED')),
    CONSTRAINT chk_order_track_to_status CHECK (to_status IN ('PENDING', 'ACCEPTED', 'DELIVERING', 'DONE', 'REVIEWED', 'CANCELLED'))
);

CREATE TABLE review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    reviewer_id BIGINT NOT NULL,
    reviewee_id BIGINT NOT NULL,
    score INT NOT NULL,
    content VARCHAR(500),
    role_type VARCHAR(20) NOT NULL,
    anonymous INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_review_order_reviewer UNIQUE (order_id, reviewer_id),
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES order_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (id),
    CONSTRAINT fk_review_reviewee FOREIGN KEY (reviewee_id) REFERENCES sys_user (id),
    CONSTRAINT chk_review_score CHECK (score BETWEEN 1 AND 5),
    CONSTRAINT chk_review_role_type CHECK (role_type = 'USER_TO_RUNNER'),
    CONSTRAINT chk_review_anonymous CHECK (anonymous IN (0, 1)),
    CONSTRAINT chk_review_not_self CHECK (reviewer_id <> reviewee_id)
);

CREATE TABLE contact_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_id BIGINT,
    content VARCHAR(500) NOT NULL,
    reply VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    replied_by BIGINT,
    replied_at DATETIME,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_contact_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_contact_order FOREIGN KEY (order_id) REFERENCES order_task (id) ON DELETE CASCADE,
    CONSTRAINT fk_contact_replied_by FOREIGN KEY (replied_by) REFERENCES sys_user (id) ON DELETE SET NULL,
    CONSTRAINT chk_contact_status CHECK (status IN ('PENDING', 'REPLIED'))
);
