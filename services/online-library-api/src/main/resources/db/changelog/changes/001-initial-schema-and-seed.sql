-- liquibase formatted sql

-- changeset mycode:001-initial-schema-and-seed
CREATE TABLE app_user (
    id INT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL,
    phone_number VARCHAR(30),
    password_hash VARCHAR(255),
    is_active BIT(1) NOT NULL,
    last_login_at DATETIME(6),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_user_email UNIQUE (email)
);

CREATE TABLE user_permissions (
    user_id INT NOT NULL,
    permission VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, permission),
    CONSTRAINT fk_user_permissions_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE TABLE librarian (
    id INT NOT NULL,
    employee_code VARCHAR(50),
    department VARCHAR(100),
    job_title VARCHAR(100),
    PRIMARY KEY (id),
    CONSTRAINT uk_librarian_employee_code UNIQUE (employee_code),
    CONSTRAINT fk_librarian_user FOREIGN KEY (id) REFERENCES app_user (id)
);

CREATE TABLE member (
    id INT NOT NULL,
    member_code VARCHAR(50),
    membership_date DATE,
    address VARCHAR(200),
    PRIMARY KEY (id),
    CONSTRAINT uk_member_member_code UNIQUE (member_code),
    CONSTRAINT fk_member_user FOREIGN KEY (id) REFERENCES app_user (id)
);

CREATE TABLE book (
    id INT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    published_year INT,
    total_copies INT NOT NULL,
    available_copies INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_book_isbn UNIQUE (isbn)
);

CREATE TABLE loan (
    id BIGINT NOT NULL AUTO_INCREMENT,
    member_id INT NOT NULL,
    book_id INT NOT NULL,
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,
    returned_at DATE,
    PRIMARY KEY (id),
    CONSTRAINT fk_loan_member FOREIGN KEY (member_id) REFERENCES member (id),
    CONSTRAINT fk_loan_book FOREIGN KEY (book_id) REFERENCES book (id)
);

