-- Constraints and relationships for the bookstore schema.
-- Runs in one transaction: if any statement fails, nothing is applied.

BEGIN;

-- "order" is a reserved word
ALTER TABLE "order" RENAME TO orders;

-- employee had no primary key
ALTER TABLE employee ADD PRIMARY KEY (id);

-- ===== genre =====
ALTER TABLE genre
    ALTER COLUMN genre_name SET NOT NULL,
    ADD CONSTRAINT genre_name_uq UNIQUE (genre_name);

-- ===== publisher =====
ALTER TABLE publisher
    ALTER COLUMN publisher_name SET NOT NULL,
    ADD CONSTRAINT publisher_name_uq UNIQUE (publisher_name),
    ADD CONSTRAINT publisher_rating_ck CHECK (publisher_rating BETWEEN 0 AND 5);

-- ===== work_role =====
ALTER TABLE work_role
    ALTER COLUMN role_name SET NOT NULL,
    ADD CONSTRAINT role_name_uq UNIQUE (role_name);

-- ===== book =====
ALTER TABLE book
    ALTER COLUMN title     SET NOT NULL,
    ALTER COLUMN author    SET NOT NULL,
    ALTER COLUMN publisher SET NOT NULL,
    ALTER COLUMN genre     SET NOT NULL,
    ADD CONSTRAINT book_nr_copies_ck CHECK (nr_copies >= 0),
    ADD CONSTRAINT book_rating_ck    CHECK (rating BETWEEN 0 AND 5),
    ADD CONSTRAINT book_publisher_fk FOREIGN KEY (publisher)
        REFERENCES publisher (id) ON DELETE RESTRICT,
    ADD CONSTRAINT book_genre_fk FOREIGN KEY (genre)
        REFERENCES genre (id) ON DELETE RESTRICT;

-- ===== customer =====
ALTER TABLE customer
    ALTER COLUMN first_name SET NOT NULL,
    ALTER COLUMN last_name  SET NOT NULL,
    ALTER COLUMN email      SET NOT NULL,
    ADD CONSTRAINT customer_email_uq    UNIQUE (email),
    ADD CONSTRAINT customer_nr_orders_ck CHECK (nr_orders >= 0);

-- ===== employee =====
ALTER TABLE employee
    ALTER COLUMN first_name SET NOT NULL,
    ALTER COLUMN last_name  SET NOT NULL,
    ALTER COLUMN role       SET NOT NULL,
    ADD CONSTRAINT employee_rating_ck CHECK (employee_rating BETWEEN 0 AND 5),
    ADD CONSTRAINT employee_role_fk FOREIGN KEY (role)
        REFERENCES work_role (id) ON DELETE RESTRICT;

-- ===== orders =====
ALTER TABLE orders
    ALTER COLUMN buyer         SET NOT NULL,
    ALTER COLUMN product       SET NOT NULL,
    ALTER COLUMN date_of_order SET NOT NULL,
    ADD CONSTRAINT orders_shipping_fee_ck CHECK (shipping_fee >= 0),
    ADD CONSTRAINT orders_dates_ck CHECK (date_of_delivery >= date_of_order),
    ADD CONSTRAINT orders_buyer_fk FOREIGN KEY (buyer)
        REFERENCES customer (id) ON DELETE RESTRICT,
    ADD CONSTRAINT orders_product_fk FOREIGN KEY (product)
        REFERENCES book (id) ON DELETE RESTRICT;

COMMIT;
