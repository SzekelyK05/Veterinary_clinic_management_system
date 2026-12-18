--
-- PostgreSQL database dump
--


-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: appointment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.appointment (
    id integer NOT NULL,
    date timestamp without time zone NOT NULL,
    duration integer NOT NULL,
    pet_id integer NOT NULL,
    veterinarian_id integer NOT NULL,
    problem_id integer,
    treatment_id integer,
    CONSTRAINT appointment_check CHECK (((problem_id IS NULL) = (treatment_id IS NULL))),
    CONSTRAINT appointment_duration_check CHECK (((duration >= 1) AND (duration <= 480))),
    CONSTRAINT appointment_id_check CHECK ((id > 0))
);


--
-- Name: medication; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.medication (
    id integer NOT NULL,
    name text NOT NULL,
    stock integer DEFAULT 0 NOT NULL,
    CONSTRAINT medication_stock_check CHECK ((stock >= 0))
);


--
-- Name: medication_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.medication ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.medication_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: owner; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.owner (
    id integer NOT NULL,
    name character varying NOT NULL,
    email character varying,
    address text NOT NULL,
    CONSTRAINT owner_id_check CHECK ((id > 0))
);


--
-- Name: payment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.payment (
    id integer NOT NULL,
    appointment_id integer NOT NULL,
    amount integer NOT NULL,
    date date DEFAULT CURRENT_DATE NOT NULL,
    method text NOT NULL,
    CONSTRAINT payment_amount_check CHECK ((amount > 0)),
    CONSTRAINT payment_method_check CHECK ((method = ANY (ARRAY['cash'::text, 'card'::text, 'transfer'::text])))
);


--
-- Name: payment_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.payment ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.payment_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: pet; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pet (
    id integer NOT NULL,
    name text NOT NULL,
    age integer NOT NULL,
    weight integer NOT NULL,
    owner_id integer NOT NULL,
    species text NOT NULL,
    indoor boolean,
    breed text,
    CONSTRAINT pet_age_check CHECK (((age >= 0) AND (age <= 50))),
    CONSTRAINT pet_check CHECK ((((species = 'Cat'::text) AND (indoor IS NOT NULL) AND (breed IS NULL)) OR ((species = 'Dog'::text) AND (breed IS NOT NULL) AND (indoor IS NULL)))),
    CONSTRAINT pet_id_check CHECK ((id > 0)),
    CONSTRAINT pet_weight_check CHECK ((weight > 0))
);


--
-- Name: problem; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.problem (
    id integer CONSTRAINT newtable_problem_not_null NOT NULL,
    name character varying,
    severity integer NOT NULL,
    CONSTRAINT problem_id_check CHECK ((id > 0)),
    CONSTRAINT problem_severity_check CHECK (((severity >= 1) AND (severity <= 5)))
);


--
-- Name: specialization; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.specialization (
    id integer NOT NULL,
    name text NOT NULL
);


--
-- Name: specialization_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.specialization ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.specialization_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: treatment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.treatment (
    id integer NOT NULL,
    description character varying NOT NULL,
    cost integer NOT NULL,
    CONSTRAINT treatment_cost_check CHECK ((cost >= 0)),
    CONSTRAINT treatment_id_check CHECK ((id > 0))
);


--
-- Name: treatment_medication; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.treatment_medication (
    treatment_id integer NOT NULL,
    medication_id integer NOT NULL,
    quantity integer DEFAULT 1 NOT NULL,
    dosage text,
    CONSTRAINT treatment_medication_quantity_check CHECK ((quantity > 0))
);


--
-- Name: vaccination; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.vaccination (
    id integer NOT NULL,
    pet_id integer NOT NULL,
    vaccine_id integer NOT NULL,
    veterinarian_id integer NOT NULL,
    date date NOT NULL
);


--
-- Name: vaccination_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.vaccination ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.vaccination_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: vaccine; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.vaccine (
    id integer NOT NULL,
    name text NOT NULL,
    valid_months integer NOT NULL,
    CONSTRAINT vaccine_valid_months_check CHECK ((valid_months > 0))
);


--
-- Name: vaccine_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.vaccine ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.vaccine_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: veterinarian; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.veterinarian (
    id integer NOT NULL,
    name character varying,
    email character varying,
    specialization_id integer NOT NULL,
    CONSTRAINT veterinarian_id_check CHECK ((id > 0))
);


