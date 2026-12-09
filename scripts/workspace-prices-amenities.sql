-- Run once after RmiServerMain has created the tables.
-- 1. Prices in TND per hour for every workspace still at zero, by type. Edit the numbers as needed.
UPDATE resources SET price_per_hour = CASE type
    WHEN 'HOT_DESK'       THEN 8.000
    WHEN 'PRIVATE_OFFICE' THEN 30.000
    WHEN 'MEETING_ROOM'   THEN 25.000
    WHEN 'EVENT_SPACE'    THEN 120.000
    ELSE price_per_hour END
WHERE price_per_hour = 0;

-- 2. Curated amenities: coffee for everyone, monitors for desks and offices, gym for everyone,
--    pool access for event spaces, wardrobes for hot desks.
INSERT INTO resource_amenities (resource_id, amenity_id)
SELECT r.id, a.id FROM resources r JOIN amenities a ON a.name = 'Coffee break'
ON CONFLICT DO NOTHING;

INSERT INTO resource_amenities (resource_id, amenity_id)
SELECT r.id, a.id FROM resources r JOIN amenities a ON a.name = 'Monitor'
WHERE r.type IN ('HOT_DESK', 'PRIVATE_OFFICE')
ON CONFLICT DO NOTHING;

INSERT INTO resource_amenities (resource_id, amenity_id)
SELECT r.id, a.id FROM resources r JOIN amenities a ON a.name = 'Gym access'
ON CONFLICT DO NOTHING;

INSERT INTO resource_amenities (resource_id, amenity_id)
SELECT r.id, a.id FROM resources r JOIN amenities a ON a.name = 'Pool access'
WHERE r.type = 'EVENT_SPACE'
ON CONFLICT DO NOTHING;

INSERT INTO resource_amenities (resource_id, amenity_id)
SELECT r.id, a.id FROM resources r JOIN amenities a ON a.name = 'Wardrobe'
WHERE r.type = 'HOT_DESK'
ON CONFLICT DO NOTHING;