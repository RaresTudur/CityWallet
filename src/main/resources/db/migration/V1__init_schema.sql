CREATE TABLE app_user (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(255),
    last_name     VARCHAR(255),
    phone_number  VARCHAR(255),
    role          VARCHAR(255),
    created_at    TIMESTAMP
);

CREATE TABLE eveniment (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name             VARCHAR(255) NOT NULL,
    location         VARCHAR(255),
    event_date       TIMESTAMP,
    price            NUMERIC(19,4) NOT NULL,
    total_seats      INTEGER,
    available_seats  INTEGER
);

CREATE TABLE tag_eveniment (
    id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL
);

CREATE TABLE wallet (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL UNIQUE REFERENCES app_user(id),
    balance    NUMERIC(19,4) NOT NULL,
    currency   VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP
);

CREATE TABLE tranzactie (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wallet_id      UUID NOT NULL REFERENCES wallet(id),
    amount         NUMERIC(19,4) NOT NULL,
    type           VARCHAR(255),
    category       VARCHAR(255),
    payment_method VARCHAR(255),
    card_last_four VARCHAR(255),
    status         VARCHAR(255),
    description    VARCHAR(255),
    created_at     TIMESTAMP
);

CREATE TABLE abonament (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID NOT NULL REFERENCES app_user(id),
    tranzactie_id  UUID UNIQUE REFERENCES tranzactie(id),
    tip            VARCHAR(255),
    valid_from     DATE,
    valid_until    DATE,
    status         VARCHAR(255),
    qr_code        VARCHAR(255)
);

CREATE TABLE bilet (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID NOT NULL REFERENCES app_user(id),
    eveniment_id  UUID NOT NULL REFERENCES eveniment(id),
    tranzactie_id UUID UNIQUE REFERENCES tranzactie(id),
    linie         VARCHAR(255),
    tip           VARCHAR(255),
    qr_code       VARCHAR(255),
    status        VARCHAR(255),
    purchased_at  TIMESTAMP
);

CREATE TABLE chitanta_sgr (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL REFERENCES app_user(id),
    tranzactie_id   UUID UNIQUE REFERENCES tranzactie(id),
    sgr_code        VARCHAR(255),
    valoare         NUMERIC(19,4) NOT NULL,
    status          VARCHAR(255),
    issuer_location VARCHAR(255),
    redeemed_at     TIMESTAMP
);

CREATE TABLE eveniment_tag_eveniment (
    eveniment_id     UUID NOT NULL REFERENCES eveniment(id),
    tag_eveniment_id UUID NOT NULL REFERENCES tag_eveniment(id),
    PRIMARY KEY (eveniment_id, tag_eveniment_id)
);
