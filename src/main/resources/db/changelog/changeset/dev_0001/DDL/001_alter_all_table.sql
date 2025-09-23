CREATE TABLE demo.bank_card (
    id SERIAL PRIMARY KEY,
    number VARCHAR(255) NOT NULL UNIQUE,
    user_id INTEGER NOT NULL,
    status VARCHAR(255) NOT NULL,
    balance NUMERIC(19,2) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

