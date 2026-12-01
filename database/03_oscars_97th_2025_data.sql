-- =====================================================
-- 97th Academy Awards (ceremony year 2025) - sample data
-- Schema: `oscars`. Run AFTER 01_schema.sql and your existing data.
-- Run this script ONCE (re-running will create duplicates).
--
-- Notes:
--  * Movie IDs are NOT hard-coded. New movies get the next AUTO_INCREMENT
--    ids, and nominations/nominees look up ids by movie title.
--  * Film-type categories (Best Picture, Animated Feature, etc.) and
--    categories with no names provided (craft, score, song) have a
--    nomination row and NO nominee rows, same as the Godfather II data.
--  * Each category has exactly one 'Won' for 2025.
--  * Titles must match the movie table exactly (e.g. 'Emilia Perez').
-- =====================================================
SET NAMES utf8mb4;
USE `oscars`;

-- 1. New movies (movies 20-38 already exist) ----------
INSERT INTO movie (movie_title, director, genre, duration_in_minutes, age_rating, release_date) VALUES
  ('Elton John: Never Too Late', 'R.J. Cutler, David Furnish', 'Documentary', 97, 'R13', '2024-12-13'),
  ('Inside Out 2', 'Kelsey Mann', 'Animation', 96, 'PG', '2024-06-14'),
  ('Memoir of a Snail', 'Adam Elliot', 'Animation', 95, 'R13', '2024-10-17'),
  ('Wallace & Gromit: Vengeance Most Fowl', 'Nick Park, Merlin Crossingham', 'Animation', 79, 'PG', '2024-12-25'),
  ('Black Box Diaries', 'Shiori Ito', 'Documentary', 103, 'R13', '2024-10-25'),
  ('No Other Land', 'Basel Adra, Hamdan Ballal, Yuval Abraham, Rachel Szor', 'Documentary', 95, 'R13', '2024-02-16'),
  ('Porcelain War', 'Brendan Bellomo, Slava Leontyev', 'Documentary', 94, 'R13', '2024-01-20'),
  ('Soundtrack to a Coup d''Etat', 'Johan Grimonprez', 'Documentary', 150, 'PG', '2024-01-19'),
  ('Sugarcane', 'Julian Brave NoiseCat, Emily Kassie', 'Documentary', 107, 'R13', '2024-01-18'),
  ('Nosferatu', 'Robert Eggers', 'Horror', 132, 'R18', '2024-12-25'),
  ('Gladiator II', 'Ridley Scott', 'Action', 148, 'R16', '2024-11-22'),
  ('A Different Man', 'Aaron Schimberg', 'Drama', 112, 'R16', '2024-09-20'),
  ('Maria', 'Pablo Larrain', 'Drama', 124, 'R16', '2024-12-11'),
  ('Alien: Romulus', 'Fede Alvarez', 'Horror', 119, 'R18', '2024-08-16'),
  ('Better Man', 'Michael Gracey', 'Musical', 135, 'R16', '2024-12-25'),
  ('Kingdom of the Planet of the Apes', 'Wes Ball', 'Sci-Fi', 145, 'PG', '2024-05-10'),
  ('Anuja', 'Adam J. Graves', 'Drama', 22, 'PG', '2024-08-01'),
  ('I''m Not a Robot', 'Victoria Warmerdam', 'Drama', 22, 'R13', '2023-10-01'),
  ('The Last Ranger', 'Cindy Lee', 'Drama', 32, 'PG', '2024-01-01'),
  ('A Lien', 'Sam Cutler-Kreutz, David Cutler-Kreutz', 'Drama', 15, 'PG', '2024-01-01'),
  ('The Man Who Could Not Remain Silent', 'Nebojsa Slijepcevic', 'Drama', 13, 'R13', '2024-05-24'),
  ('Beautiful Men', 'Nicolas Keppens', 'Animation', 20, 'PG', '2024-01-01'),
  ('In the Shadow of the Cypress', 'Hossein Molayemi, Shirin Sohani', 'Animation', 20, 'PG', '2023-01-01'),
  ('Magic Candies', 'Daisuke Nishio, Takashi Washio', 'Animation', 21, 'PG', '2024-01-01'),
  ('Wander to Wonder', 'Nina Gantz, Stienette Bosklopper', 'Animation', 12, 'PG', '2024-01-01'),
  ('Yuck!', 'Loic Espuche', 'Animation', 11, 'PG', '2024-01-01'),
  ('Death by Numbers', 'Kim A. Snyder', 'Documentary', 40, 'R13', '2024-01-01'),
  ('I Am Ready, Warden', 'Smriti Mundhra', 'Documentary', 35, 'R13', '2024-01-01'),
  ('Incident', 'Bill Morrison', 'Documentary', 31, 'R13', '2024-01-01'),
  ('Instruments of a Beating Heart', 'Ema Ryan Yamazaki', 'Documentary', 23, 'PG', '2024-01-01'),
  ('The Only Girl in the Orchestra', 'Molly O''Brien, Lisa Remington', 'Documentary', 34, 'PG', '2023-01-01');

