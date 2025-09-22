INSERT INTO demo.roles (name) VALUES
  ('ROLE_ADMIN'),
  ('ROLE_USER');

INSERT INTO demo.users (name, password, is_archived) VALUES
  ('admin',   '$2a$10$eW5uZzEwMDAwMDAwMDAwOeW5uZzEwMDAwMDAwMDAwOeW5uZzEwMDA', false),
  ('alice',   '$2a$10$eW5uZzIwMDAwMDAwMDAwOeW5uZzIwMDAwMDAwMDAwOeW5uZzIwMDA', false),
  ('bob',     '$2a$10$eW5uZzMwMDAwMDAwMDAwOeW5uZzMwMDAwMDAwMDAwOeW5uZzMwMDA', false),
  ('charlie', '$2a$10$eW5uZzQwMDAwMDAwMDAwOeW5uZzQwMDAwMDAwMDAwOeW5uZzQwMDA', true),
  ('diana',   '$2a$10$eW5uZzUwMDAwMDAwMDAwOeW5uZzUwMDAwMDAwMDAwOeW5uZzUwMDA', false);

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

