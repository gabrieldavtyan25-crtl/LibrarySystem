-- Authors
INSERT INTO authors (name) VALUES
('J.R.R. Tolkien'),
('Robert C. Martin'),
('J.K. Rowling');

-- Genres
INSERT INTO genres (name) VALUES
('Fantasy'),
('Programming'),
('Adventure');

-- Books
INSERT INTO books (title, year, author_id, genre_id) VALUES
('The Hobbit', 1937, 1, 1),
('Clean Code', 2008, 2, 2),
('Harry Potter', 1997, 3, 1);