-- INSERT INTO
--     ticket (
--         event_name,
--         price,
--         available_stock
--     )
-- SELECT seed.event_name, seed.price, seed.available_stock
-- FROM (
--         VALUES ('Avangers', 25000.00, 1387), ('Batman', 20000.00, 1500), (
--                 'Interstellar', 30000.00, 1450
--             )
--     ) AS seed (
--         event_name, price, available_stock
--     )
-- WHERE
--     NOT EXISTS (
--         SELECT 1
--         FROM ticket AS existing
--         WHERE
--             existing.event_name = seed.event_name
--     );


-- Seed Movie
BEGIN;

WITH movie_seed(name) AS (
    VALUES
        ('Avengers: Endgame'),
        ('Inside Out'),
        ('The Conjuring'),
        ('Titanic'),
        ('Interstellar')
),
inserted_movies AS (
    INSERT INTO movie (name)
    SELECT name
    FROM movie_seed
    RETURNING id, name
),
movie_category_seed(movie_name, category_name) AS (
    VALUES
        ('Avengers: Endgame', 'Action'),
        ('Avengers: Endgame', 'Adventure'),
        ('Avengers: Endgame', 'Sci-Fi'),

        ('Inside Out', 'Animation'),
        ('Inside Out', 'Comedy'),
        ('Inside Out', 'Drama'),

        ('The Conjuring', 'Horror'),
        ('The Conjuring', 'Thriller'),

        ('Titanic', 'Drama'),
        ('Titanic', 'Romance'),

        ('Interstellar', 'Adventure'),
        ('Interstellar', 'Drama'),
        ('Interstellar', 'Sci-Fi')
)
INSERT INTO movie_category (movie_id, category_id)
SELECT
    im.id,
    c.id
FROM inserted_movies im
JOIN movie_category_seed mcs
    ON mcs.movie_name = im.name
JOIN category c
    ON c.name = mcs.category_name;

COMMIT;

-- Cek Isi Tabel movie
SELECT * FROM movie ORDER BY id;

-- Cek tabel Relasi movie-category
SELECT
    m.id AS movie_id,
    m.name AS movie_name,
    c.id AS category_id,
    c.name AS category_name
FROM movie m
JOIN movie_category mc ON mc.movie_id = m.id
JOIN category c ON c.id = mc.category_id
ORDER BY m.id, c.id;