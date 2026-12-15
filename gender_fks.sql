-- Link customer.gender and employee.gender to the gender table.

BEGIN;

ALTER TABLE customer
    ADD CONSTRAINT customer_gender_fk FOREIGN KEY (gender)
        REFERENCES gender (id) ON DELETE RESTRICT;

ALTER TABLE employee
    ADD CONSTRAINT employee_gender_fk FOREIGN KEY (gender)
        REFERENCES gender (id) ON DELETE RESTRICT;

COMMIT;
