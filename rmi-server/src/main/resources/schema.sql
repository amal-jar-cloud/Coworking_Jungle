-- Idempotent: safe to run every time the server starts.
-- btree_gist is created by infra/postgres/init.sql.

CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
    category      VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

ALTER TABLE users ADD COLUMN IF NOT EXISTS category VARCHAR(20) NOT NULL DEFAULT 'STUDENT';

CREATE TABLE IF NOT EXISTS resources (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    type        VARCHAR(30)  NOT NULL,
    description TEXT,
    location    VARCHAR(150),
    capacity    INT          NOT NULL CHECK (capacity > 0),
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS reservations (
    id          BIGSERIAL PRIMARY KEY,
    resource_id BIGINT       NOT NULL REFERENCES resources (id),
    user_id     BIGINT       NOT NULL REFERENCES users (id),
    start_time  TIMESTAMPTZ  NOT NULL,
    end_time    TIMESTAMPTZ  NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'CONFIRMED',
    purpose     TEXT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CHECK (end_time > start_time)
);

-- When a reservation was last booked or cancelled. Feeds the activity feed.
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

-- Seats taken by one booking. A shared resource can hold several bookings at once, up to its capacity.
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS seats INT NOT NULL DEFAULT 1;
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'seats_positive') THEN
        ALTER TABLE reservations ADD CONSTRAINT seats_positive CHECK (seats > 0);
    END IF;
END $$;

-- Replaced by the seat count in code: the exclusion constraint would forbid any shared booking.
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS no_double_booking;
-- Categories: the old ADMINISTRATION becomes OWNER, and owners are administrators.
-- Only rows still holding ADMINISTRATION are touched, so this is effectively one-time.
UPDATE users SET category = 'OWNER', role = 'ADMIN' WHERE category = 'ADMINISTRATION';
ALTER TABLE users ADD COLUMN IF NOT EXISTS university_email VARCHAR(255);
-- Coworking vocabulary: migrate the old test types, then add the TND price per hour.
UPDATE resources SET type = 'HOT_DESK'       WHERE type = 'COMPUTER';
UPDATE resources SET type = 'PRIVATE_OFFICE' WHERE type = 'LABORATORY';
UPDATE resources SET type = 'EVENT_SPACE'    WHERE type IN ('PROJECTOR', 'OTHER');
ALTER TABLE resources ADD COLUMN IF NOT EXISTS price_per_hour NUMERIC(10,3) NOT NULL DEFAULT 0;
-- Amenities: things a workspace offers. price is an add-on price in TND (0 means included).
CREATE TABLE IF NOT EXISTS amenities (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE,
    price NUMERIC(10,3) NOT NULL DEFAULT 0,
    icon  VARCHAR(40)
);

CREATE TABLE IF NOT EXISTS resource_amenities (
    resource_id BIGINT NOT NULL REFERENCES resources (id) ON DELETE CASCADE,
    amenity_id  BIGINT NOT NULL REFERENCES amenities (id) ON DELETE CASCADE,
    PRIMARY KEY (resource_id, amenity_id)
);

INSERT INTO amenities (name, price, icon) VALUES
    ('Wi-Fi', 0, 'wifi'),
    ('Coffee break', 5, 'coffee'),
    ('Monitor', 3, 'monitor'),
    ('Wardrobe', 2, 'wardrobe'),
    ('Gym access', 0, 'gym'),
    ('Pool access', 0, 'pool')
ON CONFLICT (name) DO NOTHING;

-- Wi-Fi is included in every workspace.
INSERT INTO resource_amenities (resource_id, amenity_id)
SELECT r.id, a.id FROM resources r JOIN amenities a ON a.name = 'Wi-Fi'
ON CONFLICT DO NOTHING;