-- 2. Nominations ---------------------------------------
-- Staged in a temp table so we can look up movie_id by title.
CREATE TEMPORARY TABLE tmp_nomination (
  category_code VARCHAR(5), movie_title VARCHAR(100), result VARCHAR(10));

INSERT INTO tmp_nomination (category_code, movie_title, result) VALUES
  ('BPIC', 'Anora', 'Won'),
  ('BPIC', 'The Brutalist', 'Nominated'),
  ('BPIC', 'A Complete Unknown', 'Nominated'),
  ('BPIC', 'Conclave', 'Nominated'),
  ('BPIC', 'Dune: Part Two', 'Nominated'),
  ('BPIC', 'Emilia Perez', 'Nominated'),
  ('BPIC', 'I''m Still Here', 'Nominated'),
  ('BPIC', 'Nickel Boys', 'Nominated'),
  ('BPIC', 'The Substance', 'Nominated'),
  ('BPIC', 'Wicked', 'Nominated'),
  ('BACT', 'The Brutalist', 'Won'),
  ('BACT', 'A Complete Unknown', 'Nominated'),
  ('BACT', 'Sing Sing', 'Nominated'),
  ('BACT', 'Conclave', 'Nominated'),
  ('BACT', 'The Apprentice', 'Nominated'),
  ('BACTR', 'Wicked', 'Nominated'),
  ('BACTR', 'Emilia Perez', 'Nominated'),
  ('BACTR', 'Anora', 'Won'),
  ('BACTR', 'The Substance', 'Nominated'),
  ('BACTR', 'I''m Still Here', 'Nominated'),
  ('BSACR', 'A Complete Unknown', 'Nominated'),
  ('BSACR', 'Wicked', 'Nominated'),
  ('BSACR', 'The Brutalist', 'Nominated'),
  ('BSACR', 'Conclave', 'Nominated'),
  ('BSACR', 'Emilia Perez', 'Won'),
  ('BSACT', 'Anora', 'Nominated'),
  ('BSACT', 'A Real Pain', 'Won'),
  ('BSACT', 'A Complete Unknown', 'Nominated'),
  ('BSACT', 'The Brutalist', 'Nominated'),
  ('BSACT', 'The Apprentice', 'Nominated'),
  ('BDIR', 'Emilia Perez', 'Nominated'),
  ('BDIR', 'Anora', 'Won'),
  ('BDIR', 'The Brutalist', 'Nominated'),
  ('BDIR', 'The Substance', 'Nominated'),
  ('BDIR', 'A Complete Unknown', 'Nominated'),
  ('BADSP', 'A Complete Unknown', 'Nominated'),
  ('BADSP', 'Conclave', 'Won'),
  ('BADSP', 'Emilia Perez', 'Nominated'),
  ('BADSP', 'Nickel Boys', 'Nominated'),
  ('BADSP', 'Sing Sing', 'Nominated'),
  ('BORSP', 'Anora', 'Won'),
  ('BORSP', 'The Brutalist', 'Nominated'),
  ('BORSP', 'A Real Pain', 'Nominated'),
  ('BORSP', 'September 5', 'Nominated'),
  ('BORSP', 'The Substance', 'Nominated'),
  ('BSONG', 'Elton John: Never Too Late', 'Nominated'),
  ('BSONG', 'Emilia Perez', 'Won'),
  ('BSONG', 'Emilia Perez', 'Nominated'),
  ('BSONG', 'Sing Sing', 'Nominated'),
  ('BSONG', 'The Six Triple Eight', 'Nominated'),
  ('BSCOR', 'The Brutalist', 'Won'),
  ('BSCOR', 'Conclave', 'Nominated'),
  ('BSCOR', 'Emilia Perez', 'Nominated'),
  ('BSCOR', 'Wicked', 'Nominated'),
  ('BSCOR', 'The Wild Robot', 'Nominated'),
  ('BINTL', 'I''m Still Here', 'Won'),
  ('BINTL', 'The Girl with the Needle', 'Nominated'),
  ('BINTL', 'Emilia Perez', 'Nominated'),
  ('BINTL', 'The Seed of the Sacred Fig', 'Nominated'),
  ('BINTL', 'Flow', 'Nominated'),
  ('BANFT', 'Flow', 'Won'),
  ('BANFT', 'Inside Out 2', 'Nominated'),
  ('BANFT', 'Memoir of a Snail', 'Nominated'),
  ('BANFT', 'Wallace & Gromit: Vengeance Most Fowl', 'Nominated'),
  ('BANFT', 'The Wild Robot', 'Nominated'),
  ('BDOCF', 'Black Box Diaries', 'Nominated'),
  ('BDOCF', 'No Other Land', 'Won'),
  ('BDOCF', 'Porcelain War', 'Nominated'),
  ('BDOCF', 'Soundtrack to a Coup d''Etat', 'Nominated'),
  ('BDOCF', 'Sugarcane', 'Nominated'),
  ('BCOST', 'Wicked', 'Won'),
  ('BCOST', 'Nosferatu', 'Nominated'),
  ('BCOST', 'A Complete Unknown', 'Nominated'),
  ('BCOST', 'Conclave', 'Nominated'),
  ('BCOST', 'Gladiator II', 'Nominated'),
  ('BMAKE', 'A Different Man', 'Nominated'),
  ('BMAKE', 'Emilia Perez', 'Nominated'),
  ('BMAKE', 'Nosferatu', 'Nominated'),
  ('BMAKE', 'The Substance', 'Won'),
  ('BMAKE', 'Wicked', 'Nominated'),
  ('BPROD', 'Wicked', 'Won'),
  ('BPROD', 'The Brutalist', 'Nominated'),
  ('BPROD', 'Dune: Part Two', 'Nominated'),
  ('BPROD', 'Nosferatu', 'Nominated'),
  ('BPROD', 'Conclave', 'Nominated'),
  ('BSND', 'A Complete Unknown', 'Nominated'),
  ('BSND', 'Dune: Part Two', 'Won'),
  ('BSND', 'Emilia Perez', 'Nominated'),
  ('BSND', 'Wicked', 'Nominated'),
  ('BSND', 'The Wild Robot', 'Nominated'),
  ('BEDIT', 'Anora', 'Won'),
  ('BEDIT', 'The Brutalist', 'Nominated'),
  ('BEDIT', 'Conclave', 'Nominated'),
  ('BEDIT', 'Emilia Perez', 'Nominated'),
  ('BEDIT', 'Wicked', 'Nominated'),
  ('BCINE', 'The Brutalist', 'Won'),
  ('BCINE', 'Dune: Part Two', 'Nominated'),
  ('BCINE', 'Emilia Perez', 'Nominated'),
  ('BCINE', 'Maria', 'Nominated'),
  ('BCINE', 'Nosferatu', 'Nominated'),
  ('BVFX', 'Alien: Romulus', 'Nominated'),
  ('BVFX', 'Better Man', 'Nominated'),
  ('BVFX', 'Dune: Part Two', 'Won'),
  ('BVFX', 'Kingdom of the Planet of the Apes', 'Nominated'),
  ('BVFX', 'Wicked', 'Nominated'),
  ('BLASH', 'Anuja', 'Nominated'),
  ('BLASH', 'I''m Not a Robot', 'Won'),
  ('BLASH', 'The Last Ranger', 'Nominated'),
  ('BLASH', 'A Lien', 'Nominated'),
  ('BLASH', 'The Man Who Could Not Remain Silent', 'Nominated'),
  ('BANSH', 'Beautiful Men', 'Nominated'),
  ('BANSH', 'In the Shadow of the Cypress', 'Won'),
  ('BANSH', 'Magic Candies', 'Nominated'),
  ('BANSH', 'Wander to Wonder', 'Nominated'),
  ('BANSH', 'Yuck!', 'Nominated'),
  ('BDOSH', 'Death by Numbers', 'Nominated'),
  ('BDOSH', 'I Am Ready, Warden', 'Nominated'),
  ('BDOSH', 'Incident', 'Nominated'),
  ('BDOSH', 'Instruments of a Beating Heart', 'Nominated'),
  ('BDOSH', 'The Only Girl in the Orchestra', 'Won');

