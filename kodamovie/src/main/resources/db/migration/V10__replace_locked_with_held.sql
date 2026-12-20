
-- Replace LOCKED with HELD in existing showtime seat records
UPDATE showtime_seats
SET status = 'HELD'
WHERE status = 'LOCKED';

-- Update the allowed seat statuses
ALTER TABLE showtime_seats
DROP CONSTRAINT chk_showtime_seat_status;

ALTER TABLE showtime_seats
ADD CONSTRAINT chk_showtime_seat_status
CHECK (status IN ('AVAILABLE', 'HELD', 'BOOKED'));
