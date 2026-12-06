
    create schema AUDIT;
GO


    create table AUDIT.AuditActions (
        Id tinyint not null,
        Code nvarchar(20) not null,
        Name nvarchar(100) not null,
        primary key (Id)
    );
GO


    create table AUDIT.AuditLogs (
        Id bigint identity not null,
        EntityId nvarchar(50) not null,
        EntityName nvarchar(100) not null,
        IpAddress nvarchar(45),
        NewValues nvarchar(max),
        OccurredAt datetime2(7) not null,
        OldValues nvarchar(max),
        AuditActionId tinyint not null,
        UserId int,
        primary key (Id),
        constraint CK_AuditLogs_OldValues check (OldValues IS NULL OR ISJSON(OldValues) = 1),
        constraint CK_AuditLogs_NewValues check (NewValues IS NULL OR ISJSON(NewValues) = 1)
    );
GO


    alter table AUDIT.AuditActions
       drop constraint if exists UQ_AuditActions_Code;
GO


    alter table AUDIT.AuditActions
       add constraint UQ_AuditActions_Code unique (Code);
GO


    create schema CATALOG;
GO


    create table CATALOG.Categories (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Code nvarchar(20) not null,
        Description nvarchar(300),
        Name nvarchar(100) not null,
        primary key (Id)
    );
GO


    create table CATALOG.Products (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Description nvarchar(500),
        Name nvarchar(150) not null,
        Price numeric(18,2) not null,
        Sku nvarchar(30) not null,
        CategoryId int not null,
        primary key (Id),
        constraint CK_Products_Price check (Price >= 0)
    );
GO


    alter table CATALOG.Categories
       drop constraint if exists UQ_Categories_Code;
GO


    alter table CATALOG.Categories
       add constraint UQ_Categories_Code unique (Code);
GO


    create index IX_Products_Name
       on CATALOG.Products (Name);
GO


    create index IX_Products_CategoryId_Price
       on CATALOG.Products (CategoryId, Price);
GO


    create index IX_Products_IsActive
       on CATALOG.Products (IsActive);
GO


    alter table CATALOG.Products
       drop constraint if exists UQ_Products_Sku;
GO


    alter table CATALOG.Products
       add constraint UQ_Products_Sku unique (Sku);
GO


    create schema INVENTORY;
GO


    create table INVENTORY.Inventories (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        MinStock int not null,
        Quantity int not null,
        ProductId int not null,
        primary key (Id),
        constraint CK_Inventories_Quantity check (Quantity >= 0),
        constraint CK_Inventories_MinStock check (MinStock >= 0)
    );
GO


    create table INVENTORY.InventoryMovements (
        Id bigint identity not null,
        CreatedBy nvarchar(50) not null,
        OccurredAt datetime2(7) not null,
        Quantity int not null,
        Reason nvarchar(250),
        MovementTypeId tinyint not null,
        OrderId bigint,
        ProductId int not null,
        primary key (Id),
        constraint CK_InventoryMovements_Quantity check (Quantity > 0)
    );
GO


    create table INVENTORY.MovementTypes (
        Id tinyint not null,
        Code nvarchar(20) not null,
        Name nvarchar(100) not null,
        Sign smallint not null,
        primary key (Id),
        constraint CK_MovementTypes_Sign check (Sign IN (-1, 0, 1))
    );
GO


    alter table INVENTORY.Inventories
       drop constraint if exists UQ_Inventories_ProductId;
GO


    alter table INVENTORY.Inventories
       add constraint UQ_Inventories_ProductId unique (ProductId);
GO


    alter table INVENTORY.MovementTypes
       drop constraint if exists UQ_MovementTypes_Code;
GO


    alter table INVENTORY.MovementTypes
       add constraint UQ_MovementTypes_Code unique (Code);
GO


    create schema MASTER;
GO


    create table MASTER.DocumentTypes (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Code nvarchar(10) not null,
        Name nvarchar(100) not null,
        primary key (Id)
    );
GO


    create table MASTER.SystemParameters (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Description nvarchar(300),
        ParamKey nvarchar(60) not null,
        ParamValue nvarchar(250) not null,
        primary key (Id)
    );
GO


    alter table MASTER.DocumentTypes
       drop constraint if exists UQ_DocumentTypes_Code;
GO


    alter table MASTER.DocumentTypes
       add constraint UQ_DocumentTypes_Code unique (Code);
GO


    alter table MASTER.SystemParameters
       drop constraint if exists UQ_SystemParameters_ParamKey;