--
-- Data for Name: appointment; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.appointment VALUES (1000, '2026-11-05 10:00:00', 30, 10, 101, 1000, 1000);
INSERT INTO public.appointment VALUES (1001, '2026-11-12 09:00:00', 120, 11, 100, 1001, 1001);
INSERT INTO public.appointment VALUES (1002, '2026-11-20 14:30:00', 20, 12, 104, 1002, 1002);
INSERT INTO public.appointment VALUES (1003, '2026-12-02 11:00:00', 45, 13, 102, 1003, 1003);
INSERT INTO public.appointment VALUES (1004, '2026-12-09 16:00:00', 60, 15, 103, 1004, 1004);
INSERT INTO public.appointment VALUES (1005, '2027-01-11 10:00:00', 30, 14, 104, NULL, NULL);
INSERT INTO public.appointment VALUES (1006, '2027-01-14 12:30:00', 30, 13, 102, NULL, NULL);


--
-- Data for Name: medication; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.medication OVERRIDING SYSTEM VALUE VALUES (1, 'Apoquel', 20);
INSERT INTO public.medication OVERRIDING SYSTEM VALUE VALUES (2, 'Amoxicillin', 50);
INSERT INTO public.medication OVERRIDING SYSTEM VALUE VALUES (3, 'Meloxicam', 35);
INSERT INTO public.medication OVERRIDING SYSTEM VALUE VALUES (4, 'Pimobendan', 12);
INSERT INTO public.medication OVERRIDING SYSTEM VALUE VALUES (5, 'Otomax', 8);


--
-- Data for Name: owner; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.owner VALUES (1, 'Ana Pop', 'ana@mail.com', 'Str. Mihai Viteazu 10, Cluj');
INSERT INTO public.owner VALUES (2, 'Mihai Ionescu', 'mihai@mail.com', 'Str. Horea 5, Cluj');
INSERT INTO public.owner VALUES (3, 'Ioana Muresan', 'ioana@mail.com', 'Str. Memorandumului 21, Cluj');
INSERT INTO public.owner VALUES (4, 'Andrei Stan', 'andrei@mail.com', 'Str. Dorobantilor 48, Cluj');
INSERT INTO public.owner VALUES (5, 'Maria Dobre', 'maria@mail.com', 'Str. Eroilor 3, Floresti');
INSERT INTO public.owner VALUES (6, 'Szekely Krisztian', 'szekely@email.com', 'str. Strada nr. 1');


--
-- Data for Name: payment; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.payment OVERRIDING SYSTEM VALUE VALUES (1, 1000, 150, '2026-11-05', 'card');
INSERT INTO public.payment OVERRIDING SYSTEM VALUE VALUES (2, 1001, 500, '2026-11-12', 'cash');
INSERT INTO public.payment OVERRIDING SYSTEM VALUE VALUES (3, 1001, 400, '2026-11-26', 'transfer');
INSERT INTO public.payment OVERRIDING SYSTEM VALUE VALUES (4, 1002, 120, '2026-11-20', 'cash');
INSERT INTO public.payment OVERRIDING SYSTEM VALUE VALUES (5, 1003, 200, '2026-12-02', 'card');


--
-- Data for Name: pet; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.pet VALUES (10, 'Tom', 3, 4, 1, 'Cat', true, NULL);
INSERT INTO public.pet VALUES (11, 'Rex', 5, 25, 2, 'Dog', NULL, 'German Shepherd');
INSERT INTO public.pet VALUES (12, 'Luna', 2, 3, 3, 'Cat', false, NULL);
INSERT INTO public.pet VALUES (13, 'Bruno', 8, 30, 4, 'Dog', NULL, 'Labrador');
INSERT INTO public.pet VALUES (14, 'Bella', 1, 9, 5, 'Dog', NULL, 'Beagle');
INSERT INTO public.pet VALUES (15, 'Mia', 11, 5, 1, 'Cat', true, NULL);
INSERT INTO public.pet VALUES (16, 'Motan', 3, 2, 6, 'Cat', true, NULL);


--
-- Data for Name: problem; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.problem VALUES (1000, 'Skin allergy', 2);
INSERT INTO public.problem VALUES (1001, 'Broken leg', 4);
INSERT INTO public.problem VALUES (1002, 'Ear infection', 2);
INSERT INTO public.problem VALUES (1003, 'Heart murmur', 5);
INSERT INTO public.problem VALUES (1004, 'Tooth decay', 3);


