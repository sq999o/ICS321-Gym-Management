import java.util.ArrayList;
import java.util.List;

/**
 * Membership side (Saeed): Members, Memberships and Payments pages.
 * TEMPORARY version so the project compiles. Saeed replaces it completely
 * on the saeed branch, keeping the same method names and return types.
 */
public final class MembershipData {

    private MembershipData() {}

    /** Members page: Member, Email, Current Plan, Status. */
    public static List<String[]> membersRows() { return new ArrayList<>(); }

    /** Memberships page: Plan, Duration, Price (SAR), Benefits. */
    public static List<String[]> membershipsRows() { return new ArrayList<>(); }

    /** Payments page: Member, Plan, Period Start, Amount (SAR), Date, Method. */
    public static List<String[]> paymentsRows() { return new ArrayList<>(); }

    /** Lines like "Basic | 2026-09-01 to 2026-09-30 | Expired". */
    public static List<String> subscriptionHistory(String memberName) { return new ArrayList<>(); }
}
