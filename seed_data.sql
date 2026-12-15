-- Sample data. Run after constraints.sql and employee_tables.sql.
-- Explicit ids keep foreign keys predictable; OVERRIDING SYSTEM VALUE lets
-- them go into identity columns too. Id counters are reset at the end.

BEGIN;

INSERT INTO genre (id, genre_name) OVERRIDING SYSTEM VALUE VALUES
    (1, 'Fantasy'),
    (2, 'Science Fiction'),
    (3, 'Mystery'),
    (4, 'Romance'),
    (5, 'History'),
    (6, 'Classic');

INSERT INTO publisher (id, publisher_name, publisher_rating) OVERRIDING SYSTEM VALUE VALUES
    (1, 'Penguin Random House', 5),
    (2, 'HarperCollins',        4),
    (3, 'Bloomsbury',           4),
    (4, 'Tor Books',            3),
    (5, 'Polirom',              4);

INSERT INTO work_role (id, role_name) OVERRIDING SYSTEM VALUE VALUES
    (1, 'Manager'),
    (2, 'Cashier'),
    (3, 'Stocker'),
    (4, 'Courier');

INSERT INTO book (id, title, author, publisher, nr_copies, genre, rating) OVERRIDING SYSTEM VALUE VALUES
    (1,  'The Hobbit',                               'J.R.R. Tolkien',     2, 14, 1, 5),
    (2,  'Harry Potter and the Philosopher''s Stone', 'J.K. Rowling',       3, 20, 1, 5),
    (3,  'Dune',                                     'Frank Herbert',      1,  9, 2, 5),
    (4,  'Foundation',                               'Isaac Asimov',       1,  7, 2, 4),
    (5,  'The Martian',                              'Andy Weir',          1, 11, 2, 4),
    (6,  'Murder on the Orient Express',             'Agatha Christie',    2,  8, 3, 5),
    (7,  'The Girl with the Dragon Tattoo',          'Stieg Larsson',      1,  6, 3, 4),
    (8,  'Pride and Prejudice',                      'Jane Austen',        1, 12, 4, 5),
    (9,  'Me Before You',                            'Jojo Moyes',         1,  5, 4, 3),
    (10, 'Sapiens',                                  'Yuval Noah Harari',  2, 10, 5, 4),
    (11, 'The Name of the Wind',                     'Patrick Rothfuss',   4,  4, 1, 4),
    (12, 'Crime and Punishment',                     'Fyodor Dostoevsky',  5,  6, 6, 5);

-- nr_orders matches the rows in orders below
INSERT INTO customer (id, first_name, last_name, nr_orders, email, address) OVERRIDING SYSTEM VALUE VALUES
    (1, 'Andrei', 'Popescu', 3, 'andrei.popescu@example.com', 'Str. Memorandumului 12, Cluj-Napoca'),
    (2, 'Maria',  'Ionescu', 3, 'maria.ionescu@example.com',  'Str. Horea 45, Cluj-Napoca'),
    (3, 'Alex',   'Szabo',   2, 'alex.szabo@example.com',     'Calea Dorobantilor 8, Cluj-Napoca'),
    (4, 'Ioana',  'Muresan', 2, 'ioana.muresan@example.com',  'Str. Observatorului 30, Cluj-Napoca'),
    (5, 'David',  'Kovacs',  2, 'david.kovacs@example.com',   'Bd. 21 Decembrie 1989 77, Cluj-Napoca'),
    (6, 'Elena',  'Dumitru', 2, 'elena.dumitru@example.com',  'Str. Fabricii 3, Cluj-Napoca'),
    (7, 'Mihai',  'Pop',     1, 'mihai.pop@example.com',      'Str. Republicii 21, Cluj-Napoca'),
    (8, 'Laura',  'Toth',    0, 'laura.toth@example.com',     'Str. Motilor 56, Cluj-Napoca');

INSERT INTO employee (id, first_name, last_name, role, date_of_employment, employee_rating) OVERRIDING SYSTEM VALUE VALUES
    (1, 'Radu',     'Moldovan', 1, '2019-03-01', 5),
    (2, 'Ana',      'Rus',      2, '2021-06-15', 4),
    (3, 'Bogdan',   'Lazar',    3, '2022-01-10', 4),
    (4, 'Cristina', 'Varga',    3, '2023-09-01', 3),
    (5, 'Florin',   'Matei',    4, '2020-11-20', 4),
    (6, 'Diana',    'Pal',      2, '2024-02-05', 4);

