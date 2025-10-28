-- V3: Ticketing core tables (SQL Server)
-- This migration creates the core tables for ticket feature:
--   ticket_item, ticket_issue, ticket_serial, ticket_recipient
-- It also adds indexes and foreign keys. Guards are included to avoid re-creation.

SET XACT_ABORT ON;
BEGIN TRAN;

-- 1) ticket_item: 基本票券品項
IF OBJECT_ID(N'dbo.ticket_item', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ticket_item (
        itemId        BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ticket_item PRIMARY KEY,
        name          NVARCHAR(200)        NOT NULL,
        amount        INT                  NOT NULL,
        restrictStore BIT                  NOT NULL CONSTRAINT DF_ticket_item_restrictStore DEFAULT(0),
        storeUserId   BIGINT               NULL,
        expiryDate    DATETIME2(0)         NULL
    );
END;

-- 外鍵: ticket_item.storeUserId -> users(id)（可為 NULL）
IF OBJECT_ID(N'dbo.users', N'U') IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ticket_item_storeUser')
BEGIN
    ALTER TABLE dbo.ticket_item
    ADD CONSTRAINT FK_ticket_item_storeUser FOREIGN KEY (storeUserId)
        REFERENCES dbo.users(id);
END;

-- 2) ticket_issue: 發行批次
IF OBJECT_ID(N'dbo.ticket_issue', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ticket_issue (
        issueId          BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ticket_issue PRIMARY KEY,
        itemId           BIGINT               NOT NULL,
        redeemableCount  INT                  NOT NULL CONSTRAINT DF_ticket_issue_redeemableCount DEFAULT(0),
        redeemedCount    INT                  NOT NULL CONSTRAINT DF_ticket_issue_redeemedCount DEFAULT(0),
        createdAt        DATETIME2(0)         NOT NULL CONSTRAINT DF_ticket_issue_createdAt DEFAULT (SYSUTCDATETIME()),
        updatedAt        DATETIME2(0)         NOT NULL CONSTRAINT DF_ticket_issue_updatedAt DEFAULT (SYSUTCDATETIME())
    );
END;

-- 外鍵: ticket_issue.itemId -> ticket_item(itemId)
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ticket_issue_item')
BEGIN
    ALTER TABLE dbo.ticket_issue
    ADD CONSTRAINT FK_ticket_issue_item FOREIGN KEY (itemId)
        REFERENCES dbo.ticket_item(itemId);
END;

-- 索引: ticket_issue.itemId
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_ticket_issue_itemId' AND object_id = OBJECT_ID(N'dbo.ticket_issue'))
BEGIN
    CREATE INDEX IX_ticket_issue_itemId ON dbo.ticket_issue(itemId);
END;

-- 3) ticket_serial: 每張實際序號
IF OBJECT_ID(N'dbo.ticket_serial', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ticket_serial (
        serialId     BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ticket_serial PRIMARY KEY,
        issueId      BIGINT               NOT NULL,
        serialNumber VARCHAR(64)          NOT NULL,
        status       VARCHAR(20)          NOT NULL CONSTRAINT DF_ticket_serial_status DEFAULT('REDEEMABLE'),
        redeemedAt   DATETIME2(0)         NULL,
        redeemedBy   BIGINT               NULL
    );
END;

-- 外鍵: ticket_serial.issueId -> ticket_issue(issueId)
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ticket_serial_issue')
BEGIN
    ALTER TABLE dbo.ticket_serial
    ADD CONSTRAINT FK_ticket_serial_issue FOREIGN KEY (issueId)
        REFERENCES dbo.ticket_issue(issueId);
END;

-- 外鍵: ticket_serial.redeemedBy -> users(id)
IF OBJECT_ID(N'dbo.users', N'U') IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ticket_serial_redeemedBy_user')
BEGIN
    ALTER TABLE dbo.ticket_serial
    ADD CONSTRAINT FK_ticket_serial_redeemedBy_user FOREIGN KEY (redeemedBy)
        REFERENCES dbo.users(id);
END;

-- 唯一：ticket_serial.serialNumber
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_ticket_serial_serialNumber' AND object_id = OBJECT_ID(N'dbo.ticket_serial'))
BEGIN
    CREATE UNIQUE INDEX UQ_ticket_serial_serialNumber ON dbo.ticket_serial(serialNumber);
END;

-- 索引: ticket_serial.issueId
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_ticket_serial_issueId' AND object_id = OBJECT_ID(N'dbo.ticket_serial'))
BEGIN
    CREATE INDEX IX_ticket_serial_issueId ON dbo.ticket_serial(issueId);
END;

-- 檢查約束：status 僅允許 REDEEMABLE/REDEEMED/EXPIRED
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = N'CK_ticket_serial_status')
BEGIN
    ALTER TABLE dbo.ticket_serial
    ADD CONSTRAINT CK_ticket_serial_status CHECK (status IN ('REDEEMABLE','REDEEMED','EXPIRED'));
END;

-- 4) ticket_recipient: 受領人（最初未指定，學生領取時綁定）
IF OBJECT_ID(N'dbo.ticket_recipient', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ticket_recipient (
        recipientId BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_ticket_recipient PRIMARY KEY,
        serialId    BIGINT               NOT NULL,
        ownerUserId BIGINT               NULL,
        ownerName   NVARCHAR(100)        NULL
    );
END;

-- 外鍵: ticket_recipient.serialId -> ticket_serial(serialId)
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ticket_recipient_serial')
BEGIN
    ALTER TABLE dbo.ticket_recipient
    ADD CONSTRAINT FK_ticket_recipient_serial FOREIGN KEY (serialId)
        REFERENCES dbo.ticket_serial(serialId);
END;

-- 外鍵: ticket_recipient.ownerUserId -> users(id)
IF OBJECT_ID(N'dbo.users', N'U') IS NOT NULL
AND NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_ticket_recipient_ownerUser')
BEGIN
    ALTER TABLE dbo.ticket_recipient
    ADD CONSTRAINT FK_ticket_recipient_ownerUser FOREIGN KEY (ownerUserId)
        REFERENCES dbo.users(id);
END;

-- 唯一：每個 serial 只會有一筆 recipient 記錄
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UX_ticket_recipient_serialId' AND object_id = OBJECT_ID(N'dbo.ticket_recipient'))
BEGIN
    CREATE UNIQUE INDEX UX_ticket_recipient_serialId ON dbo.ticket_recipient(serialId);
END;

-- 索引：依 ownerUserId 查詢「我的票券」
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_ticket_recipient_ownerUserId' AND object_id = OBJECT_ID(N'dbo.ticket_recipient'))
BEGIN
    CREATE INDEX IX_ticket_recipient_ownerUserId ON dbo.ticket_recipient(ownerUserId);
END;

COMMIT TRAN;