INSERT INTO app_user (id, first_name, last_name, email, phone_number, password_hash, is_active, last_login_at, created_at, updated_at) VALUES
    (1, 'System', 'Librarian', 'admin@online-library.ro', '+40750000001', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (10, 'Mara', 'Ionescu', 'mara.ionescu@online-library.ro', '+40750000010', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (11, 'Paul', 'Popescu', 'paul.popescu@online-library.ro', '+40750000011', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (12, 'Irina', 'Stan', 'irina.stan@online-library.ro', '+40750000012', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (20, 'Ana', 'Marinescu', 'ana.marinescu@member.online-library.ro', '+40750000020', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (21, 'Vlad', 'Petrescu', 'vlad.petrescu@member.online-library.ro', '+40750000021', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (22, 'Elena', 'Rusu', 'elena.rusu@member.online-library.ro', '+40750000022', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (23, 'Matei', 'Enache', 'matei.enache@member.online-library.ro', '+40750000023', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00'),
    (24, 'Sofia', 'Tudor', 'sofia.tudor@member.online-library.ro', '+40750000024', '$2a$10$jg3d2Ltol2A8tyaVg9VoNeG47.fj1iIqGv0ndQpmSxc96JfpBMTLi', b'1', NULL, '2026-12-01 09:00:00', '2026-12-01 09:00:00');

INSERT INTO user_permissions (user_id, permission)
SELECT id, 'MEMBER_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'BOOK_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'LOAN_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'PROFILE_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'PROFILE_WRITE' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'AUTH_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'AUTH_WRITE' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'PASSWORD_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'PASSWORD_WRITE' FROM app_user WHERE id IN (20, 21, 22, 23, 24)
UNION ALL SELECT id, 'DASHBOARD_READ' FROM app_user WHERE id IN (20, 21, 22, 23, 24);

INSERT INTO user_permissions (user_id, permission)
SELECT id, 'MEMBER_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'MEMBER_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'LIBRARIAN_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'BOOK_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'BOOK_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'LOAN_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'LOAN_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'PROFILE_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'PROFILE_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'AUTH_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'AUTH_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'PASSWORD_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'PASSWORD_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'DASHBOARD_READ' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'DASHBOARD_WRITE' FROM app_user WHERE id IN (10, 11, 12)
UNION ALL SELECT id, 'REPORT_READ' FROM app_user WHERE id IN (10, 11, 12);

INSERT INTO user_permissions (user_id, permission)
SELECT id, 'MEMBER_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'MEMBER_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'LIBRARIAN_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'LIBRARIAN_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'USER_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'USER_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'BOOK_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'BOOK_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'LOAN_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'LOAN_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'PROFILE_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'PROFILE_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'AUTH_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'AUTH_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'PASSWORD_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'PASSWORD_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'PERMISSION_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'PERMISSION_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'DASHBOARD_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'DASHBOARD_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'REPORT_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'REPORT_WRITE' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'SETTINGS_READ' FROM app_user WHERE id IN (1)
UNION ALL SELECT id, 'SETTINGS_WRITE' FROM app_user WHERE id IN (1);

INSERT INTO librarian (id, employee_code, department, job_title) VALUES
    (1, 'LIB-001', 'Administration', 'Head Librarian'),
    (10, 'LIB-002', 'Circulation', 'Circulation Librarian'),
    (11, 'LIB-003', 'Acquisitions', 'Acquisitions Librarian'),
    (12, 'LIB-004', 'Reference', 'Reference Librarian');

INSERT INTO member (id, member_code, membership_date, address) VALUES
    (20, 'MEM-001', '2025-09-15', 'Str. Libertatii 12, Cluj-Napoca'),
    (21, 'MEM-002', '2025-09-20', 'Str. Aviatorilor 8, Bucuresti'),
    (22, 'MEM-003', '2025-10-02', 'Bd. Eroilor 25, Brasov'),
    (23, 'MEM-004', '2025-10-18', 'Str. Mihai Viteazu 3, Timisoara'),
    (24, 'MEM-005', '2025-11-05', 'Str. Unirii 41, Iasi');

INSERT INTO book (id, title, author, isbn, published_year, total_copies, available_copies) VALUES
    (100, 'Clean Code', 'Robert C. Martin', '9780132350884', 2008, 4, 3),
    (101, 'Clean Architecture', 'Robert C. Martin', '9780134494166', 2017, 2, 0),
    (102, 'Effective Java', 'Joshua Bloch', '9780134685991', 2018, 3, 2),
    (103, 'Refactoring', 'Martin Fowler', '9780134757599', 2018, 2, 2),
    (104, 'Domain-Driven Design', 'Eric Evans', '9780321125217', 2003, 2, 2),
    (105, 'Design Patterns', 'Erich Gamma', '9780201633610', 1994, 3, 3),
    (106, 'The Pragmatic Programmer', 'Andrew Hunt', '9780135957059', 2019, 3, 3),
    (107, 'Head First Java', 'Kathy Sierra', '9781491910771', 2022, 2, 2),
    (108, 'Spring in Action', 'Craig Walls', '9781617297571', 2022, 3, 3),
    (109, 'Java Concurrency in Practice', 'Brian Goetz', '9780321349606', 2006, 2, 2),
    (110, 'Designing Data-Intensive Applications', 'Martin Kleppmann', '9781449373320', 2017, 3, 2),
    (111, 'Continuous Delivery', 'Jez Humble', '9780321601919', 2010, 2, 2),
    (112, 'The Phoenix Project', 'Gene Kim', '9781942788294', 2018, 2, 2),
    (113, 'Docker Deep Dive', 'Nigel Poulton', '9781521822807', 2018, 3, 3);

INSERT INTO loan (id, member_id, book_id, loan_date, due_date, returned_at) VALUES
    (200, 20, 100, '2026-11-01', '2026-11-15', '2026-11-10'),
    (201, 20, 101, '2026-11-20', '2026-12-04', NULL),
    (202, 21, 101, '2026-11-22', '2026-12-06', NULL),
    (203, 21, 104, '2026-11-05', '2026-11-19', '2026-11-18'),
    (204, 22, 102, '2026-11-25', '2026-12-09', NULL),
    (205, 23, 110, '2026-11-28', '2026-12-12', NULL),
    (206, 24, 100, '2026-11-30', '2026-12-14', NULL),
    (207, 22, 107, '2026-10-20', '2026-11-03', '2026-11-02');
