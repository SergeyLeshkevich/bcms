INSERT INTO demo.roles (name) VALUES
  ('ROLE_ADMIN'),
  ('ROLE_USER');

INSERT INTO demo.users (name, password, is_archived) VALUES
  ('admin',   '$2a$10$BXcZHj6SzHTjybE3bQ1UAe8e.127RykSGDL6XBpu0im1sUkocKiYC', false),
  ('alice',   '$2a$10$1TrUtvPpoZiY0.WUTj/FZ.qwEP5f5Lg3MFe1ErO1lTW0R0AfUL6VS', false),
  ('bob',     '$2a$10$0Y9enYZBwmMgaIKUUTg4/ODQ2pq5/K9fMCoh5WoALNWAEzP65gvle', false),
  ('charlie', '$2a$10$ezrA0BRjtlybtk1RINRmbuAC.fAAKMN7MDlJfuoTs3EYoYZiWVIMG', true),
  ('diana',   '$2a$10$J6ANTEBRgWPM.89rUL8q4ejo92sRFCER6u0Ux4OhwlCkrehtvClw2', false);

INSERT INTO demo.user_role (user_id, role_id) VALUES
  (1, 1),
  (2, 2),
  (3, 2),
  (4, 2),
  (5, 2);

INSERT INTO demo.bank_card (number, user_id, status, balance) VALUES
('EC2YFuft4i2hznM6DX/fneEMzausKjrdd9+OgsyA6jI=', 2, 'ACTIVE', 1500.00),
('BG0Is+i+E6zCUH/gLhDsevm9G+PMOkS/tHaVYMFnTKk=', 2, 'BLOCKED', 0.00),
('tdTWIDvtkrmLf4EP5CHNrbsaTX9gvLDScvhH1DC4UZM=', 3, 'ACTIVE', 200.00),
('P1oe0pM85CB2hPTnoBSm69t6E76/azZ9I4YquhwxIDU=', 3, 'EXPIRED', 50.00),
('7JfC8idXm0rf/uUOAF4IbOirWroOkMkIgVE5Q5p0iFY=', 3, 'ACTIVE', -10.00),
('151kfLHi+xNJrgPQD9K1RMq03z9E0nkQab2yVqSkfyk=', 1, 'ACTIVE', 999999.99);