INSERT INTO nomination (ceremony_year, result, movie_id, category_code)
SELECT 2025, t.result, m.movie_id, t.category_code
FROM tmp_nomination t
JOIN movie m ON m.movie_title = t.movie_title;

DROP TEMPORARY TABLE tmp_nomination;

-- 3. Nominees ------------------------------------------
-- movie_id and nomination_id both come from the matching nomination,
-- so the "nominee movie = nomination movie" rule always holds.
CREATE TEMPORARY TABLE tmp_nominee (
  last_name VARCHAR(45), first_name VARCHAR(45), gender VARCHAR(15),
  role VARCHAR(45), category_code VARCHAR(5), movie_title VARCHAR(100));

INSERT INTO tmp_nominee (last_name, first_name, gender, role, category_code, movie_title) VALUES
  ('Brody', 'Adrien', 'Male', 'Actor', 'BACT', 'The Brutalist'),
  ('Chalamet', 'Timothee', 'Male', 'Actor', 'BACT', 'A Complete Unknown'),
  ('Domingo', 'Colman', 'Male', 'Actor', 'BACT', 'Sing Sing'),
  ('Fiennes', 'Ralph', 'Male', 'Actor', 'BACT', 'Conclave'),
  ('Stan', 'Sebastian', 'Male', 'Actor', 'BACT', 'The Apprentice'),
  ('Erivo', 'Cynthia', 'Female', 'Actress', 'BACTR', 'Wicked'),
  ('Gascon', 'Karla Sofia', 'Female', 'Actress', 'BACTR', 'Emilia Perez'),
  ('Madison', 'Mikey', 'Female', 'Actress', 'BACTR', 'Anora'),
  ('Moore', 'Demi', 'Female', 'Actress', 'BACTR', 'The Substance'),
  ('Torres', 'Fernanda', 'Female', 'Actress', 'BACTR', 'I''m Still Here'),
  ('Barbaro', 'Monica', 'Female', 'Actress', 'BSACR', 'A Complete Unknown'),
  ('Grande', 'Ariana', 'Female', 'Actress', 'BSACR', 'Wicked'),
  ('Jones', 'Felicity', 'Female', 'Actress', 'BSACR', 'The Brutalist'),
  ('Rossellini', 'Isabella', 'Female', 'Actress', 'BSACR', 'Conclave'),
  ('Saldana', 'Zoe', 'Female', 'Actress', 'BSACR', 'Emilia Perez'),
  ('Borisov', 'Yura', 'Male', 'Actor', 'BSACT', 'Anora'),
  ('Culkin', 'Kieran', 'Male', 'Actor', 'BSACT', 'A Real Pain'),
  ('Norton', 'Edward', 'Male', 'Actor', 'BSACT', 'A Complete Unknown'),
  ('Pearce', 'Guy', 'Male', 'Actor', 'BSACT', 'The Brutalist'),
  ('Strong', 'Jeremy', 'Male', 'Actor', 'BSACT', 'The Apprentice'),
  ('Audiard', 'Jacques', 'Male', 'Director', 'BDIR', 'Emilia Perez'),
  ('Baker', 'Sean', 'Male', 'Director', 'BDIR', 'Anora'),
  ('Corbet', 'Brady', 'Male', 'Director', 'BDIR', 'The Brutalist'),
  ('Fargeat', 'Coralie', 'Female', 'Director', 'BDIR', 'The Substance'),
  ('Mangold', 'James', 'Male', 'Director', 'BDIR', 'A Complete Unknown'),
  ('Cocks', 'Jay', 'Male', 'Screenwriter', 'BADSP', 'A Complete Unknown'),
  ('Mangold', 'James', 'Male', 'Screenwriter', 'BADSP', 'A Complete Unknown'),
  ('Straughan', 'Peter', 'Male', 'Screenwriter', 'BADSP', 'Conclave'),
  ('Audiard', 'Jacques', 'Male', 'Screenwriter', 'BADSP', 'Emilia Perez'),
  ('Ross', 'RaMell', 'Male', 'Screenwriter', 'BADSP', 'Nickel Boys'),
  ('Barnes', 'Joslyn', 'Female', 'Screenwriter', 'BADSP', 'Nickel Boys'),
  ('Bentley', 'Clint', 'Male', 'Screenwriter', 'BADSP', 'Sing Sing'),
  ('Kwedar', 'Greg', 'Male', 'Screenwriter', 'BADSP', 'Sing Sing'),
  ('Baker', 'Sean', 'Male', 'Screenwriter', 'BORSP', 'Anora'),
  ('Corbet', 'Brady', 'Male', 'Screenwriter', 'BORSP', 'The Brutalist'),
  ('Fastvold', 'Mona', 'Female', 'Screenwriter', 'BORSP', 'The Brutalist'),
  ('Eisenberg', 'Jesse', 'Male', 'Screenwriter', 'BORSP', 'A Real Pain'),
  ('Binder', 'Moritz', 'Male', 'Screenwriter', 'BORSP', 'September 5'),
  ('Fehlbaum', 'Tim', 'Male', 'Screenwriter', 'BORSP', 'September 5'),
  ('David', 'Alex', 'Male', 'Screenwriter', 'BORSP', 'September 5'),
  ('Fargeat', 'Coralie', 'Female', 'Screenwriter', 'BORSP', 'The Substance');

