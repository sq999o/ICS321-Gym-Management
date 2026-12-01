import java.util.List;

/** STUDENT WORKSPACE: implement each operation using your MySQL schema and JDBC.
 * Do not modify the provided UI or the GymData interface.
 * The methods return display-oriented rows in the column order documented in README.
 */
public class MySqlGymData implements GymData {
    // TODO: create a JDBC connection using DatabaseConnection.open().
    // TODO: implement SELECT/JOIN/aggregation queries for each page.
    /** Return the six UI page tables in the exact display-column order specified in IMPLEMENTATION_GUIDE.md; never return null. */
    @Override public List<String[]> rows(String page) {
        throw new UnsupportedOperationException("TODO: implement rows for " + page);
    }
    /** Return only confirmed/current registered member display names for this class; cancelled enrollments are excluded. */
    @Override public List<String> registeredMembers(String className) {
        throw new UnsupportedOperationException("TODO: registeredMembers");
    }
    /** Return readable subscription history lines for the selected member; the UI displays each item on a new line. */
    @Override public List<String> subscriptionHistory(String memberName) {
        throw new UnsupportedOperationException("TODO: subscriptionHistory");
    }
    /** Return readable class-assignment lines for the selected trainer. */
    @Override public List<String> trainerClasses(String trainerName) {
        throw new UnsupportedOperationException("TODO: trainerClasses");
    }
    /** Attempt enrollment, reject an active duplicate and full class, preserve appropriate history, and return a user-facing result message. */
    @Override public String enroll(String memberName, String className) {
        throw new UnsupportedOperationException("TODO: enroll");
    }
    /** Cancel the selected enrollment without deleting history; return a user-facing result message. */
    @Override public String cancel(String memberName, String className) {
        throw new UnsupportedOperationException("TODO: cancel");
    }
}
