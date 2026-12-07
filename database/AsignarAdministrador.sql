USE EcommerceDb;
GO

DECLARE @Email NVARCHAR(150) = N'admin@ecommerce.com';

INSERT INTO SECURITY.UserRoles (UserId, RoleId, AssignedAt, AssignedBy)
SELECT u.Id, r.Id, SYSUTCDATETIME(), N'system'
FROM SECURITY.Users u
CROSS JOIN SECURITY.Roles r
WHERE u.Email = @Email
  AND r.Code = N'ADMIN'
  AND NOT EXISTS (
      SELECT 1
      FROM SECURITY.UserRoles ur
      WHERE ur.UserId = u.Id
        AND ur.RoleId = r.Id
  );

SELECT u.UserName, u.Email, r.Code AS Rol
FROM SECURITY.Users u
JOIN SECURITY.UserRoles ur ON ur.UserId = u.Id
JOIN SECURITY.Roles r ON r.Id = ur.RoleId
WHERE u.Email = @Email;
GO