-- On-site orders: no address, no fee, picked up the same day.
-- Orders 14 and 15 are still in transit (no delivery date).
INSERT INTO orders (id, buyer, product, shipping_address, shipping_fee, date_of_order, date_of_delivery, on_site) OVERRIDING SYSTEM VALUE VALUES
    (1,  1, 3,  'Str. Memorandumului 12, Cluj-Napoca',   15, '2026-01-12', '2026-01-15', false),
    (2,  2, 2,  NULL,                                    0,  '2026-01-20', '2026-01-20', true),
    (3,  3, 1,  'Calea Dorobantilor 8, Cluj-Napoca',     15, '2026-02-03', '2026-02-06', false),
    (4,  1, 8,  NULL,                                    0,  '2026-02-14', '2026-02-14', true),
    (5,  4, 6,  'Str. Observatorului 30, Cluj-Napoca',   20, '2026-03-01', '2026-03-05', false),
    (6,  5, 10, 'Bd. 21 Decembrie 1989 77, Cluj-Napoca', 15, '2026-03-18', '2026-03-21', false),
    (7,  2, 5,  NULL,                                    0,  '2026-04-02', '2026-04-02', true),
    (8,  6, 9,  'Str. Fabricii 3, Cluj-Napoca',          15, '2026-04-22', '2026-04-25', false),
    (9,  3, 12, NULL,                                    0,  '2026-05-10', '2026-05-10', true),
    (10, 7, 4,  'Str. Republicii 21, Cluj-Napoca',       20, '2026-06-07', '2026-06-11', false),
    (11, 1, 11, 'Str. Memorandumului 12, Cluj-Napoca',   15, '2026-07-19', '2026-07-23', false),
    (12, 4, 7,  NULL,                                    0,  '2026-08-30', '2026-08-30', true),
    (13, 5, 2,  'Bd. 21 Decembrie 1989 77, Cluj-Napoca', 15, '2026-09-14', '2026-09-17', false),
    (14, 2, 3,  'Str. Horea 45, Cluj-Napoca',            20, '2026-11-25', NULL,         false),
    (15, 6, 1,  'Str. Fabricii 3, Cluj-Napoca',          15, '2026-11-28', NULL,         false);

-- Only stockers (3, 4) and the manager (1) restock
INSERT INTO restock (id, employee, book, quantity, restock_date) OVERRIDING SYSTEM VALUE VALUES
    (1,  3, 1,  10, '2026-01-05'),
    (2,  3, 2,  15, '2026-01-05'),
    (3,  4, 3,   8, '2026-02-10'),
    (4,  1, 6,   5, '2026-03-03'),
    (5,  3, 10,  6, '2026-04-14'),
    (6,  4, 5,  10, '2026-05-02'),
    (7,  3, 8,  12, '2026-06-20'),
    (8,  1, 12,  4, '2026-07-08'),
    (9,  4, 11,  3, '2026-09-01'),
    (10, 3, 2,  10, '2026-11-15');

INSERT INTO shift (id, employee, shift_start, shift_end) OVERRIDING SYSTEM VALUE VALUES
    (1,  1, '2026-11-30 08:00', '2026-11-30 16:00'),
    (2,  2, '2026-11-30 08:00', '2026-11-30 16:00'),
    (3,  6, '2026-11-30 12:00', '2026-11-30 20:00'),
    (4,  3, '2026-12-01 08:00', '2026-12-01 16:00'),
    (5,  5, '2026-12-01 09:00', '2026-12-01 17:00'),
    (6,  2, '2026-12-01 12:00', '2026-12-01 20:00'),
    (7,  4, '2026-12-02 08:00', '2026-12-02 16:00'),
    (8,  6, '2026-12-02 12:00', '2026-12-02 20:00'),
    (9,  1, '2026-12-03 08:00', '2026-12-03 16:00'),
    (10, 5, '2026-12-03 09:00', '2026-12-03 17:00'),
    (11, 3, '2026-12-07 08:00', '2026-12-07 16:00'),
    (12, 2, '2026-12-07 12:00', '2026-12-07 20:00');

-- Move id counters past the inserted rows (no-op for tables without one)
SELECT setval(pg_get_serial_sequence('genre',     'id'), (SELECT max(id) FROM genre));
SELECT setval(pg_get_serial_sequence('publisher', 'id'), (SELECT max(id) FROM publisher));
SELECT setval(pg_get_serial_sequence('work_role', 'id'), (SELECT max(id) FROM work_role));
SELECT setval(pg_get_serial_sequence('book',      'id'), (SELECT max(id) FROM book));
SELECT setval(pg_get_serial_sequence('customer',  'id'), (SELECT max(id) FROM customer));
SELECT setval(pg_get_serial_sequence('employee',  'id'), (SELECT max(id) FROM employee));
SELECT setval(pg_get_serial_sequence('orders',    'id'), (SELECT max(id) FROM orders));
SELECT setval(pg_get_serial_sequence('restock',   'id'), (SELECT max(id) FROM restock));
SELECT setval(pg_get_serial_sequence('shift',     'id'), (SELECT max(id) FROM shift));

COMMIT;
