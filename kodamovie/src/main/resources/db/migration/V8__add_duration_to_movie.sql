ALTER TABLE movie
    ADD COLUMN duration_minutes INTEGER NOT NULL DEFAULT 120;

ALTER TABLE movie
    ADD CONSTRAINT chk_movie_duration_minutes
        CHECK (duration_minutes > 0)