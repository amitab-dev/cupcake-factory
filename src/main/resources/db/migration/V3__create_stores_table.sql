CREATE TABLE stores (
    id          UUID PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    owner_id    UUID REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(250) NOT NULL,
    slug        TEXT UNIQUE NOT NULL,
    avatar      TEXT NOT NULL DEFAULT '',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);