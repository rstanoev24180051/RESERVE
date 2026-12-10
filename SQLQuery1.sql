USE master;
GO

CREATE LOGIN reserve_user
WITH PASSWORD = 'Reserve2026!';
GO

USE ReservationsDB;
GO

CREATE USER reserve_user FOR LOGIN reserve_user;
GO

ALTER ROLE db_datareader ADD MEMBER reserve_user;
ALTER ROLE db_datawriter ADD MEMBER reserve_user;
GO