-- Insert movies
INSERT INTO movies (title, genre, duration, rating, release_year) VALUES
('The Matrix', 'Action', 136, 8.7, 1999),
('Inception', 'Sci-Fi', 148, 8.8, 2010),
('The Shawshank Redemption', 'Drama', 142, 9.3, 1994),
('Pulp Fiction', 'Crime', 154, 8.9, 1994),
('The Dark Knight', 'Action', 152, 9.0, 2008)
ON CONFLICT (title) DO NOTHING;

-- Insert showtimes
INSERT INTO showtimes (movie_id, theater, start_time, end_time, price) VALUES
(1, 'Theater A', '2026-01-20 14:00:00', '2026-01-20 16:16:00', 12.50),
(1, 'Theater B', '2026-01-20 18:00:00', '2026-01-20 20:16:00', 15.00),
(2, 'Theater A', '2026-01-20 15:00:00', '2026-01-20 17:28:00', 13.00),
(3, 'Theater C', '2026-01-21 19:00:00', '2026-01-21 21:22:00', 11.00),
(4, 'Theater B', '2026-01-21 16:30:00', '2026-01-21 19:04:00', 12.00)
ON CONFLICT DO NOTHING;

