-- Tables connecting employee to the rest of the schema.
-- Run after constraints.sql (needs employee's primary key).

BEGIN;

-- Which employee restocked which book, and how many copies
CREATE TABLE restock (
    id           integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee     integer NOT NULL,
    book         integer NOT NULL,
    quantity     integer NOT NULL,
    restock_date date    NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT restock_quantity_ck CHECK (quantity > 0),
    CONSTRAINT restock_employee_fk FOREIGN KEY (employee)
        REFERENCES employee (id) ON DELETE RESTRICT,
    CONSTRAINT restock_book_fk FOREIGN KEY (book)
        REFERENCES book (id) ON DELETE RESTRICT
);

-- Employee work schedule
CREATE TABLE shift (
    id          integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee    integer   NOT NULL,
    shift_start timestamp NOT NULL,
    shift_end   timestamp NOT NULL,
    CONSTRAINT shift_times_ck CHECK (shift_end > shift_start),
    CONSTRAINT shift_employee_fk FOREIGN KEY (employee)
        REFERENCES employee (id) ON DELETE RESTRICT
);

COMMIT;