--
-- Data for Name: specialization; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.specialization OVERRIDING SYSTEM VALUE VALUES (1, 'Surgery');
INSERT INTO public.specialization OVERRIDING SYSTEM VALUE VALUES (2, 'Dermatology');
INSERT INTO public.specialization OVERRIDING SYSTEM VALUE VALUES (3, 'Cardiology');
INSERT INTO public.specialization OVERRIDING SYSTEM VALUE VALUES (4, 'Dentistry');
INSERT INTO public.specialization OVERRIDING SYSTEM VALUE VALUES (5, 'General medicine');


--
-- Data for Name: treatment; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.treatment VALUES (1000, 'Anti-itch therapy', 150);
INSERT INTO public.treatment VALUES (1001, 'Surgery and cast', 900);
INSERT INTO public.treatment VALUES (1002, 'Ear cleaning and drops', 120);
INSERT INTO public.treatment VALUES (1003, 'Heart medication plan', 400);
INSERT INTO public.treatment VALUES (1004, 'Tooth extraction', 350);


--
-- Data for Name: treatment_medication; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.treatment_medication VALUES (1000, 1, 1, '1 tablet per day');
INSERT INTO public.treatment_medication VALUES (1001, 2, 2, '1 tablet every 12 hours');
INSERT INTO public.treatment_medication VALUES (1001, 3, 1, '1 tablet per day, with food');
INSERT INTO public.treatment_medication VALUES (1002, 5, 1, '4 drops twice a day');
INSERT INTO public.treatment_medication VALUES (1003, 4, 3, '1 tablet every 12 hours');
INSERT INTO public.treatment_medication VALUES (1004, 2, 1, '1 tablet every 12 hours');


--
-- Data for Name: vaccination; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.vaccination OVERRIDING SYSTEM VALUE VALUES (1, 10, 2, 104, '2026-03-15');
INSERT INTO public.vaccination OVERRIDING SYSTEM VALUE VALUES (2, 11, 1, 104, '2025-11-02');
INSERT INTO public.vaccination OVERRIDING SYSTEM VALUE VALUES (3, 12, 1, 100, '2026-06-20');
INSERT INTO public.vaccination OVERRIDING SYSTEM VALUE VALUES (4, 13, 3, 104, '2024-09-10');
INSERT INTO public.vaccination OVERRIDING SYSTEM VALUE VALUES (5, 14, 5, 101, '2026-08-01');
INSERT INTO public.vaccination OVERRIDING SYSTEM VALUE VALUES (6, 15, 2, 104, '2025-05-18');


--
-- Data for Name: vaccine; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.vaccine OVERRIDING SYSTEM VALUE VALUES (1, 'Rabies', 12);
INSERT INTO public.vaccine OVERRIDING SYSTEM VALUE VALUES (2, 'Feline leukemia', 12);
INSERT INTO public.vaccine OVERRIDING SYSTEM VALUE VALUES (3, 'Canine distemper', 36);
INSERT INTO public.vaccine OVERRIDING SYSTEM VALUE VALUES (4, 'Canine parvovirus', 36);
INSERT INTO public.vaccine OVERRIDING SYSTEM VALUE VALUES (5, 'Kennel cough', 12);


--
-- Data for Name: veterinarian; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.veterinarian VALUES (100, 'Elena Rusu', 'elena@clinic.com', 1);
INSERT INTO public.veterinarian VALUES (101, 'Dan Marin', 'dan@clinic.com', 2);
INSERT INTO public.veterinarian VALUES (102, 'Radu Popescu', 'radu@clinic.com', 3);
INSERT INTO public.veterinarian VALUES (103, 'Carmen Vlad', 'carmen@clinic.com', 4);
INSERT INTO public.veterinarian VALUES (104, 'Paul Neagu', 'paul@clinic.com', 5);
INSERT INTO public.veterinarian VALUES (105, 'Szabo Evelin', 'evelin@email.com', 1);


--
-- Name: medication_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.medication_id_seq', 5, true);


--
-- Name: payment_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.payment_id_seq', 5, true);


--
-- Name: specialization_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.specialization_id_seq', 6, true);


--
-- Name: vaccination_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.vaccination_id_seq', 6, true);


--
-- Name: vaccine_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.vaccine_id_seq', 5, true);


--
-- Name: appointment appointment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_pkey PRIMARY KEY (id);


--
-- Name: appointment appointment_problem_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_problem_id_key UNIQUE (problem_id);


--
-- Name: appointment appointment_treatment_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_treatment_id_key UNIQUE (treatment_id);


