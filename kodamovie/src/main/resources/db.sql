CREATE DATABASE koda_movie;

CREATE DATABASE koda_movie_test;

SELECT
    id,
    ticket_id,
    original_filename,
    content_type,
    file_size,
    octet_length(file_data) AS actual_file_size
FROM file_metadata
ORDER BY created_at DESC
LIMIT 5;

SELECT
    id,
    ticket_id,
    original_filename,
    file_size,
    octet_length(file_data) AS actual_file_size
FROM file_metadata
ORDER BY created_at DESC;