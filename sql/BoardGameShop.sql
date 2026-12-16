-- Стартирайте целия скрипт в SQL Server Management Studio.
IF DB_ID(N'BoardGameShop') IS NULL
    CREATE DATABASE BoardGameShop;
GO

USE BoardGameShop;
GO

IF OBJECT_ID(N'dbo.BoardGames', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.BoardGames (
        id INT IDENTITY(1,1) PRIMARY KEY,
        title NVARCHAR(100) NOT NULL,
        category NVARCHAR(60) NOT NULL,
        min_players INT NOT NULL,
        max_players INT NOT NULL,
        price DECIMAL(10,2) NOT NULL,
        qty INT NOT NULL,
        CONSTRAINT CK_BoardGames_Players CHECK (min_players >= 1 AND max_players >= min_players),
        CONSTRAINT CK_BoardGames_Price CHECK (price >= 0),
        CONSTRAINT CK_BoardGames_Qty CHECK (qty >= 0)
    );

    INSERT INTO dbo.BoardGames (title, category, min_players, max_players, price, qty)
    VALUES
        (N'Catan', N'Стратегически', 3, 4, 39.90, 12),
        (N'Carcassonne', N'Стратегически', 2, 5, 29.90, 8),
        (N'Dixit', N'Семейни', 3, 6, 32.90, 15),
        (N'Azul', N'Абстрактни', 2, 4, 34.90, 7),
        (N'Ticket to Ride: Europe', N'Семейни', 2, 5, 44.90, 10),
        (N'Codenames', N'Парти', 2, 8, 24.90, 18),
        (N'Pandemic', N'Кооперативни', 2, 4, 36.90, 5),
        (N'Chess', N'Класически', 2, 2, 19.90, 20);
END;
GO

SELECT * FROM dbo.BoardGames ORDER BY id;
GO
