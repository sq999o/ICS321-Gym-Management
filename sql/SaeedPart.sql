-- ============================================================
-- ICS 321 - Gym Management Application
-- SaeedPart.sql : Membership side (Member, Plan, Subscription, Payment)
-- Author: Saeed Ibrahim Alorayj (202338250)
--
-- Run order agreed by the team:
--   1. SaeedPart.sql   (this file)
--   2. HammadPart.sql  (Trainer, Class, Enrollment)
--
-- WARNING: this script drops and recreates its tables. Run it only on the
-- local development database zybooksdb.
-- ============================================================

USE zybooksdb;

-- Enrollment (Hammad's table) references Member, so it must be dropped
-- first. HammadPart.sql creates it again.
DROP TABLE IF EXISTS Enrollment;

-- Drop child tables before parent tables (foreign key order).
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Subscription;
DROP TABLE IF EXISTS Plan;
DROP TABLE IF EXISTS Member;

-- ------------------------------------------------------------
-- Tables
-- ------------------------------------------------------------

CREATE TABLE Member (
    MemberID    INT          NOT NULL AUTO_INCREMENT,
    MemberName  VARCHAR(100) NOT NULL,
    Email       VARCHAR(100) NOT NULL,
    PRIMARY KEY (MemberID),
    UNIQUE (MemberName),
    UNIQUE (Email)
);

CREATE TABLE Plan (
    PlanID          INT           NOT NULL AUTO_INCREMENT,
    PlanName        VARCHAR(50)   NOT NULL,
    DurationMonths  INT           NOT NULL,
    Price           DECIMAL(8,2)  NOT NULL,
    Benefits        VARCHAR(200)  NOT NULL,
    PRIMARY KEY (PlanID),
    UNIQUE (PlanName),
    CHECK (DurationMonths > 0),
    CHECK (Price >= 0)
);

CREATE TABLE Subscription (
    SubscriptionID  INT   NOT NULL AUTO_INCREMENT,
    MemberID        INT   NOT NULL,
    PlanID          INT   NOT NULL,
    StartDate       DATE  NOT NULL,
    EndDate         DATE  NOT NULL,
    PRIMARY KEY (SubscriptionID),
    -- A member cannot start two subscriptions on the same day.
    UNIQUE (MemberID, StartDate),
    CHECK (EndDate >= StartDate),
    FOREIGN KEY (MemberID) REFERENCES Member (MemberID)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (PlanID) REFERENCES Plan (PlanID)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE Payment (
    PaymentID       INT           NOT NULL AUTO_INCREMENT,
    SubscriptionID  INT           NOT NULL,
    Amount          DECIMAL(8,2)  NOT NULL,
    PaymentDate     DATE          NOT NULL,
    PaymentMethod   VARCHAR(20)   NOT NULL,
    PRIMARY KEY (PaymentID),
    CHECK (Amount > 0),
    CHECK (PaymentMethod IN ('Cash', 'Card')),
    FOREIGN KEY (SubscriptionID) REFERENCES Subscription (SubscriptionID)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ------------------------------------------------------------
-- Sample data
-- ------------------------------------------------------------

-- Members 1 to 4 are fixed by the team agreement (same as the mock data).
-- Member 5 has no subscription, to show "None" on the Members page.
INSERT INTO Member (MemberID, MemberName, Email) VALUES
    (1, 'Ali Hassan',   'ali@example.com'),
    (2, 'Reem Saleh',   'reem@example.com'),
    (3, 'Omar Fahad',   'omar@example.com'),
    (4, 'Lina Ahmed',   'lina@example.com'),
    (5, 'Khalid Nasser', 'khalid@example.com');

INSERT INTO Plan (PlanID, PlanName, DurationMonths, Price, Benefits) VALUES
    (1, 'Basic',   1, 150.00, 'Gym access'),
    (2, 'Premium', 1, 260.00, 'Gym + classes'),
    (3, 'Student', 1, 110.00, 'Discounted access');

-- Subscription status (Active / Expired) is not stored. It is computed from
-- EndDate and the current date when the data is read. The start dates below
-- are set relative to the day the script runs, so the sample always contains
-- both active and expired subscriptions. Every plan lasts one month, so
-- EndDate = StartDate + 1 month - 1 day (same pattern as the mock data).
SET @AliBasicStart     = CURDATE() - INTERVAL 50 DAY;  -- expired
SET @AliPremiumStart   = CURDATE() - INTERVAL 10 DAY;  -- active
SET @ReemBasicStart    = CURDATE() - INTERVAL 8 DAY;   -- active
SET @OmarStudentStart  = CURDATE() - INTERVAL 80 DAY;  -- expired
SET @LinaPremiumStart  = CURDATE() - INTERVAL 5 DAY;   -- active

INSERT INTO Subscription (SubscriptionID, MemberID, PlanID, StartDate, EndDate) VALUES
    (1, 1, 1, @AliBasicStart,    @AliBasicStart    + INTERVAL 1 MONTH - INTERVAL 1 DAY),
    (2, 1, 2, @AliPremiumStart,  @AliPremiumStart  + INTERVAL 1 MONTH - INTERVAL 1 DAY),
    (3, 2, 1, @ReemBasicStart,   @ReemBasicStart   + INTERVAL 1 MONTH - INTERVAL 1 DAY),
    (4, 3, 3, @OmarStudentStart, @OmarStudentStart + INTERVAL 1 MONTH - INTERVAL 1 DAY),
    (5, 4, 2, @LinaPremiumStart, @LinaPremiumStart + INTERVAL 1 MONTH - INTERVAL 1 DAY);

-- Same payments as the mock data: one payment for each current subscription,
-- paid on the start day. The expired subscriptions have no recorded payment.
INSERT INTO Payment (PaymentID, SubscriptionID, Amount, PaymentDate, PaymentMethod) VALUES
    (1, 2, 260.00, @AliPremiumStart,  'Card'),
    (2, 3, 150.00, @ReemBasicStart,   'Cash'),
    (3, 5, 260.00, @LinaPremiumStart, 'Card');
