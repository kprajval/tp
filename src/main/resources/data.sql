-- Sample data for the portfolio management system

-- Insert a sample user (password is 'password' encoded with BCrypt)
INSERT IGNORE INTO users (username, email, password, cash_balance) VALUES
('demo', 'demo@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 100000.00);

-- Insert some sample holdings
INSERT IGNORE INTO holdings (user_id, stock_symbol, quantity, cost_basis) VALUES
(1, 'AAPL', 10, 1500.00),
(1, 'MSFT', 5, 750.00),
(1, 'GOOGL', 2, 2800.00);

-- Insert some sample watchlist items
INSERT IGNORE INTO watchlist (user_id, stock_symbol) VALUES
(1, 'TSLA'),
(1, 'NVDA'),
(1, 'AMZN');

-- Insert some sample transactions
INSERT IGNORE INTO transactions (user_id, stock_symbol, transaction_type, quantity, price_per_share, total_amount, transaction_date) VALUES
(1, 'AAPL', 'BUY', 10, 150.00, 1500.00, '2024-01-15 10:00:00'),
(1, 'MSFT', 'BUY', 5, 150.00, 750.00, '2024-01-20 14:30:00'),
(1, 'GOOGL', 'BUY', 2, 1400.00, 2800.00, '2024-02-01 09:15:00');