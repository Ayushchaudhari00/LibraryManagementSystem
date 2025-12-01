-- Schema for Library Management System

CREATE TABLE books (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    author VARCHAR(200),
    publisher VARCHAR(200),
    quantity INTEGER DEFAULT 1
);

-- Optional: Insert sample book data
-- Uncomment these if you want demo data

-- INSERT INTO books (name, author, publisher, quantity) VALUES
-- ('Java Programming', 'James Gosling', 'Sun Microsystems', 5),
-- ('Database Systems', 'Elmasri', 'Pearson', 3),
-- ('Core Java', 'Cay Horstmann', 'Prentice Hall', 4);

-- Sequence Fix (Optional)
-- Run this only if your IDs jump after deleting rows:

-- SELECT setval(
--     pg_get_serial_sequence('books', 'id'),
--     COALESCE((SELECT MAX(id) FROM books), 0),
--     true
-- );
