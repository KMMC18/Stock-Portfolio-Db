-- DROP DATABASE IF EXISTS stock_portfoliodb;
-- CREATE DATABASE stock_portfoliodb;
-- USE stock_portfoliodb;

-- CREATE TABLE INVESTOR (
--     InvestorID INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
--     FirstName VARCHAR(50) NOT NULL,
--     LastName VARCHAR(50) NOT NULL,
--     Email VARCHAR(100) NOT NULL,
--     Country VARCHAR(60) NOT NULL,
--     Phone VARCHAR(20) NULL
-- );

-- CREATE TABLE BROKERAGEACCOUNT (
--     AccountID INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
--     AccountType VARCHAR(30) NOT NULL,
--     BrokerName VARCHAR(80) NOT NULL,
--     Balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
--     InvestorID INT NOT NULL
-- );

-- CREATE TABLE COMPANY (
--     CompanyID INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
--     CompanyName VARCHAR(100) NOT NULL,
--     Industry VARCHAR(60) NOT NULL,
--     Headquarters VARCHAR(80) NOT NULL,
--     FoundedYear INT NULL
-- );

-- CREATE TABLE STOCK (
--     StockID INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
--     TickerSymbol VARCHAR(10) NOT NULL,
--     ExchangeName VARCHAR(50) NOT NULL,
--     CurrentPrice DECIMAL(10,2) NOT NULL,
--     CompanyID INT NOT NULL
-- );

-- CREATE TABLE TRADETRANSACTION (
--     TransactionID INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
--     TradeDate DATE NOT NULL,
--     TradeType ENUM('BUY','SELL') NOT NULL,
--     Quantity INT NOT NULL,
--     PricePerShare  DECIMAL(10,2)  NOT NULL,
--     AccountID INT NOT NULL,
--     StockID INT NOT NULL
-- );

-- ALTER TABLE BROKERAGEACCOUNT
--     ADD CONSTRAINT fk_account_investor
--     FOREIGN KEY (InvestorID) REFERENCES INVESTOR (InvestorID)
--     ON UPDATE CASCADE ON DELETE RESTRICT;

-- ALTER TABLE STOCK
--     ADD CONSTRAINT fk_stock_company
--     FOREIGN KEY (CompanyID) REFERENCES COMPANY (CompanyID)
--     ON UPDATE CASCADE ON DELETE RESTRICT;

-- ALTER TABLE TRADETRANSACTION
--     ADD CONSTRAINT fk_transaction_account
--     FOREIGN KEY (AccountID) REFERENCES BROKERAGEACCOUNT (AccountID)
--     ON UPDATE CASCADE ON DELETE RESTRICT;

-- ALTER TABLE TRADETRANSACTION
--     ADD CONSTRAINT fk_transaction_stock
--     FOREIGN KEY (StockID) REFERENCES STOCK (StockID)
--     ON UPDATE CASCADE ON DELETE RESTRICT;

-- INSERT INTO INVESTOR (FirstName, LastName, Email, Country, Phone) VALUES
-- ('Alice', 'Chen', 'alice.chen@gmail.com', 'United States', '555-0101'),
-- ('Bruno', 'Martins', 'bruno.m@gmail.com', 'Brazil', '555-0102'),
-- ('Chloe', 'Dupont', 'chloe.d@gmail.com', 'France', NULL),
-- ('David', 'Kim', 'david.kim@gmail.com', 'South Korea', '555-0104'),
-- ('Elena', 'Rossi', 'elena.r@gmail.com', 'Italy', '555-0105');

-- INSERT INTO BROKERAGEACCOUNT (AccountType, BrokerName, Balance, InvestorID) VALUES
-- ('IRA', 'Charles Schwab',30000.00, 1),
-- ('Individual', 'TD Ameritrade', 75000.00, 2),
-- ('Individual', 'Fidelity', 20000.00, 3),
-- ('Roth IRA', 'Vanguard', 45000.00, 4),
-- ('Individual', 'E*TRADE', 60000.00, 5);

-- INSERT INTO COMPANY (CompanyName, Industry, Headquarters, FoundedYear) VALUES
-- ('Apple Inc.', 'Technology', 'Cupertino, CA', 1976),
-- ('Tesla Inc.', 'Automotive', 'Austin, TX', 2003),
-- ('JPMorgan Chase', 'Finance', 'New York, NY', 1799),
-- ('Johnson & Johnson', 'Healthcare', 'New Brunswick, NJ', 1886),
-- ('Amazon.com Inc.', 'E-Commerce', 'Seattle, WA', 1994);

-- INSERT INTO STOCK (TickerSymbol, ExchangeName, CurrentPrice, CompanyID) VALUES
-- ('AAPL', 'NASDAQ', 189.50, 1),
-- ('TSLA', 'NASDAQ', 245.30, 2),
-- ('JPM', 'NYSE', 198.75, 3),
-- ('JNJ', 'NYSE', 152.40, 4),
-- ('AMZN',  'NASDAQ', 178.90, 5);

-- INSERT INTO TRADETRANSACTION (TradeDate, TradeType, Quantity, PricePerShare, AccountID, StockID) VALUES
-- -- Alice (AccountID 1 & 2)
-- ('2024-01-10', 'BUY', 50, 180.00, 1, 1),
-- ('2024-02-14', 'BUY', 20, 210.00, 1, 2),
-- ('2024-03-05', 'SELL', 15, 188.50, 1, 3),
-- ('2024-04-18', 'BUY', 30, 400.00, 2, 4),
-- ('2024-05-22', 'BUY', 10, 170.00, 2, 5);



