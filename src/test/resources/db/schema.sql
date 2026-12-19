-- Test database schema used ONLY by the integration tests.
-- It mirrors the tables and columns used by the JDBC repositories.
-- The code uses both customer1/employee1/orders1 and customer/employee/orders,
-- so the second names are views over the same data.

DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public;

CREATE TABLE public.customer1 (
    customer_id SERIAL PRIMARY KEY,
    first_name  VARCHAR(15) NOT NULL,
    last_name   VARCHAR(15) NOT NULL,
    gender      VARCHAR(1),
    email       VARCHAR(50) NOT NULL UNIQUE,
    password    TEXT,
    phonenum    VARCHAR(15),
    status      VARCHAR(10) NOT NULL DEFAULT 'active'
);

CREATE TABLE public.employee1 (
    employee_id SERIAL PRIMARY KEY,
    first_name  VARCHAR(15) NOT NULL,
    last_name   VARCHAR(15) NOT NULL,
    gender      VARCHAR(1),
    job         VARCHAR(20) NOT NULL,
    email       VARCHAR(50) NOT NULL UNIQUE,
    password    TEXT,
    phone_num   VARCHAR(15),
    salary      DOUBLE PRECISION,
    hire_date   DATE,
    status      VARCHAR(10) NOT NULL DEFAULT 'active'
);

CREATE TABLE public.restaurants (
    restaurants_id    SERIAL PRIMARY KEY,
    restaurants_name  VARCHAR(100) NOT NULL,
    location          VARCHAR(200) NOT NULL,
    city              VARCHAR(50) NOT NULL,
    opening_time      TIME NOT NULL,
    closing_time      TIME NOT NULL,
    restaurant_status VARCHAR(10) NOT NULL,
    restaurant_mode   VARCHAR(10) NOT NULL,
    latitude          NUMERIC(10, 7),
    longitude         NUMERIC(10, 7)
);

CREATE TABLE public.meals (
    meals_id       SERIAL PRIMARY KEY,
    meals_name     VARCHAR(100) NOT NULL,
    price          NUMERIC(10, 2) NOT NULL,
    "type"         VARCHAR(50) NOT NULL,
    restaurants_id INT NOT NULL REFERENCES public.restaurants (restaurants_id)
);

CREATE TABLE public.orders (
    order_id       SERIAL PRIMARY KEY,
    order_status   VARCHAR(30) NOT NULL,
    location       VARCHAR(300),
    order_date     TIMESTAMP,
    employee_id    INT REFERENCES public.employee1 (employee_id),
    customer_id    INT REFERENCES public.customer1 (customer_id),
    delivery_fee   NUMERIC(10, 2),
    restaurants_id INT REFERENCES public.restaurants (restaurants_id)
);

CREATE TABLE public.order_items (
    order_item_id SERIAL PRIMARY KEY,
    order_id      INT NOT NULL REFERENCES public.orders (order_id),
    meals_id      INT,
    meals_name    VARCHAR(100),
    quantity      INT NOT NULL,
    unit_price    NUMERIC(10, 2),
    total_price   NUMERIC(10, 2)
);

CREATE VIEW public.customer AS SELECT * FROM public.customer1;
CREATE VIEW public.employee AS SELECT * FROM public.employee1;
CREATE VIEW public.orders1  AS SELECT * FROM public.orders;