GO


    alter table MASTER.SystemParameters
       add constraint UQ_SystemParameters_ParamKey unique (ParamKey);
GO


    create schema PROMOTIONS;
GO


    create table PROMOTIONS.DiscountPeriods (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        EndAt datetime2(7) not null,
        Name nvarchar(100) not null,
        StartAt datetime2(7) not null,
        primary key (Id),
        constraint CK_DiscountPeriods_Range check (EndAt > StartAt)
    );
GO


    create table PROMOTIONS.DiscountTypes (
        Id tinyint not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Code nvarchar(30) not null,
        Name nvarchar(100) not null,
        Percentage numeric(5,2) not null,
        RequiresActivePeriod bit not null,
        primary key (Id),
        constraint CK_DiscountTypes_Percentage check (Percentage >= 0 AND Percentage <= 100)
    );
GO


    alter table PROMOTIONS.DiscountTypes
       drop constraint if exists UQ_DiscountTypes_Code;
GO


    alter table PROMOTIONS.DiscountTypes
       add constraint UQ_DiscountTypes_Code unique (Code);
GO


    create schema SALES;
GO


    create table SALES.Customers (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Address nvarchar(250),
        DocumentNumber nvarchar(20) not null,
        FirstName nvarchar(100) not null,
        LastName nvarchar(100) not null,
        Phone nvarchar(20),
        DocumentTypeId int not null,
        UserId int not null,
        primary key (Id)
    );
GO


    create table SALES.OrderDiscounts (
        Id bigint identity not null,
        Amount numeric(18,2) not null,
        Percentage numeric(5,2) not null,
        DiscountTypeId tinyint not null,
        OrderId bigint not null,
        primary key (Id)
    );
GO


    create table SALES.OrderItems (
        Id bigint identity not null,
        LineTotal numeric(18,2) not null,
        Quantity int not null,
        UnitPrice numeric(18,2) not null,
        OrderId bigint not null,
        ProductId int not null,
        primary key (Id),
        constraint CK_OrderItems_Quantity check (Quantity > 0),
        constraint CK_OrderItems_UnitPrice check (UnitPrice >= 0)
    );
GO


    create table SALES.Orders (
        Id bigint identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        DiscountTotal numeric(18,2) not null,
        OrderDate datetime2(7) not null,
        OrderNumber nvarchar(20) not null,
        IsRandomOrder bit not null,
        Subtotal numeric(18,2) not null,
        Total numeric(18,2) not null,
        CustomerId int not null,
        DiscountPeriodId int,
        OrderStatusId tinyint not null,
        primary key (Id),
        constraint CK_Orders_Totals check (Subtotal >= 0 AND DiscountTotal >= 0 AND Total >= 0)
    );
GO


    create table SALES.OrderStatuses (
        Id tinyint not null,
        IsActive bit not null,
        Code nvarchar(20) not null,
        Name nvarchar(100) not null,
        primary key (Id)
    );
GO


    alter table SALES.Customers
       drop constraint if exists UQ_Customers_UserId;
GO


    alter table SALES.Customers
       add constraint UQ_Customers_UserId unique (UserId);
GO


    alter table SALES.Customers
       drop constraint if exists UQ_Customers_Document;
GO


    alter table SALES.Customers
       add constraint UQ_Customers_Document unique (DocumentTypeId, DocumentNumber);
GO


    alter table SALES.OrderDiscounts
       drop constraint if exists UQ_OrderDiscounts_Order_DiscountType;
GO


    alter table SALES.OrderDiscounts
       add constraint UQ_OrderDiscounts_Order_DiscountType unique (OrderId, DiscountTypeId);
GO


    create index IX_OrderItems_ProductId_Quantity
       on SALES.OrderItems (ProductId, Quantity);
GO


    alter table SALES.OrderItems
       drop constraint if exists UQ_OrderItems_Order_Product;
GO


    alter table SALES.OrderItems
       add constraint UQ_OrderItems_Order_Product unique (OrderId, ProductId);
GO


    create index IX_Orders_CustomerId_OrderDate
       on SALES.Orders (CustomerId, OrderDate);
GO


    alter table SALES.Orders
       drop constraint if exists UQ_Orders_OrderNumber;
GO


    alter table SALES.Orders
       add constraint UQ_Orders_OrderNumber unique (OrderNumber);
GO


    alter table SALES.OrderStatuses
       drop constraint if exists UQ_OrderStatuses_Code;
GO


    alter table SALES.OrderStatuses
       add constraint UQ_OrderStatuses_Code unique (Code);
