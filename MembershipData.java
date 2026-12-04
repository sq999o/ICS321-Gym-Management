import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Membership side of the Gym Management Application (Saeed's part).
 * Reads the Members, Memberships and Payments pages and the subscription
 * history from the MySQL tables Member, Plan, Subscription and Payment.
 *
 * Every method opens its connection through DatabaseConnection, uses a
 * PreparedStatement, returns the columns in the order the page shows them,
 * and returns an empty list (never null) when there are no rows.
 */
public final class MembershipData {

    private MembershipData() {}

    /** Members page: Member, Email, Current Plan, Status. */
    public static List<String[]> membersRows() {
        // The current plan is the member's latest subscription (by StartDate).
        // A subscription is Active while today is on or before its EndDate.
        String sql =
            "SELECT m.MemberName, m.Email, "
          + "       COALESCE(p.PlanName, 'None') AS CurrentPlan, "
          + "       CASE WHEN s.SubscriptionID IS NULL THEN 'None' "
          + "            WHEN s.EndDate >= CURDATE() THEN 'Active' "
          + "            ELSE 'Expired' END AS Status "
          + "FROM Member m "
          + "LEFT JOIN Subscription s ON s.SubscriptionID = ( "
          + "     SELECT s2.SubscriptionID FROM Subscription s2 "
          + "     WHERE s2.MemberID = m.MemberID "
          + "     ORDER BY s2.StartDate DESC, s2.SubscriptionID DESC LIMIT 1) "
          + "LEFT JOIN Plan p ON p.PlanID = s.PlanID "
          + "ORDER BY m.MemberID";
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[] {
                    rs.getString("MemberName"),
                    rs.getString("Email"),
                    rs.getString("CurrentPlan"),
                    rs.getString("Status")
                });
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load members: " + ex.getMessage(), ex);
        }
        return rows;
    }

    /** Memberships page: Plan, Duration, Price (SAR), Benefits. */
    public static List<String[]> membershipsRows() {
        String sql =
            "SELECT PlanName, DurationMonths, Price, Benefits "
          + "FROM Plan ORDER BY PlanID";
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int months = rs.getInt("DurationMonths");
                rows.add(new String[] {
                    rs.getString("PlanName"),
                    months + (months == 1 ? " month" : " months"),
                    money(rs.getBigDecimal("Price")),
                    rs.getString("Benefits")
                });
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load memberships: " + ex.getMessage(), ex);
        }
        return rows;
    }

    /** Payments page: Member, Plan, Period Start, Amount (SAR), Date, Method. */
    public static List<String[]> paymentsRows() {
        String sql =
            "SELECT m.MemberName, p.PlanName, s.StartDate, "
          + "       pay.Amount, pay.PaymentDate, pay.PaymentMethod "
          + "FROM Payment pay "
          + "JOIN Subscription s ON s.SubscriptionID = pay.SubscriptionID "
          + "JOIN Member m ON m.MemberID = s.MemberID "
          + "JOIN Plan p ON p.PlanID = s.PlanID "
          + "ORDER BY pay.PaymentDate, pay.PaymentID";
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[] {
                    rs.getString("MemberName"),
                    rs.getString("PlanName"),
                    rs.getString("StartDate"),
                    money(rs.getBigDecimal("Amount")),
                    rs.getString("PaymentDate"),
                    rs.getString("PaymentMethod")
                });
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load payments: " + ex.getMessage(), ex);
        }
        return rows;
    }

    /**
     * "View subscription history" on the Members page.
     * One line per subscription, oldest first: "Plan | Start to End | Status".
     */
    public static List<String> subscriptionHistory(String memberName) {
        String sql =
            "SELECT p.PlanName, s.StartDate, s.EndDate, "
          + "       CASE WHEN s.EndDate >= CURDATE() THEN 'Active' ELSE 'Expired' END AS Status "
          + "FROM Subscription s "
          + "JOIN Member m ON m.MemberID = s.MemberID "
          + "JOIN Plan p ON p.PlanID = s.PlanID "
          + "WHERE m.MemberName = ? "
          + "ORDER BY s.StartDate, s.SubscriptionID";
        List<String> lines = new ArrayList<>();
        try (Connection conn = DatabaseConnection.open();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, memberName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lines.add(rs.getString("PlanName") + " | "
                            + rs.getString("StartDate") + " to " + rs.getString("EndDate")
                            + " | " + rs.getString("Status"));
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load subscription history: " + ex.getMessage(), ex);
        }
        return lines;
    }

    /** Shows 150.00 as "150" and 99.50 as "99.5", like the original mock data. */
    private static String money(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
