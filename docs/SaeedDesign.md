# Membership Side – Design Notes (Saeed)

Working notes for the Members, Memberships and Payments pages. They feed sections 2–8 of the report.

## 1. Observed facts (from the starter code)

Source: `GymManagementApp.java`, `GymData.java`, `MockGymData.java`.

| Page | Columns (in order) | Button |
|---|---|---|
| Members | Member, Email, Current Plan, Status | View subscription history |
| Memberships | Plan, Duration, Price (SAR), Benefits | none |
| Payments | Member, Plan, Period Start, Amount (SAR), Date, Method | none |

- O1. Every member has a name and an email. The four mock members have different names and emails.
- O2. The UI finds a member by name (`subscriptionHistory(memberName)` receives the value of column 0).
- O3. A member can have several subscriptions over time (Ali Hassan has Basic, then Premium).
- O4. A subscription has a member, a plan, a start date, an end date and a status (Active / Expired).
- O5. "Current Plan" and "Status" on the Members page come from the member's latest subscription. A member with no subscription shows "None" for both.
- O6. Mock end dates are start date + 1 month − 1 day (e.g. 2026-10-01 to 2026-10-31).
- O7. A plan has a name, a duration ("1 month"), a price in SAR and a benefits description. Plan names are different.
- O8. A payment shows the member, the plan and the **period start**, which together identify one subscription. So a payment belongs to a subscription.
- O9. Not every subscription has a payment (Ali's Basic and Omar's Student subscriptions have none).
- O10. In the mock data the payment amount equals the plan price and the payment date equals the period start.
- O11. Payment methods seen: Card, Cash.
- O12. Subscription history line format: `Plan | Start to End | Status`.
- O13. Enrolling in a class does not check the subscription (`MockGymData.enroll`).

## 2. Team rules (from the work-division document)

Singular PascalCase table names, `<Table>ID` keys, `MemberID` INT auto-increment, `MemberName` UNIQUE, DATE / DECIMAL / VARCHAR types, foreign keys with ON DELETE RESTRICT and ON UPDATE CASCADE, members 1–4 fixed, SaeedPart.sql runs first and starts with `DROP TABLE IF EXISTS Enrollment`.

## 3. Assumptions (design decisions not fixed by the app)

- A1. **Status is derived, not stored.** A subscription is Active when `EndDate >= CURDATE()`, otherwise Expired. Storing it would duplicate information already in EndDate and would become wrong when the date passes.
- A2. Because status depends on today's date, the sample start dates are relative to the day the script runs (`CURDATE() - INTERVAL n DAY`). The sample therefore always has active and expired subscriptions.
- A3. The "current" subscription is the one with the latest StartDate.
- A4. A member cannot start two subscriptions on the same day: UNIQUE (MemberID, StartDate). The database does not stop overlapping subscriptions; the app does not show that rule.
- A5. A subscription can have zero or many payments (for example a later or split payment). Each payment belongs to exactly one subscription.
- A6. Amount is stored in Payment, not copied from Plan, because it is the amount actually paid. It stays correct if the plan price changes later.
- A7. EndDate is stored rather than calculated from the plan duration, so the history stays correct if a plan's duration changes later.
- A8. Duration is stored as a number of months (`DurationMonths`) and displayed as "1 month" / "n months".
- A9. Payment methods are limited to Cash and Card, the values seen in the app.
- A10. Emails are required and unique, because each member has their own email in the mock data.

## 4. ER model

Entities: Member, Plan, Subscription, Payment.

| Relationship | Cardinality |
|---|---|
| Member **Has** Subscription | a member has 0..many subscriptions; a subscription belongs to exactly 1 member |
| Plan **Chosen in** Subscription | a plan is used in 0..many subscriptions; a subscription has exactly 1 plan |
| Subscription **Paid by** Payment | a subscription has 0..many payments; a payment belongs to exactly 1 subscription |

Subscription works as the link between Member and Plan (a many-to-many relationship with its own attributes: StartDate, EndDate).

## 5. Relational schema

- **Member**(<u>MemberID</u>, MemberName, Email) — MemberName UNIQUE, Email UNIQUE
- **Plan**(<u>PlanID</u>, PlanName, DurationMonths, Price, Benefits) — PlanName UNIQUE
- **Subscription**(<u>SubscriptionID</u>, MemberID → Member, PlanID → Plan, StartDate, EndDate) — UNIQUE (MemberID, StartDate)
- **Payment**(<u>PaymentID</u>, SubscriptionID → Subscription, Amount, PaymentDate, PaymentMethod)

## 6. Functional dependencies and normalization

- Member: MemberID → MemberName, Email; MemberName → MemberID, Email; Email → MemberID, MemberName.
- Plan: PlanID → PlanName, DurationMonths, Price, Benefits; PlanName → PlanID, ...
- Subscription: SubscriptionID → MemberID, PlanID, StartDate, EndDate; (MemberID, StartDate) → SubscriptionID, PlanID, EndDate.
- Payment: PaymentID → SubscriptionID, Amount, PaymentDate, PaymentMethod.

In every table, the left side of every non-trivial FD is a candidate key, so all four tables are in **BCNF** (and therefore 3NF, 2NF and 1NF). All values are atomic.

Why this avoids anomalies, compared with storing the Payments page as one table:
- **Update:** a plan's name or price is stored once in Plan, not repeated in every subscription or payment.
- **Insertion:** a new plan or a new member can be added before any subscription or payment exists.
- **Deletion:** deleting a payment does not lose the member, plan or subscription. ON DELETE RESTRICT stops deleting a member, plan or subscription that is still referenced.

## 7. Queries used by MembershipData.java

| Method | Tables | Notes |
|---|---|---|
| `membersRows()` | Member LEFT JOIN latest Subscription LEFT JOIN Plan | LEFT JOIN keeps members without subscriptions ("None") |
| `membershipsRows()` | Plan | |
| `paymentsRows()` | Payment JOIN Subscription JOIN Member JOIN Plan | Period Start = Subscription.StartDate |
| `subscriptionHistory(name)` | Subscription JOIN Member JOIN Plan, WHERE MemberName = ? | oldest first |
