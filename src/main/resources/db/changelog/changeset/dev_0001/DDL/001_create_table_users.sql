CREATE TABLE demo.users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    is_archived BOOLEAN NOT NULL
);
