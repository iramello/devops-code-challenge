-- Sample data for testing
INSERT INTO events (name, venue, event_date, total_tickets, available_tickets) VALUES
('Spring Concert', 'Madison Square Garden', '2024-12-15 19:00:00', 1000, 1000),
('Tech Conference 2024', 'Convention Center', '2024-12-20 09:00:00', 500, 500),
('Jazz Festival', 'Central Park', '2024-12-25 16:00:00', 2000, 2000),
('Comedy Night', 'Comedy Club', '2024-12-30 20:00:00', 200, 200);

-- Create some tickets for events
INSERT INTO tickets (event_id, status, created_at) VALUES
(1, 'AVAILABLE', '2024-11-01 10:00:00'),
(1, 'AVAILABLE', '2024-11-01 10:00:00'),
(1, 'AVAILABLE', '2024-11-01 10:00:00'),
(1, 'AVAILABLE', '2024-11-01 10:00:00'),
(1, 'AVAILABLE', '2024-11-01 10:00:00'),
(2, 'AVAILABLE', '2024-11-01 10:00:00'),
(2, 'AVAILABLE', '2024-11-01 10:00:00'),
(2, 'AVAILABLE', '2024-11-01 10:00:00'),
(3, 'AVAILABLE', '2024-11-01 10:00:00'),
(3, 'AVAILABLE', '2024-11-01 10:00:00'),
(4, 'AVAILABLE', '2024-11-01 10:00:00');
