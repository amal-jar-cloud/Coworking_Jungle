-- Test data for Coworking Jungle.
-- Run after RmiServerMain has created the schema (it creates the tables on startup).
-- Safe to run more than once: each workspace is inserted only if its name is missing.
-- Users are created through sign-up. To make one administrator, run:
--   UPDATE users SET category='OWNER', role='ADMIN' WHERE email='you@example.com';

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Hot Desk A1', 'HOT_DESK', 'Open desk near the window', 'Ground floor', 1, 'ACTIVE', 8.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Hot Desk A1');

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Hot Desk A2', 'HOT_DESK', 'Open desk near the window', 'Ground floor', 1, 'ACTIVE', 8.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Hot Desk A2');

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Hot Desk A3', 'HOT_DESK', 'Open desk by the terrace', 'Ground floor', 1, 'ACTIVE', 8.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Hot Desk A3');

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Private Office P1', 'PRIVATE_OFFICE', 'Lockable office, quiet zone', 'First floor', 2, 'ACTIVE', 30.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Private Office P1');

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Private Office P2', 'PRIVATE_OFFICE', 'Lockable office, quiet zone', 'First floor', 4, 'ACTIVE', 45.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Private Office P2');

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Meeting Room A', 'MEETING_ROOM', 'Seats 10, screen and whiteboard', 'Block B', 10, 'ACTIVE', 25.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Meeting Room A');

INSERT INTO resources (name, type, description, location, capacity, status, price_per_hour)
SELECT 'Event Space Main', 'EVENT_SPACE', 'Open hall for workshops and talks', 'Ground floor', 40, 'ACTIVE', 120.000
WHERE NOT EXISTS (SELECT 1 FROM resources WHERE name = 'Event Space Main');