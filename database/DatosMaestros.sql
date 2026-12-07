USE EcommerceDb;
GO

INSERT INTO SECURITY.Roles (CreatedAt, CreatedBy, IsActive, Code, Name, Description)
SELECT SYSUTCDATETIME(), N'system', 1, v.Code, v.Name, v.Description
FROM (VALUES
    (N'ADMIN', N'Administrador', N'Gestiona productos, inventario, promociones y reportes'),
    (N'CUSTOMER', N'Cliente', N'Realiza compras en la tienda')
) AS v (Code, Name, Description)
WHERE NOT EXISTS (SELECT 1 FROM SECURITY.Roles r WHERE r.Code = v.Code);
GO

INSERT INTO MASTER.DocumentTypes (CreatedAt, CreatedBy, IsActive, Code, Name)
SELECT SYSUTCDATETIME(), N'system', 1, v.Code, v.Name
FROM (VALUES
    (N'CC', N'Cédula de ciudadanía'),
    (N'CE', N'Cédula de extranjería'),
    (N'TI', N'Tarjeta de identidad'),
    (N'PP', N'Pasaporte'),
    (N'NIT', N'Número de identificación tributaria')
) AS v (Code, Name)
WHERE NOT EXISTS (SELECT 1 FROM MASTER.DocumentTypes d WHERE d.Code = v.Code);
GO

INSERT INTO MASTER.SystemParameters (CreatedAt, CreatedBy, IsActive, ParamKey, ParamValue, Description)
SELECT SYSUTCDATETIME(), N'system', 1, v.ParamKey, v.ParamValue, v.Description
FROM (VALUES
    (N'FREQUENT_CUSTOMER_MIN_ORDERS', N'5', N'Órdenes pagadas necesarias para considerar a un cliente frecuente'),
    (N'LOGIN_MAX_ATTEMPTS', N'5', N'Intentos fallidos de inicio de sesión antes de bloquear la cuenta'),
    (N'LOGIN_LOCKOUT_MINUTES', N'15', N'Minutos que la cuenta permanece bloqueada')
) AS v (ParamKey, ParamValue, Description)
WHERE NOT EXISTS (SELECT 1 FROM MASTER.SystemParameters p WHERE p.ParamKey = v.ParamKey);
GO

INSERT INTO SALES.OrderStatuses (Id, IsActive, Code, Name)
SELECT v.Id, 1, v.Code, v.Name
FROM (VALUES
    (1, N'PENDING', N'Pendiente'),
    (2, N'PAID', N'Pagada'),
    (3, N'CANCELLED', N'Cancelada')
) AS v (Id, Code, Name)
WHERE NOT EXISTS (SELECT 1 FROM SALES.OrderStatuses s WHERE s.Id = v.Id);
GO

INSERT INTO INVENTORY.MovementTypes (Id, Code, Name, Sign)
SELECT v.Id, v.Code, v.Name, v.Sign
FROM (VALUES
    (1, N'IN', N'Entrada', 1),
    (2, N'OUT', N'Salida', -1),
    (3, N'ADJUST', N'Ajuste', 0)
) AS v (Id, Code, Name, Sign)
WHERE NOT EXISTS (SELECT 1 FROM INVENTORY.MovementTypes m WHERE m.Id = v.Id);
GO

INSERT INTO AUDIT.AuditActions (Id, Code, Name)
SELECT v.Id, v.Code, v.Name
FROM (VALUES
    (1, N'INSERT', N'Creación'),
    (2, N'UPDATE', N'Actualización'),
    (3, N'DELETE', N'Eliminación'),
    (4, N'LOGIN', N'Inicio de sesión')
) AS v (Id, Code, Name)
WHERE NOT EXISTS (SELECT 1 FROM AUDIT.AuditActions a WHERE a.Id = v.Id);
GO

INSERT INTO PROMOTIONS.DiscountTypes (Id, CreatedAt, CreatedBy, IsActive, Code, Name, Percentage, RequiresActivePeriod)
SELECT v.Id, SYSUTCDATETIME(), N'system', 1, v.Code, v.Name, v.Percentage, v.RequiresActivePeriod
FROM (VALUES
    (1, N'TIME_RANGE', N'Descuento por rango de horario', 10.00, 1),
    (2, N'RANDOM_ORDER', N'Descuento por pedido aleatorio', 50.00, 1),
    (3, N'FREQUENT_CUSTOMER', N'Descuento por cliente frecuente', 5.00, 0)
) AS v (Id, Code, Name, Percentage, RequiresActivePeriod)
WHERE NOT EXISTS (SELECT 1 FROM PROMOTIONS.DiscountTypes t WHERE t.Id = v.Id);
GO

UPDATE PROMOTIONS.DiscountTypes
SET RequiresActivePeriod = 1
WHERE Code = N'RANDOM_ORDER' AND RequiresActivePeriod = 0;
GO
