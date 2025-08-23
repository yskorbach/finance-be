--liquibase formatted sql

--changeset yskorbach:001_init
CREATE TABLE budget_category (
                                 id BIGSERIAL PRIMARY KEY,
                                 code VARCHAR(64) NOT NULL UNIQUE,
                                 name VARCHAR(128) NOT NULL
);

CREATE TABLE transaction (
                             id BIGSERIAL PRIMARY KEY,
                             category_id BIGINT NOT NULL,
                             amount NUMERIC(19,2) NOT NULL,
                             date DATE NOT NULL,
                             description VARCHAR(256),
                             CONSTRAINT fk_tx_category FOREIGN KEY (category_id)
                                 REFERENCES budget_category(id)
);

INSERT INTO budget_category (code, name) VALUES
                                             ('FOOD', 'Jedzenie'),
                                             ('HOUSING', 'Mieszkanie'),
                                             ('TRANSPORT', 'Transport');
