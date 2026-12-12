INSERT INTO
    ticket (
        event_name,
        price,
        available_stock
    )
SELECT seed.event_name, seed.price, seed.available_stock
FROM (
        VALUES ('Avangers', 25000.00, 1387), ('Batman', 20000.00, 1500), (
                'Interstellar', 30000.00, 1450
            )
    ) AS seed (
        event_name, price, available_stock
    )
WHERE
    NOT EXISTS (
        SELECT 1
        FROM ticket AS existing
        WHERE
            existing.event_name = seed.event_name
    );