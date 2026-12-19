-- Test database schema used ONLY by the integration tests.
-- It is the same structure as the project database (food_delivery_database.sql), without data.

DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public;

CREATE TABLE public.customer1 (
    customer_id integer NOT NULL,
    email character varying(50) NOT NULL,
    first_name character varying(15) NOT NULL,
    last_name character varying(15) NOT NULL,
    gender character(1),
    phonenum character varying(15),
    password character varying(255) NOT NULL,
    status character varying(20) DEFAULT 'active'::character varying NOT NULL,
    CONSTRAINT customer_gender_check CHECK ((gender = ANY (ARRAY['M'::bpchar, 'F'::bpchar]))),
    CONSTRAINT customer_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text])))
);

CREATE SEQUENCE public.customer1_customer_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.customer1_customer_id_seq OWNED BY public.customer1.customer_id;

CREATE TABLE public.employee1 (
    employee_id integer NOT NULL,
    first_name character varying(15) NOT NULL,
    last_name character varying(15) NOT NULL,
    gender character(1),
    email character varying(50) NOT NULL,
    phone_num character varying(15),
    password character varying(255) NOT NULL,
    job character varying(25) NOT NULL,
    salary numeric(14,2) DEFAULT 0.00,
    hire_date date,
    status character varying(50) DEFAULT 'active'::character varying NOT NULL,
    CONSTRAINT employee_gender_check CHECK ((gender = ANY (ARRAY['M'::bpchar, 'F'::bpchar]))),
    CONSTRAINT employee_status_check CHECK (((status)::text = ANY (ARRAY[('active'::character varying)::text, ('inactive'::character varying)::text])))
);

CREATE SEQUENCE public.employee1_employee_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.employee1_employee_id_seq OWNED BY public.employee1.employee_id;

CREATE TABLE public.meals (
    meals_id integer NOT NULL,
    meals_name character varying(100) NOT NULL,
    price numeric(10,2) NOT NULL,
    type character varying(30) NOT NULL,
    restaurants_id integer NOT NULL,
    CONSTRAINT meals_price_check CHECK ((price >= (0)::numeric))
);

ALTER TABLE public.meals ALTER COLUMN meals_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.meals_meals_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.order_items (
    order_item_id integer NOT NULL,
    order_id integer NOT NULL,
    meals_id integer NOT NULL,
    meals_name character varying(100) NOT NULL,
    quantity integer NOT NULL,
    unit_price numeric(10,2) NOT NULL,
    total_price numeric(10,2) GENERATED ALWAYS AS (((quantity)::numeric * unit_price)) STORED,
    CONSTRAINT order_items_price_check CHECK ((unit_price >= (0)::numeric)),
    CONSTRAINT order_items_quantity_check CHECK ((quantity > 0))
);

ALTER TABLE public.order_items ALTER COLUMN order_item_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.order_items_order_item_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.orders1 (
    order_id integer NOT NULL,
    order_status character varying(20) NOT NULL,
    location character varying(100) NOT NULL,
    order_date timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    employee_id integer,
    customer_id integer,
    delivery_fee numeric(10,2) DEFAULT 0 NOT NULL,
    restaurants_id integer,
    CONSTRAINT orders_delivery_fee_check CHECK ((delivery_fee >= (0)::numeric))
);

ALTER TABLE public.orders1 ALTER COLUMN order_id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.orders1_order_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);

CREATE TABLE public.restaurants (
    restaurants_id integer NOT NULL,
    restaurants_name character varying(50) NOT NULL,
    location character varying(100) NOT NULL,
    city character varying(50) NOT NULL,
    opening_time time without time zone,
    closing_time time without time zone,
    restaurant_status character varying(10) DEFAULT 'active'::character varying NOT NULL,
    restaurant_mode character varying(10) DEFAULT 'closed'::character varying NOT NULL,
    latitude numeric(10,7),
    longitude numeric(10,7),
    CONSTRAINT chk_restaurant_mode CHECK ((lower((restaurant_mode)::text) = ANY (ARRAY['open'::text, 'closed'::text]))),
    CONSTRAINT chk_restaurant_status CHECK ((lower((restaurant_status)::text) = ANY (ARRAY['active'::text, 'inactive'::text]))),
    CONSTRAINT restaurants_coordinates_pair_check CHECK ((((latitude IS NULL) AND (longitude IS NULL)) OR ((latitude IS NOT NULL) AND (longitude IS NOT NULL) AND ((latitude >= ('-90'::integer)::numeric) AND (latitude <= (90)::numeric)) AND ((longitude >= ('-180'::integer)::numeric) AND (longitude <= (180)::numeric)))))
);

CREATE SEQUENCE public.restaurants_restaurants_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.restaurants_restaurants_id_seq OWNED BY public.restaurants.restaurants_id;

ALTER TABLE ONLY public.customer1 ALTER COLUMN customer_id SET DEFAULT nextval('public.customer1_customer_id_seq'::regclass);

ALTER TABLE ONLY public.employee1 ALTER COLUMN employee_id SET DEFAULT nextval('public.employee1_employee_id_seq'::regclass);

ALTER TABLE ONLY public.restaurants ALTER COLUMN restaurants_id SET DEFAULT nextval('public.restaurants_restaurants_id_seq'::regclass);

ALTER TABLE ONLY public.customer1
    ADD CONSTRAINT customer1_email_unique UNIQUE (email);

ALTER TABLE ONLY public.customer1
    ADD CONSTRAINT customer1_pkey PRIMARY KEY (customer_id);

ALTER TABLE ONLY public.employee1
    ADD CONSTRAINT employee1_email_unique UNIQUE (email);

ALTER TABLE ONLY public.employee1
    ADD CONSTRAINT employee1_pkey PRIMARY KEY (employee_id);

ALTER TABLE ONLY public.meals
    ADD CONSTRAINT meals_pkey PRIMARY KEY (meals_id);

ALTER TABLE ONLY public.order_items
    ADD CONSTRAINT order_items_pkey PRIMARY KEY (order_item_id);

ALTER TABLE ONLY public.orders1
    ADD CONSTRAINT orders_pke PRIMARY KEY (order_id);

ALTER TABLE ONLY public.restaurants
    ADD CONSTRAINT restaurants_pkey PRIMARY KEY (restaurants_id);

CREATE INDEX idx_order_items_order_id ON public.order_items USING btree (order_id);

CREATE INDEX idx_orders_employee_status ON public.orders1 USING btree (employee_id, order_status);

CREATE INDEX idx_orders_restaurants_id ON public.orders1 USING btree (restaurants_id);

CREATE INDEX idx_restaurants_city ON public.restaurants USING btree (city);

ALTER TABLE ONLY public.meals
    ADD CONSTRAINT meals_restaurants_fkey FOREIGN KEY (restaurants_id) REFERENCES public.restaurants(restaurants_id);

ALTER TABLE ONLY public.order_items
    ADD CONSTRAINT order_items_meals_fkey FOREIGN KEY (meals_id) REFERENCES public.meals(meals_id);

ALTER TABLE ONLY public.order_items
    ADD CONSTRAINT order_items_order_fkey FOREIGN KEY (order_id) REFERENCES public.orders1(order_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.orders1
    ADD CONSTRAINT orders_restaurants_id_fkey FOREIGN KEY (restaurants_id) REFERENCES public.restaurants(restaurants_id) ON UPDATE CASCADE ON DELETE RESTRICT;

