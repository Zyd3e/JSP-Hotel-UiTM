-- Back up uitm_hotel_db before running this one-time inventory migration.
-- Keeps room and hall IDs used by existing records, except the explicitly
-- removed demo booking B002 for the old H01 demo venue.

START TRANSACTION;

DELETE FROM bookings
WHERE bookID = 'B002'
  AND bookType = 'hall'
  AND itemId = 'H01'
  AND itemName = 'Dewan Seri Budiman (Grand Ballroom)'
  AND bookStatus = 'pending_payment';

INSERT INTO rooms (roomID, numGuest, type) VALUES
  ('101', 2, 'Super Real Twins'), ('102', 2, 'Super Real Twins'),
  ('103', 2, 'Super Real Twins'), ('104', 2, 'Super Real Twins'),
  ('105', 2, 'Super Real Twins'), ('106', 2, 'Super Real Twins'),
  ('107', 2, 'Super Real Twins'), ('108', 2, 'Super Real Twins'),
  ('109', 2, 'Super Real Twins'), ('110', 2, 'Super Real Twins'),
  ('111', 2, 'Super Real Twins'), ('112', 2, 'Super Real Twins'),
  ('113', 2, 'Super Real Twins'), ('114', 2, 'Super Real Twins'),
  ('115', 2, 'Super Real Twins'), ('116', 2, 'Super Real Twins'),
  ('117', 2, 'Super Real Twins'), ('118', 2, 'Super Real Twins'),
  ('119', 2, 'Super Real Twins'), ('120', 2, 'Super Real Twins'),
  ('121', 2, 'Super Real Twins'), ('122', 2, 'Super Real Twins'),
  ('123', 2, 'Super Real Twins'), ('124', 2, 'Super Real Twins'),
  ('125', 2, 'Super Real Twins'), ('126', 2, 'Super Real Twins'),
  ('127', 2, 'Super Real Twins'),
  ('201', 2, 'Super Real King'), ('202', 2, 'Super Real King'),
  ('203', 2, 'Super Real King'), ('204', 2, 'Super Real King'),
  ('205', 2, 'Super Real King'), ('206', 2, 'Super Real King'),
  ('207', 2, 'Super Real King'), ('208', 2, 'Super Real King'),
  ('209', 2, 'Super Real King'),
  ('301', 2, 'Suite'), ('302', 2, 'Suite'),
  ('401', 4, 'Family Room'), ('402', 4, 'Family Room')
ON DUPLICATE KEY UPDATE
  numGuest = VALUES(numGuest),
  type = VALUES(type);

INSERT INTO halls (hallID, capacity, name) VALUES
  ('H01', 300, 'Dewan Sri Impian'),
  ('H02', 40, 'Dewan Puspa Sari'),
  ('H03', 40, 'Dewan Cempaka Sari'),
  ('H04', 30, 'Meranti Grill')
ON DUPLICATE KEY UPDATE
  capacity = VALUES(capacity),
  name = VALUES(name);

COMMIT;
