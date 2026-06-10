-- ============================================================
-- Seed Data: Customer Rewards Program
--
-- Dates are computed relative to CURRENT_DATE so the data always
-- falls within the configured rolling calculation window.
-- Data spans 6 months (current + 5 previous months).
-- Change rewards.calculation.months in application.properties
-- to 3, 4, 5, or 6 to vary the window.
-- ============================================================

-- ---------------------------------------------------------------
-- Customers
-- ---------------------------------------------------------------
INSERT INTO customers (id, name) VALUES (101, 'Alice Johnson');
INSERT INTO customers (id, name) VALUES (102, 'Bob Smith');
INSERT INTO customers (id, name) VALUES (103, 'Carol Williams');
INSERT INTO customers (id, name) VALUES (104, 'David Brown');

-- ---------------------------------------------------------------
-- Alice Johnson (ID: 101)
--   5 months ago : $65.00  → 15 pts,  $40.00 → 0 pts   = 15 pts
--   4 months ago : $130.00 → 110 pts, $50.00 → 0 pts   = 110 pts
--   3 months ago : $85.00  → 35 pts,  $100.00 → 50 pts = 85 pts
--   2 months ago : $120.00 → 90 pts,  $30.00  → 0 pts  = 90 pts
--   1 month ago  : $75.00  → 25 pts,  $55.00  → 5 pts  = 30 pts
--   current month: $200.00 → 250 pts, $110.00 → 70 pts = 320 pts
-- ---------------------------------------------------------------
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  65.00, DATEADD('MONTH', -5, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  40.00, DATEADD('MONTH', -5, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101, 130.00, DATEADD('MONTH', -4, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  50.00, DATEADD('MONTH', -4, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  85.00, DATEADD('MONTH', -3, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101, 100.00, DATEADD('MONTH', -3, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101, 120.00, DATEADD('MONTH', -2, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  30.00, DATEADD('MONTH', -2, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  75.00, DATEADD('MONTH', -1, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101,  55.00, DATEADD('MONTH', -1, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101, 200.00, CURRENT_DATE);
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (101, 110.00, CURRENT_DATE);

-- ---------------------------------------------------------------
-- Bob Smith (ID: 102)
--   5 months ago : $55.00  → 5 pts                = 5 pts
--   4 months ago : $105.00 → 60 pts               = 60 pts
--   3 months ago : $80.00  → 30 pts, $45.00 → 0   = 30 pts
--   2 months ago : $60.00  → 10 pts               = 10 pts
--   1 month ago  : $110.00 → 70 pts, $90.00 → 40  = 110 pts
--   current month: $180.00 → 210 pts              = 210 pts
-- ---------------------------------------------------------------
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102,  55.00, DATEADD('MONTH', -5, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102, 105.00, DATEADD('MONTH', -4, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102,  80.00, DATEADD('MONTH', -3, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102,  45.00, DATEADD('MONTH', -3, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102,  60.00, DATEADD('MONTH', -2, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102, 110.00, DATEADD('MONTH', -1, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102,  90.00, DATEADD('MONTH', -1, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (102, 180.00, CURRENT_DATE);

-- ---------------------------------------------------------------
-- Carol Williams (ID: 103)
--   5 months ago : $30.00  → 0 pts   (below $50)  = 0 pts
--   4 months ago : $78.00  → 28 pts               = 28 pts
--   3 months ago : $115.00 → 80 pts               = 80 pts
--   2 months ago : $45.00  → 0 pts   (below $50)  = 0 pts
--   1 month ago  : $95.00  → 45 pts               = 45 pts
--   current month: $150.00 → 150 pts, $70.00 → 20 = 170 pts
-- ---------------------------------------------------------------
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103,  30.00, DATEADD('MONTH', -5, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103,  78.00, DATEADD('MONTH', -4, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103, 115.00, DATEADD('MONTH', -3, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103,  45.00, DATEADD('MONTH', -2, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103,  95.00, DATEADD('MONTH', -1, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103, 150.00, CURRENT_DATE);
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (103,  70.00, CURRENT_DATE);

-- ---------------------------------------------------------------
-- David Brown (ID: 104)
--   5 months ago : $50.00  → 0 pts   (at boundary) = 0 pts
--   4 months ago : $160.00 → 170 pts               = 170 pts
--   3 months ago : $90.00  → 40 pts                = 40 pts
--   2 months ago : $25.00  → 0 pts   (below $50)   = 0 pts
--   1 month ago  : $0 transactions                  = 0 pts
--   current month: $300.00 → 450 pts               = 450 pts
-- ---------------------------------------------------------------
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (104,  50.00, DATEADD('MONTH', -5, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (104, 160.00, DATEADD('MONTH', -4, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (104,  90.00, DATEADD('MONTH', -3, CURRENT_DATE));
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (104,  25.00, DATEADD('MONTH', -2, CURRENT_DATE));
-- No transaction in month -1 (tests 0-point month in middle of window)
INSERT INTO transactions (customer_id, amount, transaction_date)
    VALUES (104, 300.00, CURRENT_DATE);
