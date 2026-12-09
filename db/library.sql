CREATE TABLE IF NOT EXISTS books (
    id     INTEGER PRIMARY KEY,
    title  TEXT    NOT NULL,
    author TEXT    NOT NULL,
    year   INTEGER NOT NULL,
    pages  INTEGER NOT NULL CHECK (pages > 0)
);

DELETE FROM books;

INSERT INTO books (id, title, author, year, pages) VALUES
    (1, 'Don Quijote de la Mancha', 'Miguel de Cervantes', 1605, 863),
    (2, 'Pride and Prejudice', 'Jane Austen', 1813, 432),
    (3, 'Nineteen Eighty-Four', 'George Orwell', 1949, 328),
    (4, 'The Fellowship of the Ring', 'J. R. R. Tolkien', 1954, 423),
    (5, 'Cien años de soledad', 'Gabriel García Márquez', 1967, 471),
    (6, 'The Left Hand of Darkness', 'Ursula K. Le Guin', 1969, 304),
    (7, 'The Name of the Rose', 'Umberto Eco', 1980, 512),
    (8, 'La sombra del viento', 'Carlos Ruiz Zafón', 2001, 565),
    (9, 'Neuromancer', 'William Gibson', 1984, 271),
    (10, 'The Road', 'Cormac McCarthy', 2006, 287);
