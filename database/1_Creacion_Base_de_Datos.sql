-- ============================================================
-- 00 - Creación de la base de datos y del usuario de la aplicación
-- Se ejecuta UNA sola vez con un usuario administrador (Windows)
-- Las tablas NO se crean aquí: las crea Flyway al arrancar la API
-- ============================================================
USE master;
GO

-- 1. Base de datos
-- Modern_Spanish_CI_AI = no distingue mayúsculas (CI) ni tildes (AI):
-- buscar "cafe" encuentra "Café"
IF DB_ID(N'EcommerceDb') IS NULL
    CREATE DATABASE EcommerceDb COLLATE Modern_Spanish_CI_AI;
GO

-- 2. Login: la "llave" para entrar al SERVIDOR
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'ecommerce_app')
    CREATE LOGIN ecommerce_app
        WITH PASSWORD = '<CONTRASEÑA>',
             DEFAULT_DATABASE = EcommerceDb,
             CHECK_POLICY = ON;
GO

ALTER LOGIN ecommerce_app WITH PASSWORD = '<CONTRASEÑA>';

-- 3. Usuario: el permiso para entrar a ESTA base de datos
USE EcommerceDb;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'ecommerce_app')
    CREATE USER ecommerce_app FOR LOGIN ecommerce_app;
GO

-- 4. Permisos: db_owner porque Flyway necesita crear esquemas y tablas
-- (en producción se separa: un usuario para migraciones y otro, con menos permisos, para la app)
ALTER ROLE db_owner ADD MEMBER ecommerce_app;
GO