INSERT INTO nominee (last_name, first_name, gender, role, movie_id, nomination_id)
SELECT t.last_name, t.first_name, t.gender, t.role, n.movie_id, n.nomination_id
FROM tmp_nominee t
JOIN movie m      ON m.movie_title = t.movie_title
JOIN nomination n ON n.movie_id = m.movie_id
                 AND n.category_code = t.category_code
                 AND n.ceremony_year = 2025;

DROP TEMPORARY TABLE tmp_nominee;

-- 4. Sanity checks (should return no rows / expected counts) ----
-- SELECT category_code, SUM(result='Won') w FROM nomination
--   WHERE ceremony_year=2025 GROUP BY category_code HAVING w<>1;
-- SELECT COUNT(*) FROM nomination WHERE ceremony_year=2025;  -- 120
-- SELECT COUNT(*) FROM nominee e JOIN nomination n USING (nomination_id)
--   WHERE n.ceremony_year=2025;                              -- 41

SELECT COUNT(*) FROM movie;                            -- 69 if you had 38 before
SELECT COUNT(*) FROM nomination WHERE ceremony_year = 2025;   -- 120
SELECT COUNT(*) FROM nominee;                          -- 57
SELECT category_code, SUM(result = 'Won') AS winners
FROM nomination WHERE ceremony_year = 2025
GROUP BY category_code HAVING winners <> 1;            -- no rows