--
-- Name: medication medication_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.medication
    ADD CONSTRAINT medication_name_key UNIQUE (name);


--
-- Name: medication medication_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.medication
    ADD CONSTRAINT medication_pkey PRIMARY KEY (id);


--
-- Name: problem newtable_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.problem
    ADD CONSTRAINT newtable_pk PRIMARY KEY (id);


--
-- Name: owner owner_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.owner
    ADD CONSTRAINT owner_pk PRIMARY KEY (id);


--
-- Name: payment payment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment
    ADD CONSTRAINT payment_pkey PRIMARY KEY (id);


--
-- Name: pet pet_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pet
    ADD CONSTRAINT pet_pkey PRIMARY KEY (id);


--
-- Name: specialization specialization_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialization
    ADD CONSTRAINT specialization_name_key UNIQUE (name);


--
-- Name: specialization specialization_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.specialization
    ADD CONSTRAINT specialization_pkey PRIMARY KEY (id);


--
-- Name: treatment_medication treatment_medication_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.treatment_medication
    ADD CONSTRAINT treatment_medication_pkey PRIMARY KEY (treatment_id, medication_id);


--
-- Name: treatment treatment_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.treatment
    ADD CONSTRAINT treatment_pk PRIMARY KEY (id);


--
-- Name: vaccination vaccination_pet_id_vaccine_id_date_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccination
    ADD CONSTRAINT vaccination_pet_id_vaccine_id_date_key UNIQUE (pet_id, vaccine_id, date);


--
-- Name: vaccination vaccination_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccination
    ADD CONSTRAINT vaccination_pkey PRIMARY KEY (id);


--
-- Name: vaccine vaccine_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccine
    ADD CONSTRAINT vaccine_name_key UNIQUE (name);


--
-- Name: vaccine vaccine_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccine
    ADD CONSTRAINT vaccine_pkey PRIMARY KEY (id);


--
-- Name: veterinarian veterinarian_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.veterinarian
    ADD CONSTRAINT veterinarian_pk PRIMARY KEY (id);


--
-- Name: appointment appointment_pet_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_pet_id_fkey FOREIGN KEY (pet_id) REFERENCES public.pet(id);


--
-- Name: appointment appointment_problem_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_problem_id_fkey FOREIGN KEY (problem_id) REFERENCES public.problem(id);


--
-- Name: appointment appointment_treatment_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_treatment_id_fkey FOREIGN KEY (treatment_id) REFERENCES public.treatment(id);


--
-- Name: appointment appointment_veterinarian_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.appointment
    ADD CONSTRAINT appointment_veterinarian_id_fkey FOREIGN KEY (veterinarian_id) REFERENCES public.veterinarian(id);


--
-- Name: payment payment_appointment_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.payment
    ADD CONSTRAINT payment_appointment_id_fkey FOREIGN KEY (appointment_id) REFERENCES public.appointment(id);


--
-- Name: pet pet_owner_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pet
    ADD CONSTRAINT pet_owner_id_fkey FOREIGN KEY (owner_id) REFERENCES public.owner(id);


--
-- Name: treatment_medication treatment_medication_medication_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.treatment_medication
    ADD CONSTRAINT treatment_medication_medication_id_fkey FOREIGN KEY (medication_id) REFERENCES public.medication(id);


--
-- Name: treatment_medication treatment_medication_treatment_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.treatment_medication
    ADD CONSTRAINT treatment_medication_treatment_id_fkey FOREIGN KEY (treatment_id) REFERENCES public.treatment(id);


--
-- Name: vaccination vaccination_pet_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccination
    ADD CONSTRAINT vaccination_pet_id_fkey FOREIGN KEY (pet_id) REFERENCES public.pet(id);


--
-- Name: vaccination vaccination_vaccine_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccination
    ADD CONSTRAINT vaccination_vaccine_id_fkey FOREIGN KEY (vaccine_id) REFERENCES public.vaccine(id);


--
-- Name: vaccination vaccination_veterinarian_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vaccination
    ADD CONSTRAINT vaccination_veterinarian_id_fkey FOREIGN KEY (veterinarian_id) REFERENCES public.veterinarian(id);


--
-- Name: veterinarian veterinarian_specialization_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.veterinarian
    ADD CONSTRAINT veterinarian_specialization_id_fkey FOREIGN KEY (specialization_id) REFERENCES public.specialization(id);


--
-- PostgreSQL database dump complete
--


