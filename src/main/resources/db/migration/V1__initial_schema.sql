-- V1: initial schema (taken from the Phase 1 DDL, unchanged)

CREATE TABLE customer (
    customer_id       INTEGER PRIMARY KEY,
    first_name        VARCHAR(50)  NOT NULL,
    last_name         VARCHAR(50)  NOT NULL,
    street            VARCHAR(150) NOT NULL,
    city              VARCHAR(80)  NOT NULL,
    governorate       VARCHAR(80)  NOT NULL,
    email             VARCHAR(255) NOT NULL UNIQUE
                      CHECK (email = LOWER(email) AND email LIKE '%@%.%'),
    registration_date DATE         NOT NULL
);

CREATE TABLE customer_phone (
    customer_id INTEGER     NOT NULL
                REFERENCES customer(customer_id) ON DELETE CASCADE,
    phone       VARCHAR(20) NOT NULL,
    PRIMARY KEY (customer_id, phone)
);

CREATE TABLE appliance (
    appliance_id         INTEGER PRIMARY KEY,
    customer_id          INTEGER     NOT NULL
                         REFERENCES customer(customer_id) ON DELETE CASCADE,
    type                 VARCHAR(50) NOT NULL,
    brand                VARCHAR(50) NOT NULL,
    model                VARCHAR(50) NOT NULL,
    serial_number        VARCHAR(60) NOT NULL UNIQUE,
    purchase_date        DATE        NOT NULL,
    warranty_expiry_date DATE,
    CHECK (warranty_expiry_date IS NULL OR warranty_expiry_date >= purchase_date),
    UNIQUE (appliance_id, customer_id)
);

CREATE TABLE technician (
    technician_id INTEGER PRIMARY KEY,
    first_name    VARCHAR(50)   NOT NULL,
    last_name     VARCHAR(50)   NOT NULL,
    specialty     VARCHAR(80)   NOT NULL,
    hire_date     DATE          NOT NULL,
    salary        NUMERIC(10,2) NOT NULL CHECK (salary > 0),
    supervisor_id INTEGER
                  REFERENCES technician(technician_id) ON DELETE SET NULL,
    CHECK (supervisor_id IS NULL OR supervisor_id <> technician_id)
);

CREATE TABLE technician_skill (
    technician_id INTEGER     NOT NULL
                  REFERENCES technician(technician_id) ON DELETE CASCADE,
    skill         VARCHAR(80) NOT NULL,
    PRIMARY KEY (technician_id, skill)
);

CREATE TABLE service_request (
    request_id        INTEGER PRIMARY KEY,
    customer_id       INTEGER NOT NULL
                      REFERENCES customer(customer_id) ON DELETE CASCADE,
    appliance_id      INTEGER NOT NULL,
    technician_id     INTEGER
                      REFERENCES technician(technician_id) ON DELETE SET NULL,
    request_date      DATE          NOT NULL,
    issue_description TEXT          NOT NULL,
    status            VARCHAR(20)   NOT NULL
                      CHECK (status IN ('Pending','Assigned','In Progress','Completed','Cancelled')),
    priority          VARCHAR(10)   NOT NULL
                      CHECK (priority IN ('Low','Medium','High','Urgent')),
    scheduled_date    DATE,
    completion_date   DATE,
    labor_cost        NUMERIC(10,2) NOT NULL CHECK (labor_cost >= 0),
    FOREIGN KEY (appliance_id, customer_id)
        REFERENCES appliance(appliance_id, customer_id) ON DELETE CASCADE,
    CHECK (scheduled_date IS NULL OR scheduled_date >= request_date),
    CHECK (completion_date IS NULL OR completion_date >= request_date),
    CHECK (NOT (status = 'Completed' AND completion_date IS NULL))
);

CREATE TABLE spare_part (
    part_id        INTEGER PRIMARY KEY,
    part_name      VARCHAR(100)  NOT NULL,
    brand          VARCHAR(50)   NOT NULL,
    unit_price     NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),
    stock_quantity INTEGER       NOT NULL CHECK (stock_quantity >= 0),
    UNIQUE (part_name, brand)
);

CREATE TABLE request_part (
    request_id         INTEGER NOT NULL
                       REFERENCES service_request(request_id) ON DELETE CASCADE,
    part_id            INTEGER NOT NULL
                       REFERENCES spare_part(part_id),
    quantity_used      INTEGER       NOT NULL CHECK (quantity_used > 0),
    unit_price_at_time NUMERIC(10,2) NOT NULL CHECK (unit_price_at_time >= 0),
    PRIMARY KEY (request_id, part_id)
);

CREATE TABLE payment (
    payment_id     INTEGER PRIMARY KEY,
    request_id     INTEGER       NOT NULL UNIQUE
                   REFERENCES service_request(request_id) ON DELETE CASCADE,
    amount         NUMERIC(10,2) NOT NULL CHECK (amount > 0),
    payment_date   DATE          NOT NULL,
    payment_method VARCHAR(10)   NOT NULL
                   CHECK (payment_method IN ('Cash','Card','Online'))
);