GO


    create schema SECURITY;
GO


    create table SECURITY.Roles (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        IsActive bit not null,
        Code nvarchar(30) not null,
        Description nvarchar(250),
        Name nvarchar(100) not null,
        primary key (Id)
    );
GO


    create table SECURITY.UserRoles (
        AssignedAt datetime2(7) not null,
        AssignedBy nvarchar(50) not null,
        RoleId int not null,
        UserId int not null,
        primary key (RoleId, UserId)
    );
GO


    create table SECURITY.Users (
        Id int identity not null,
        CreatedAt datetime2(7) not null,
        CreatedBy nvarchar(50) not null,
        UpdatedAt datetime2(7),
        UpdatedBy nvarchar(50),
        AccessFailedCount int not null,
        IsActive bit not null,
        Email nvarchar(150) not null,
        LastLoginAt datetime2(7),
        LockoutEndAt datetime2(7),
        PasswordHash nvarchar(500) not null,
        UserName nvarchar(50) not null,
        primary key (Id)
    );
GO


    alter table SECURITY.Roles
       drop constraint if exists UQ_Roles_Code;
GO


    alter table SECURITY.Roles
       add constraint UQ_Roles_Code unique (Code);
GO


    alter table SECURITY.Users
       drop constraint if exists UQ_Users_UserName;
GO


    alter table SECURITY.Users
       add constraint UQ_Users_UserName unique (UserName);
GO


    alter table SECURITY.Users
       drop constraint if exists UQ_Users_Email;
GO


    alter table SECURITY.Users
       add constraint UQ_Users_Email unique (Email);
GO


    alter table AUDIT.AuditLogs
       add constraint FK_AuditLogs_AuditActions
       foreign key (AuditActionId)
       references AUDIT.AuditActions;
GO


    alter table AUDIT.AuditLogs
       add constraint FK_AuditLogs_Users
       foreign key (UserId)
       references SECURITY.Users;
GO


    alter table CATALOG.Products
       add constraint FK_Products_Categories
       foreign key (CategoryId)
       references CATALOG.Categories;
GO


    alter table INVENTORY.Inventories
       add constraint FK_Inventories_Products
       foreign key (ProductId)
       references CATALOG.Products;
GO


    alter table INVENTORY.InventoryMovements
       add constraint FK_InventoryMovements_MovementTypes
       foreign key (MovementTypeId)
       references INVENTORY.MovementTypes;
GO


    alter table INVENTORY.InventoryMovements
       add constraint FK_InventoryMovements_Orders
       foreign key (OrderId)
       references SALES.Orders;
GO


    alter table INVENTORY.InventoryMovements
       add constraint FK_InventoryMovements_Products
       foreign key (ProductId)
       references CATALOG.Products;
GO


    alter table SALES.Customers
       add constraint FK_Customers_DocumentTypes
       foreign key (DocumentTypeId)
       references MASTER.DocumentTypes;
GO


    alter table SALES.Customers
       add constraint FK_Customers_Users
       foreign key (UserId)
       references SECURITY.Users;
GO


    alter table SALES.OrderDiscounts
       add constraint FK_OrderDiscounts_DiscountTypes
       foreign key (DiscountTypeId)
       references PROMOTIONS.DiscountTypes;
GO


    alter table SALES.OrderDiscounts
       add constraint FK_OrderDiscounts_Orders
       foreign key (OrderId)
       references SALES.Orders;
GO


    alter table SALES.OrderItems
       add constraint FK_OrderItems_Orders
       foreign key (OrderId)
       references SALES.Orders;
GO


    alter table SALES.OrderItems
       add constraint FK_OrderItems_Products
       foreign key (ProductId)
       references CATALOG.Products;
GO


    alter table SALES.Orders
       add constraint FK_Orders_Customers
       foreign key (CustomerId)
       references SALES.Customers;
GO


    alter table SALES.Orders
       add constraint FK_Orders_DiscountPeriods
       foreign key (DiscountPeriodId)
       references PROMOTIONS.DiscountPeriods;
GO


    alter table SALES.Orders
       add constraint FK_Orders_OrderStatuses
       foreign key (OrderStatusId)
       references SALES.OrderStatuses;
GO


    alter table SECURITY.UserRoles
       add constraint FK_UserRoles_Roles
       foreign key (RoleId)
       references SECURITY.Roles;
GO


    alter table SECURITY.UserRoles
       add constraint FK_UserRoles_Users
       foreign key (UserId)
       references SECURITY.Users;
GO

