-- ============================================================
-- Step 1: Create the database named moviedb
-- ============================================================
CREATE DATABASE IF NOT EXISTS moviedb;

-- ============================================================
-- Step 2: Set moviedb as default schema and create table movie
-- (Note: CREATE TABLE defines the table structure; INSERT adds rows)
-- ============================================================
USE moviedb;

CREATE TABLE IF NOT EXISTS movie (
    movieID INT NOT NULL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    `year` INT NOT NULL,
    director VARCHAR(255) NOT NULL
);

-- ============================================================
-- Step 3: Insert the initial row manually
-- ============================================================
INSERT INTO movie (movieID, title, `year`, director)
VALUES (109, 'Pousse-pousse', 1982, 'Kamwa')
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    `year` = VALUES(`year`),
    director = VALUES(director);

-- Verify the inserted data
SELECT * FROM movie;
